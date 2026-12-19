package de.cas_ual_ty.spells.spell.action.effect;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import net.minecraft.world.phys.Vec3;

public class TeleportToAction extends AffectTypeAction<EntityTarget>
{
    public static Codec<TeleportToAction> makeCodec(SpellActionType<TeleportToAction> type)
    {
        ActionCodecBuilder<TeleportToAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.singleTarget("position")), TeleportToAction::getPosition);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var position = values.get(field2);
            return new TeleportToAction(type, activation, multiTargets, position);
        });
    }
    
    public static TeleportToAction make(Object activation, Object multiTargets, String position)
    {
        return new TeleportToAction(SpellActionTypes.TELEPORT_TO.get(), activation.toString(), multiTargets.toString(), position);
    }
    
    protected String position;
    
    public TeleportToAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public TeleportToAction(SpellActionType<?> type, String activation, String multiTargets, String position)
    {
        super(type, activation, multiTargets);
        this.position = position;
    }
    
    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }
    
    public String getPosition()
    {
        return position;
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, EntityTarget target)
    {
        ctx.getTargetGroup(position).getSingleType(TargetTypes.POSITION.get(), position ->
        {
            Vec3 pos = position.getPosition();
            target.getEntity().teleportTo(pos.x, pos.y, pos.z);
        });
    }
}
