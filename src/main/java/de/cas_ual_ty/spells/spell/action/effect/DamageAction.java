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
import net.minecraft.world.damagesource.DamageSource;

public class DamageAction extends AffectTypeAction<LivingEntityTarget>
{
    public static Codec<DamageAction> makeCodec(SpellActionType<DamageAction> type)
    {
        ActionCodecBuilder<DamageAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("damage")), DamageAction::getDamage);
        var field3 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().optionalFieldOf(ParamNames.paramBoolean("direct"), CtxVarTypes.BOOLEAN.get().immediate(true)), DamageAction::getDirect);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var damage = values.get(field2);
            var direct = values.get(field3);
            return new DamageAction(type, activation, multiTargets, damage, direct);
        });
    }
    
    public static DamageAction make(Object activation, Object multiTargets, DynamicCtxVar<Double> damage)
    {
        return make(activation, multiTargets, damage, CtxVarTypes.BOOLEAN.get().immediate(true));
    }

    public static DamageAction make(Object activation, Object multiTargets, DynamicCtxVar<Double> damage, DynamicCtxVar<Boolean> direct)
    {
        return new DamageAction(SpellActionTypes.DAMAGE.get(), activation.toString(), multiTargets.toString(), damage, direct);
    }
    
    protected DynamicCtxVar<Double> damage;
    protected DynamicCtxVar<Boolean> direct;
    
    public DamageAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public DamageAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Double> damage, DynamicCtxVar<Boolean> direct)
    {
        super(type, activation, multiTargets);
        this.damage = damage;
        this.direct = direct;
    }

    public DynamicCtxVar<Boolean> getDirect()
    {
        return direct;
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }
    
    public DynamicCtxVar<Double> getDamage()
    {
        return damage;
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget target)
    {
        damage.getValue(ctx).ifPresent(damage ->
        {
            // vanilla argument order: (direct entity, causing entity). "direct" (default): the damage counts as dealt by
            // the owner (friendly fire/pvp checks, kill credit, retaliation). Otherwise the owner is only the direct entity
            DamageSource source = ctx.owner == null ? ctx.level.damageSources().magic() : ctx.level.damageSources().indirectMagic(ctx.owner, direct.getValue(ctx).orElse(true) ? ctx.owner : null);
            target.getLivingEntity().hurt(source, damage.floatValue());
        });
    }
}
