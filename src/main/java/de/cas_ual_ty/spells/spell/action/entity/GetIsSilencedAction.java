package de.cas_ual_ty.spells.spell.action.entity;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.LivingEntityTarget;
import de.cas_ual_ty.spells.spell.SpellHelper;

public class GetIsSilencedAction extends GetTargetAttributeAction<LivingEntityTarget>
{
    public static Codec<GetIsSilencedAction> makeCodec(SpellActionType<GetIsSilencedAction> type)
    {
        ActionCodecBuilder<GetIsSilencedAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("is_silenced")), GetIsSilencedAction::getIsSilenced);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var isSilenced = values.get(field2);
            return new GetIsSilencedAction(type, activation, source, isSilenced);
        });
    }
    
    public static GetIsSilencedAction make(Object activation, Object source, String isSilenced)
    {
        return new GetIsSilencedAction(SpellActionTypes.GET_IS_SILENCED.get(), activation.toString(), source.toString(), isSilenced);
    }
    
    protected String isSilenced;
    
    public GetIsSilencedAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetIsSilencedAction(SpellActionType<?> type, String activation, String source, String isSilenced)
    {
        super(type, activation, source);
        this.isSilenced = isSilenced;
        
        if(!isSilenced.isEmpty())
        {
            addVariableAttribute(t -> SpellHelper.isSilenced(t.getLivingEntity()), CtxVarTypes.BOOLEAN.get(), isSilenced);
        }
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }
    
    public String getIsSilenced()
    {
        return isSilenced;
    }
}
