package de.cas_ual_ty.spells.spell.action.effect;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.EntityTarget;

/**
 * Kills entities via {@link net.minecraft.world.entity.Entity#kill()}: living entities die (drops, death message),
 * other entities (items, display entities, projectiles...) are just removed.
 */
public class KillEntityAction extends AffectTypeAction<EntityTarget>
{
    public static Codec<KillEntityAction> makeCodec(SpellActionType<KillEntityAction> type)
    {
        ActionCodecBuilder<KillEntityAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            return new KillEntityAction(type, activation, multiTargets);
        });
    }

    public static KillEntityAction make(Object activation, Object multiTargets)
    {
        return new KillEntityAction(SpellActionTypes.KILL_ENTITY.get(), activation.toString(), multiTargets.toString());
    }

    public KillEntityAction(SpellActionType<?> type)
    {
        super(type);
    }

    public KillEntityAction(SpellActionType<?> type, String activation, String multiTargets)
    {
        super(type, activation, multiTargets);
    }

    @Override
    public ITargetType<EntityTarget> getAffectedType()
    {
        return TargetTypes.ENTITY.get();
    }

    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, EntityTarget target)
    {
        target.getEntity().kill();
    }
}
