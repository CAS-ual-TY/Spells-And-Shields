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
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class CubeBlockTargetsAction extends AffectSingleTypeAction<PositionTarget>
{
    public static Codec<CubeBlockTargetsAction> makeCodec(SpellActionType<CubeBlockTargetsAction> type)
    {
        ActionCodecBuilder<CubeBlockTargetsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.destinationTarget("targets")), CubeBlockTargetsAction::getTargets);
        var field3 = codecBuilder.field(CtxVarTypes.VEC3.get().refCodec().fieldOf(ParamNames.paramVec3("corner1")), CubeBlockTargetsAction::getCorner1);
        var field4 = codecBuilder.field(CtxVarTypes.VEC3.get().refCodec().fieldOf(ParamNames.paramVec3("corner2")), CubeBlockTargetsAction::getCorner2);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var targets = values.get(field2);
            var corner1 = values.get(field3);
            var corner2 = values.get(field4);
            return new CubeBlockTargetsAction(type, activation, source, targets, corner1, corner2);
        });
    }
    
    public static CubeBlockTargetsAction make(Object activation, Object source, String targets, DynamicCtxVar<Vec3> corner1, DynamicCtxVar<Vec3> corner2)
    {
        return new CubeBlockTargetsAction(SpellActionTypes.CUBE_BLOCK_TARGETS.get(), activation.toString(), source.toString(), targets, corner1, corner2);
    }
    
    protected String targets;
    protected DynamicCtxVar<Vec3> corner1;
    protected DynamicCtxVar<Vec3> corner2;
    
    public CubeBlockTargetsAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public CubeBlockTargetsAction(SpellActionType<?> type, String activation, String source, String targets, DynamicCtxVar<Vec3> corner1, DynamicCtxVar<Vec3> corner2)
    {
        super(type, activation, source);
        this.targets = targets;
        this.corner1 = corner1;
        this.corner2 = corner2;
    }
    
    public String getTargets()
    {
        return targets;
    }
    
    public DynamicCtxVar<Vec3> getCorner1()
    {
        return corner1;
    }
    
    public DynamicCtxVar<Vec3> getCorner2()
    {
        return corner2;
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        TargetGroup destination = ctx.getOrCreateTargetGroup(targets);
        
        corner1.getValue(ctx).ifPresent(corner1 ->
        {
            corner2.getValue(ctx).ifPresent(corner2 ->
            {
                Vec3 p1v = positionTarget.getPosition().add(corner1);
                Vec3 p2v = positionTarget.getPosition().add(corner2);
                BlockPos p1 = BlockPos.containing(p1v.x, p1v.y, p1v.z);
                BlockPos p2 = BlockPos.containing(p2v.x, p2v.y, p2v.z);
                
                int minX = Math.min(p1.getX(), p2.getX());
                int maxX = Math.max(p1.getX(), p2.getX());
                int minY = Math.min(p1.getY(), p2.getY());
                int maxY = Math.max(p1.getY(), p2.getY());
                int minZ = Math.min(p1.getZ(), p2.getZ());
                int maxZ = Math.max(p1.getZ(), p2.getZ());
                
                for(int x = minX; x <= maxX; x++)
                {
                    for(int y = minY; y <= maxY; y++)
                    {
                        for(int z = minZ; z <= maxZ; z++)
                        {
                            destination.addTargets(Target.of(positionTarget.getLevel(), new BlockPos(x, y, z)));
                        }
                    }
                }
            });
        });
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
}
