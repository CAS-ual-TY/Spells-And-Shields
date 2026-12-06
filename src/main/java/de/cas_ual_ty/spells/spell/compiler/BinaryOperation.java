package de.cas_ual_ty.spells.spell.compiler;

import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.SpellsConfig;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

public class BinaryOperation
{
    // compiler built-in
    public static final BinaryOperation ADD = new BinaryOperation("+").commutative();
    public static final BinaryOperation SUB = new BinaryOperation("-");
    public static final BinaryOperation MUL = new BinaryOperation("*").commutative();
    public static final BinaryOperation DIV = new BinaryOperation("/");
    public static final BinaryOperation REM = new BinaryOperation("%");
    public static final BinaryOperation EQ = new BinaryOperation("==").commutative();
    public static final BinaryOperation NEQ = new BinaryOperation("!=").commutative();
    public static final BinaryOperation GT = new BinaryOperation(">");
    public static final BinaryOperation GEQ = new BinaryOperation(">=");
    public static final BinaryOperation LT = new BinaryOperation("<");
    public static final BinaryOperation LEQ = new BinaryOperation("<=");
    public static final BinaryOperation AND = new BinaryOperation("&&").commutative();
    public static final BinaryOperation OR = new BinaryOperation("||").commutative();
    
    public static final BinaryOperation MIN = new BinaryOperation("min").commutative();
    public static final BinaryOperation MAX = new BinaryOperation("max").commutative();
    public static final BinaryOperation MOVE_X = new BinaryOperation("move_x");
    public static final BinaryOperation MOVE_Y = new BinaryOperation("move_y");
    public static final BinaryOperation MOVE_Z = new BinaryOperation("move_z");
    public static final BinaryOperation NBT_CONTAINS = new BinaryOperation("nbt_contains");
    public static final BinaryOperation GET_NBT_INT = new BinaryOperation("get_nbt_int");
    public static final BinaryOperation GET_NBT_DOUBLE = new BinaryOperation("get_nbt_double");
    public static final BinaryOperation GET_NBT_BOOLEAN = new BinaryOperation("get_nbt_boolean");
    public static final BinaryOperation GET_NBT_TAG = new BinaryOperation("get_nbt_compound_tag");
    public static final BinaryOperation GET_NBT_STRING = new BinaryOperation("get_nbt_string");
    public static final BinaryOperation GET_NBT_UUID = new BinaryOperation("get_nbt_uuid");
    public static final BinaryOperation GET_NBT_VEC3 = new BinaryOperation("get_nbt_vec3");
    
    public static void registerToCompiler()
    {
        Compiler.registerBinaryFunction("min", MIN);
        Compiler.registerBinaryFunction("max", MAX);
        Compiler.registerBinaryFunction("move_x", MOVE_X);
        Compiler.registerBinaryFunction("move_y", MOVE_Y);
        Compiler.registerBinaryFunction("move_z", MOVE_Z);
        Compiler.registerBinaryFunction("nbt_contains", NBT_CONTAINS);
        Compiler.registerBinaryFunction("get_nbt_int", GET_NBT_INT);
        Compiler.registerBinaryFunction("get_nbt_double", GET_NBT_DOUBLE);
        Compiler.registerBinaryFunction("get_nbt_boolean", GET_NBT_BOOLEAN);
        Compiler.registerBinaryFunction("get_nbt_tag", GET_NBT_TAG);
        Compiler.registerBinaryFunction("get_nbt_string", GET_NBT_STRING);
        Compiler.registerBinaryFunction("get_nbt_uuid", GET_NBT_UUID);
        Compiler.registerBinaryFunction("get_nbt_vec3", GET_NBT_VEC3);
    }
    
    public final String name;
    private boolean pure = true;
    private boolean commutative = false;
    private List<Entry<?, ?, ?>> map;
    
    public BinaryOperation(String name)
    {
        this.name = name;
        map = new LinkedList<>();
    }
    
    /**
     * Marks this operation as not always returning the same result for the same operands (eg. random), so the
     * compiler never folds it into a constant.
     */
    public BinaryOperation impure()
    {
        pure = false;
        return this;
    }
    
    public boolean isPure()
    {
        return pure;
    }

