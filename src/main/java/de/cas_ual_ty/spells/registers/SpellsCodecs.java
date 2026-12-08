package de.cas_ual_ty.spells.registers;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.cas_ual_ty.spells.progression.SpellNode;
import de.cas_ual_ty.spells.progression.SpellTree;
import de.cas_ual_ty.spells.requirement.Requirement;
import de.cas_ual_ty.spells.requirement.RequirementType;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellFunction;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.SpellOverrides;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.icon.SpellIcon;
import de.cas_ual_ty.spells.spell.icon.SpellIconType;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;

import java.util.*;

public class SpellsCodecs
{
    public static Codec<Holder<Spell>> SPELL;
    public static Codec<Holder<SpellTree>> SPELL_TREE;
    public static Codec<Holder<SpellFunction>> SPELL_FUNCTION;
    
    public static Codec<RequirementType<?>> REQUIREMENT_TYPE;
    public static Codec<SpellActionType<?>> SPELL_ACTION_TYPE;
    public static Codec<CtxVarType<?>> CTX_VAR_TYPE;
    public static Codec<SpellIconType<?>> SPELL_ICON_TYPE;
    public static Codec<ITargetType<?>> TARGET_TYPE;
    
    public static Codec<Requirement> REQUIREMENT;
    public static Codec<SpellAction> SPELL_ACTION;
    public static Codec<CtxVar<?>> CTX_VAR;
    public static Codec<SpellIcon> SPELL_ICON;
    
    public static Codec<SpellNode> SPELL_NODE;
    public static Codec<SpellOverrides> SPELL_OVERRIDES;
    public static Codec<SpellOverrides> SPELL_OVERRIDES_SYNC;
    public static Codec<SpellTree> SPELL_TREE_CONTENTS;
    public static Codec<SpellTree> SPELL_TREE_SYNC;
    
    public static Codec<Spell> SPELL_CONTENTS;
    public static Codec<Spell> SPELL_SYNC;
    public static Codec<SpellFunction> SPELL_FUNCTION_CONTENTS;

    public static Codec<Map<String, String>> STRING_MAP;

