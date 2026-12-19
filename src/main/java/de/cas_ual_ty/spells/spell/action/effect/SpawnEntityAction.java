package de.cas_ual_ty.spells.spell.action.effect;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class SpawnEntityAction extends SpellAction
{
    public static Codec<SpawnEntityAction> makeCodec(SpellActionType<SpawnEntityAction> type)
    {
        ActionCodecBuilder<SpawnEntityAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.optionalField(Codec.STRING, ParamNames.destinationTarget("entity"), "", SpawnEntityAction::getEntity);
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("entity_type")), SpawnEntityAction::getEntityType);
        var field3 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.singleTarget("position")), SpawnEntityAction::getPosition);
        var field4 = codecBuilder.field(CtxVarTypes.VEC3.get().refCodec().fieldOf(ParamNames.paramVec3("direction")), SpawnEntityAction::getDirection);
        var field5 = codecBuilder.optionalField(CtxVarTypes.VEC3.get().refCodec(), ParamNames.paramVec3("motion"), CtxVarTypes.VEC3.get().immediate(Vec3.ZERO), SpawnEntityAction::getMotion);
        var field6 = codecBuilder.field(CtxVarTypes.TAG.get().optionalRefCodec(ParamNames.paramTag("tag")), SpawnEntityAction::getTag);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var entity = values.get(field1);
            var entityType = values.get(field2);
            var position = values.get(field3);
            var direction = values.get(field4);
            var motion = values.get(field5);
            var tag = values.get(field6);
            return new SpawnEntityAction(type, activation, entity, entityType, position, direction, motion, tag);
        });
    }
    
    public static SpawnEntityAction make(Object activation, String entity, DynamicCtxVar<String> entityType, Object position, DynamicCtxVar<Vec3> direction, DynamicCtxVar<Vec3> motion, @Nullable DynamicCtxVar<CompoundTag> tag)
    {
        return new SpawnEntityAction(SpellActionTypes.SPAWN_ENTITY.get(), activation.toString(), entity, entityType, position.toString(), direction, motion, tag);
    }
    
    public static SpawnEntityAction make(Object activation, String entity, DynamicCtxVar<String> entityType, Object position, DynamicCtxVar<Vec3> direction, DynamicCtxVar<Vec3> motion)
    {
        return make(activation, entity, entityType, position, direction, motion, null);
    }
    
    protected String entity;
    protected DynamicCtxVar<String> entityType;
    protected String position;
    protected DynamicCtxVar<Vec3> direction;
    protected DynamicCtxVar<Vec3> motion;
    protected DynamicCtxVar<CompoundTag> tag;
    
    public SpawnEntityAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public SpawnEntityAction(SpellActionType<?> type, String activation, String entity, DynamicCtxVar<String> entityType, String position, DynamicCtxVar<Vec3> direction, DynamicCtxVar<Vec3> motion, DynamicCtxVar<CompoundTag> tag)
    {
        super(type, activation);
        this.entity = entity;
        this.entityType = entityType;
        this.position = position;
        this.direction = direction;
        this.motion = motion;
        this.tag = tag;
    }
    
    public String getEntity()
    {
        return entity;
    }
    
    public DynamicCtxVar<String> getEntityType()
    {
        return entityType;
    }
    
    public String getPosition()
    {
        return position;
    }
    
    public DynamicCtxVar<Vec3> getDirection()
    {
        return direction;
    }
    
    public DynamicCtxVar<Vec3> getMotion()
    {
        return motion;
    }
    
    public DynamicCtxVar<CompoundTag> getTag()
    {
        return tag;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        SpellsUtil.stringToObject(ctx, entityType, BuiltInRegistries.ENTITY_TYPE).ifPresent(entityType ->
        {
            if(entityType != EntityType.PLAYER)
            {
                ctx.getTargetGroup(position).getSingleType(TargetTypes.POSITION.get(), position ->
                {
                    Vec3 direction = this.direction.getValue(ctx).orElse(Vec3.ZERO);
                    Vec3 motion = this.motion.getValue(ctx).orElse(Vec3.ZERO);
                    Entity entity = entityType.create(ctx.getLevel());
                    
                    if(entity != null)
                    {
                        tag.getValue(ctx).ifPresent(tag0 ->
                        {
                            CompoundTag tag = entity.saveWithoutId(new CompoundTag());
                            for(String key : tag0.getAllKeys())
                            {
                                Tag t = tag0.get(key);
                                
                                if(t != null)
                                {
                                    tag.put(key, t);
                                }
                            }
                            
                            entity.load(tag);
                        });
                        
                        entity.setPos(position.getPosition());
                        
                        float yRot;
                        float xRot;

                        if(entity instanceof Projectile)
                        {
                            // projectiles use their own mirrored convention, see Projectile#shoot
                            yRot = (float) (Mth.atan2(direction.x, direction.z) * (double) (180F / (float) Math.PI));
                            xRot = (float) (Mth.atan2(direction.y, direction.horizontalDistance()) * (double) (180F / (float) Math.PI));
                        }
                        else
                        {
                            // inverse of Entity#calculateViewVector
                            yRot = (float) (Mth.atan2(-direction.x, direction.z) * (double) (180F / (float) Math.PI));
                            xRot = (float) (-Mth.atan2(direction.y, direction.horizontalDistance()) * (double) (180F / (float) Math.PI));
                        }

                        entity.setYRot(yRot);
                        entity.setXRot(xRot);
                        entity.yRotO = yRot;
                        entity.xRotO = xRot;

                        if(entity instanceof LivingEntity livingEntity)
                        {
                            livingEntity.setYHeadRot(yRot);
                            livingEntity.setYBodyRot(yRot);
                            livingEntity.yHeadRotO = yRot;
                            livingEntity.yBodyRotO = yRot;
                        }

                        entity.setDeltaMovement(motion);
                        
                        ctx.getLevel().addFreshEntity(entity);
                        ctx.getOrCreateTargetGroup(this.entity).addTargets(Target.of(entity));
                    }
                });
            }
        });
    }
}
