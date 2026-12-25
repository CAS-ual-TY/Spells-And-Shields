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
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class RepairItemAction extends AffectTypeAction<ItemTarget>
{
    public static Codec<RepairItemAction> makeCodec(SpellActionType<RepairItemAction> type)
    {
        ActionCodecBuilder<RepairItemAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), RepairItemAction::getAmount);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var amount = values.get(field2);
            return new RepairItemAction(type, activation, multiTargets, amount);
        });
    }

    public static RepairItemAction make(Object activation, Object multiTargets, DynamicCtxVar<Integer> amount)
    {
        return new RepairItemAction(SpellActionTypes.REPAIR_ITEM.get(), activation.toString(), multiTargets.toString(), amount);
    }

    protected DynamicCtxVar<Integer> amount;

    public RepairItemAction(SpellActionType<?> type)
    {
        super(type);
    }

    public RepairItemAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Integer> amount)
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
            ItemStack item = itemTarget.getItem();
            
            // a negative amount damages the item, which creative players are spared from
            if(item.isDamageableItem() && (amount > 0 || !itemTarget.isCreative()))
            {
                item.setDamageValue(Mth.clamp(item.getDamageValue() - amount, 0, item.getMaxDamage()));
            }
        });
    }

    @Override
    public ITargetType<ItemTarget> getAffectedType()
    {
        return TargetTypes.ITEM.get();
    }
}
