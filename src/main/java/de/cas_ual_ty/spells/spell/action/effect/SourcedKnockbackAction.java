package de.cas_ual_ty.spells.spell.action.effect;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.LivingEntityTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.world.phys.Vec3;

public class SourcedKnockbackAction extends AffectTypeAction<LivingEntityTarget>
{
    public static Codec<SourcedKnockbackAction> makeCodec(SpellActionType<SourcedKnockbackAction> type)
    {
        ActionCodecBuilder<SourcedKnockbackAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("strength")), SourcedKnockbackAction::getStrength);
        var field3 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.singleTarget("source")), SourcedKnockbackAction::getSource);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var strength = values.get(field2);
            var source = values.get(field3);
            return new SourcedKnockbackAction(type, activation, multiTargets, strength, source);
        });
    }
    
    public static SourcedKnockbackAction make(Object activation, Object multiTargets, DynamicCtxVar<Double> strength, Object source)
    {
        return new SourcedKnockbackAction(SpellActionTypes.SOURCED_KNOCKBACK.get(), activation.toString(), multiTargets.toString(), strength, source.toString());
    }
    
    protected DynamicCtxVar<Double> strength;
    protected String source;
    
    public SourcedKnockbackAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public SourcedKnockbackAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Double> strength, String source)
    {
        super(type, activation, multiTargets);
        this.strength = strength;
        this.source = source;
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }
    
    public DynamicCtxVar<Double> getStrength()
    {
        return strength;
    }
    
    public String getSource()
    {
        return source;
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget target)
    {
        strength.getValue(ctx).ifPresent(strength ->
        {
            ctx.getTargetGroup(source).getSingleType(TargetTypes.POSITION.get(), source ->
            {
                Vec3 vec = source.getPosition().subtract(target.getPosition()).multiply(1, 0, 1);
                target.getLivingEntity().knockback(strength, vec.x, vec.z);
            });
        });
    }
}
