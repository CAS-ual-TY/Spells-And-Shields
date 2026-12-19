package de.cas_ual_ty.spells.spell.action.mana;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.capability.ManaHolder;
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
import net.minecraft.world.entity.player.Player;

public class BurnManaAction extends AffectTypeAction<LivingEntityTarget>
{
    public static Codec<BurnManaAction> makeCodec(SpellActionType<BurnManaAction> type)
    {
        ActionCodecBuilder<BurnManaAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("amount")), BurnManaAction::getAmount);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var amount = values.get(field2);
            return new BurnManaAction(type, activation, multiTargets, amount);
        });
    }
    
    public static BurnManaAction make(Object activation, Object multiTargets, DynamicCtxVar<Double> amount)
    {
        return new BurnManaAction(SpellActionTypes.BURN_MANA.get(), activation.toString(), multiTargets.toString(), amount);
    }
    
    protected DynamicCtxVar<Double> amount;
    
    public BurnManaAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public BurnManaAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Double> amount)
    {
        super(type, activation, multiTargets);
        this.amount = amount;
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }
    
    public DynamicCtxVar<Double> getAmount()
    {
        return amount;
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget target)
    {
        if(!(target.getLivingEntity() instanceof Player player && player.isCreative()))
        {
            amount.getValue(ctx).ifPresent(amount ->
            {
                ManaHolder.getManaHolder(target.getLivingEntity()).ifPresent(manaHolder ->
                {
                    manaHolder.burn(amount.floatValue());
                });
            });
        }
    }
}
