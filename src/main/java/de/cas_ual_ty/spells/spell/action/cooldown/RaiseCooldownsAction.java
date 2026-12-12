package de.cas_ual_ty.spells.spell.action.cooldown;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
 * Raises the cooldown of every spell slot to at least {@code amount} ticks; longer cooldowns stay. Eg. to lock all slots while casting.
 */
public class RaiseCooldownsAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<RaiseCooldownsAction> makeCodec(SpellActionType<RaiseCooldownsAction> type)
    {
        return RecordCodecBuilder.create(instance -> instance.group(
                activationCodec(),
                singleTargetCodec(),
                CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")).forGetter(RaiseCooldownsAction::getAmount)
        ).apply(instance, (activation, target, amount) -> new RaiseCooldownsAction(type, activation, target, amount)));
    }

    public static RaiseCooldownsAction make(Object activation, Object target, DynamicCtxVar<Integer> amount)
    {
        return new RaiseCooldownsAction(SpellActionTypes.RAISE_COOLDOWNS.get(), activation.toString(), target.toString(), amount);
    }

    protected DynamicCtxVar<Integer> amount;

    public RaiseCooldownsAction(SpellActionType<?> type)
    {
        super(type);
    }

    public RaiseCooldownsAction(SpellActionType<?> type, String activation, String target, DynamicCtxVar<Integer> amount)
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
        amount.getValue(ctx).ifPresent(amount -> SpellHolder.getSpellHolder(target.getPlayer()).ifPresent(spellHolder -> spellHolder.updateCooldowns(cooldown -> Math.max(cooldown, amount))));
    }
}
