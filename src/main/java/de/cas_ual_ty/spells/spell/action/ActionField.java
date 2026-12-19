package de.cas_ual_ty.spells.spell.action;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import de.cas_ual_ty.spells.spell.variable.ImmediateCtxVar;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * One field of an action's codec: the (vanilla) field codec, eg. {@code Codec.STRING.fieldOf("activation")}, and how
 * to read the value back from the action for encoding. See {@link ActionCodecBuilder}.
 * <p>
 * Optional fields with a default should be made with {@link #optional}: it builds the same vanilla
 * {@code optionalFieldOf(key, default)}, but also keeps the default readable, eg. for the docs (DocsGen). Values equal
 * to the default are left out when encoding; unlike vanilla, an immediate value (eg. {@code 180.0}) counts as equal to
 * an immediate default with the same value. References and formulas ({@code "<< x >>"}) are always written.
 */
public record ActionField<A, F>(MapCodec<F> codec, Function<? super A, F> getter, @Nullable Default<F> defaultValue)
{
    /** The default of an optional field, with the codec of the value itself (the field codec omits defaults). */
    public record Default<F>(String key, Codec<F> valueCodec, F value)
    {
    }

    public static <A, F> ActionField<A, F> of(MapCodec<F> codec, Function<? super A, F> getter)
    {
        return new ActionField<>(codec, getter, null);
    }

    public static <A, F> ActionField<A, F> optional(Codec<F> valueCodec, String key, F defaultValue, Function<? super A, F> getter)
    {
        MapCodec<F> codec = valueCodec.optionalFieldOf(key).xmap(o -> o.orElse(defaultValue), value -> isDefault(value, defaultValue) ? Optional.empty() : Optional.of(value));
        return new ActionField<>(codec, getter, new Default<>(key, valueCodec, defaultValue));
    }

    public static boolean isDefault(Object value, Object defaultValue)
    {
        if(value instanceof ImmediateCtxVar<?> immediate && defaultValue instanceof ImmediateCtxVar<?> immediateDefault)
        {
            return immediate.getType() == immediateDefault.getType() && Objects.equals(immediate.getImm(), immediateDefault.getImm());
        }

        return Objects.equals(value, defaultValue);
    }
}
