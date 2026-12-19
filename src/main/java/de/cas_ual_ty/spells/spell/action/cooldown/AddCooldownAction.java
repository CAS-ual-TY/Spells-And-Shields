package de.cas_ual_ty.spells.spell.action.cooldown;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.capability.SpellHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;

public class AddCooldownAction extends CooldownAction
{
    public static Codec<AddCooldownAction> makeCodec(SpellActionType<AddCooldownAction> type)
    {
        ActionCodecBuilder<AddCooldownAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(slotCodec());
        var field3 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), AddCooldownAction::getAmount);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var target = values.get(field1);
            var slot = values.get(field2);
            var amount = values.get(field3);
            return new AddCooldownAction(type, activation, target, slot, amount);
        });
    }

    public static AddCooldownAction make(Object activation, Object target, DynamicCtxVar<Integer> slot, DynamicCtxVar<Integer> amount)
    {
        return new AddCooldownAction(SpellActionTypes.ADD_COOLDOWN.get(), activation.toString(), target.toString(), slot, amount);
    }

    protected DynamicCtxVar<Integer> amount;

    public AddCooldownAction(SpellActionType<?> type)
    {
        super(type);
    }

    public AddCooldownAction(SpellActionType<?> type, String activation, String target, DynamicCtxVar<Integer> slot, DynamicCtxVar<Integer> amount)
    {
        super(type, activation, target, slot);
        this.amount = amount;
    }

    public DynamicCtxVar<Integer> getAmount()
    {
        return amount;
    }

    @Override
    protected void affectCooldown(SpellContext ctx, SpellHolder spellHolder, int slot)
    {
        amount.getValue(ctx).ifPresent(amount -> spellHolder.setCooldown(slot, spellHolder.getCooldown(slot) + amount));
    }
}
