package de.cas_ual_ty.spells.spell.action.base;

import de.cas_ual_ty.spells.spell.action.ActionField;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.Target;

public abstract class AffectTypeAction<T extends Target> extends SpellAction
{
    public static <T extends AffectTypeAction<?>> ActionField<T, String> multiTargetsCodec()
    {
        return ActionField.of(Codec.STRING.fieldOf(ParamNames.multiTarget()), AffectTypeAction::getMultiTargets);
    }
    
    public static <T extends AffectTypeAction<?>> ActionField<T, String> singleTargetCodec()
    {
        return ActionField.of(Codec.STRING.fieldOf(ParamNames.singleTarget()), AffectTypeAction::getMultiTargets);
    }
    
    public static <T extends AffectTypeAction<?>> ActionField<T, String> sourceCodec()
    {
        return ActionField.of(Codec.STRING.fieldOf(ParamNames.singleTarget("source")), AffectTypeAction::getMultiTargets);
    }
    
    protected String multiTargets;
    
    public AffectTypeAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public AffectTypeAction(SpellActionType<?> type, String activation, String multiTargets)
    {
        super(type, activation);
        this.multiTargets = multiTargets;
    }
    
    public abstract ITargetType<T> getAffectedType();
    
    public String getMultiTargets()
    {
        return multiTargets;
    }
    
    @Override
    protected void wasActivated(SpellContext ctx)
    {
        ctx.forTargetGroup(multiTargets, targetGroup -> targetGroup.forEachTypeSafe(getAffectedType(), t -> affectTarget(ctx, targetGroup, getAffectedType().asType(t))));
    }
    
    public abstract void affectTarget(SpellContext ctx, TargetGroup group, T t);
}
