package de.cas_ual_ty.spells.spell.action.variable;

import de.cas_ual_ty.spells.spell.action.ActionField;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;

import java.util.function.BiConsumer;

public abstract class UnaryVarAction extends SpellAction
{
    public static <T extends UnaryVarAction> ActionField<T, String> operantCodec()
    {
        return ActionField.of(Codec.STRING.fieldOf(ParamNames.var("operant")), UnaryVarAction::getOperant);
    }
    
    public static <T extends UnaryVarAction> ActionField<T, String> resultCodec()
    {
        return ActionField.of(Codec.STRING.fieldOf(ParamNames.varResult()), UnaryVarAction::getResult);
    }
    
    protected String operant;
    protected String result;
    
    public UnaryVarAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public UnaryVarAction(SpellActionType<?> type, String activation, String operant, String result)
    {
        super(type, activation);
        this.operant = operant;
        this.result = result;
    }
    
    public String getOperant()
    {
        return operant;
    }
    
    public String getResult()
    {
        return result;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        CtxVar<?> operant = ctx.getCtxVar(this.operant);
        
        if(operant == null)
        {
            return;
        }
        
        tryCalculate(ctx, operant, (type, value) -> ctx.setCtxVar(type, result, value));
    }
    
    protected abstract <T, U> void tryCalculate(SpellContext ctx, CtxVar<T> operant, BiConsumer<CtxVarType<U>, U> result);
}
