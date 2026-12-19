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

/**
 * Checks whether a position has open sky above it.
 */
public class CanSeeSkyAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<CanSeeSkyAction> makeCodec(SpellActionType<CanSeeSkyAction> type)
    {
        ActionCodecBuilder<CanSeeSkyAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("can_see_sky")), CanSeeSkyAction::getCanSeeSky);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var canSeeSky = values.get(field2);
            return new CanSeeSkyAction(type, activation, singleTarget, canSeeSky);
        });
    }
    
    public static CanSeeSkyAction make(Object activation, Object singleTarget, String canSeeSky)
    {
        return new CanSeeSkyAction(SpellActionTypes.CAN_SEE_SKY.get(), activation.toString(), singleTarget.toString(), canSeeSky);
    }
    
    protected String canSeeSky;
    
    public CanSeeSkyAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public CanSeeSkyAction(SpellActionType<?> type, String activation, String singleTarget, String canSeeSky)
    {
        super(type, activation, singleTarget);
        this.canSeeSky = canSeeSky;
    }
    
    public String getCanSeeSky()
    {
        return canSeeSky;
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
        ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), canSeeSky, ctx.level.canSeeSky(pos));
    }
}
