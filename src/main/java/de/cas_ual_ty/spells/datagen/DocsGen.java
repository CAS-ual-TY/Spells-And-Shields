package de.cas_ual_ty.spells.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.SpellFunctions;
import de.cas_ual_ty.spells.registers.SpellTrees;
import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.registers.SpellsCodecs;
import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import de.cas_ual_ty.spells.spell.action.ActionField;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Generates {@code src/generated/docs/actions.json} - machine-readable documentation of every registered spell
 * action type, consumed by the wiki (Spells-and-Shields-Wiki, {@code <ActionParams />} component).
 * Written outside {@code resources} on purpose so it never ends up in the mod jar.
 * <p>
 * Per action type:
 * <ul>
 *     <li>{@code params}: every JSON key, in codec order, read via {@link MapCodec#keys} (no changes to actions needed).
 *     The key itself encodes kind and value type thanks to the {@link de.cas_ual_ty.spells.spell.action.ParamNames}
 *     convention ({@code d/double/x}, {@code ts/x}, {@code a/x}, ...), so that is parsed from the key.</li>
 *     <li>{@code required}: removal probe - drop one key, decode again; decodes fine -> optional. Primary source is a
 *     synthetic dummy instance built from the key conventions ({@link #probeSynthetic}), fallback (and cross-check,
 *     disagreements are logged) is the same probe on every real usage in the generated spells/functions.
 *     {@code null} only if neither could decide.</li>
 *     <li>{@code default} of optional keys: read from the action's {@link ActionCodecBuilder} fields (only where
 *     the action records one, see {@link ActionField#optional}), encoded like in the data pack.</li>
 *     <li>{@code used_by} and one real {@code example} (encoded exactly as it appears in the data pack).</li>
 * </ul>
 * Descriptions are not derivable from codecs; those are hand-written in the wiki.
 */
public class DocsGen implements DataProvider
{
    protected final PackOutput output;
    protected final CompletableFuture<HolderLookup.Provider> registries;
    protected String firstFunctionId = null;
    protected int dummyAttempts = 0;

    public DocsGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        this.output = output;
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache)
    {
        return registries.thenCompose(lookup ->
        {
            DynamicOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, lookup);

            Map<String, ActionInfo> infos = new HashMap<>();

            // a real function id, used as dummy value for function references in the synthetic probe
            firstFunctionId = lookup.lookupOrThrow(SpellFunctions.REGISTRY_KEY).listElementIds()
                    .map(k -> k.location().toString()).sorted().findFirst().orElse(null);

            // usages: read the JSON files the Registries provider wrote earlier in this run (providers run in
            // order) - exactly what pack makers see, and no re-encoding of registry objects (holder references
            // like call_function's "function" don't survive that). Spells first, then functions, sorted by id.
            Path data = output.getOutputFolder(PackOutput.Target.DATA_PACK);
            readUsages(data, Spells.REGISTRY_KEY.location(), json -> topLevelActions(json, "s6/spell_actions"), "spell", infos, ops);
            readUsages(data, SpellFunctions.REGISTRY_KEY.location(), json -> topLevelActions(json, "f5/actions"), "function", infos, ops);
            readUsages(data, SpellTrees.REGISTRY_KEY.location(), this::nodeOverrideActions, "spell_tree", infos, ops);

            JsonObject actions = new JsonObject();

            SpellActionTypes.REGISTRY.entrySet().stream()
                    .sorted(Comparator.comparing(e -> e.getKey().location().toString()))
                    .forEach(e -> actions.add(e.getKey().location().toString(), describe(e.getValue(), infos.get(e.getKey().location().toString()), ops)));

            JsonObject root = new JsonObject();
            root.addProperty("_comment", "Generated by DocsGen (mod datagen). Do not edit by hand.");
            root.add("actions", actions);

            Path path = output.getOutputFolder().getParent().resolve("docs").resolve("actions.json");
            return DataProvider.saveStable(cache, root, path);
        });
    }

    /**
     * Walks {@code data/<namespace>/<registry namespace>/<registry path>/**.json} for every namespace and records
     * each action the extractor finds. The extractor returns action lists by a suffix for the usage id
     * ("" for the file itself, eg. "#node_id" for a spell tree node).
     */
    protected void readUsages(Path data, ResourceLocation registry, Function<JsonObject, Map<String, JsonArray>> extractor, String kind, Map<String, ActionInfo> infos, DynamicOps<JsonElement> ops)
    {
        List<Map.Entry<String, JsonArray>> files = new ArrayList<>();

        try(DirectoryStream<Path> namespaces = Files.newDirectoryStream(data))
        {
            for(Path ns : namespaces)
            {
                Path dir = ns.resolve(registry.getNamespace()).resolve(registry.getPath());

                if(!Files.isDirectory(dir))
                {
                    continue;
                }

                try(Stream<Path> walk = Files.walk(dir))
                {
                    for(Path file : walk.filter(p -> p.toString().endsWith(".json")).toList())
                    {
                        String rel = dir.relativize(file).toString().replace('\\', '/');
                        String id = ns.getFileName() + ":" + rel.substring(0, rel.length() - ".json".length());

                        try(Reader reader = Files.newBufferedReader(file))
                        {
                            JsonElement json = JsonParser.parseReader(reader);

                            if(json.isJsonObject())
                            {
                                extractor.apply(json.getAsJsonObject()).forEach((suffix, array) -> files.add(Map.entry(id + suffix, array)));
                            }
                        }
                    }
                }
            }
        }
        catch(IOException e)
        {
            SpellsAndShields.LOGGER.error("DocsGen: could not read {} files from {}", kind, data, e);
        }

        files.sort(Map.Entry.comparingByKey());

        for(Map.Entry<String, JsonArray> file : files)
        {
            for(JsonElement action : file.getValue())
            {
                if(action.isJsonObject() && action.getAsJsonObject().get("type") instanceof JsonPrimitive type)
                {
                    String typeId = ResourceLocation.parse(type.getAsString()).toString();
                    recordUsage(infos.computeIfAbsent(typeId, t -> new ActionInfo()), ops, action.getAsJsonObject(), kind + ":" + file.getKey());
                }
            }
        }
    }

    protected Map<String, JsonArray> topLevelActions(JsonObject json, String key)
    {
        return json.get(key) instanceof JsonArray array ? Map.of("", array) : Map.of();
    }

    /**
     * Actions from {@code n3/overrides} of every node in the tree, keyed "#node_id".
     */
    protected Map<String, JsonArray> nodeOverrideActions(JsonObject tree)
    {
        Map<String, JsonArray> found = new LinkedHashMap<>();
        if(tree.get("t3/root_nodes") instanceof JsonArray roots)
        {
            for(JsonElement root : roots)
            {
                if(root instanceof JsonObject rootNode)
                {
                    collectNodeOverrideActions(rootNode, found);
                }
            }
        }
        return found;
    }

    private void collectNodeOverrideActions(JsonObject node, Map<String, JsonArray> found)
    {
        if(node.get("n3/overrides") instanceof JsonObject overrides && overrides.get("s6/spell_actions") instanceof JsonArray array)
        {
            String nodeId = node.get("n1/node_id") instanceof JsonPrimitive id ? id.getAsString() : "?";
            found.put("#" + nodeId, array);
        }

        if(node.get("n8/child_nodes") instanceof JsonArray children)
        {
            for(JsonElement child : children)
            {
                if(child instanceof JsonObject childNode)
                {
                    collectNodeOverrideActions(childNode, found);
                }
            }
        }
    }

    protected void recordUsage(ActionInfo info, DynamicOps<JsonElement> ops, JsonObject json, String usedBy)
    {
        info.usedBy.add(usedBy);

        if(info.example == null)
        {
            info.example = json;
        }

        // removal probe only makes sense if the usage itself decodes
        if(!decodes(json, ops))
        {
            SpellsAndShields.LOGGER.warn("DocsGen: usage in {} does not decode on its own, not probed", usedBy);
            return;
        }

        for(String key : json.keySet())
        {
            if(key.equals("type") || info.optional.contains(key))
            {
                continue;
            }

            JsonObject without = json.deepCopy();
            without.remove(key);

            if(decodes(without, ops))
            {
                info.optional.add(key);
                info.required.remove(key);
            }
            else
            {
                info.required.add(key);
            }
        }
    }

    protected JsonObject describe(SpellActionType<?> type, ActionInfo info, DynamicOps<JsonElement> ops)
    {
        JsonObject o = new JsonObject();

        try
        {
            SpellAction instance = type.makeInstance();
            String pkg = instance.getClass().getPackageName();
            o.addProperty("category", pkg.substring(pkg.lastIndexOf('.') + 1));
            o.addProperty("class", instance.getClass().getSimpleName());
        }
        catch(Exception e)
        {
            o.addProperty("category", "unknown");
        }

        JsonArray params = new JsonArray();
        List<String> keys = keysOf(type.getCodec(), ops);

        if(keys == null)
        {
            // not a plain record codec: fall back to whatever keys real usages show
            keys = info != null && info.example != null ? new ArrayList<>(info.example.keySet()) : new ArrayList<>();
            keys.remove("type");
            o.addProperty("keys_from_usage_only", true);
        }

        // primary: synthetic probe (uniform, covers every key); fallback + cross-check: probe on real usages
        Set<String> synthRequired = new HashSet<>();
        Set<String> synthOptional = new HashSet<>();
        probeSynthetic(type, keys, ops, synthRequired, synthOptional);
        Map<String, JsonElement> defaults = defaultsOf(type.getCodec(), ops);

        for(String key : keys)
        {
            if(key.equals("type"))
            {
                continue;
            }

            JsonObject p = parseKey(key);

            Boolean synth = synthRequired.contains(key) ? Boolean.TRUE : synthOptional.contains(key) ? Boolean.FALSE : null;
            Boolean usage = info == null ? null : info.required.contains(key) ? Boolean.TRUE : info.optional.contains(key) ? Boolean.FALSE : null;

            if(synth != null && usage != null && !synth.equals(usage))
            {
                SpellsAndShields.LOGGER.warn("DocsGen: {} key {} - synthetic probe says required={}, usage probe says required={}; using synthetic",
                        SpellActionTypes.REGISTRY.getKey(type), key, synth, usage);
            }

            Boolean required = synth != null ? synth : usage;

            if(required == null && defaults.containsKey(key))
            {
                // a recorded default means optional, even if no probe could decide (eg. no usage writes the key anymore)
                required = false;
            }

            if(required != null)
            {
                p.addProperty("required", required);
            }
            else
            {
                p.add("required", null);
            }

            if(defaults.containsKey(key))
            {
                p.add("default", defaults.get(key));
            }

            params.add(p);
        }

        o.add("params", params);

        JsonArray usedBy = new JsonArray();
        if(info != null)
        {
            info.usedBy.forEach(usedBy::add);
        }
        o.add("used_by", usedBy);

        if(info != null && info.example != null)
        {
            o.add("example", info.example);
        }

        return o;
    }

    /**
     * Builds a dummy instance from the key conventions (names -> "x", dynamic values -> "<< x >>", immediates ->
     * a neutral literal). If that decodes, every key is probed by removal. Keys without a dummy value that still
     * decode are optional. If the dummy doesn't decode (exotic non-dynamic fields), nothing is concluded.
     */
    protected void probeSynthetic(SpellActionType<?> type, List<String> keys, DynamicOps<JsonElement> ops, Set<String> required, Set<String> optional)
    {
        ResourceKey<SpellActionType<?>> id = SpellActionTypes.REGISTRY.getResourceKey(type).orElse(null);

        if(id == null)
        {
            return;
        }

        JsonObject base = new JsonObject();
        base.addProperty("type", id.location().toString());
        List<String> unknown = new ArrayList<>();

        for(String key : keys)
        {
            if(key.equals("type"))
            {
                continue;
            }

            JsonElement value = dummyValue(parseKey(key));

            if(value != null)
            {
                base.add(key, value);
            }
            else
            {
                unknown.add(key);
            }
        }

        // keys without an obvious dummy (item stacks, function references, lists, ...): try every combination of
        // generic candidates (each also as "left out") until the dummy decodes
        dummyAttempts = 0;
        JsonObject dummy = findDecodingDummy(base, unknown, 0, ops);

        if(dummy == null)
        {
            return;
        }

        for(String key : keys)
        {
            if(key.equals("type"))
            {
                continue;
            }

            if(!dummy.has(key))
            {
                optional.add(key);
                continue;
            }

            JsonObject without = dummy.deepCopy();
            without.remove(key);
            (decodes(without, ops) ? optional : required).add(key);
        }
    }

    protected JsonObject findDecodingDummy(JsonObject current, List<String> unknown, int index, DynamicOps<JsonElement> ops)
    {
        if(++dummyAttempts > 100000)
        {
            return null; // give up, combinatorial explosion
        }

        if(index >= unknown.size())
        {
            return decodes(current, ops) ? current : null;
        }

        // null = leave the key out
        List<JsonElement> candidates = new ArrayList<>();
        candidates.add(null);
        candidates.add(new JsonPrimitive("x"));
        candidates.add(new JsonArray());
        candidates.add(new JsonObject());
        candidates.add(new JsonPrimitive(0));
        candidates.add(new JsonPrimitive(false));
        JsonObject stack = new JsonObject();
        stack.addProperty("id", "minecraft:stone");
        candidates.add(stack);
        candidates.add(new JsonPrimitive("minecraft:stone"));
        if(firstFunctionId != null)
        {
            candidates.add(new JsonPrimitive(firstFunctionId));
        }

        for(JsonElement candidate : candidates)
        {
            JsonObject next = current.deepCopy();

            if(candidate != null)
            {
                next.add(unknown.get(index), candidate);
            }

            JsonObject found = findDecodingDummy(next, unknown, index + 1, ops);

            if(found != null)
            {
                return found;
            }
        }

        return null;
    }

    protected static JsonElement dummyValue(JsonObject param)
    {
        String kind = param.get("kind").getAsString();

        if(!kind.equals("parameter"))
        {
            return new JsonPrimitive("x");
        }

        if(param.get("dynamic").getAsBoolean())
        {
            return new JsonPrimitive("<< x >>");
        }

        if(!param.has("value_type"))
        {
            return null;
        }

        return switch(param.get("value_type").getAsString())
        {
            case "int" -> new JsonPrimitive(0);
            case "double" -> new JsonPrimitive(0D);
            case "boolean" -> new JsonPrimitive(false);
            case "string" -> new JsonPrimitive("x");
            case "tag" -> new JsonObject();
            default -> null;
        };
    }

    protected static boolean decodes(JsonObject json, DynamicOps<JsonElement> ops)
    {
        try
        {
            return SpellsCodecs.SPELL_ACTION.parse(ops, json).isSuccess();
        }
        catch(Exception e)
        {
            return false;
        }
    }

    /**
     * The defaults of the optional keys, by key, if the codec is an {@link ActionCodecBuilder} one.
     */
    protected static Map<String, JsonElement> defaultsOf(Codec<?> codec, DynamicOps<JsonElement> ops)
    {
        Map<String, JsonElement> defaults = new LinkedHashMap<>();

        for(ActionField<?, ?> field : ActionCodecBuilder.fieldsOf(codec))
        {
            if(field.defaultValue() != null)
            {
                encodeDefault(field.defaultValue(), ops).ifPresent(json -> defaults.put(field.defaultValue().key(), json));
            }
        }

        return defaults;
    }

    protected static <F> Optional<JsonElement> encodeDefault(ActionField.Default<F> defaultValue, DynamicOps<JsonElement> ops)
    {
        return defaultValue.valueCodec().encodeStart(ops, defaultValue.value()).result();
    }

    protected static List<String> keysOf(Codec<?> codec, DynamicOps<JsonElement> ops)
    {
        if(codec instanceof MapCodec.MapCodecCodec<?> mapCodecCodec)
        {
            // keys() of a RecordCodecBuilder codec concatenates encoder + decoder keys -> every key twice, dedupe keeping
            // order (ActionCodecBuilder lists each key once, the dedupe is harmless there)
            Set<String> keys = new LinkedHashSet<>();
            mapCodecCodec.codec().keys(ops).forEach(k -> keys.add(k.getAsString()));
            return new ArrayList<>(keys);
        }

        return null;
    }

    /**
     * Splits a key following the ParamNames convention into name/kind/value type.
     */
    protected static JsonObject parseKey(String key)
    {
        JsonObject p = new JsonObject();
        p.addProperty("key", key);

        String[] parts = key.split("/");
        String name = parts[parts.length - 1];
        String kind = "parameter";
        String valueType = null;
        boolean dynamic = false;

        if(key.equals("activation"))
        {
            kind = "trigger";
        }
        else if(parts.length >= 2)
        {
            switch(parts[0])
            {
                case "a" -> kind = "activation";
                case "ad" -> kind = "delayed_activation";
                case "t" -> kind = "target";
                case "ts" -> kind = "targets";
                case "td" -> kind = "target_destination";
                case "var" -> kind = name.startsWith("operant") ? "input_variable" : "output_variable";
                case "d" ->
                {
                    dynamic = true;
                    if(parts.length >= 3)
                    {
                        valueType = parts[1];
                    }
                }
                default -> valueType = parts[0];
            }
        }

        p.addProperty("name", name);
        p.addProperty("kind", kind);
        if(valueType != null)
        {
            p.addProperty("value_type", valueType);
        }
        p.addProperty("dynamic", dynamic);
        return p;
    }

    @Override
    public String getName()
    {
        return "Spells & Shields Docs (actions.json)";
    }

    protected static class ActionInfo
    {
        final Set<String> usedBy = new LinkedHashSet<>();
        final Set<String> required = new LinkedHashSet<>();
        final Set<String> optional = new LinkedHashSet<>();
        JsonObject example = null;
    }
}
