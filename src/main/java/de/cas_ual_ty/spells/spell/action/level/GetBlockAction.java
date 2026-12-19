package de.cas_ual_ty.spells.spell.action.level;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class GetBlockAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<GetBlockAction> makeCodec(SpellActionType<GetBlockAction> type)
    {
        ActionCodecBuilder<GetBlockAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("block"), "", GetBlockAction::getBlock);
        var field3 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("block_state"), "", GetBlockAction::getBlockState);
        var field4 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("is_air"), "", GetBlockAction::getIsAir);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var block = values.get(field2);
            var blockState = values.get(field3);
            var isAir = values.get(field4);
            return new GetBlockAction(type, activation, singleTarget, block, blockState, isAir);
        });
    }
    
    public static GetBlockAction make(Object activation, Object singleTarget, String block, String blockState, String isAir)
    {
        return new GetBlockAction(SpellActionTypes.GET_BLOCK.get(), activation.toString(), singleTarget.toString(), block, blockState, isAir);
    }
    
    protected String block;
    protected String blockState;
    protected String isAir;
    
    public GetBlockAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetBlockAction(SpellActionType<?> type, String activation, String singleTarget, String block, String blockState, String isAir)
    {
        super(type, activation, singleTarget);
        this.block = block;
        this.blockState = blockState;
        this.isAir = isAir;
    }
    
    public String getBlock()
    {
        return block;
    }
    
    public String getBlockState()
    {
        return blockState;
    }
    
    public String getIsAir()
    {
        return isAir;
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
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(blockState.getBlock());
        
        if(id == null)
        {
            return;
        }
        
        if(!blockState.isAir())
        {
            ctx.setCtxVar(CtxVarTypes.TAG.get(), this.blockState, SpellsUtil.stateToTag(blockState));
        }
        
        ctx.setCtxVar(CtxVarTypes.STRING.get(), block, id.toString());
        ctx.setCtxVar(CtxVarTypes.BOOLEAN.get(), isAir, blockState.isAir());
    }
}
