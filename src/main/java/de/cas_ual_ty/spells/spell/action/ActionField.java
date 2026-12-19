package de.cas_ual_ty.spells.spell.action;

import com.mojang.serialization.MapCodec;

import java.util.function.Function;

/**
 * One field of an action's codec: the (vanilla) field codec, eg. {@code Codec.STRING.fieldOf("activation")}, and how
 * to read the value back from the action for encoding. See {@link ActionCodecBuilder}.
 */
public record ActionField<A, F>(MapCodec<F> codec, Function<? super A, F> getter)
{
    public static <A, F> ActionField<A, F> of(MapCodec<F> codec, Function<? super A, F> getter)
    {
        return new ActionField<>(codec, getter);
    }
}
