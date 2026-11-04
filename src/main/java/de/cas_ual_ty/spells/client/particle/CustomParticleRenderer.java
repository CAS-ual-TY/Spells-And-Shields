package de.cas_ual_ty.spells.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import de.cas_ual_ty.spells.SpellsAndShields;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws every active {@link CustomParticleEmitterInstance}'s particles as camera-facing colored quads, at
 * {@link RenderLevelStageEvent.Stage#AFTER_PARTICLES}.
 */
@EventBusSubscriber(modid = SpellsAndShields.MOD_ID, value = Dist.CLIENT)
public class CustomParticleRenderer
{
    public static final List<CustomParticleEmitterInstance> ACTIVE = new ArrayList<>();

    private static final RenderType RENDER_TYPE = RenderType.create(
            SpellsAndShields.MOD_ID + ":custom_particle",
            com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR,
            com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS,
            1536,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                    .createCompositeState(false)
    );
    
    private static final float PARTICLE_SIZE = 0.1F;
    // billboard quad corners (x, y), as unit offsets scaled by PARTICLE_SIZE
    private static final float[] CORNERS = {1.0F, -1.0F, 1.0F, 1.0F, -1.0F, 1.0F, -1.0F, -1.0F};
    
    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event)
    {
        if(event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ACTIVE.isEmpty())
        {
            return;
        }

        Camera camera = event.getCamera();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cameraPos = camera.getPosition();

        // the 4 billboard corner offsets are the same for every particle this frame - rotate + scale them once
        float[] corners = new float[12];
        Quaternionf billboard = camera.rotation();
        Vector3f corner = new Vector3f();
        for(int i = 0; i < 4; i++)
        {
            corner.set(CORNERS[i * 2], CORNERS[i * 2 + 1], 0.0F).rotate(billboard).mul(PARTICLE_SIZE);
            corners[i * 3] = corner.x();
            corners[i * 3 + 1] = corner.y();
            corners[i * 3 + 2] = corner.z();
        }

        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer buffer = bufferSource.getBuffer(RENDER_TYPE);

        for(CustomParticleEmitterInstance emitter : ACTIVE)
        {
            if(!emitter.culled)
            {
                renderEmitter(buffer, emitter, corners, cameraPos, partialTick);
            }
        }

        bufferSource.endBatch(RENDER_TYPE);
    }

    /**
     * Position ABSOLUTE anchors to the particle's own spawnPosition; RELATIVE anchors to the entity's live
     * position. Rotation RELATIVE always uses the entity's full current yaw/pitch (never frozen at spawn),
     * composed pitch-then-yaw like vanilla's {@code Player#getRopeHoldPosition}. Anchor and rotation are resolved
     * once per emitter, since they are the same for all of its particles.
     */
    private static void renderEmitter(VertexConsumer buffer, CustomParticleEmitterInstance emitter, float[] corners, Vec3 cameraPos, float partialTick)
    {
        Vec3 relativeAnchor = null;
        boolean rotate = false;
        float pitchCos = 1.0F;
        float pitchSin = 0.0F;
        float yawCos = 1.0F;
        float yawSin = 0.0F;

        if(emitter.needsAttachedEntity())
        {
            Entity attachedTo = emitter.attachedTo;

            if(emitter.positionAttachMode == CustomParticleAttachMode.RELATIVE)
            {
                relativeAnchor = attachedTo.getPosition(partialTick);
            }

            if(emitter.rotationAttachMode == CustomParticleAttachMode.RELATIVE)
            {
                float yaw = attachedTo.getViewYRot(partialTick);
                float pitch = attachedTo.getViewXRot(partialTick);

                if(pitch != 0.0F || yaw != 0.0F)
                {
                    // same as Vec3#xRot(-pitch) followed by Vec3#yRot(-yaw)
                    float pitchRad = (float) -Math.toRadians(pitch);
                    float yawRad = (float) -Math.toRadians(yaw);
                    pitchCos = Mth.cos(pitchRad);
                    pitchSin = Mth.sin(pitchRad);
                    yawCos = Mth.cos(yawRad);
                    yawSin = Mth.sin(yawRad);
                    rotate = true;
                }
            }
        }

        for(CustomParticleInstance particle : emitter.particles)
        {
            double localX = Mth.lerp(partialTick, particle.prevPosition.x(), particle.position.x());
            double localY = Mth.lerp(partialTick, particle.prevPosition.y(), particle.position.y());
            double localZ = Mth.lerp(partialTick, particle.prevPosition.z(), particle.position.z());

            if(rotate)
            {
                double y1 = localY * pitchCos + localZ * pitchSin;
                double z1 = localZ * pitchCos - localY * pitchSin;
                double x2 = localX * yawCos + z1 * yawSin;
                double z2 = z1 * yawCos - localX * yawSin;
                localX = x2;
                localY = y1;
                localZ = z2;
            }

            Vec3 anchor = relativeAnchor != null ? relativeAnchor : particle.spawnPosition;

            float x = (float) (anchor.x() + localX - cameraPos.x());
            float y = (float) (anchor.y() + localY - cameraPos.y());
            float z = (float) (anchor.z() + localZ - cameraPos.z());

            float r = (float) particle.red;
            float g = (float) particle.green;
            float b = (float) particle.blue;
            float a = (float) particle.alpha;

            for(int i = 0; i < 4; i++)
            {
                buffer.addVertex(x + corners[i * 3], y + corners[i * 3 + 1], z + corners[i * 3 + 2]).setColor(r, g, b, a);
            }
        }
    }
}
