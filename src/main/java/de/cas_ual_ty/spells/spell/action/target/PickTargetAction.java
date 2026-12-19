package de.cas_ual_ty.spells.spell.action.target;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.Target;

public class PickTargetAction extends CopyTargetsAction
{
    public static Codec<PickTargetAction> makeCodec2(SpellActionType<PickTargetAction> type)
    {
        ActionCodecBuilder<PickTargetAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(dstCodec());
        var field2 = codecBuilder.field(srcCodec());
        var field3 = codecBuilder.optionalField(Codec.BOOL, ParamNames.paramBooleanImm("remove"), true, PickTargetAction::getRemove);
        var field4 = codecBuilder.optionalField(Codec.BOOL, ParamNames.paramBooleanImm("random"), false, PickTargetAction::getRandom);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var dst = values.get(field1);
            var src = values.get(field2);
            var remove = values.get(field3);
            var random = values.get(field4);
            return new PickTargetAction(type, activation, dst, src, remove, random);
        });
    }
    
    public static PickTargetAction make(Object activation, Object dst, Object src, boolean remove, boolean random)
    {
        return new PickTargetAction(SpellActionTypes.PICK_TARGET.get(), activation.toString(), dst.toString(), src.toString(), remove, random);
    }
    
    protected boolean remove;
    protected boolean random;
    
    public PickTargetAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public PickTargetAction(SpellActionType<?> type, String activation, String dst, String src, boolean remove, boolean random)
    {
        super(type, activation, dst, src);
        this.remove = remove;
        this.random = random;
    }
    
    public boolean getRemove()
    {
        return remove;
    }
    
    public boolean getRandom()
    {
        return random;
    }
    
    @Override
    public void findTargets(SpellContext ctx, TargetGroup source, TargetGroup destination)
    {
        if(source == null || source.isEmpty())
        {
            return;
        }
        
        int pick = random ? ctx.level.getRandom().nextInt(source.size()) : 0;
        Target t = remove ? source.getTargets().remove(pick) : source.getTargets().get(pick);
        
        destination.addTargets(t);
    }
}
