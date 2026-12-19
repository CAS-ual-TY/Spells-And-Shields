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

public class ApplyMobEffectAction extends AffectTypeAction<LivingEntityTarget>
{
    public static Codec<ApplyMobEffectAction> makeCodec(SpellActionType<ApplyMobEffectAction> type)
    {
        ActionCodecBuilder<ApplyMobEffectAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("mob_effect")), ApplyMobEffectAction::getMobEffect);
        var field3 = codecBuilder.field(CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("duration")), ApplyMobEffectAction::getDuration);
        var field4 = codecBuilder.optionalField(CtxVarTypes.INT.get().refCodec(), ParamNames.paramInt("amplifier"), CtxVarTypes.INT.get().immediate(0), ApplyMobEffectAction::getAmplifier);
        var field5 = codecBuilder.optionalField(CtxVarTypes.BOOLEAN.get().refCodec(), ParamNames.paramBoolean("ambient"), CtxVarTypes.BOOLEAN.get().immediate(false), ApplyMobEffectAction::getAmbient);
        var field6 = codecBuilder.optionalField(CtxVarTypes.BOOLEAN.get().refCodec(), ParamNames.paramBoolean("visible"), CtxVarTypes.BOOLEAN.get().immediate(true), ApplyMobEffectAction::getVisible);
        var field7 = codecBuilder.optionalField(CtxVarTypes.BOOLEAN.get().refCodec(), ParamNames.paramBoolean("showIcon"), CtxVarTypes.BOOLEAN.get().immediate(true), ApplyMobEffectAction::getShowIcon);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var mobEffect = values.get(field2);
            var duration = values.get(field3);
            var amplifier = values.get(field4);
            var ambient = values.get(field5);
            var visible = values.get(field6);
            var showIcon = values.get(field7);
            return new ApplyMobEffectAction(type, activation, multiTargets, mobEffect, duration, amplifier, ambient, visible, showIcon);
        });
    }
    
    public static ApplyMobEffectAction make(Object activation, Object multiTargets, DynamicCtxVar<String> mobEffect, DynamicCtxVar<Integer> duration, DynamicCtxVar<Integer> amplifier, DynamicCtxVar<Boolean> ambient, DynamicCtxVar<Boolean> visible, DynamicCtxVar<Boolean> showIcon)
    {
        return new ApplyMobEffectAction(SpellActionTypes.APPLY_MOB_EFFECT.get(), activation.toString(), multiTargets.toString(), mobEffect, duration, amplifier, ambient, visible, showIcon);
    }
    
    protected DynamicCtxVar<String> mobEffect;
    protected DynamicCtxVar<Integer> duration;
    protected DynamicCtxVar<Integer> amplifier;
    protected DynamicCtxVar<Boolean> ambient;
    protected DynamicCtxVar<Boolean> visible;
    protected DynamicCtxVar<Boolean> showIcon;
    
    public ApplyMobEffectAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public ApplyMobEffectAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<String> mobEffect, DynamicCtxVar<Integer> duration, DynamicCtxVar<Integer> amplifier, DynamicCtxVar<Boolean> ambient, DynamicCtxVar<Boolean> visible, DynamicCtxVar<Boolean> showIcon)
    {
        super(type, activation, multiTargets);
        this.mobEffect = mobEffect;
        this.duration = duration;
        this.amplifier = amplifier;
        this.ambient = ambient;
        this.visible = visible;
        this.showIcon = showIcon;
    }
    
    public DynamicCtxVar<String> getMobEffect()
    {
        return mobEffect;
    }
    
    public DynamicCtxVar<Integer> getDuration()
    {
        return duration;
    }
    
    public DynamicCtxVar<Integer> getAmplifier()
    {
        return amplifier;
    }
    
    public DynamicCtxVar<Boolean> getAmbient()
    {
        return ambient;
    }
    
    public DynamicCtxVar<Boolean> getVisible()
    {
        return visible;
    }
    
    public DynamicCtxVar<Boolean> getShowIcon()
    {
        return showIcon;
    }
    
    @Override
    public ITargetType<LivingEntityTarget> getAffectedType()
    {
        return TargetTypes.LIVING_ENTITY.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, LivingEntityTarget target)
    {
        SpellsUtil.stringToHolder(ctx, mobEffect, BuiltInRegistries.MOB_EFFECT).ifPresent(mobEffect ->
        {
            duration.getValue(ctx).ifPresent(duration ->
            {
                amplifier.getValue(ctx).ifPresent(amplifier ->
                {
                    ambient.getValue(ctx).ifPresent(ambient ->
                    {
                        visible.getValue(ctx).ifPresent(visible ->
                        {
                            showIcon.getValue(ctx).ifPresent(showIcon ->
                            {
                                target.getLivingEntity().addEffect(new MobEffectInstance(mobEffect, duration, amplifier, ambient, visible, showIcon));
                            });
                        });
                    });
                });
            });
        });
    }
}
