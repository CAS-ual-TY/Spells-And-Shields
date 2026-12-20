package de.cas_ual_ty.spells.spell.action.effect;

import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;

/**
 * The targets stop riding whatever they ride. See {@link MountAction}.
 */
public class DismountAction extends AffectTypeAction<EntityTarget>
{
    public static Codec<DismountAction> makeCodec(SpellActionType<DismountAction> type)
    {
        ActionCodecBuilder<DismountAction> codecBuilder = new ActionCodecBuilder<>();
        var activation = codecBuilder.field(activationCodec());
        var targets = codecBuilder.field(multiTargetsCodec());
        return codecBuilder.build(values -> new DismountAction(type, values.get(activation), values.get(targets)));
    }

    public static DismountAction make(Object activation, Object targets)
    {
        return new DismountAction(SpellActionTypes.DISMOUNT.get(), activation.toString(), targets.toString());
    }

    public DismountAction(SpellActionType<?> type)
    {
        super(type);
    }

    public DismountAction(SpellActionType<?> type, String activation, String targets)
    {
        super(type, activation, targets);
    }

    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }

    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, EntityTarget target)
    {
        target.getEntity().stopRiding();
    }
}
