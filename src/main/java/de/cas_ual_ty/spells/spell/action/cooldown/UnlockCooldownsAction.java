package de.cas_ual_ty.spells.spell.action.cooldown;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.capability.SpellHolder;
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

/**
 * Sets every spell slot whose cooldown is at most {@code amount} ticks to 0; longer cooldowns stay. Undoes a {@link RaiseCooldownsAction} lock that has {@code amount} ticks left.
 */
public class UnlockCooldownsAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<UnlockCooldownsAction> makeCodec(SpellActionType<UnlockCooldownsAction> type)
    {
        ActionCodecBuilder<UnlockCooldownsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), UnlockCooldownsAction::getAmount);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var target = values.get(field1);
            var amount = values.get(field2);
            return new UnlockCooldownsAction(type, activation, target, amount);
        });
    }

    public static UnlockCooldownsAction make(Object activation, Object target, DynamicCtxVar<Integer> amount)
    {
        return new UnlockCooldownsAction(SpellActionTypes.UNLOCK_COOLDOWNS.get(), activation.toString(), target.toString(), amount);
    }

    protected DynamicCtxVar<Integer> amount;

    public UnlockCooldownsAction(SpellActionType<?> type)
    {
        super(type);
    }

    public UnlockCooldownsAction(SpellActionType<?> type, String activation, String target, DynamicCtxVar<Integer> amount)
    {
        super(type, activation, target);
        this.amount = amount;
    }

    public DynamicCtxVar<Integer> getAmount()
    {
        return amount;
    }

    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }

    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PlayerTarget target)
    {
        amount.getValue(ctx).ifPresent(amount -> SpellHolder.getSpellHolder(target.getPlayer()).ifPresent(spellHolder -> spellHolder.updateCooldowns(cooldown -> cooldown <= amount ? 0 : cooldown)));
    }
}
