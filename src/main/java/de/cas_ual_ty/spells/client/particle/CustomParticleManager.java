package de.cas_ual_ty.spells.client.particle;

import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.client.SpellsClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.Iterator;
import java.util.List;

/**
 * Advances every active {@link CustomParticleEmitterInstance} once per client tick - evaluates DSL expressions,
 * ages/removes particles and emitters, spawns repeat batches.
 */
@EventBusSubscriber(modid = SpellsAndShields.MOD_ID, value = Dist.CLIENT)
public class CustomParticleManager
{
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event)
    {
        if(Minecraft.getInstance().isPaused())
        {
            return;
        }

        int cullDistance = SpellsClientConfig.PARTICLE_CULL_DISTANCE.get();
        double cullDistanceSqr = (double) cullDistance * cullDistance;
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();

        Iterator<CustomParticleEmitterInstance> iterator = CustomParticleRenderer.ACTIVE.iterator();

        while(iterator.hasNext())
        {
            CustomParticleEmitterInstance emitter = iterator.next();

            if(emitter.isExpired() || (emitter.needsAttachedEntity() && (emitter.attachedTo == null || !emitter.attachedTo.isAlive())))
            {
                iterator.remove();
                continue;
            }

            // source entity gone (eg. projectile hit something): stop emitting, let the remaining particles fade out
            boolean sourceGone = emitter.attachedTo != null && !emitter.attachedTo.isAlive();

            if(sourceGone && emitter.particles.isEmpty())
            {
                iterator.remove();
                continue;
            }

            emitter.age++;

            Vec3 sourcePosition = emitter.attachedTo != null ? emitter.attachedTo.position() : emitter.spawnPosition;
            emitter.culled = cullDistance > 0 && sourcePosition.distanceToSqr(cameraPos) > cullDistanceSqr;

            if(emitter.culled)
            {
                // still age everything so effects expire on time, but skip all formulas and new batches
                ageParticles(emitter);
                continue;
            }

            emitter.context.setFrameVars(
                    emitter.attachedTo != null ? emitter.attachedTo.getDeltaMovement() : Vec3.ZERO,
                    emitter.attachedTo != null ? emitter.attachedTo.getViewYRot(1.0F) : 0.0F,
                    emitter.attachedTo != null ? emitter.attachedTo.getViewXRot(1.0F) : 0.0F
            );

            // in-place compaction: surviving particles are moved down to "kept", the expired tail is cut off once
            List<CustomParticleInstance> particles = emitter.particles;
            int size = particles.size();
            int kept = 0;

            for(int i = 0; i < size; i++)
            {
                CustomParticleInstance particle = particles.get(i);
                particle.prevPosition = particle.position;
                emitter.context.beginParticle(particle);

                if(emitter.motionExpr != null)
                {
                    particle.motion = emitter.context.evaluate(emitter.motionExpr).orElse(Vec3.ZERO);
                    particle.position = particle.position.add(particle.motion);
                }
                else if(emitter.positionExpr != null)
                {
                    particle.position = emitter.context.evaluate(emitter.positionExpr).orElse(particle.position);
                }

                emitter.context.evaluate(emitter.colorExpr).ifPresent(color ->
                {
                    particle.red = color.x();
                    particle.green = color.y();
                    particle.blue = color.z();
                });
                emitter.context.evaluate(emitter.alphaExpr).ifPresent(alpha -> particle.alpha = alpha);

                particle.age++;

                if(particle.maxAge < 0 || particle.age < particle.maxAge)
                {
                    particles.set(kept++, particle);
                }
            }

            if(kept < size)
            {
                particles.subList(kept, size).clear();
            }

            if(sourceGone)
            {
                continue;
            }

            if(emitter.delay > 0 && emitter.age == emitter.delay)
            {
                emitter.spawnBatch();
            }
            else if(emitter.period > 0 && emitter.age > emitter.delay && (emitter.age - emitter.delay) % emitter.period == 0)
            {
                emitter.spawnBatch();
            }
        }
    }

    /**
     * Ages and removes expired particles only, without evaluating any formula - used for culled emitters.
     */
    private static void ageParticles(CustomParticleEmitterInstance emitter)
    {
        List<CustomParticleInstance> particles = emitter.particles;
        int size = particles.size();
        int kept = 0;

        for(int i = 0; i < size; i++)
        {
            CustomParticleInstance particle = particles.get(i);
            particle.age++;

            if(particle.maxAge < 0 || particle.age < particle.maxAge)
            {
                particles.set(kept++, particle);
            }
        }

        if(kept < size)
        {
            particles.subList(kept, size).clear();
        }
    }

    /**
     * The amount of particles of all active emitters combined, for the global particle limit.
     */
    public static int countParticles()
    {
        int count = 0;

        for(CustomParticleEmitterInstance emitter : CustomParticleRenderer.ACTIVE)
        {
            count += emitter.particles.size();
        }

        return count;
    }
}
