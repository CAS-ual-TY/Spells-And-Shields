package de.cas_ual_ty.spells.spell.action.item;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.ItemTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public class TryDamageItemAction extends AffectSingleTypeAction<ItemTarget>
{
    public static Codec<TryDamageItemAction> makeCodec(SpellActionType<TryDamageItemAction> type)
    {
        ActionCodecBuilder<TryDamageItemAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("damage")), TryDamageItemAction::getDamage);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var damage = values.get(field2);
            return new TryDamageItemAction(type, activation, singleTarget, damage);
        });
    }
    
    public static TryDamageItemAction make(Object activation, Object singleTarget, DynamicCtxVar<Integer> damage)
    {
        return new TryDamageItemAction(SpellActionTypes.TRY_DAMAGE_ITEM.get(), activation.toString(), singleTarget.toString(), damage);
    }
    
    protected DynamicCtxVar<Integer> damage;
    
    public TryDamageItemAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public TryDamageItemAction(SpellActionType<?> type, String activation, String singleTarget, DynamicCtxVar<Integer> damage)
    {
        super(type, activation, singleTarget);
        this.damage = damage;
    }
    
    public DynamicCtxVar<Integer> getDamage()
    {
        return damage;
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, ItemTarget itemTarget)
    {
        damage.getValue(ctx).ifPresent(damage ->
        {
            if(itemTarget.getItem().getMaxDamage() - itemTarget.getItem().getDamageValue() < damage)
            {
                ctx.deactivate(activation);
                return;
            }
            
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
