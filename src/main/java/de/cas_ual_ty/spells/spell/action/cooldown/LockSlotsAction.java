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

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * Locks spell slots for {@code amount} ticks: raises their lock (see {@link SpellHolder#getLock}) to at least that,
 * longer locks stay. Every slot, or only {@code slot} if given. The lock counts down by itself; cooldowns are not
 * touched. Spells check it with {@link HasSlotLockAction} (eg. via the check_can_cast function).
 */
public class LockSlotsAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<LockSlotsAction> makeCodec(SpellActionType<LockSlotsAction> type)
    {
        ActionCodecBuilder<LockSlotsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), LockSlotsAction::getAmount);
        var field3 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().optionalFieldOf(ParamNames.paramInt("slot")), a -> Optional.ofNullable(a.getSlot()));
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var target = values.get(field1);
            var amount = values.get(field2);
            var slot = values.get(field3);
            return new LockSlotsAction(type, activation, target, amount, slot.orElse(null));
        });
    }

    public static LockSlotsAction make(Object activation, Object target, DynamicCtxVar<Integer> amount, @Nullable DynamicCtxVar<Integer> slot)
    {
        return new LockSlotsAction(SpellActionTypes.LOCK_SLOTS.get(), activation.toString(), target.toString(), amount, slot);
    }

    public static LockSlotsAction make(Object activation, Object target, DynamicCtxVar<Integer> amount)
    {
        return make(activation, target, amount, null);
    }

    protected DynamicCtxVar<Integer> amount;
    @Nullable
    protected DynamicCtxVar<Integer> slot;

    public LockSlotsAction(SpellActionType<?> type)
    {
        super(type);
    }

    public LockSlotsAction(SpellActionType<?> type, String activation, String target, DynamicCtxVar<Integer> amount, @Nullable DynamicCtxVar<Integer> slot)
    {
        super(type, activation, target);
        this.amount = amount;
        this.slot = slot;
    }

    public DynamicCtxVar<Integer> getAmount()
    {
        return amount;
    }

    @Nullable
    public DynamicCtxVar<Integer> getSlot()
    {
        return slot;
    }

    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }

    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PlayerTarget target)
    {
        amount.getValue(ctx).ifPresent(amount -> SpellHolder.getSpellHolder(target.getPlayer()).ifPresent(spellHolder ->
        {
            if(slot == null)
            {
                spellHolder.updateLocks(lock -> Math.max(lock, amount));
            }
            else
            {
                slot.getValue(ctx).filter(s -> s >= 0 && s < SpellHolder.SPELL_SLOTS).ifPresent(s -> spellHolder.setLock(s, Math.max(spellHolder.getLock(s), amount)));
            }
        }));
    }
}
