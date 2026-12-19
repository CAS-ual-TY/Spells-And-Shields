package de.cas_ual_ty.spells.spell.action.ai;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.LivingEntityTarget;
import net.minecraft.world.entity.Mob;

public class ClearMobTargetAction extends AffectTypeAction<LivingEntityTarget>
{
    public static Codec<ClearMobTargetAction> makeCodec(SpellActionType<ClearMobTargetAction> type)
    {
        ActionCodecBuilder<ClearMobTargetAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(Codec.STRING.fieldOf(ParamNames.multiTarget("mobs")), ClearMobTargetAction::getMultiTargets);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var mobs = values.get(field1);
            return new ClearMobTargetAction(type, activation, mobs);
        });
    }
    
    public static ClearMobTargetAction make(Object activation, Object mobs)
    {
        return new ClearMobTargetAction(SpellActionTypes.CLEAR_MOB_TARGET.get(), activation.toString(), mobs.toString());
    }
    
    public ClearMobTargetAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ClearMobTargetAction(SpellActionType<?> type, String activation, String mobs)
    {
        super(type, activation, mobs);
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget target)
    {
        if(target.getLivingEntity() instanceof Mob mob)
        {
            mob.setTarget(null);
        }
    }
}
