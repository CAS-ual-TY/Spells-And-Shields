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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;

public class SourcedDamageAction extends AffectTypeAction<LivingEntityTarget>
{
    public static Codec<SourcedDamageAction> makeCodec(SpellActionType<SourcedDamageAction> type)
    {
        ActionCodecBuilder<SourcedDamageAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("damage")), SourcedDamageAction::getDamage);
        var field3 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.singleTarget("source")), SourcedDamageAction::getSource);
        var field4 = codecBuilder.field(CtxVarTypes.BOOLEAN.get().refCodec().optionalFieldOf(ParamNames.paramBoolean("direct"), CtxVarTypes.BOOLEAN.get().immediate(true)), SourcedDamageAction::getDirect);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var damage = values.get(field2);
            var source = values.get(field3);
            var direct = values.get(field4);
            return new SourcedDamageAction(type, activation, multiTargets, damage, source, direct);
        });
    }
    
    public static SourcedDamageAction make(Object activation, Object multiTargets, DynamicCtxVar<Double> damage, Object source)
    {
        return make(activation, multiTargets, damage, source, CtxVarTypes.BOOLEAN.get().immediate(true));
    }

    public static SourcedDamageAction make(Object activation, Object multiTargets, DynamicCtxVar<Double> damage, Object source, DynamicCtxVar<Boolean> direct)
    {
        return new SourcedDamageAction(SpellActionTypes.SOURCED_DAMAGE.get(), activation.toString(), multiTargets.toString(), damage, source.toString(), direct);
    }
    
    protected DynamicCtxVar<Double> damage;
    protected String source;
    protected DynamicCtxVar<Boolean> direct;
    
    public SourcedDamageAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public SourcedDamageAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Double> damage, String source, DynamicCtxVar<Boolean> direct)
    {
        super(type, activation, multiTargets);
        this.damage = damage;
        this.source = source;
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
    
    public String getSource()
    {
        return source;
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget target)
    {
        damage.getValue(ctx).ifPresent(damage ->
        {
            ctx.getTargetGroup(source).getSingleType(TargetTypes.ENTITY.get(), entityTarget ->
            {
                Entity entity = entityTarget.getEntity();
                // vanilla argument order: (direct entity, causing entity). "direct" (default): the damage counts as
                // dealt by the source - or, for a projectile, by whoever shot it. That's what vanilla checks for
                // friendly fire and pvp, credits kills to and makes mobs retaliate against.
                // Otherwise there is no causing entity: only the source as direct entity, like it used to be
                Entity causing = null;
                if(direct.getValue(ctx).orElse(true))
                {
                    causing = entity instanceof Projectile projectile && projectile.getOwner() != null ? projectile.getOwner() : entity;
                }
                target.getLivingEntity().hurt(ctx.level.damageSources().indirectMagic(entity, causing), damage.floatValue());
            });
        });
    }
}
