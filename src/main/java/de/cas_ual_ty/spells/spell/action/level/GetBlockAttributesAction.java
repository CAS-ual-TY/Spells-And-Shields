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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class GetBlockAttributesAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<GetBlockAttributesAction> makeCodec(SpellActionType<GetBlockAttributesAction> type)
    {
        ActionCodecBuilder<GetBlockAttributesAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("is_air"), "", GetBlockAttributesAction::getIsAir);
        var field3 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("is_fluid"), "", GetBlockAttributesAction::getIsFluid);
        var field4 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("has_collider"), "", GetBlockAttributesAction::getHasCollider);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var isAir = values.get(field2);
            var isFluid = values.get(field3);
            var hasCollider = values.get(field4);
            return new GetBlockAttributesAction(type, activation, singleTarget, isAir, isFluid, hasCollider);
        });
    }
    
    public static GetBlockAttributesAction make(Object activation, Object singleTarget, String isAir, String isFluid, String hasCollider)
    {
        return new GetBlockAttributesAction(SpellActionTypes.GET_BLOCK_ATTRIBUTES.get(), activation.toString(), singleTarget.toString(), isAir, isFluid, hasCollider);
    }
    
    protected String isAir;
    protected String isFluid;
    protected String hasCollider;
    
    public GetBlockAttributesAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetBlockAttributesAction(SpellActionType<?> type, String activation, String singleTarget, String isAir, String isFluid, String hasCollider)
    {
        super(type, activation, singleTarget);
        this.isAir = isAir;
        this.isFluid = isFluid;
        this.hasCollider = hasCollider;
    }
    
    public String getIsAir()
    {
        return isAir;
    }
    
    public String getIsFluid()
    {
        return isFluid;
    }
    
    public String getHasCollider()
    {
        return hasCollider;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        BlockState blockState = ctx.level.getBlockState(positionTarget.getBlockPos());
        FluidState fluidState = blockState.getFluidState();
        
        ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), isAir, blockState.isAir());
        ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), isFluid, !fluidState.isEmpty());
        ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), hasCollider, !blockState.getCollisionShape(ctx.level, positionTarget.getBlockPos()).isEmpty());
    }
}
