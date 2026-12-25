package de.cas_ual_ty.spells.spell.action.ai;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.LivingEntityTarget;
import de.cas_ual_ty.spells.spell.target.Target;
import net.minecraft.world.entity.Mob;

public class GetMobTargetAction extends GetTargetAttributeAction<LivingEntityTarget>
{
    public static Codec<GetMobTargetAction> makeCodec(SpellActionType<GetMobTargetAction> type)
    {
        ActionCodecBuilder<GetMobTargetAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.optionalField(Codec.STRING, ParamNames.destinationTarget("target"), "", GetMobTargetAction::getTarget);
        var field3 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("has_target"), "", GetMobTargetAction::getHasTarget);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var target = values.get(field2);
            var hasTarget = values.get(field3);
            return new GetMobTargetAction(type, activation, source, target, hasTarget);
        });
    }
    
    public static GetMobTargetAction make(Object activation, Object source, Object target, String hasTarget)
    {
        return new GetMobTargetAction(SpellActionTypes.GET_MOB_TARGET.get(), activation.toString(), source.toString(), target.toString(), hasTarget);
    }
    
    protected String target;
    protected String hasTarget;
    
    public GetMobTargetAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetMobTargetAction(SpellActionType<?> type, String activation, String source, String target, String hasTarget)
    {
        super(type, activation, source);
        this.target = target;
        this.hasTarget = hasTarget;
        
        if(!target.isEmpty())
        {
            addTargetAttribute(e -> e.getLivingEntity() instanceof Mob mob && mob.getTarget() != null ? Target.of(mob.getTarget()) : null, target);
        }
        
        if(!hasTarget.isEmpty())
        {
            addVariableAttribute(e -> e.getLivingEntity() instanceof Mob mob ? (mob.getTarget() != null) : false, CtxVarTypes.BOOLEAN.get(), hasTarget);
        }
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }
    
    public String getTarget()
    {
        return target;
    }
    
    public String getHasTarget()
    {
        return hasTarget;
    }
}
