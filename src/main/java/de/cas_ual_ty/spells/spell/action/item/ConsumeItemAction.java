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

public class ConsumeItemAction extends AffectTypeAction<ItemTarget>
{
    public static Codec<ConsumeItemAction> makeCodec(SpellActionType<ConsumeItemAction> type)
    {
        ActionCodecBuilder<ConsumeItemAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.optionalField(CtxVarTypes.INT.get().refCodec(), ParamNames.paramInt("amount"), CtxVarTypes.INT.get().immediate(1), ConsumeItemAction::getAmount);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var amount = values.get(field2);
            return new ConsumeItemAction(type, activation, multiTargets, amount);
        });
    }
    
    public static ConsumeItemAction make(Object activation, Object multiTargets, DynamicCtxVar<Integer> amount)
    {
        return new ConsumeItemAction(SpellActionTypes.CONSUME_ITEM.get(), activation.toString(), multiTargets.toString(), amount);
    }
    
    protected DynamicCtxVar<Integer> amount;
    
    public ConsumeItemAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ConsumeItemAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Integer> amount)
    {
        super(type, activation, multiTargets);
        this.amount = amount;
    }
    
    public DynamicCtxVar<Integer> getAmount()
    {
        return amount;
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, ItemTarget itemTarget)
    {
        amount.getValue(ctx).ifPresent(amount ->
        {
            if(!itemTarget.isCreative())
            {
                itemTarget.getItem().shrink(amount);
            }
        });
    }
    
    @Override
    public ITargetType<ItemTarget> getAffectedType()
    {
        return TargetTypes.ITEM.get();
    }
}
