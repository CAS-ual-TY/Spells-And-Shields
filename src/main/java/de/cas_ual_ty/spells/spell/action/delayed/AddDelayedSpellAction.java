package de.cas_ual_ty.spells.spell.action.delayed;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.capability.ChunkDelayedSpellHolder;
import de.cas_ual_ty.spells.capability.DelayedSpellHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.SpellsCodecs;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.action.variable.PackTagAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.nbt.CompoundTag;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class AddDelayedSpellAction extends AffectTypeAction<PositionTarget>
{
    public static Codec<AddDelayedSpellAction> makeCodec(SpellActionType<AddDelayedSpellAction> type)
    {
        ActionCodecBuilder<AddDelayedSpellAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.asynchronousActivation("on_remove")), AddDelayedSpellAction::getRemoveActivation);
        var field3 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("tick_time")), AddDelayedSpellAction::getTickTime);
        var field4 = codecBuilder.optionalField(CtxVarTypes.STRING.get().refCodec(), ParamNames.paramString("uuid"), CtxVarTypes.STRING.get().immediate(""), AddDelayedSpellAction::getUuid);
        var field5 = codecBuilder.field(Codec.lazyInitialized(() -> SpellsCodecs.STRING_MAP).optionalFieldOf("events_map").xmap(o -> o.orElse(new HashMap<>()), m -> m.isEmpty() ? Optional.empty() : Optional.of(m)), AddDelayedSpellAction::getEventsMap, "events_map", Codec.lazyInitialized(() -> SpellsCodecs.STRING_MAP), new HashMap<>());
        var field6 = codecBuilder.optionalField(Codec.STRING.listOf(), "captured_variables", List.of(), AddDelayedSpellAction::getCapturedVariables);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var removeActivation = values.get(field2);
            var tickTime = values.get(field3);
            var uuid = values.get(field4);
            var eventsMap = values.get(field5);
            var capturedVariables = values.get(field6);
            return new AddDelayedSpellAction(type, activation, multiTargets, removeActivation, tickTime, uuid, eventsMap, capturedVariables);
        });
    }

    public static AddDelayedSpellAction make(Object activation, Object multiTargets, Object removeActivation, DynamicCtxVar<Integer> tickTime, DynamicCtxVar<String> uuid, Map<String, String> eventsMap, List<String> capturedVariables)
    {
        return new AddDelayedSpellAction(SpellActionTypes.ADD_DELAYED_SPELL.get(), activation.toString(), multiTargets.toString(), removeActivation.toString(), tickTime, uuid, eventsMap, capturedVariables);
    }

    public static AddDelayedSpellAction make(Object activation, Object multiTargets, Object removeActivation, DynamicCtxVar<Integer> tickTime, DynamicCtxVar<String> uuid, Map<String, String> eventsMap)
    {
        return make(activation, multiTargets, removeActivation, tickTime, uuid, eventsMap, List.of());
    }

    protected String removeActivation;
    protected DynamicCtxVar<Integer> tickTime;
    protected DynamicCtxVar<String> uuid;
    protected Map<String, String> eventsMap;
    protected List<String> capturedVariables;
    
    public AddDelayedSpellAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public AddDelayedSpellAction(SpellActionType<?> type, String activation, String multiTargets, String removeActivation, DynamicCtxVar<Integer> tickTime, DynamicCtxVar<String> uuid, Map<String, String> eventsMap, List<String> capturedVariables)
    {
        super(type, activation, multiTargets);
        this.removeActivation = removeActivation;
        this.tickTime = tickTime;
        this.uuid = uuid;
        this.eventsMap = eventsMap;
        this.capturedVariables = capturedVariables;
    }
    
    public String getRemoveActivation()
    {
        return removeActivation;
    }
    
    public DynamicCtxVar<Integer> getTickTime()
    {
        return tickTime;
    }
    
    public DynamicCtxVar<String> getUuid()
    {
        return uuid;
    }
    
    public Map<String, String> getEventsMap()
    {
        return eventsMap;
    }
    
    public List<String> getCapturedVariables()
    {
        return capturedVariables;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, PositionTarget target)
    {
        tickTime.getValue(ctx).ifPresent(tickTime ->
        {
            if(tickTime > 0)
            {
                UUID uuid = this.uuid.getValue(ctx).map(SpellsUtil::uuidFromString).orElse(null);
                CompoundTag captured = PackTagAction.packCapturedVariables(ctx, capturedVariables);
                
                if(target instanceof EntityTarget entityTarget)
                {
                    DelayedSpellHolder.getHolder(entityTarget.getEntity()).ifPresent(holder -> holder.addDelayedSpell(ctx.spell, uuid, removeActivation, tickTime, eventsMap, captured, ctx.getOriginPlayerUuid()));
                }
                else
                {
                    // plain position: world attachment on the chunk containing it
                    ChunkDelayedSpellHolder.getHolder(target.getLevel(), target.getPosition()).ifPresent(holder -> holder.addDelayedSpell(target.getPosition(), ctx.spell, uuid, removeActivation, tickTime, eventsMap, captured, ctx.getOriginPlayerUuid()));
                }
            }
        });
    }
}
