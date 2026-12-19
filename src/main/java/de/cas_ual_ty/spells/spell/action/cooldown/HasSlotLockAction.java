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
 * Disables the current activation if the slot is locked (see {@link LockSlotsAction}). Does nothing for slots out of
 * range, eg. -1 when cast via command.
 */
public class HasSlotLockAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<HasSlotLockAction> makeCodec(SpellActionType<HasSlotLockAction> type)
    {
        ActionCodecBuilder<HasSlotLockAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("slot")), HasSlotLockAction::getSlot);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var slot = values.get(field2);
            return new HasSlotLockAction(type, activation, source, slot);
        });
    }

    public static HasSlotLockAction make(Object activation, Object source, DynamicCtxVar<Integer> slot)
    {
        return new HasSlotLockAction(SpellActionTypes.HAS_SLOT_LOCK.get(), activation.toString(), source.toString(), slot);
    }

    protected DynamicCtxVar<Integer> slot;

    public HasSlotLockAction(SpellActionType<?> type)
    {
        super(type);
    }

    public HasSlotLockAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<Integer> slot)
    {
        super(type, activation, source);
        this.slot = slot;
    }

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
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PlayerTarget playerTarget)
    {
        slot.getValue(ctx).filter(s -> s >= 0 && s < SpellHolder.SPELL_SLOTS).ifPresent(slot1 ->
        {
            SpellHolder.getSpellHolder(playerTarget.getPlayer()).ifPresent(spellHolder ->
            {
                if(spellHolder.getLock(slot1) > 0)
                {
                    ctx.deactivate(activation);
                }
            });
        });
    }
}
