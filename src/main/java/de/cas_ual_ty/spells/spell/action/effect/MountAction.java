package de.cas_ual_ty.spells.spell.action.effect;

import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;

/**
 * Makes the targets ride the vehicle (forced, like the vanilla /ride command: works for any entity, eg. a display
 * entity on a projectile). Vanilla then keeps the passengers on the vehicle. A target already riding something
 * switches over.
 */
public class MountAction extends AffectTypeAction<EntityTarget>
{
    public static Codec<MountAction> makeCodec(SpellActionType<MountAction> type)
    {
        ActionCodecBuilder<MountAction> codecBuilder = new ActionCodecBuilder<>();
        var activation = codecBuilder.field(activationCodec());
        var targets = codecBuilder.field(multiTargetsCodec());
        var vehicle = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.singleTarget("vehicle")), MountAction::getVehicle);
        return codecBuilder.build(values -> new MountAction(type, values.get(activation), values.get(targets), values.get(vehicle)));
    }

    public static MountAction make(Object activation, Object targets, Object vehicle)
    {
        return new MountAction(SpellActionTypes.MOUNT.get(), activation.toString(), targets.toString(), vehicle.toString());
    }

    protected String vehicle;

    public MountAction(SpellActionType<?> type)
    {
        super(type);
    }

    public MountAction(SpellActionType<?> type, String activation, String targets, String vehicle)
    {
        super(type, activation, targets);
        this.vehicle = vehicle;
    }

    public String getVehicle()
    {
        return vehicle;
    }

    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }

    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, EntityTarget target)
    {
        ctx.getTargetGroup(vehicle).getSingleType(TargetTypes.ENTITY.get(), vehicleTarget ->
        {
            if(vehicleTarget.getEntity() != target.getEntity())
            {
                target.getEntity().startRiding(vehicleTarget.getEntity(), true);
            }
        });
    }
}
