package de.cas_ual_ty.spells.spell.action.effect;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.LivingEntityTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;

public class ApplyPotionEffectAction extends AffectTypeAction<LivingEntityTarget>
{
    public static Codec<ApplyPotionEffectAction> makeCodec(SpellActionType<ApplyPotionEffectAction> type)
    {
        ActionCodecBuilder<ApplyPotionEffectAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("potion")), ApplyPotionEffectAction::getPotion);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var potion = values.get(field2);
            return new ApplyPotionEffectAction(type, activation, multiTargets, potion);
        });
    }
    
    public static ApplyPotionEffectAction make(Object activation, Object multiTargets, DynamicCtxVar<String> potion)
    {
        return new ApplyPotionEffectAction(SpellActionTypes.APPLY_POTION_EFFECT.get(), activation.toString(), multiTargets.toString(), potion);
    }
    
    protected DynamicCtxVar<String> potion;
    
    public ApplyPotionEffectAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ApplyPotionEffectAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<String> potion)
    {
        super(type, activation, multiTargets);
        this.potion = potion;
    }
    
    public DynamicCtxVar<String> getPotion()
    {
        return potion;
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget target)
    {
        SpellsUtil.stringToObject(ctx, potion, BuiltInRegistries.POTION).ifPresent(potion ->
        {
            potion.getEffects().forEach(effect ->
            {
                // copy: these instances belong to the registered potion, and the entity ticks down the one it is given
                target.getLivingEntity().addEffect(new MobEffectInstance(effect));
            });
        });
    }
}
