package de.cas_ual_ty.spells.spell.action.progress;

import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.capability.ProgressHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.resources.ResourceLocation;

/**
 * Adds {@code amount} (may be negative) to a progress counter of every target player. Counters never go below 0. See {@link ProgressHolder}.
 */
public class AddProgressAction extends AffectSingleTypeAction<PlayerTarget>
{
    public static Codec<AddProgressAction> makeCodec(SpellActionType<AddProgressAction> type)
    {
        ActionCodecBuilder<AddProgressAction> codecBuilder = new ActionCodecBuilder<>();
        var activation = codecBuilder.field(activationCodec());
        var targets = codecBuilder.field(multiTargetsCodec());
        var progress = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("progress")), AddProgressAction::getProgress);
        var amount = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), AddProgressAction::getAmount);
        return codecBuilder.build(values -> new AddProgressAction(type, values.get(activation), values.get(targets), values.get(progress), values.get(amount)));
    }

    public static AddProgressAction make(Object activation, Object targets, DynamicCtxVar<String> progress, DynamicCtxVar<Integer> amount)
    {
        return new AddProgressAction(SpellActionTypes.ADD_PROGRESS.get(), activation.toString(), targets.toString(), progress, amount);
    }

    protected DynamicCtxVar<String> progress;
    protected DynamicCtxVar<Integer> amount;

    public AddProgressAction(SpellActionType<?> type)
    {
        super(type);
    }

    public AddProgressAction(SpellActionType<?> type, String activation, String targets, DynamicCtxVar<String> progress, DynamicCtxVar<Integer> amount)
    {
        super(type, activation, targets);
        this.progress = progress;
        this.amount = amount;
    }

    public DynamicCtxVar<String> getProgress()
    {
        return progress;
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
        progress.getValue(ctx).map(ResourceLocation::tryParse).ifPresent(id -> amount.getValue(ctx).ifPresent(amount ->
                ProgressHolder.getHolder(target.getPlayer()).ifPresent(holder -> holder.add(id, amount))));
    }
}
