package de.cas_ual_ty.spells.spell.action.progress;

import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.capability.ProgressHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PlayerTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.resources.ResourceLocation;

/**
 * Reads a progress counter of a player (0 if never counted). See {@link ProgressHolder}.
 */
public class GetProgressAction extends GetTargetAttributeAction<PlayerTarget>
{
    public static Codec<GetProgressAction> makeCodec(SpellActionType<GetProgressAction> type)
    {
        ActionCodecBuilder<GetProgressAction> codecBuilder = new ActionCodecBuilder<>();
        var activation = codecBuilder.field(activationCodec());
        var source = codecBuilder.field(sourceCodec());
        var progress = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("progress")), GetProgressAction::getProgress);
        var amount = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("amount")), GetProgressAction::getAmount);
        return codecBuilder.build(values -> new GetProgressAction(type, values.get(activation), values.get(source), values.get(progress), values.get(amount)));
    }

    public static GetProgressAction make(Object activation, Object source, DynamicCtxVar<String> progress, String amount)
    {
        return new GetProgressAction(SpellActionTypes.GET_PROGRESS.get(), activation.toString(), source.toString(), progress, amount);
    }

    protected DynamicCtxVar<String> progress;
    protected String amount;

    public GetProgressAction(SpellActionType<?> type)
    {
        super(type);
    }

    public GetProgressAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<String> progress, String amount)
    {
        super(type, activation, source);
        this.progress = progress;
        this.amount = amount;

        if(!amount.isEmpty())
        {
            addVariableAttribute((ctx, target) -> progress.getValue(ctx)
                    .map(ResourceLocation::tryParse)
                    .flatMap(id -> ProgressHolder.getHolder(target.getPlayer()).map(holder -> holder.get(id)))
                    .orElse(null), CtxVarTypes.INT.get(), amount);
        }
    }

    public DynamicCtxVar<String> getProgress()
    {
        return progress;
    }

    public String getAmount()
    {
        return amount;
    }

    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
}
