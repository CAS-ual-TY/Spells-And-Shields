package de.cas_ual_ty.spells.spell.action.level;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;

public class SetBlockAction extends AffectTypeAction<PositionTarget>
{
    public static Codec<SetBlockAction> makeCodec(SpellActionType<SetBlockAction> type)
    {
        ActionCodecBuilder<SetBlockAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("block")), SetBlockAction::getBlock);
        var field3 = codecBuilder.optionalField(CtxVarTypes.TAG.get().refCodec(), ParamNames.paramTag("block_state"), CtxVarTypes.TAG.get().immediate(new CompoundTag()), SetBlockAction::getBlockState);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var block = values.get(field2);
            var blockState = values.get(field3);
            return new SetBlockAction(type, activation, multiTargets, block, blockState);
        });
    }
    
    public static SetBlockAction make(Object activation, Object multiTargets, DynamicCtxVar<String> block, DynamicCtxVar<CompoundTag> blockState)
    {
        return new SetBlockAction(SpellActionTypes.SET_BLOCK.get(), activation.toString(), multiTargets.toString(), block, blockState);
    }
    
    protected DynamicCtxVar<String> block;
    protected DynamicCtxVar<CompoundTag> blockState;
    
    public SetBlockAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public SetBlockAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<String> block, DynamicCtxVar<CompoundTag> blockState)
    {
        super(type, activation, multiTargets);
        this.block = block;
        this.blockState = blockState;
    }
    
    public DynamicCtxVar<String> getBlock()
    {
        return block;
    }
    
    public DynamicCtxVar<CompoundTag> getBlockState()
    {
        return blockState;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        SpellsUtil.stringToObject(ctx, block, BuiltInRegistries.BLOCK).ifPresent(block ->
        {
            blockState.getValue(ctx).ifPresent(blockState ->
            {
                ctx.level.setBlockAndUpdate(positionTarget.getBlockPos(), SpellsUtil.tagToState(block, blockState));
            });
        });
    }
}
