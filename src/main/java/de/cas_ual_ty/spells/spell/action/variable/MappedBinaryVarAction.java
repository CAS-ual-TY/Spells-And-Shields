package de.cas_ual_ty.spells.spell.action.variable;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.compiler.BinaryOperation;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;

import java.util.function.BiConsumer;

public class MappedBinaryVarAction extends BinaryVarAction
{
    public static Codec<MappedBinaryVarAction> makeCodec(SpellActionType<MappedBinaryVarAction> type, BinaryOperation map)
    {
        ActionCodecBuilder<MappedBinaryVarAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(operant1Codec());
        var field2 = codecBuilder.field(operant2Codec());
        var field3 = codecBuilder.field(resultCodec());
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var operant1 = values.get(field1);
            var operant2 = values.get(field2);
            var result = values.get(field3);
            return new MappedBinaryVarAction(type, activation, operant1, operant2, result, map);
        });
    }
    
    protected BinaryOperation map;
    
    public MappedBinaryVarAction(SpellActionType<?> type, BinaryOperation map)
    {
        super(type);
        this.map = map;
    }
    
    public MappedBinaryVarAction(SpellActionType<?> type, String activation, String operant1, String operant2, String result, BinaryOperation map)
    {
        super(type, activation, operant1, operant2, result);
        this.map = map;
    }
    
    @Override
    protected <T, U, V> void tryCalculate(SpellContext ctx, CtxVar<T> operant1, CtxVar<U> operant2, BiConsumer<CtxVarType<V>, V> result)
    {
        map.applyAndSet(operant1, operant2, result);
    }
    
    public static SpellActionType<MappedBinaryVarAction> makeType(BinaryOperation map)
    {
        return new SpellActionType<>((type) -> new MappedBinaryVarAction(type, map), (type) -> makeCodec(type, map));
    }
}
