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
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;

public class CheckHasDelayedSpellAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<CheckHasDelayedSpellAction> makeCodec(SpellActionType<CheckHasDelayedSpellAction> type)
    {
        ActionCodecBuilder<CheckHasDelayedSpellAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("uuid")), CheckHasDelayedSpellAction::getUuid);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var uuid = values.get(field2);
            return new CheckHasDelayedSpellAction(type, activation, singleTarget, uuid);
        });
    }
    
    public static CheckHasDelayedSpellAction make(Object activation, Object singleTarget, DynamicCtxVar<String> uuid)
    {
        return new CheckHasDelayedSpellAction(SpellActionTypes.CHECK_HAS_DELAYED_SPELL.get(), activation.toString(), singleTarget.toString(), uuid);
    }
    
    protected DynamicCtxVar<String> uuid;
    
    public CheckHasDelayedSpellAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public CheckHasDelayedSpellAction(SpellActionType<?> type, String activation, String singleTarget, DynamicCtxVar<String> uuid)
    {
        super(type, activation, singleTarget);
        this.uuid = uuid;
    }
    
    public DynamicCtxVar<String> getUuid()
    {
        return uuid;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget target)
    {
        uuid.getValue(ctx).map(SpellsUtil::uuidFromString).ifPresent(uuid1 ->
        {
            boolean has;
            
            if(target instanceof EntityTarget entityTarget)
            {
                has = DelayedSpellHolder.getHolder(entityTarget.getEntity()).map(holder -> holder.hasDelayedSpell(uuid1)).orElse(false);
            }
            else
            {
                has = ChunkDelayedSpellHolder.getHolder(target.getLevel(), target.getPosition()).map(holder -> holder.hasDelayedSpell(uuid1)).orElse(false);
            }
            
            if(!has)
            {
                ctx.deactivate(activation);
            }
        });
    }
}
