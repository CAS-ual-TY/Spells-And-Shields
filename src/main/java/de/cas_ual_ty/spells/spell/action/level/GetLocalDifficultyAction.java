package de.cas_ual_ty.spells.spell.action.level;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.DifficultyInstance;

/**
 * Gets vanilla's regional ("local") difficulty at a position, as shown on the F3 screen.
 */
public class GetLocalDifficultyAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<GetLocalDifficultyAction> makeCodec(SpellActionType<GetLocalDifficultyAction> type)
    {
        ActionCodecBuilder<GetLocalDifficultyAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("local_difficulty"), "", GetLocalDifficultyAction::getLocalDifficulty);
        var field3 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("clamped_difficulty"), "", GetLocalDifficultyAction::getClampedDifficulty);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var localDifficulty = values.get(field2);
            var clampedDifficulty = values.get(field3);
            return new GetLocalDifficultyAction(type, activation, singleTarget, localDifficulty, clampedDifficulty);
        });
    }
    
    public static GetLocalDifficultyAction make(Object activation, Object singleTarget, String localDifficulty, String clampedDifficulty)
    {
        return new GetLocalDifficultyAction(SpellActionTypes.GET_LOCAL_DIFFICULTY.get(), activation.toString(), singleTarget.toString(), localDifficulty, clampedDifficulty);
    }
    
    protected String localDifficulty;
    protected String clampedDifficulty;
    
    public GetLocalDifficultyAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetLocalDifficultyAction(SpellActionType<?> type, String activation, String singleTarget, String localDifficulty, String clampedDifficulty)
    {
        super(type, activation, singleTarget);
        this.localDifficulty = localDifficulty;
        this.clampedDifficulty = clampedDifficulty;
    }
    
    public String getLocalDifficulty()
    {
        return localDifficulty;
    }
    
    public String getClampedDifficulty()
    {
        return clampedDifficulty;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        BlockPos pos = positionTarget.getBlockPos();
        DifficultyInstance difficulty = ctx.level.getCurrentDifficultyAt(pos);
        ctx.setCtxVar(CtxVarTypes.DOUBLE.get(), localDifficulty, (double) difficulty.getEffectiveDifficulty());
        ctx.setCtxVar(CtxVarTypes.DOUBLE.get(), clampedDifficulty, (double) difficulty.getSpecialMultiplier());
    }
}
