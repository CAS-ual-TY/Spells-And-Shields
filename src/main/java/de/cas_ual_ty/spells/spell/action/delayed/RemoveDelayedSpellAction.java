package de.cas_ual_ty.spells.spell.action.delayed;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.capability.ChunkDelayedSpellHolder;
import de.cas_ual_ty.spells.capability.DelayedSpellHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;

public class RemoveDelayedSpellAction extends AffectTypeAction<PositionTarget>
{
    public static Codec<RemoveDelayedSpellAction> makeCodec(SpellActionType<RemoveDelayedSpellAction> type)
    {
        ActionCodecBuilder<RemoveDelayedSpellAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("uuid")), RemoveDelayedSpellAction::getUuid);
        var field3 = codecBuilder.optionalField(CtxVarTypes.BOOLEAN.get().refCodec(), ParamNames.paramBoolean("force_activate"), CtxVarTypes.BOOLEAN.get().immediate(false), RemoveDelayedSpellAction::getForceActivate);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var uuid = values.get(field2);
            var forceActivate = values.get(field3);
            return new RemoveDelayedSpellAction(type, activation, multiTargets, uuid, forceActivate);
        });
    }
    
    public static RemoveDelayedSpellAction make(Object activation, Object multiTargets, DynamicCtxVar<String> uuid, DynamicCtxVar<Boolean> forceActivate)
    {
        return new RemoveDelayedSpellAction(SpellActionTypes.REMOVE_DELAYED_SPELL.get(), activation.toString(), multiTargets.toString(), uuid, forceActivate);
    }
    
    protected DynamicCtxVar<String> uuid;
    protected DynamicCtxVar<Boolean> forceActivate;
    
    public RemoveDelayedSpellAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public RemoveDelayedSpellAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<String> uuid, DynamicCtxVar<Boolean> forceActivate)
    {
        super(type, activation, multiTargets);
        this.uuid = uuid;
        this.forceActivate = forceActivate;
    }
    
    public DynamicCtxVar<String> getUuid()
    {
        return uuid;
    }
    
    public DynamicCtxVar<Boolean> getForceActivate()
    {
        return forceActivate;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, PositionTarget target)
    {
        uuid.getValue(ctx).map(SpellsUtil::uuidFromString).ifPresent(uuid1 ->
        {
            boolean force = forceActivate.getValue(ctx).orElse(false);
            
            if(target instanceof EntityTarget entityTarget)
            {
                DelayedSpellHolder.getHolder(entityTarget.getEntity()).ifPresent(holder -> holder.removeDelayedSpell(uuid1, force));
            }
            else
            {
                ChunkDelayedSpellHolder.getHolder(target.getLevel(), target.getPosition()).ifPresent(holder -> holder.removeDelayedSpell(uuid1, force));
            }
        });
    }
}