    /**
     * Marks this operation as order-independent ({@code a op b == b op a}), which allows {@link #getEntry} to match
     * a registration with the operands swapped (eg. {@code 2 * vec} using the {@code (vec3, double)} entry).
     * Non-commutative operations (eg. {@code -}, {@code /}) never swap - {@code 2 / vec} must not silently become
     * {@code vec / 2}.
     */
    public BinaryOperation commutative()
    {
        commutative = true;
        return this;
    }

    public boolean isCommutative()
    {
        return commutative;
    }
    
    public <T, U, V> BinaryOperation register(CtxVarType<T> operant1, CtxVarType<U> operant2, CtxVarType<V> result, BiFunction<T, U, V> function)
    {
        Entry<T, U, V> entry = new Entry<>(operant1, operant2, result, function);
        map.add(entry);
        return this;
    }
    
    /**
     * {@code reversed} is true when {@code entry} only matched with the operands swapped (eg. {@code 2 + vec}
     * matching a {@code (vec, double)} registration) - callers must apply {@code entry} to the operands in that
     * swapped order. Only ever true for {@link #commutative()} operations.
     */
    public record Resolution(Entry<?, ?, ?> entry, boolean reversed)
    {
    }

    public Resolution getEntry(CtxVarType<?> operant1, CtxVarType<?> operant2)
    {
        Entry<?, ?, ?> entry = map.stream().filter(e -> e.areTypesDirectlyApplicable(operant1, operant2)).findFirst().orElse(null);
        boolean reversed = false;

        if(entry == null && commutative)
        {
            entry = map.stream().filter(e -> e.areTypesDirectlyApplicable(operant2, operant1)).findFirst().orElse(null);
            reversed = entry != null;
        }

        if(entry == null)
        {
            entry = map.stream().filter(e -> e.areTypesIndirectlyApplicable(operant1, operant2)).findFirst().orElse(null);
        }

        if(entry == null && commutative)
        {
            entry = map.stream().filter(e -> e.areTypesIndirectlyApplicable(operant2, operant1)).findFirst().orElse(null);
            reversed = entry != null;
        }

        if(entry == null && SpellsConfig.DEBUG_SPELLS.get())
        {
            SpellsAndShields.LOGGER.info("Can not execute binary operation \"" + name + "\" with types " + CtxVarTypes.REGISTRY.getKey(operant1) + ", " + CtxVarTypes.REGISTRY.getKey(operant2));
        }

        return new Resolution(entry, reversed);
    }

    public <V> boolean applyAndSet(CtxVar<?> operant1, CtxVar<?> operant2, BiConsumer<CtxVarType<V>, V> result)
    {
        Resolution resolution = getEntry(operant1.getType(), operant2.getType());

        if(resolution.entry() != null)
        {
            return resolution.reversed() ? resolution.entry().applyAndSet(operant2, operant1, result) : resolution.entry().applyAndSet(operant1, operant2, result);
        }
        else
        {
            return false;
        }
    }

    public static record Entry<T, U, V>(CtxVarType<T> operant1, CtxVarType<U> operant2, CtxVarType<V> result,
                                        BiFunction<T, U, V> function)
    {
        public boolean areTypesIndirectlyApplicable(CtxVarType<?> operant1, CtxVarType<?> operant2)
        {
            return operant1.canConvertTo(this.operant1) && operant2.canConvertTo(this.operant2);
        }

        public boolean areTypesDirectlyApplicable(CtxVarType<?> operant1, CtxVarType<?> operant2)
        {
            return operant1 == this.operant1 && operant2 == this.operant2;
        }

        public <X> boolean applyAndSet(CtxVar<?> operant1, CtxVar<?> operant2, BiConsumer<CtxVarType<X>, X> result)
        {
            Optional<T> op1 = operant1.tryGetAs(this.operant1);
            Optional<U> op2 = operant2.tryGetAs(this.operant2);

            if(op1.isPresent() && op2.isPresent())
            {
                X value = (X) function.apply(op1.get(), op2.get());

                if(value != null)
                {
                    result.accept((CtxVarType<X>) result(), value);
                    return true;
                }
            }

            return false;
        }
    }
}
