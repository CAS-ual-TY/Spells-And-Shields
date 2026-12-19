package de.cas_ual_ty.spells.spell.action.variable;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.compiler.UnaryOperation;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;

import java.util.function.BiConsumer;

public class MappedUnaryVarAction extends UnaryVarAction
{
    public static Codec<MappedUnaryVarAction> makeCodec(SpellActionType<MappedUnaryVarAction> type, UnaryOperation map)
    {
        ActionCodecBuilder<MappedUnaryVarAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(operantCodec());
        var field2 = codecBuilder.field(resultCodec());
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var operant = values.get(field1);
            var result = values.get(field2);
            return new MappedUnaryVarAction(type, activation, operant, result, map);
        });
    }
    
    protected UnaryOperation map;
    
    public MappedUnaryVarAction(SpellActionType<?> type, UnaryOperation map)
    {
        super(type);
        this.map = map;
    }
    
    public MappedUnaryVarAction(SpellActionType<?> type, String activation, String operant, String result, UnaryOperation map)
    {
        super(type, activation, operant, result);
        this.map = map;
    }
    
    @Override
    protected <T, U> void tryCalculate(SpellContext ctx, CtxVar<T> operant, BiConsumer<CtxVarType<U>, U> result)
    {
        map.applyAndSet(operant, result);
    }
    
    public static SpellActionType<MappedUnaryVarAction> makeType(UnaryOperation map)
    {
        return new SpellActionType<>((type) -> new MappedUnaryVarAction(type, map), (type) -> makeCodec(type, map));
    }
}
