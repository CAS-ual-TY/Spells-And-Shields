package de.cas_ual_ty.spells.spell.action.mana;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.capability.ManaHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;

public class TryBurnManaAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<TryBurnManaAction> makeCodec(SpellActionType<TryBurnManaAction> type)
    {
        ActionCodecBuilder<TryBurnManaAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("amount")), TryBurnManaAction::getAmount);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var amount = values.get(field2);
            return new TryBurnManaAction(type, activation, singleTarget, amount);
        });
    }
    
    public static TryBurnManaAction make(Object activation, Object singleTarget, DynamicCtxVar<Double> amount)
    {
        return new TryBurnManaAction(SpellActionTypes.TRY_BURN_MANA.get(), activation.toString(), singleTarget.toString(), amount);
    }
    
    protected DynamicCtxVar<Double> amount;
    
    public TryBurnManaAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public TryBurnManaAction(SpellActionType<?> type, String activation, String singleTarget, DynamicCtxVar<Double> amount)
    {
        super(type, activation, singleTarget);
        this.amount = amount;
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
    
    public DynamicCtxVar<Double> getAmount()
    {
        return amount;
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PlayerTarget target)
    {
        if(!target.getPlayer().isCreative())
        {
            amount.getValue(ctx).ifPresent(amount ->
            {
                ManaHolder.getManaHolder(target.getPlayer()).ifPresent(manaHolder ->
                {
                    if(manaHolder.getUsableMana() >= amount)
                    {
                        manaHolder.burn(amount.floatValue());
                    }
                    else
                    {
                        ctx.deactivate(activation);
                    }
                });
            });
        }
    }
}
