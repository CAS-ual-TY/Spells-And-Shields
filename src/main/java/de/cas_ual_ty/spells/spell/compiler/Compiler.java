package de.cas_ual_ty.spells.spell.compiler;

import com.mojang.serialization.DataResult;
import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.SpellsConfig;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import de.cas_ual_ty.spells.spell.variable.ReferencedCtxVar;
import net.minecraft.nbt.CompoundTag;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public class Compiler
{
    private static Map<String, Supplier<CtxVar<?>>> SUPPLIERS = new HashMap<>();
    // bare names (no parentheses) read live from the running context, eg. g_day_time - never folded
    private static Map<String, Function<SpellContext, CtxVar<?>>> CONTEXT_VALUES = new HashMap<>();
    // suppliers that always return the same value, so they can be folded at compile time
    private static Set<String> CONSTANT_SUPPLIERS = new HashSet<>();
    private static Map<String, UnaryOperation> UNARY_FUNCTIONS = new HashMap<>();
    private static Map<String, BinaryOperation> BINARY_FUNCTIONS = new HashMap<>();
    private static Map<String, TernaryOperation> TERNARY_FUNCTIONS = new HashMap<>();
    
    public static final Random RANDOM = new Random();
    
    public static <T> void registerSuppliers()
    {
        registerConstant("pi", CtxVarTypes.DOUBLE, () -> Math.PI);
        
        double sqrt2 = Math.sqrt(2D);
        registerConstant("sqrt2", CtxVarTypes.DOUBLE, () -> sqrt2);
        
        registerSupplier("random_int", CtxVarTypes.INT, RANDOM::nextInt);
        registerSupplier("random_double", CtxVarTypes.DOUBLE, RANDOM::nextDouble);
        registerSupplier("random_uuid", CtxVarTypes.STRING, () -> UUID.randomUUID().toString());
        
        registerSupplier("new_tag", CtxVarTypes.TAG, () -> new CompoundTag());
    }
    
    public static <T> void registerSupplier(String name, Supplier<CtxVarType<T>> type, Supplier<T> value)
    {
        SUPPLIERS.put(name, () -> new CtxVar<>(type.get(), value.get()));
    }
    
    /**
     * Like {@link #registerSupplier}, but the value never changes (eg. {@code pi}), so it is folded at compile time.
     * Random or config-backed values must use {@link #registerSupplier} instead.
     */
    public static <T> void registerConstant(String name, Supplier<CtxVarType<T>> type, Supplier<T> value)
    {
        registerSupplier(name, type, value);
        CONSTANT_SUPPLIERS.add(name);
    }
    
    /**
     * A read-only value used in formulas by its bare name (no parentheses), eg. {@code g_day_time}.
     * Computed from the running context only when a formula uses it; never stored as a variable and never folded at compile time.
     */
    public static <T> void registerContextValue(String name, Supplier<CtxVarType<T>> type, Function<SpellContext, T> value)
    {
        CONTEXT_VALUES.put(name, ctx -> new CtxVar<>(type.get(), value.apply(ctx)));
    }
    
    public static void registerUnaryFunction(String name, UnaryOperation op)
    {
        UNARY_FUNCTIONS.put(name, op);
    }
    
    public static void registerBinaryFunction(String name, BinaryOperation op)
    {
        BINARY_FUNCTIONS.put(name, op);
    }
    
    public static void registerTernaryFunction(String name, TernaryOperation op)
    {
        TERNARY_FUNCTIONS.put(name, op);
    }
    
    public static <T> DataResult<DynamicCtxVar<T>> compileData(String input, CtxVarType<T> type)
    {
        try
        {
            return DataResult.success(compile(input, type));
        }
        catch(InlineCompilationException e)
        {
            return DataResult.error(e::getMessage);
        }
    }

    /** Call TYPE.compile instead */
    public static <T> ReferencedCtxVar<T> compileString(String input, CtxVarType<T> type)
    {
        try
        {
            return compile(input, type);
        }
        catch(InlineCompilationException e)
        {
            SpellsAndShields.LOGGER.error(e.getMessage());
            return new ReferencedCtxVar<>(type, input, (ctx) -> Optional.empty());
        }
    }
    
    private static <T> ReferencedCtxVar<T> compile(String input, CtxVarType<T> type) throws InlineCompilationException
    {
        Parser parser = new Parser(input);
        
        Part part = parser.compile();
        
        if(parser.position < input.length())
        {
            throw parser.makeException("Expected end of string.");
        }
        
        if(part.isConstant())
        {
            // whole expression is constant: convert once, every evaluation returns the same result
            Optional<T> value = part.getValue(null).map(v -> v.tryConvertTo(type));
            return new ReferencedCtxVar<T>(type, input, (ctx) -> value);
        }
        
        return new ReferencedCtxVar<T>(type, input, (ctx) -> part.getValue(ctx).map(v -> v.tryConvertTo(type)));
    }
    
    private static Part makeUnaryFunc(UnaryOperation op, Part operant1)
    {
        Part part = new UnaryPart(op, operant1);
        return op.isPure() && operant1.isConstant() ? tryFold(part) : part;
    }
    
    private static Part makeBinaryFunc(BinaryOperation op, Part operant1, Part operant2)
    {
        Part part = new BinaryPart(op, operant1, operant2);
        return op.isPure() && operant1.isConstant() && operant2.isConstant() ? tryFold(part) : part;
    }
    
    private static Part makeTernaryFunc(TernaryOperation op, Part operant1, Part operant2, Part operant3)
    {
        Part part = new TernaryPart(op, operant1, operant2, operant3);
        return op.isPure() && operant1.isConstant() && operant2.isConstant() && operant3.isConstant() ? tryFold(part) : part;
    }
    
    /**
     * {@code &&} ({@code decidingValue} false) and {@code ||} ({@code decidingValue} true), see {@link ShortCircuitPart}.
     */
    private static Part makeShortCircuitFunc(BinaryOperation op, Part operant1, Part operant2, boolean decidingValue)
    {
        ShortCircuitPart part = new ShortCircuitPart(op, operant1, operant2, decidingValue);

        if(operant1.isConstant())
        {
            // eg. "false && x": the result is known without x
            Optional<CtxVar<?>> decided = part.decide(operant1.getValue(null));

            if(decided.isPresent())
            {
                return new ConstantPart(decided);
            }
        }

        return op.isPure() && operant1.isConstant() && operant2.isConstant() ? tryFold(part) : part;
    }

    /**
     * {@code condition ? ifTrue : ifFalse}, see {@link ConditionalPart}.
     */
    private static Part makeConditionalFunc(Part condition, Part ifTrue, Part ifFalse)
    {
        Part part = new ConditionalPart(condition, ifTrue, ifFalse);
        return TernaryOperation.CONDITIONAL.isPure() && condition.isConstant() && ifTrue.isConstant() && ifFalse.isConstant() ? tryFold(part) : part;
    }

    /**
     * Evaluates a part whose operands are all constant once at compile time. Stays dynamic if that fails (so the
     * runtime behavior and debug logging stay exactly as before) or if the result is mutable (eg. a compound tag,
     * which must not be shared between evaluations).
     */
    private static Part tryFold(Part part)
    {
        Optional<CtxVar<?>> value;
        
        try
        {
            value = part.getValue(null);
        }
        catch(RuntimeException e)
        {
            // eg. integer division by zero, or config not loaded yet (datagen) - leave it to runtime
            return part;
        }
        
        if(value.isPresent() && !isMutable(value.get()))
        {
            return new ConstantPart(value);
        }
        
        return part;
    }
    
    /**
     * Mutable values (compound tags) can change their contents without being replaced, so they are never folded or
     * memoized - every evaluation must compute them fresh.
     */
    private static boolean isMutable(CtxVar<?> value)
    {
        return value.getType() == CtxVarTypes.TAG.get();
    }
    
    /**
     * Last operand values (by reference) and the result computed from them. Immutable and replaced as a whole, so a
     * reader on another thread can never see operands and result from two different evaluations.
     */
    private record Memo(Object operant1, Object operant2, Object operant3, Optional<CtxVar<?>> result)
    {
    }
    
    /**
     * A part with a fixed value, eg. a literal or a folded subexpression - allocates nothing per evaluation.
     */
    private static final class ConstantPart implements Part
    {
        private final Optional<CtxVar<?>> value;
        
        private ConstantPart(Optional<CtxVar<?>> value)
        {
            this.value = value;
        }
        
        private ConstantPart(CtxVar<?> value)
        {
            this(Optional.of(value));
        }
        
        @Override
        public Optional<CtxVar<?>> getValue(SpellContext ctx)
        {
            return value;
        }
        
        @Override
        public boolean isConstant()
        {
            return true;
        }
    }
    
    /**
     * Caches the resolved {@link UnaryOperation.Entry} (keyed by operand type) so repeat evaluations of the same
     * compiled node - eg. every particle, every tick - skip {@link UnaryOperation#getEntry} entirely instead of
     * re-scanning its whole overload list every single call.
     * <p>
     * Also memoizes the last result of a pure operation: if the operand values are the very same objects as last
     * time (eg. a variable that was not set again since), the previous result is returned without recomputing.
     */
    private static final class UnaryPart implements Part
    {
        private final UnaryOperation op;
        private final Part operant1;

        private CtxVarType<?> cachedType;
        private UnaryOperation.Entry<?, ?> cachedEntry;
        private Memo memo;

        private UnaryPart(UnaryOperation op, Part operant1)
        {
            this.op = op;
            this.operant1 = operant1;
        }

        @Override
        public Optional<CtxVar<?>> getValue(SpellContext ctx)
        {
            Optional<CtxVar<?>> optional1 = operant1.getValue(ctx);
            CtxVar<?> newVar = null;

            if(optional1.isPresent())
            {
                CtxVar<?> op1 = optional1.get();
                Memo memo = this.memo;

                if(memo != null && memo.operant1() == op1.getValue())
                {
                    return memo.result();
                }

                CtxVarType<?> type1 = op1.getType();

                if(cachedEntry == null || cachedType != type1)
                {
                    cachedType = type1;
                    cachedEntry = op.getEntry(type1);
                }

                if(cachedEntry != null)
                {
                    CtxVar<?>[] result = new CtxVar<?>[1];
                    cachedEntry.applyAndSet(op1, (type, value) -> result[0] = new CtxVar<>(type, value));
                    newVar = result[0];
                }
            }

            if((optional1.isEmpty() || newVar == null) && SpellsConfig.DEBUG_SPELLS.get())
            {
                SpellsAndShields.LOGGER.info("Error executing compiled unary operation \"" + op.name + "\":");
                if(optional1.isEmpty())
                {
                    SpellsAndShields.LOGGER.info("Operant 1 does not exist.");
                }
                if(newVar == null)
                {
                    SpellsAndShields.LOGGER.info("Result does not exist.");
                }
            }

            Optional<CtxVar<?>> result = Optional.ofNullable(newVar);

            if(newVar != null && op.isPure() && !isMutable(optional1.get()) && !isMutable(newVar))
            {
                this.memo = new Memo(optional1.get().getValue(), null, null, result);
            }

            return result;
        }
    }

    /**
     * @see UnaryPart
     */
    private static final class BinaryPart implements Part
    {
        private final BinaryOperation op;
        private final Part operant1;
        private final Part operant2;

        private CtxVarType<?> cachedType1;
        private CtxVarType<?> cachedType2;
        private BinaryOperation.Entry<?, ?, ?> cachedEntry;
        private boolean cachedReversed;
        private Memo memo;

        private BinaryPart(BinaryOperation op, Part operant1, Part operant2)
        {
            this.op = op;
            this.operant1 = operant1;
            this.operant2 = operant2;
        }

        @Override
        public Optional<CtxVar<?>> getValue(SpellContext ctx)
        {
            return apply(operant1.getValue(ctx), operant2.getValue(ctx));
        }

        /**
         * Applies the operation to already evaluated operands.
         */
        private Optional<CtxVar<?>> apply(Optional<CtxVar<?>> optional1, Optional<CtxVar<?>> optional2)
        {
            CtxVar<?> newVar = null;

            if(optional1.isPresent() && optional2.isPresent())
            {
                CtxVar<?> op1 = optional1.get();
                CtxVar<?> op2 = optional2.get();
                Memo memo = this.memo;

                if(memo != null && memo.operant1() == op1.getValue() && memo.operant2() == op2.getValue())
                {
                    return memo.result();
                }

                CtxVarType<?> type1 = op1.getType();
                CtxVarType<?> type2 = op2.getType();

                if(cachedEntry == null || cachedType1 != type1 || cachedType2 != type2)
                {
                    BinaryOperation.Resolution resolution = op.getEntry(type1, type2);
                    cachedEntry = resolution.entry();
                    cachedReversed = resolution.reversed();
                    cachedType1 = type1;
                    cachedType2 = type2;
                }

                if(cachedEntry != null)
                {
                    CtxVar<?>[] result = new CtxVar<?>[1];

                    if(cachedReversed)
                    {
                        cachedEntry.applyAndSet(op2, op1, (type, value) -> result[0] = new CtxVar<>(type, value));
                    }
                    else
                    {
                        cachedEntry.applyAndSet(op1, op2, (type, value) -> result[0] = new CtxVar<>(type, value));
                    }

                    newVar = result[0];
                }
            }

            if((optional1.isEmpty() || optional2.isEmpty() || newVar == null) && SpellsConfig.DEBUG_SPELLS.get())
            {
                SpellsAndShields.LOGGER.info("Error executing compiled binary operation \"" + op.name + "\":");
                if(optional1.isEmpty())
                {
                    SpellsAndShields.LOGGER.info("Operant 1 does not exist.");
                }
                if(optional2.isEmpty())
                {
                    SpellsAndShields.LOGGER.info("Operant 2 does not exist.");
                }
                if(newVar == null)
                {
                    SpellsAndShields.LOGGER.info("Result does not exist.");
                }
            }

            Optional<CtxVar<?>> result = Optional.ofNullable(newVar);

            if(newVar != null && op.isPure() && !isMutable(optional1.get()) && !isMutable(optional2.get()) && !isMutable(newVar))
            {
                this.memo = new Memo(optional1.get().getValue(), optional2.get().getValue(), null, result);
            }

            return result;
        }
    }

    /**
     * @see UnaryPart
     */
    private static final class TernaryPart implements Part
    {
        private final TernaryOperation op;
        private final Part operant1;
        private final Part operant2;
        private final Part operant3;

        private CtxVarType<?> cachedType1;
        private CtxVarType<?> cachedType2;
        private CtxVarType<?> cachedType3;
        private TernaryOperation.Entry<?, ?, ?, ?> cachedEntry;
        private Memo memo;

        private TernaryPart(TernaryOperation op, Part operant1, Part operant2, Part operant3)
        {
            this.op = op;
            this.operant1 = operant1;
            this.operant2 = operant2;
            this.operant3 = operant3;
        }

        @Override
        public Optional<CtxVar<?>> getValue(SpellContext ctx)
        {
            return apply(operant1.getValue(ctx), operant2.getValue(ctx), operant3.getValue(ctx));
        }

        /**
         * Applies the operation to already evaluated operands.
         */
        private Optional<CtxVar<?>> apply(Optional<CtxVar<?>> optional1, Optional<CtxVar<?>> optional2, Optional<CtxVar<?>> optional3)
        {
            CtxVar<?> newVar = null;

            if(optional1.isPresent() && optional2.isPresent() && optional3.isPresent())
            {
                CtxVar<?> op1 = optional1.get();
                CtxVar<?> op2 = optional2.get();
                CtxVar<?> op3 = optional3.get();
                Memo memo = this.memo;

                if(memo != null && memo.operant1() == op1.getValue() && memo.operant2() == op2.getValue() && memo.operant3() == op3.getValue())
                {
                    return memo.result();
                }

                CtxVarType<?> type1 = op1.getType();
                CtxVarType<?> type2 = op2.getType();
                CtxVarType<?> type3 = op3.getType();

                if(cachedEntry == null || cachedType1 != type1 || cachedType2 != type2 || cachedType3 != type3)
                {
                    cachedEntry = op.getEntry(type1, type2, type3);
                    cachedType1 = type1;
                    cachedType2 = type2;
                    cachedType3 = type3;
                }

                if(cachedEntry != null)
                {
                    CtxVar<?>[] result = new CtxVar<?>[1];
                    cachedEntry.applyAndSet(op1, op2, op3, (type, value) -> result[0] = new CtxVar<>(type, value));
                    newVar = result[0];
                }
            }

            if((optional1.isEmpty() || optional2.isEmpty() || optional3.isEmpty() || newVar == null) && SpellsConfig.DEBUG_SPELLS.get())
            {
                SpellsAndShields.LOGGER.info("Error executing compiled ternary operation \"" + op.name + "\":");
                if(optional1.isEmpty())
                {
                    SpellsAndShields.LOGGER.info("Operant 1 does not exist.");
                }
                if(optional2.isEmpty())
                {
                    SpellsAndShields.LOGGER.info("Operant 2 does not exist.");
                }
                if(optional3.isEmpty())
                {
                    SpellsAndShields.LOGGER.info("Operant 3 does not exist.");
                }
                if(newVar == null)
                {
                    SpellsAndShields.LOGGER.info("Result does not exist.");
                }
            }

            Optional<CtxVar<?>> result = Optional.ofNullable(newVar);

            if(newVar != null && op.isPure() && !isMutable(optional1.get()) && !isMutable(optional2.get()) && !isMutable(optional3.get()) && !isMutable(newVar))
            {
                this.memo = new Memo(optional1.get().getValue(), optional2.get().getValue(), optional3.get().getValue(), result);
            }

            return result;
        }
    }

    /**
     * {@code &&} and {@code ||}: if the first operand alone decides the result ({@code false} for {@code &&},
     * {@code true} for {@code ||}), the second one is not evaluated. So eg.
     * {@code nbt_contains(t, 'k') && get_nbt_int(t, 'k') > 0} is {@code false} if the key is missing, instead of
     * having no value at all. Otherwise it behaves exactly like the plain binary operation.
     */
    private static final class ShortCircuitPart implements Part
    {
        private final Part operant1;
        private final Part operant2;
        private final boolean decidingValue;
        private final BinaryPart full;

        private ShortCircuitPart(BinaryOperation op, Part operant1, Part operant2, boolean decidingValue)
        {
            this.operant1 = operant1;
            this.operant2 = operant2;
            this.decidingValue = decidingValue;
            this.full = new BinaryPart(op, operant1, operant2);
        }

        private Optional<CtxVar<?>> decide(Optional<CtxVar<?>> optional1)
        {
            if(optional1.isPresent() && optional1.get().tryGetAs(CtxVarTypes.BOOLEAN.get()).filter(b -> b == decidingValue).isPresent())
            {
                return Optional.<CtxVar<?>>of(new CtxVar<>(CtxVarTypes.BOOLEAN.get(), decidingValue));
            }

            return Optional.empty();
        }

        @Override
        public Optional<CtxVar<?>> getValue(SpellContext ctx)
        {
            Optional<CtxVar<?>> optional1 = operant1.getValue(ctx);
            Optional<CtxVar<?>> decided = decide(optional1);
            return decided.isPresent() ? decided : full.apply(optional1, operant2.getValue(ctx));
        }
    }

    /**
     * {@code ?:}: a missing value in the branch that is not taken does not matter. So eg.
     * {@code nbt_contains(t, 'k') ? get_nbt_int(t, 'k') : 0} is {@code 0} if the key is missing, instead of having no
     * value at all.
     * <p>
     * The other branch is still evaluated if possible, so the result type stays the same as before (eg.
     * {@code c ? 1 : 2.5} is always a double). If it has no value, the taken branch stands in for it.
     */
    private static final class ConditionalPart implements Part
    {
        private final Part condition;
        private final Part ifTrue;
        private final Part ifFalse;
        private final TernaryPart full;

        private ConditionalPart(Part condition, Part ifTrue, Part ifFalse)
        {
            this.condition = condition;
            this.ifTrue = ifTrue;
            this.ifFalse = ifFalse;
            this.full = new TernaryPart(TernaryOperation.CONDITIONAL, condition, ifTrue, ifFalse);
        }

        @Override
        public Optional<CtxVar<?>> getValue(SpellContext ctx)
        {
            Optional<CtxVar<?>> optionalCondition = condition.getValue(ctx);
            Optional<Boolean> bool = optionalCondition.flatMap(c -> c.tryGetAs(CtxVarTypes.BOOLEAN.get()));

            if(bool.isEmpty())
            {
                return full.apply(optionalCondition, ifTrue.getValue(ctx), ifFalse.getValue(ctx));
            }

            Optional<CtxVar<?>> taken = (bool.get() ? ifTrue : ifFalse).getValue(ctx);

            if(taken.isEmpty())
            {
                return full.apply(optionalCondition, taken, taken);
            }

            Optional<CtxVar<?>> other = (bool.get() ? ifFalse : ifTrue).getValue(ctx);

            if(other.isEmpty())
            {
                other = taken;
            }

            return bool.get() ? full.apply(optionalCondition, taken, other) : full.apply(optionalCondition, other, taken);
        }
    }

    /**
     * Cursor state for one {@link Compiler#compile(String, CtxVarType)} call - one instance per compile, so concurrent
     * compiles (eg. server registry load vs. client particle formulas in singleplayer) can't trample each other.
     */
    private static final class Parser
    {
        private final String s;
        private int position;
        
        private Parser(String s)
        {
            this.s = s;
            this.position = 0;
        }
        
        private InlineCompilationException makeException(String msg)
        {
            return new InlineCompilationException("Can not compile \"" + s + "\" at index " + position + ": " + msg);
        }
        
        private void nextChar()
        {
            position++;
        }
        
        private char getChar()
        {
            if(position >= s.length())
            {
                return 0;
            }
            
            return s.charAt(position);
        }
        
        private void skipSpaces()
        {
            while(Character.isWhitespace(getChar()))
            {
                nextChar();
            }
        }
        
        private void nextCharSkipSpaces()
        {
            nextChar();
            skipSpaces();
        }
        
        private String readName()
        {
            int start = position;
            
            if(Character.isAlphabetic(getChar()) || getChar() == '_')
            {
                nextChar();
            }
            
            while(Character.isAlphabetic(getChar()) || Character.isDigit(getChar()) || getChar() == '_')
            {
                nextChar();
            }
            
            if(position == start)
            {
                throw makeException("Expected identifier.");
            }
            
            final int end = position;
            
            skipSpaces();
            
            return s.substring(start, end);
        }
        
        private Part readImmediate()
        {
            boolean floatingPoint = false;
            
            final int start = position;
            
            while(Character.isDigit(getChar()))
            {
                nextChar();
            }
            
            if(getChar() == '.')
            {
                nextChar();
                
                floatingPoint = true;
                
                while(Character.isDigit(getChar()))
                {
                    nextChar();
                }
            }
            
            if(position == start)
            {
                throw makeException("Expected identifier.");
            }
            
            final int end = position;
            
            skipSpaces();
            
            if(floatingPoint)
            {
                double value = Double.parseDouble(s.substring(start, end));
                return new ConstantPart(new CtxVar<>(CtxVarTypes.DOUBLE.get(), value));
            }
            else
            {
                try
                {
                    int value = Integer.parseInt(s.substring(start, end));
                    return new ConstantPart(new CtxVar<>(CtxVarTypes.INT.get(), value));
                }
                catch(NumberFormatException e)
                {
                    throw makeException("Integer out of range: " + s.substring(start, end));
                }
            }
        }
        
        private Part readString()
        {
            if(getChar() != '\'')
            {
                throw makeException("Expected string to start with '''.");
            }
            
            nextChar();
            
            StringBuilder s = new StringBuilder();
            
            char c;
            while((c = getChar()) != '\'' && position < this.s.length())
            {
                s.append(c);
                nextChar();
            }
            
            if(c == '\'')
            {
                nextChar();
            }
            else
            {
                throw makeException("Expected string to end with '''.");
            }
            
            skipSpaces();
            
            return new ConstantPart(new CtxVar<>(CtxVarTypes.STRING.get(), s.toString()));
        }
        
        private Part compileFactor()
        {
            boolean negate = false;
            boolean not = false;
            
            Part ref;
            
            if(getChar() == '-')
            {
                nextCharSkipSpaces();
                negate = true;
            }
            else if(getChar() == '!')
            {
                nextCharSkipSpaces();
                not = true;
            }
            
            if(getChar() == '(')
            {
                nextCharSkipSpaces();
                
                ref = compileExpression();
                
                if(getChar() == ')')
                {
                    nextCharSkipSpaces();
                }
                else
                {
                    throw makeException("Expected ')'");
                }
            }
            else if(Character.isDigit(getChar()))
            {
                ref = readImmediate();
            }
            else if(getChar() == '\'')
            {
                ref = readString();
            }
            else
            {
                String name = readName();
                
                if(getChar() == '(')
                {
                    nextCharSkipSpaces();
                    
                    List<Part> arguments = new ArrayList<>();
                    
                    if(getChar() != ')')
                    {
                        arguments.add(compileExpression());
                        
                        while(getChar() == ',')
                        {
                            nextCharSkipSpaces();
                            arguments.add(compileExpression());
                        }
                    }
                    
                    if(getChar() == ')')
                    {
                        nextCharSkipSpaces();
                        ref = null;
                        
                        if(arguments.isEmpty())
                        {
                            Supplier<CtxVar<?>> supplier = SUPPLIERS.get(name);
                            
                            if(supplier != null && CONSTANT_SUPPLIERS.contains(name))
                            {
                                ref = new ConstantPart(supplier.get());
                            }
                            else if(supplier != null)
                            {
                                ref = (ctx) -> Optional.ofNullable(supplier.get());
                            }
                        }
                        else if(arguments.size() == 1)
                        {
                            UnaryOperation op = UNARY_FUNCTIONS.get(name);
                            if(op != null)
                            {
                                ref = makeUnaryFunc(op, arguments.get(0));
                            }
                        }
                        else if(arguments.size() == 2)
                        {
                            BinaryOperation op = BINARY_FUNCTIONS.get(name);
                            if(op != null)
                            {
                                ref = makeBinaryFunc(op, arguments.get(0), arguments.get(1));
                            }
                        }
                        else if(arguments.size() == 3)
                        {
                            TernaryOperation op = TERNARY_FUNCTIONS.get(name);
                            if(op != null)
                            {
                                ref = makeTernaryFunc(op, arguments.get(0), arguments.get(1), arguments.get(2));
                            }
                        }
                        
                        if(ref == null)
                        {
                            throw makeException("Unknown function \"" + name + "\" with number of arguments: " + arguments.size());
                        }
                    }
                    else
                    {
                        throw makeException("Expected ')'");
                    }
                }
                else if(name.equals("true") || name.equals("false"))
                {
                    // boolean literals - reserved, can not be used as variable names inside formulas
                    ref = new ConstantPart(new CtxVar<>(CtxVarTypes.BOOLEAN.get(), name.equals("true")));
                }
                else if(CONTEXT_VALUES.containsKey(name))
                {
                    // context values - reserved, can not be used as variable names inside formulas
                    Function<SpellContext, CtxVar<?>> value = CONTEXT_VALUES.get(name);
                    ref = (ctx) -> Optional.of(value.apply(ctx));
                }
                else
                {
                    ref = (ctx) -> Optional.ofNullable(ctx.getCtxVar(name));
                }
            }
            
            if(negate)
            {
                ref = makeUnaryFunc(UnaryOperation.NEGATE, ref);
            }
            else if(not)
            {
                ref = makeUnaryFunc(UnaryOperation.NOT, ref);
            }
            
            return ref;
        }
        
        private Part compileProduct()
        {
            Part currentOp = compileFactor();

            char sign;

            while((sign = getChar()) == '*' || sign == '/' || sign == '%')
            {
                nextCharSkipSpaces();

                Part op2 = compileFactor();

                if(sign == '*')
                {
                    currentOp = makeBinaryFunc(BinaryOperation.MUL, currentOp, op2);
                }
                else if(sign == '/')
                {
                    currentOp = makeBinaryFunc(BinaryOperation.DIV, currentOp, op2);
                }
                else
                {
                    currentOp = makeBinaryFunc(BinaryOperation.REM, currentOp, op2);
                }
            }

            return currentOp;
        }
        
        private Part compileSum()
        {
            Part currentOp = compileProduct();
            
            char sign;
            
            while((sign = getChar()) == '+' || sign == '-')
            {
                nextCharSkipSpaces();
                
                Part op2 = compileProduct();
                
                if(sign == '+')
                {
                    currentOp = makeBinaryFunc(BinaryOperation.ADD, currentOp, op2);
                }
                else
                {
                    currentOp = makeBinaryFunc(BinaryOperation.SUB, currentOp, op2);
                }
            }
            
            return currentOp;
        }
        
        private Part compileRelation()
        {
            Part currentOp = compileSum();
            
            char sign;
            
            while((sign = getChar()) == '>' || sign == '<')
            {
                nextChar();
                
                BinaryOperation op;
                
                if(sign == '>')
                {
                    if(getChar() == '=')
                    {
                        nextCharSkipSpaces();
                        op = BinaryOperation.GEQ;
                    }
                    else
                    {
                        skipSpaces();
                        op = BinaryOperation.GT;
                    }
                }
                else
                {
                    if(getChar() == '=')
                    {
                        nextCharSkipSpaces();
                        op = BinaryOperation.LEQ;
                    }
                    else
                    {
                        skipSpaces();
                        op = BinaryOperation.LT;
                    }
                }
                
                Part op2 = compileSum();
                
                currentOp = makeBinaryFunc(op, currentOp, op2);
            }
            
            return currentOp;
        }
        
        private Part compileComparison()
        {
            Part currentOp = compileRelation();
            
            char sign;
            
            while((sign = getChar()) == '=' || sign == '!')
            {
                nextChar();
                
                BinaryOperation op;
                
                if(sign == '=')
                {
                    if(getChar() == '=')
                    {
                        nextCharSkipSpaces();
                        op = BinaryOperation.EQ;
                    }
                    else
                    {
                        throw makeException("Expected '='");
                    }
                }
                else
                {
                    if(getChar() == '=')
                    {
                        nextCharSkipSpaces();
                        op = BinaryOperation.NEQ;
                    }
                    else
                    {
                        throw makeException("Expected '='");
                    }
                }
                
                Part op2 = compileRelation();
                
                currentOp = makeBinaryFunc(op, currentOp, op2);
            }
            
            return currentOp;
        }
        
        private Part compileConjunction()
        {
            Part currentOp = compileComparison();
            
            char sign;
            
            while(getChar() == '&')
            {
                nextChar();
                
                if(getChar() == '&')
                {
                    nextCharSkipSpaces();
                }
                else
                {
                    throw makeException("Expected '&'");
                }
                
                Part op2 = compileComparison();
                
                currentOp = makeShortCircuitFunc(BinaryOperation.AND, currentOp, op2, false);
            }
            
            return currentOp;
        }
        
        private Part compileDisjunction()
        {
            Part currentOp = compileConjunction();
            
            while(getChar() == '|')
            {
                nextChar();
                
                if(getChar() == '|')
                {
                    nextCharSkipSpaces();
                }
                else
                {
                    throw makeException("Expected '|'");
                }
                
                Part op2 = compileConjunction();
                
                currentOp = makeShortCircuitFunc(BinaryOperation.OR, currentOp, op2, true);
            }
            
            return currentOp;
        }
        
        private Part compileConditional()
        {
            Part conditional = compileDisjunction();

            if(getChar() == '?')
            {
                nextCharSkipSpaces();

                Part op1 = compileConditional();

                if(getChar() == ':')
                {
                    nextCharSkipSpaces();
                }
                else
                {
                    throw makeException("Expected ':'");
                }

                Part op2 = compileConditional();

                return makeConditionalFunc(conditional, op1, op2);
            }

            return conditional;
        }
        
        private Part compileExpression()
        {
            return compileConditional();
        }
        
        private Part compile()
        {
            skipSpaces();
            Part part = compileExpression();
            skipSpaces();
            return part;
        }
    }
    
    private interface Part
    {
        Optional<CtxVar<?>> getValue(SpellContext ctx);
        
        /** {@code true} if this part always yields the same value and never reads {@code ctx}. */
        default boolean isConstant()
        {
            return false;
        }
    }
    
    private static class InlineCompilationException extends RuntimeException
    {
        public InlineCompilationException()
        {
            super();
        }
        
        public InlineCompilationException(String message)
        {
            super(message);
        }
    }
    
    private static record Global<T>(String name, CtxVarType<T> type, Supplier<T> value)
    {
    
    }
}
