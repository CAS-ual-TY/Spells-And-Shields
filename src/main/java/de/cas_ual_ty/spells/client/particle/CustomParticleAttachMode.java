package de.cas_ual_ty.spells.client.particle;

import com.mojang.serialization.Codec;

import java.util.Optional;

/**
 * Position and rotation attachment are independent toggles (see {@link CustomParticleEmitterInstance}), not one
 * combined "attached or not" flag - eg. {@code ABSOLUTE} position + {@code RELATIVE} rotation means a particle
 * stays put in the world but still reorients as the attached entity turns.
 */
public enum CustomParticleAttachMode
{
    /**
     * Resolved once (or independently of the entity) - the entity moving/turning afterward doesn't affect it.
     */
    ABSOLUTE,
    /**
     * Re-resolved against the entity's current (interpolated) transform every frame.
     */
    RELATIVE;

    public static final Codec<CustomParticleAttachMode> CODEC = Codec.STRING.xmap(s -> valueOf(s.toUpperCase()), mode -> mode.name().toLowerCase());

    /** The name as written in JSON, eg. {@code "relative"}. */
    public String getSerializedName()
    {
        return name().toLowerCase();
    }

    /** Case-insensitive, empty for anything that is not a mode. */
    public static Optional<CustomParticleAttachMode> byName(String name)
    {
        for(CustomParticleAttachMode mode : values())
        {
            if(mode.name().equalsIgnoreCase(name))
            {
                return Optional.of(mode);
            }
        }

        return Optional.empty();
    }
}
