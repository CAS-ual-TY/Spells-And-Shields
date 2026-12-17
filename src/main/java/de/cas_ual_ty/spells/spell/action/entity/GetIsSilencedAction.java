package de.cas_ual_ty.spells.spell.action.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
        return RecordCodecBuilder.create(instance -> instance.group(
                activationCodec(),
                sourceCodec(),
                Codec.STRING.fieldOf(ParamNames.var("is_silenced")).forGetter(GetIsSilencedAction::getIsSilenced)
        ).apply(instance, (activation, source, isSilenced) -> new GetIsSilencedAction(type, activation, source, isSilenced)));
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
