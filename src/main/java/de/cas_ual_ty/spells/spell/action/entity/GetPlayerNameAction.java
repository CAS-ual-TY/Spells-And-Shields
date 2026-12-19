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
import de.cas_ual_ty.spells.spell.target.PlayerTarget;

public class GetPlayerNameAction extends GetTargetAttributeAction<PlayerTarget>
{
    public static Codec<GetPlayerNameAction> makeCodec(SpellActionType<GetPlayerNameAction> type)
    {
        ActionCodecBuilder<GetPlayerNameAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.var("player_name")), GetPlayerNameAction::getPlayerName);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var playerName = values.get(field2);
            return new GetPlayerNameAction(type, activation, source, playerName);
        });
    }
    
    public static GetPlayerNameAction make(Object activation, Object source, String playerName)
    {
        return new GetPlayerNameAction(SpellActionTypes.GET_PLAYER_NAME.get(), activation.toString(), source.toString(), playerName);
    }
    
    protected String playerName;
    
    public GetPlayerNameAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetPlayerNameAction(SpellActionType<?> type, String activation, String source, String playerName)
    {
        super(type, activation, source);
        this.playerName = playerName;
        
        if(!playerName.isEmpty())
        {
            addVariableAttribute(e -> e.getPlayer().getScoreboardName(), CtxVarTypes.STRING.get(), playerName);
        }
    }
    
    @Override
    public ITargetType<PlayerTarget> getAffectedType()
    {
        return TargetTypes.PLAYER.get();
    }
    
    public String getPlayerName()
    {
        return playerName;
    }
}
