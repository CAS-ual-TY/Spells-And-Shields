package de.cas_ual_ty.spells.spell.action.item;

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
import de.cas_ual_ty.spells.spell.target.ItemTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public class DamageItemAction extends AffectTypeAction<ItemTarget>
{
    public static Codec<DamageItemAction> makeCodec(SpellActionType<DamageItemAction> type)
    {
        ActionCodecBuilder<DamageItemAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("damage")), DamageItemAction::getDamage);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var damage = values.get(field2);
            return new DamageItemAction(type, activation, multiTargets, damage);
        });
    }
    
    public static DamageItemAction make(Object activation, Object multiTargets, DynamicCtxVar<Integer> damage)
    {
        return new DamageItemAction(SpellActionTypes.DAMAGE_ITEM.get(), activation.toString(), multiTargets.toString(), damage);
    }
    
    protected DynamicCtxVar<Integer> damage;
    
    public DamageItemAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public DamageItemAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Integer> damage)
    {
        super(type, activation, multiTargets);
        this.damage = damage;
    }
    
    public DynamicCtxVar<Integer> getDamage()
    {
        return damage;
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, ItemTarget itemTarget)
    {
        damage.getValue(ctx).ifPresent(damage ->
        {
            if(!itemTarget.isCreative())
            {
                itemTarget.getItem().hurtAndBreak(damage, (ServerLevel) itemTarget.getLevel(), (LivingEntity) null, item -> {});
            }
        });
        
    }
    
    @Override
    public ITargetType<ItemTarget> getAffectedType()
    {
        return TargetTypes.ITEM.get();
    }
}
