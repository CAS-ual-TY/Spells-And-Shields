package de.cas_ual_ty.spells.spell.action.team;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.FilterTargetsAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;

public class FilterEnemyTargetsAction extends FilterTargetsAction
{
    public static Codec<FilterEnemyTargetsAction> makeCodec(SpellActionType<FilterEnemyTargetsAction> type)
    {
        ActionCodecBuilder<FilterEnemyTargetsAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(optionalDstCodec());
        var field2 = codecBuilder.field(srcCodec());
        var field3 = codecBuilder.field(moveCodec());
        var field4 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.singleTarget("reference")), FilterEnemyTargetsAction::getReference);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var dst = values.get(field1);
            var src = values.get(field2);
            var move = values.get(field3);
            var reference = values.get(field4);
            return new FilterEnemyTargetsAction(type, activation, dst, src, move, reference);
        });
    }

    public static FilterEnemyTargetsAction make(Object activation, Object dst, Object src, DynamicCtxVar<Boolean> move, Object reference)
    {
        return new FilterEnemyTargetsAction(SpellActionTypes.FILTER_ENEMY_TARGETS.get(), activation.toString(), dst.toString(), src.toString(), move, reference.toString());
    }

    protected String reference;

    public FilterEnemyTargetsAction(SpellActionType<?> type)
    {
        super(type);
    }

    public FilterEnemyTargetsAction(SpellActionType<?> type, String activation, String dst, String src, DynamicCtxVar<Boolean> move, String reference)
    {
        super(type, activation, dst, src, move);
        this.reference = reference;
    }

    public String getReference()
    {
        return reference;
    }

    @Override
    protected boolean acceptTarget(SpellContext ctx, Target target)
    {
        if(!(target instanceof EntityTarget entityTarget))
        {
            return false;
        }

        TargetGroup referenceGroup = ctx.getTargetGroup(reference);

        if(referenceGroup == null)
        {
            return false;
        }

        return referenceGroup.getSingleTarget()
                .filter(t -> t instanceof EntityTarget)
                .map(t -> ((EntityTarget) t).getEntity())
                .map(refEntity -> !entityTarget.getEntity().isAlliedTo(refEntity))
                .orElse(false);
    }
}
