package de.cas_ual_ty.spells.spell.action.target;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.BuiltinTargetGroups;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;


public class LookAtTargetAction extends AffectSingleTypeAction<EntityTarget>
{
    public static Codec<LookAtTargetAction> makeCodec(SpellActionType<LookAtTargetAction> type)
    {
        ActionCodecBuilder<LookAtTargetAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(CtxVarTypes.DOUBLE.get().refCodec().fieldOf(ParamNames.paramDouble("range")), LookAtTargetAction::getRange);
        var field3 = codecBuilder.optionalField(Codec.FLOAT, ParamNames.paramDoubleImm("bb_inflation"), 0F, LookAtTargetAction::getBbInflation);
        var field4 = codecBuilder.optionalField(SpellsUtil.namedEnumCodec(SpellsUtil::blockFromString, SpellsUtil::blockToString), "block_clip_context", ClipContext.Block.COLLIDER, LookAtTargetAction::getBlock);
        var field5 = codecBuilder.optionalField(SpellsUtil.namedEnumCodec(SpellsUtil::fluidFromString, SpellsUtil::fluidToString), "fluid_clip_context", ClipContext.Fluid.NONE, LookAtTargetAction::getFluid);
        var field6 = codecBuilder.optionalField(Codec.STRING, ParamNames.interactedActivation("block_hit_activation"), "", LookAtTargetAction::getBlockHitActivation);
        var field7 = codecBuilder.optionalField(Codec.STRING, ParamNames.interactedActivation("entity_hit_activation"), "", LookAtTargetAction::getEntityHitActivation);
        var field8 = codecBuilder.optionalField(Codec.STRING, ParamNames.interactedActivation("miss_activation"), "", LookAtTargetAction::getMissActivation);
        var field9 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("block_face"), "", LookAtTargetAction::getBlockFace);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var range = values.get(field2);
            var bbInflation = values.get(field3);
            var block = values.get(field4);
            var fluid = values.get(field5);
            var blockHitActivation = values.get(field6);
            var entityHitActivation = values.get(field7);
            var missActivation = values.get(field8);
            var blockFace = values.get(field9);
            LookAtTargetAction action = new LookAtTargetAction(type, activation, source, range, bbInflation, block, fluid, blockHitActivation, entityHitActivation, missActivation);
            action.blockFace = blockFace;
            return action;
        });
    }
    
    public static LookAtTargetAction make(Object activation, Object source, DynamicCtxVar<Double> range, float bbInflation, ClipContext.Block block, ClipContext.Fluid fluid, String blockHitActivation, String entityHitActivation, String missActivation)
    {
        return new LookAtTargetAction(SpellActionTypes.LOOK_AT_TARGET.get(), activation.toString(), source.toString(), range, bbInflation, block, fluid, blockHitActivation, entityHitActivation, missActivation);
    }
    
    /** variable for the unit normal (vec3) of the block face that was hit, written on block hits only; empty = none */
    protected String blockFace = "";
    protected DynamicCtxVar<Double> range;
    protected float bbInflation;
    protected ClipContext.Block block;
    protected ClipContext.Fluid fluid;
    
    protected String blockHitActivation;
    protected String entityHitActivation;
    protected String missActivation;
    
    public LookAtTargetAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public LookAtTargetAction(SpellActionType<?> type, String activation, String source, DynamicCtxVar<Double> range, float bbInflation, ClipContext.Block block, ClipContext.Fluid fluid, String blockHitActivation, String entityHitActivation, String missActivation)
    {
        super(type, activation, source);
        this.range = range;
        this.bbInflation = bbInflation;
        this.block = block;
        this.fluid = fluid;
        this.blockHitActivation = blockHitActivation;
        this.entityHitActivation = entityHitActivation;
        this.missActivation = missActivation;
    }
    
    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }
    
    public DynamicCtxVar<Double> getRange()
    {
        return range;
    }
    
    public float getBbInflation()
    {
        return bbInflation;
    }
    
    public ClipContext.Block getBlock()
    {
        return block;
    }
    
    public ClipContext.Fluid getFluid()
    {
        return fluid;
    }
    
    public String getBlockHitActivation()
    {
        return blockHitActivation;
    }
    
    public String getEntityHitActivation()
    {
        return entityHitActivation;
    }
    
    public String getMissActivation()
    {
        return missActivation;
    }

    public String getBlockFace()
    {
        return blockFace;
    }

    public LookAtTargetAction withBlockFace(String blockFace)
    {
        this.blockFace = blockFace;
        return this;
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, EntityTarget entityTarget)
    {
        range.getValue(ctx).ifPresent(range ->
        {
            HitResult hitResult = SpellsUtil.rayTrace(entityTarget.getLevel(), entityTarget.getEntity(), range, e -> true, bbInflation, block, fluid);
            
            if(hitResult.getType() == HitResult.Type.MISS)
            {
                ctx.activate(missActivation);
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.HIT_POSITION.targetGroup).addTargets(Target.of(entityTarget.getLevel(), hitResult.getLocation()));
            }
            else if(hitResult instanceof BlockHitResult blockHitResult)
            {
                ctx.activate(blockHitActivation);
                if(!blockFace.isEmpty())
                {
                    ctx.setCtxVar(CtxVarTypes.VEC3.get(), blockFace, Vec3.atLowerCornerOf(blockHitResult.getDirection().getNormal()));
                }
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.BLOCK_HIT.targetGroup).addTargets(Target.of(entityTarget.getLevel(), blockHitResult.getBlockPos()));
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.HIT_POSITION.targetGroup).addTargets(Target.of(entityTarget.getLevel(), hitResult.getLocation()));
            }
            else if(hitResult instanceof EntityHitResult entityHitResult)
            {
                ctx.activate(entityHitActivation);
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.ENTITY_HIT.targetGroup).addTargets(Target.of(entityHitResult.getEntity()));
                ctx.getOrCreateTargetGroup(BuiltinTargetGroups.HIT_POSITION.targetGroup).addTargets(Target.of(entityTarget.getLevel(), hitResult.getLocation()));
            }
        });
    }
}
