package de.cas_ual_ty.spells.spell.action;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Builds an action codec from any number of fields - like {@link com.mojang.serialization.codecs.RecordCodecBuilder},
 * but without its limit of 16 fields. Each field is a plain vanilla {@link MapCodec} (eg. {@code fieldOf},
 * {@code optionalFieldOf}) plus a getter; decoding collects all values, then hands them to a factory that calls the
 * action's constructor (so constructors may still do more than assign fields).
 * <pre>{@code
 * ActionCodecBuilder<MyAction> builder = new ActionCodecBuilder<>();
 * var activation = builder.field(activationCodec());
 * var amount = builder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("amount")), MyAction::getAmount);
 * return builder.build(values -> new MyAction(type, values.get(activation), values.get(amount)));
 * }</pre>
 * Keys are encoded in the order the fields are added.
 */
public class ActionCodecBuilder<A>
{
    protected final List<ActionField<? super A, ?>> fields = new ArrayList<>();

    /** A typed reference to a field, to get its decoded value from {@link Values}. */
    public static final class Handle<F>
    {
        private final int index;

        private Handle(int index)
        {
            this.index = index;
        }
    }

    /** The decoded values of all fields, handed to the factory. */
    public static final class Values
    {
        private final Object[] values;

        private Values(Object[] values)
        {
            this.values = values;
        }

        @SuppressWarnings("unchecked")
        public <F> F get(Handle<F> handle)
        {
            return (F) values[handle.index];
        }
    }

    public <F> Handle<F> field(ActionField<? super A, F> field)
    {
        fields.add(field);
        return new Handle<>(fields.size() - 1);
    }

    public <F> Handle<F> field(MapCodec<F> codec, Function<? super A, F> getter)
    {
        return field(ActionField.of(codec, getter));
    }

    /**
     * An optional field with its own handling (eg. an xmap that always writes the value): the codec is used as it is,
     * the default is only recorded, eg. for the docs. Prefer {@link #optionalField} where it fits.
     */
    public <F> Handle<F> field(MapCodec<F> codec, Function<? super A, F> getter, String key, Codec<F> valueCodec, F defaultValue)
    {
        return field(new ActionField<>(codec, getter, new ActionField.Default<>(key, valueCodec, defaultValue)));
    }

    /** Same as {@code valueCodec.optionalFieldOf(key, defaultValue)}, but the default stays readable, see {@link ActionField#optional}. */
    public <F> Handle<F> optionalField(Codec<F> valueCodec, String key, F defaultValue, Function<? super A, F> getter)
    {
        return field(ActionField.optional(valueCodec, key, defaultValue, getter));
    }

    public Codec<A> build(Function<Values, A> factory)
    {
        return buildMap(factory).codec();
    }

    public MapCodec<A> buildMap(Function<Values, A> factory)
    {
        return new ActionMapCodec<>(List.copyOf(fields), factory);
    }

    /**
     * The fields of a codec made by this builder, eg. for the docs (DocsGen). Empty for any other codec.
     */
    public static List<ActionField<?, ?>> fieldsOf(Codec<?> codec)
    {
        if(codec instanceof MapCodec.MapCodecCodec<?> mapCodecCodec && mapCodecCodec.codec() instanceof ActionMapCodec<?> actionMapCodec)
        {
            return List.copyOf(actionMapCodec.fields);
        }

        return List.of();
    }

    protected static class ActionMapCodec<A> extends MapCodec<A>
    {
        protected final List<ActionField<? super A, ?>> fields;
        protected final Function<Values, A> factory;

        protected ActionMapCodec(List<ActionField<? super A, ?>> fields, Function<Values, A> factory)
        {
            this.fields = fields;
            this.factory = factory;
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops)
        {
            return fields.stream().flatMap(field -> field.codec().keys(ops));
        }

        @Override
        public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input)
        {
            Object[] values = new Object[fields.size()];
            DataResult<Object[]> result = DataResult.success(values);

            for(int i = 0; i < fields.size(); i++)
            {
                int index = i;
                // like RecordCodecBuilder: errors of all fields are combined, partial results are kept
                result = result.apply2stable((array, value) ->
                {
                    array[index] = value;
                    return array;
                }, fields.get(i).codec().decode(ops, input));
            }

            return result.map(array -> factory.apply(new Values(array)));
        }

        @Override
        public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix)
        {
            for(ActionField<? super A, ?> field : fields)
            {
                prefix = encodeField(field, input, ops, prefix);
            }

            return prefix;
        }

        private <T, F> RecordBuilder<T> encodeField(ActionField<? super A, F> field, A input, DynamicOps<T> ops, RecordBuilder<T> prefix)
        {
            return field.codec().encode(field.getter().apply(input), ops, prefix);
        }

        @Override
        public String toString()
        {
            return "ActionCodec[" + fields.stream().map(field -> field.codec().toString()).collect(Collectors.joining(", ")) + "]";
        }
    }
}
