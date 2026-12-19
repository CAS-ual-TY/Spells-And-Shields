package de.cas_ual_ty.spells.spell.action.entity;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.GetTargetAttributeAction;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class GetEntityTypeAction extends GetTargetAttributeAction<EntityTarget>
{
    public static Codec<GetEntityTypeAction> makeCodec(SpellActionType<GetEntityTypeAction> type)
    {
        ActionCodecBuilder<GetEntityTypeAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(sourceCodec());
        var field2 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("entity_type"), "", GetEntityTypeAction::getEntityType);
        var field3 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("is_living"), "", GetEntityTypeAction::isLiving);
        var field4 = codecBuilder.optionalField(Codec.STRING, ParamNames.var("is_player"), "", GetEntityTypeAction::isPlayer);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var source = values.get(field1);
            var entityType = values.get(field2);
            var isLiving = values.get(field3);
            var isPlayer = values.get(field4);
            return new GetEntityTypeAction(type, activation, source, entityType, isLiving, isPlayer);
        });
    }
    
    public static GetEntityTypeAction make(Object activation, Object source, String entityType, String isLiving, String isPlayer)
    {
        return new GetEntityTypeAction(SpellActionTypes.GET_ENTITY_TYPE.get(), activation.toString(), source.toString(), entityType, isLiving, isPlayer);
    }
    
    protected String entityType;
    protected String isLiving;
    protected String isPlayer;
    
    public GetEntityTypeAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public GetEntityTypeAction(SpellActionType<?> type, String activation, String source, String entityType, String isLiving, String isPlayer)
    {
        super(type, activation, source);
        this.entityType = entityType;
        this.isLiving = isLiving;
        this.isPlayer = isPlayer;
        
        if(!entityType.isEmpty())
        {
            addVariableAttribute(e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getEntity().getType()).toString(), CtxVarTypes.STRING.get(), entityType);
        }
        
        if(!isLiving.isEmpty())
        {
            addVariableAttribute(e -> e.getEntity() instanceof LivingEntity, CtxVarTypes.BOOLEAN.get(), isLiving);
        }
        
        if(!isPlayer.isEmpty())
        {
            addVariableAttribute(e -> e.getEntity() instanceof Player, CtxVarTypes.BOOLEAN.get(), isPlayer);
        }
    }
    
    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }
    
    public String getEntityType()
    {
        return entityType;
    }
    
    public String isLiving()
    {
        return isLiving;
    }
    
    public String isPlayer()
    {
        return isPlayer;
    }
}
