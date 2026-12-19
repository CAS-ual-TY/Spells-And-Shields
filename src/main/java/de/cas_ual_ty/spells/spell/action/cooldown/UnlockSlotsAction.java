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
 * Lifts the lock of spell slots (sets it to 0): every slot, or only {@code slot} if given. Cooldowns are not touched.
 */
public class UnlockSlotsAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<UnlockSlotsAction> makeCodec(SpellActionType<UnlockSlotsAction> type)
    {
        ActionCodecBuilder<UnlockSlotsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().optionalFieldOf(ParamNames.paramInt("slot")), a -> Optional.ofNullable(a.getSlot()));
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var target = values.get(field1);
            var slot = values.get(field2);
            return new UnlockSlotsAction(type, activation, target, slot.orElse(null));
        });
    }

    public static UnlockSlotsAction make(Object activation, Object target, @Nullable DynamicCtxVar<Integer> slot)
    {
        return new UnlockSlotsAction(SpellActionTypes.UNLOCK_SLOTS.get(), activation.toString(), target.toString(), slot);
    }

    public static UnlockSlotsAction make(Object activation, Object target)
    {
        return make(activation, target, null);
    }

    @Nullable
    protected DynamicCtxVar<Integer> slot;

    public UnlockSlotsAction(SpellActionType<?> type)
    {
        super(type);
    }

    public UnlockSlotsAction(SpellActionType<?> type, String activation, String target, @Nullable DynamicCtxVar<Integer> slot)
    {
        super(type, activation, target);
        this.slot = slot;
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
        SpellHolder.getSpellHolder(target.getPlayer()).ifPresent(spellHolder ->
        {
            if(slot == null)
            {
                spellHolder.updateLocks(lock -> 0);
            }
            else
            {
                slot.getValue(ctx).filter(s -> s >= 0 && s < SpellHolder.SPELL_SLOTS).ifPresent(s -> spellHolder.setLock(s, 0));
            }
        });
    }
}
