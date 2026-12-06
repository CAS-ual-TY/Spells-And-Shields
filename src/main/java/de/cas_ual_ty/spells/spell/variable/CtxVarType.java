package de.cas_ual_ty.spells.spell.variable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.compiler.Compiler;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public class CtxVarType<T>
{
    private Function<T, T> copyFunc;
    private Codec<T> immCodec;
    private Codec<CtxVar<T>> codec;

    private Map<CtxVarType<?>, Function<T, ?>> converters;

    public CtxVarType(Function<T, T> copyFunc, Codec<T> immCodec)
    {
        this.copyFunc = copyFunc;
        this.immCodec = immCodec;
        converters = new HashMap<>();
        codec = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf(ParamNames.var("name")).forGetter(CtxVar::getName),
                getImmCodec().fieldOf("value").forGetter(CtxVar::getValue)
        ).apply(instance, (name, value) -> new CtxVar<>(this, name, value)));
    }
    
    public <U> CtxVarType<T> addConverter(CtxVarType<U> typeTo, Function<T, U> converter)
    {
        converters.put(typeTo, converter);
        return this;
    }
    
    public T copy(T t)
    {
        return copyFunc.apply(t);
    }
    
    public Codec<CtxVar<T>> getCodec()
    {
        return codec;
    }

    public Codec<T> getImmCodec()
    {
        return immCodec;
    }
    
    @Nullable
    public <U> U convertTo(CtxVarType<U> typeTo, T value)
    {
        if(typeTo == this)
        {
            return (U) value;
        }
        
        Function<T, U> converter = (Function<T, U>) converters.get(typeTo);
        if(converter != null)
        {
            return converter.apply(value);
        }
        
        return null;
    }
    
    public <U> boolean canConvertTo(CtxVarType<U> typeTo)
    {
        return typeTo == this || converters.containsKey(typeTo);
    }
    
    public Codec<DynamicCtxVar<T>> refCodec()
    {
        return DynamicCtxVar.makeCodec(this);
    }
    
    public MapCodec<DynamicCtxVar<T>> optionalRefCodec(String field, T replacement)
    {
        // a missing key decodes to immediate(replacement); encode that (and a Java null) back as "key absent",
        // otherwise e.g. immediate(null) of TAG crashes the encoder (CompoundTag.CODEC can't encode null)
        return DynamicCtxVar.makeCodec(this).optionalFieldOf(field).xmap(o -> o.orElse(immediate(replacement)),
                v -> Optional.ofNullable(v).filter(x -> !(x instanceof ImmediateCtxVar<T> imm && Objects.equals(imm.getImm(), replacement))));
    }
    
    public MapCodec<DynamicCtxVar<T>> optionalRefCodec(String field)
    {
        return optionalRefCodec(field, null);
    }
    
    public DynamicCtxVar<T> immediate(T value)
    {
        return new ImmediateCtxVar<>(this, value);
    }
    
    public DynamicCtxVar<T> reference(Object name)
    {
        return new ReferencedCtxVar<>(this, name.toString(), (ctx) -> ctx.getCtxVar(this, name.toString()));
    }

    public ReferencedCtxVar<T> compile(String expression)
    {
        return Compiler.compileString(expression, this);
    }
    
    @Override
    public String toString()
    {
        return CtxVarTypes.REGISTRY.getKey(this).toString();
    }
}
