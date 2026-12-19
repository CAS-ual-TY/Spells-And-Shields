package de.cas_ual_ty.spells.spell.action.cooldown;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.capability.SpellHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;

public class GetSlotLockAction extends GetTargetAttributeAction<PlayerTarget>
{
    public static Codec<GetSlotLockAction> makeCodec(SpellActionType<GetSlotLockAction> type)
    {
        ActionCodecBuilder<GetSlotLockAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("slot")), GetSlotLockAction::getSlot);
        var field3 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("lock")), GetSlotLockAction::getLock);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var slot = values.get(field2);
            var lock = values.get(field3);
            return new GetSlotLockAction(type, activation, source, slot, lock);
        });
    }

    public static GetSlotLockAction make(Object activation, Object source, DynamicCtxVar<Integer> slot, String lock)
    {
        return new GetSlotLockAction(SpellActionTypes.GET_SLOT_LOCK.get(), activation.toString(), source.toString(), slot, lock);
    }

    protected DynamicCtxVar<Integer> slot;
    protected String lock;

    public GetSlotLockAction(SpellActionType<?> type)
    {
        super(type);
    }

    public GetSlotLockAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<Integer> slot, String lock)
    {
        super(type, activation, source);
        this.slot = slot;
        this.lock = lock;

        if(!lock.isEmpty())
        {
            addVariableAttribute((ctx, target) -> slot.getValue(ctx)
                    .filter(s -> s >= 0 && s < SpellHolder.SPELL_SLOTS)
                    .flatMap(s -> SpellHolder.getSpellHolder(target.getPlayer()).map(holder -> holder.getLock(s)))
                    .orElse(null), CtxVarTypes.INT.get(), lock);
        }
    }

    public DynamicCtxVar<Integer> getSlot()
    {
        return slot;
    }

    public String getLock()
    {
        return lock;
    }

    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
}