    public static void makeCodecs(IEventBus modEventBus)
    {
        SPELL = Codec.lazyInitialized(() -> RegistryFileCodec.create(Spells.REGISTRY_KEY, Codec.lazyInitialized(() -> SPELL_CONTENTS), false));
        SPELL_TREE = Codec.lazyInitialized(() -> RegistryFixedCodec.create(SpellTrees.REGISTRY_KEY));
        SPELL_FUNCTION = Codec.lazyInitialized(() -> RegistryFileCodec.create(SpellFunctions.REGISTRY_KEY, Codec.lazyInitialized(() -> SPELL_FUNCTION_CONTENTS), false));

        REQUIREMENT_TYPE = Codec.lazyInitialized(() -> RequirementTypes.REGISTRY.byNameCodec());
        CTX_VAR_TYPE = Codec.lazyInitialized(() -> CtxVarTypes.REGISTRY.byNameCodec());
        SPELL_ACTION_TYPE = Codec.lazyInitialized(() -> SpellActionTypes.REGISTRY.byNameCodec());
        SPELL_ICON_TYPE = Codec.lazyInitialized(() -> SpellIconTypes.REGISTRY.byNameCodec());
        TARGET_TYPE = Codec.lazyInitialized(() -> TargetTypes.REGISTRY.byNameCodec());
        
        REQUIREMENT = Codec.lazyInitialized(() -> REQUIREMENT_TYPE.dispatch("type", Requirement::getType, type -> MapCodec.assumeMapUnsafe(type.getCodec())));
        SPELL_ACTION = Codec.lazyInitialized(() -> SPELL_ACTION_TYPE.dispatch("type", SpellAction::getType, type -> MapCodec.assumeMapUnsafe(type.getCodec())));
        CTX_VAR = Codec.lazyInitialized(() -> CTX_VAR_TYPE.dispatch("type", CtxVar::getType, type -> MapCodec.assumeMapUnsafe(type.getCodec())));
        SPELL_ICON = Codec.lazyInitialized(() -> SPELL_ICON_TYPE.dispatch("type", SpellIcon::getType, type -> MapCodec.assumeMapUnsafe(type.getCodec())));
        
        // same keys as the spell, all optional; see SpellOverrides for how each one is applied
        SPELL_OVERRIDES = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
                ComponentSerialization.CODEC.optionalFieldOf("s1/title").forGetter(SpellOverrides::getTitle),
                Codec.lazyInitialized(() -> SPELL_ICON).optionalFieldOf("s2/icon").forGetter(SpellOverrides::getIcon),
                ComponentSerialization.CODEC.listOf().optionalFieldOf("s3/tooltip").forGetter(SpellOverrides::getTooltip),
                Codec.lazyInitialized(() -> CTX_VAR).listOf().optionalFieldOf("s4/spell_parameters").xmap(o -> o.<List<CtxVar<?>>>map(LinkedList::new).orElseGet(LinkedList::new), l -> l.isEmpty() ? Optional.empty() : Optional.of(l)).forGetter(SpellOverrides::getParameters),
                Codec.lazyInitialized(() -> STRING_MAP).optionalFieldOf("s5/spell_events").xmap(o -> o.<Map<String, String>>map(LinkedHashMap::new).orElseGet(LinkedHashMap::new), m -> m.isEmpty() ? Optional.empty() : Optional.of(m)).forGetter(SpellOverrides::getEvents),
                Codec.lazyInitialized(() -> SPELL_ACTION).listOf().optionalFieldOf("s6/spell_actions").forGetter(SpellOverrides::getSpellActions)
        ).apply(instance, (title, icon, tooltip, parameters, events, actions) -> new SpellOverrides(title.orElse(null), icon.orElse(null), tooltip.orElse(null), parameters, events, actions.orElse(null)))));
        
        // what the client needs to show a node/slot: no events, no actions
        SPELL_OVERRIDES_SYNC = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
                ComponentSerialization.CODEC.optionalFieldOf("s1/title").forGetter(SpellOverrides::getTitle),
                Codec.lazyInitialized(() -> SPELL_ICON).optionalFieldOf("s2/icon").forGetter(SpellOverrides::getIcon),
                ComponentSerialization.CODEC.listOf().optionalFieldOf("s3/tooltip").forGetter(SpellOverrides::getTooltip),
                Codec.lazyInitialized(() -> CTX_VAR).listOf().optionalFieldOf("s4/spell_parameters").xmap(o -> o.<List<CtxVar<?>>>map(LinkedList::new).orElseGet(LinkedList::new), l -> l.isEmpty() ? Optional.empty() : Optional.of(l)).forGetter(SpellOverrides::getParameters)
        ).apply(instance, (title, icon, tooltip, parameters) -> new SpellOverrides(title.orElse(null), icon.orElse(null), tooltip.orElse(null), parameters, new LinkedHashMap<>(), null))));
        
        SPELL_NODE = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("n1/node_id").forGetter(SpellNode::getNodeId),
                Codec.lazyInitialized(() -> SPELL).fieldOf("n2/spell_id").forGetter(node -> node.getSpellInstance().getSpell()),
                Codec.lazyInitialized(() -> SPELL_OVERRIDES).optionalFieldOf("n3/overrides").xmap(o -> o.orElseGet(SpellOverrides::new), o -> o.isEmpty() ? Optional.empty() : Optional.of(o)).forGetter(node -> node.getSpellInstance().getOverrides()),
                Codec.INT.fieldOf("n4/level_cost").forGetter(SpellNode::getLevelCost),
                REQUIREMENT.listOf().optionalFieldOf("n5/hidden_requirements").xmap(o -> o.orElse(new LinkedList<>()), r -> Optional.of(r).map(l -> l.isEmpty() ? null : l)).forGetter(SpellNode::getHiddenRequirements),
                REQUIREMENT.listOf().optionalFieldOf("n6/learn_requirements").xmap(o -> o.orElse(new LinkedList<>()), r -> Optional.of(r).map(l -> l.isEmpty() ? null : l)).forGetter(SpellNode::getLearnRequirements),
                Codec.intRange(0, 2).optionalFieldOf("n7/node_frame").xmap(o -> o.orElse(0), f -> Optional.of(f).map(i -> i <= 0 ? null : i)).forGetter(SpellNode::getFrame),
                Codec.lazyInitialized(() -> SPELL_NODE).listOf().fieldOf("n8/child_nodes").forGetter(SpellNode::getChildren)
        ).apply(instance, (id, spell, overrides, levelCost, hiddenRequirements, learnRequirements, frame, children) -> new SpellNode(id, SpellInstance.direct(spell, overrides), levelCost, hiddenRequirements, learnRequirements, children, frame))));
        
        SPELL_TREE_CONTENTS = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
                ComponentSerialization.CODEC.fieldOf("t1/title").forGetter(SpellTree::getTitle),
                SPELL_ICON.fieldOf("t2/icon").forGetter(SpellTree::getIcon),
                SPELL_NODE.listOf().fieldOf("t3/root_nodes").xmap(l -> (List<SpellNode>) new LinkedList<>(l), l -> l).forGetter(SpellTree::getRoots),
                REQUIREMENT.listOf().optionalFieldOf("t4/hidden_requirements").xmap(o -> o.<List<Requirement>>map(LinkedList::new).orElseGet(LinkedList::new), r -> r.isEmpty() ? Optional.empty() : Optional.of(r)).forGetter(SpellTree::getHiddenRequirements),
                REQUIREMENT.listOf().optionalFieldOf("t5/learn_requirements").xmap(o -> o.<List<Requirement>>map(LinkedList::new).orElseGet(LinkedList::new), r -> r.isEmpty() ? Optional.empty() : Optional.of(r)).forGetter(SpellTree::getLearnRequirements)
        ).apply(instance, SpellTree::new)));
        
        SPELL_TREE_SYNC = Codec.unit(() -> new SpellTree());
        
        SPELL_CONTENTS = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
                ComponentSerialization.CODEC.fieldOf("s1/title").forGetter(Spell::getTitle),
                Codec.lazyInitialized(() -> SPELL_ICON).fieldOf("s2/icon").forGetter(Spell::getIcon),
                ComponentSerialization.CODEC.listOf().fieldOf("s3/tooltip").forGetter(Spell::getTooltip),
                CTX_VAR.listOf().fieldOf("s4/spell_parameters").forGetter(Spell::getParameters),
                Codec.lazyInitialized(() -> STRING_MAP).fieldOf("s5/spell_events").forGetter(Spell::getEvents),
                Codec.lazyInitialized(() -> SPELL_ACTION).listOf().fieldOf("s6/spell_actions").forGetter(Spell::getSpellActions)
        ).apply(instance, Spell::new)));
        
        SPELL_SYNC = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
                ComponentSerialization.CODEC.fieldOf("s1/title").forGetter(Spell::getTitle),
                Codec.lazyInitialized(() -> SPELL_ICON).fieldOf("s2/icon").forGetter(Spell::getIcon),
                ComponentSerialization.CODEC.listOf().fieldOf("s3/tooltip").forGetter(s -> s.getTooltip().isEmpty() ? ImmutableList.of(Component.empty()) : s.getTooltip()),
                // parameters are synced so tooltip placeholders ({damage}, {bar:mana:mana_cost}, ...) can show their values
                CTX_VAR.listOf().fieldOf("s4/spell_parameters").forGetter(Spell::getParameters)
        ).apply(instance, (title, icon, tooltip, parameters) -> new Spell(title, icon, tooltip, parameters, new HashMap<>(), new LinkedList<>()))));

        SPELL_FUNCTION_CONTENTS = Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
                CTX_VAR.listOf().fieldOf("f1/parameters").forGetter(SpellFunction::getParameters),
                Codec.lazyInitialized(() -> STRING_MAP).optionalFieldOf("f2/map_activations").xmap(o -> o.orElse(new HashMap<>()), m -> m.isEmpty() ? Optional.empty() : Optional.of(m)).forGetter(SpellFunction::getDefaultActivations),
                Codec.lazyInitialized(() -> STRING_MAP).optionalFieldOf("f3/map_variables").xmap(o -> o.orElse(new HashMap<>()), m -> m.isEmpty() ? Optional.empty() : Optional.of(m)).forGetter(SpellFunction::getDefaultVariables),
                Codec.lazyInitialized(() -> STRING_MAP).optionalFieldOf("f4/map_targets").xmap(o -> o.orElse(new HashMap<>()), m -> m.isEmpty() ? Optional.empty() : Optional.of(m)).forGetter(SpellFunction::getDefaultTargets),
                Codec.lazyInitialized(() -> SPELL_ACTION).listOf().fieldOf("f5/actions").forGetter(SpellFunction::getActions)
        ).apply(instance, (parameters, defaultActivations, defaultVariables, defaultTargets, actions) -> new SpellFunction(parameters, actions, defaultActivations, defaultVariables, defaultTargets))));

        STRING_MAP = new PrimitiveCodec<>()
        {
            @Override
            public <T> DataResult<Map<String, String>> read(DynamicOps<T> ops, T input0)
            {
                if(ops == JsonOps.INSTANCE || ops == JsonOps.COMPRESSED || ops instanceof RegistryOps)
                {
                    JsonElement input = (JsonElement) input0;
                    if(input.isJsonObject())
                    {
                        JsonObject jsonMap = input.getAsJsonObject();
                        Map<String, String> map = new HashMap<>();
                        for(String key : jsonMap.keySet())
                        {
                            JsonElement value = jsonMap.get(key);
                            if(value.isJsonPrimitive() && value.getAsJsonPrimitive().isString())
                            {
                                map.put(key, value.getAsString());
                            }
                            else
                            {
                                return DataResult.error(() -> "Value with key " + key + " is not a string");
                            }
                        }
                        
                        return DataResult.success(map);
                    }
                    else
                    {
                        DataResult.error(() -> "Not a json object");
                    }
                }
                
                return DataResult.error(() -> "Codec only works on JsonOps");
            }
            
            @Override
            public <T> T write(DynamicOps<T> ops, Map<String, String> value)
            {
                if(ops == JsonOps.INSTANCE || ops == JsonOps.COMPRESSED || ops instanceof RegistryOps)
                {
                    JsonObject jsonMap = new JsonObject();
                    value.forEach(jsonMap::addProperty);
                    return (T) jsonMap;
                }
                
                return ops.empty();
            }
        };
    }
}
