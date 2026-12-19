package de.cas_ual_ty.spells.spell.action.function;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.SpellsCodecs;
import de.cas_ual_ty.spells.spell.SpellFunction;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import net.minecraft.core.Holder;

import java.util.*;

/**
 * Calls a {@link SpellFunction}: runs its actions in their own, isolated scope (see {@link SpellContext#runFunction}).
 * The function only sees what is mapped in through the three name maps below (each a {@code host -> internal} pair),
 * the builtin variables, and its own parameters; afterwards only the mapped names (renamed back) and the builtin
 * variables are copied back into the caller. Everything else the function created is discarded - so the mappings
 * are the function's whole interface: its inputs and its outputs.
 * <p>
 * {@link #parameters} override specific declared {@link SpellFunction#getParameters()} defaults by name (in the
 * function's own internal namespace, post-mapping). Unlisted parameter names keep the value mapped in under that
 * name, or else the function's own declared default.
 * <p>
 * Each of {@link #activations}/{@link #variables}/{@link #targets} is merged on top of the function's own
 * {@link SpellFunction#getDefaultActivations()}/{@link SpellFunction#getDefaultVariables()}/
 * {@link SpellFunction#getDefaultTargets()}: a caller's entry replaces any default entry with the same host name or
 * the same internal name, all other default entries stay. So a caller only lists what differs from the
 * conventional translation (eg. {@code owner -> _owner}).
 */
public class CallFunctionAction extends SpellAction
{
    public static Codec<CallFunctionAction> makeCodec(SpellActionType<CallFunctionAction> type)
    {
        ActionCodecBuilder<CallFunctionAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(SpellsCodecs.SPELL_FUNCTION.fieldOf("function"), CallFunctionAction::getFunction);
        var field2 = codecBuilder.field(Codec.lazyInitialized(() -> SpellsCodecs.STRING_MAP).optionalFieldOf("activations").xmap(o -> o.orElse(new HashMap<>()), m -> m.isEmpty() ? Optional.empty() : Optional.of(m)), CallFunctionAction::getActivations, "activations", Codec.lazyInitialized(() -> SpellsCodecs.STRING_MAP), new HashMap<>());
        var field3 = codecBuilder.field(Codec.lazyInitialized(() -> SpellsCodecs.STRING_MAP).optionalFieldOf("variables").xmap(o -> o.orElse(new HashMap<>()), m -> m.isEmpty() ? Optional.empty() : Optional.of(m)), CallFunctionAction::getVariables, "variables", Codec.lazyInitialized(() -> SpellsCodecs.STRING_MAP), new HashMap<>());
        var field4 = codecBuilder.field(Codec.lazyInitialized(() -> SpellsCodecs.STRING_MAP).optionalFieldOf("targets").xmap(o -> o.orElse(new HashMap<>()), m -> m.isEmpty() ? Optional.empty() : Optional.of(m)), CallFunctionAction::getTargets, "targets", Codec.lazyInitialized(() -> SpellsCodecs.STRING_MAP), new HashMap<>());
        var field5 = codecBuilder.field(Codec.lazyInitialized(() -> SpellsCodecs.CTX_VAR).listOf().optionalFieldOf("parameters").xmap(o -> o.orElse(new LinkedList<>()), p -> p.isEmpty() ? Optional.empty() : Optional.of(p)), CallFunctionAction::getParameters, "parameters", Codec.lazyInitialized(() -> SpellsCodecs.CTX_VAR).listOf(), new LinkedList<>());
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var function = values.get(field1);
            var activations = values.get(field2);
            var variables = values.get(field3);
            var targets = values.get(field4);
            var parameters = values.get(field5);
            return new CallFunctionAction(type, activation, function, activations, variables, targets, parameters);
        });
    }

    public static CallFunctionAction make(Object activation, Holder<SpellFunction> function, Map<String, String> activations, Map<String, String> variables, Map<String, String> targets, List<CtxVar<?>> parameters)
    {
        return new CallFunctionAction(SpellActionTypes.CALL_FUNCTION.get(), activation.toString(), function, activations, variables, targets, parameters);
    }

    public static CallFunctionAction make(Object activation, Holder<SpellFunction> function, Map<String, String> activations, Map<String, String> variables, Map<String, String> targets)
    {
        return make(activation, function, activations, variables, targets, new LinkedList<>());
    }

    protected Holder<SpellFunction> function;
    protected Map<String, String> activations;
    protected Map<String, String> variables;
    protected Map<String, String> targets;
    protected List<CtxVar<?>> parameters;

    public CallFunctionAction(SpellActionType<?> type)
    {
        super(type);
    }

    public CallFunctionAction(SpellActionType<?> type, String activation, Holder<SpellFunction> function, Map<String, String> activations, Map<String, String> variables, Map<String, String> targets, List<CtxVar<?>> parameters)
    {
        super(type, activation);
        this.function = function;
        this.activations = activations;
        this.variables = variables;
        this.targets = targets;
        this.parameters = parameters;
    }

    public Holder<SpellFunction> getFunction()
    {
        return function;
    }

    public Map<String, String> getActivations()
    {
        return activations;
    }

    public Map<String, String> getVariables()
    {
        return variables;
    }

    public Map<String, String> getTargets()
    {
        return targets;
    }

    public List<CtxVar<?>> getParameters()
    {
        return parameters;
    }

    @Override
    protected void wasActivated(SpellContext ctx)
    {
        SpellFunction fn = function.value();
        ctx.runFunction(fn,
                merge(fn.getDefaultActivations(), activations),
                merge(fn.getDefaultVariables(), variables),
                merge(fn.getDefaultTargets(), targets),
                parameters);
    }

    /**
     * The function's default {@code host -> internal} map with the caller's entries on top: a caller entry replaces
     * every default entry with the same host name or the same internal name.
     */
    public static Map<String, String> merge(Map<String, String> defaults, Map<String, String> caller)
    {
        Map<String, String> merged = new LinkedHashMap<>();
        Collection<String> callerInternals = caller.values();

        defaults.forEach((host, internal) ->
        {
            if(!caller.containsKey(host) && !callerInternals.contains(internal))
            {
                merged.put(host, internal);
            }
        });

        merged.putAll(caller);
        return merged;
    }
}
