package de.cas_ual_ty.spells.spell.action.ai;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectSingleTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.LivingEntityTarget;
import net.minecraft.world.entity.Mob;

public class SetMobTargetAction extends AffectSingleTypeAction<LivingEntityTarget>
{
    public static Codec<SetMobTargetAction> makeCodec(SpellActionType<SetMobTargetAction> type)
    {
        ActionCodecBuilder<SetMobTargetAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(singleTargetCodec());
        var field2 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.multiTarget("mobs")), SetMobTargetAction::getMobs);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var singleTarget = values.get(field1);
            var mobs = values.get(field2);
            return new SetMobTargetAction(type, activation, singleTarget, mobs);
        });
    }
    
    public static SetMobTargetAction make(Object activation, Object singleTarget, Object mobs)
    {
        return new SetMobTargetAction(SpellActionTypes.SET_MOB_TARGET.get(), activation.toString(), singleTarget.toString(), mobs.toString());
    }
    
    protected String mobs;
    
    public SetMobTargetAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public SetMobTargetAction(SpellActionType<?> type, String activation, String singleTarget, String mobs)
    {
        super(type, activation, singleTarget);
        this.mobs = mobs;
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }
    
    public String getMobs()
    {
        return mobs;
    }
    
    @Override
    public void affectSingleTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget target)
    {
        ctx.getTargetGroup(mobs).forEachType(TargetTypes.LIVING_ENTITY.get(), mob ->
        {
            if(mob.getLivingEntity() instanceof Mob mob1)
            {
                mob1.setTarget(target.getLivingEntity());
            }
        });
    }
}
