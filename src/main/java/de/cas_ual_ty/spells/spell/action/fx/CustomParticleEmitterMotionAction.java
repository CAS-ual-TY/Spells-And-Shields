package de.cas_ual_ty.spells.spell.action.fx;

import de.cas_ual_ty.spells.spell.action.ActionCodecBuilder;
import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.client.particle.CustomParticleAttachMode;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.context.TargetGroup;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;

import java.util.List;

/**
 * "Motion" mode - {@link #initialPosition} evaluated once at spawn, {@link #motion} re-evaluated every tick and
 * integrated into position. See {@link CustomParticleEmitterPositionAction} for the other mode.
 */
public class CustomParticleEmitterMotionAction extends CustomParticleEmitterActionBase
{
    public static Codec<CustomParticleEmitterMotionAction> makeCodec(SpellActionType<CustomParticleEmitterMotionAction> type)
    {
        ActionCodecBuilder<CustomParticleEmitterMotionAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(countCodec());
        var field3 = codecBuilder.field(totalLifetimeCodec());
        var field4 = codecBuilder.field(periodCodec());
        var field5 = codecBuilder.field(delayCodec());
        var field6 = codecBuilder.field(positionAttachModeCodec());
        var field7 = codecBuilder.field(rotationAttachModeCodec());
        var field8 = codecBuilder.field(capturedVariablesCodec());
        var field9 = codecBuilder.field(Codec.STRING.fieldOf("p1/initial_position"), CustomParticleEmitterMotionAction::getInitialPosition);
        var field10 = codecBuilder.field(Codec.STRING.fieldOf("p2/motion"), CustomParticleEmitterMotionAction::getMotion);
        var field11 = codecBuilder.field(colorCodec("p3/color"));
        var field12 = codecBuilder.field(alphaCodec("p4/alpha"));
        var field13 = codecBuilder.field(particleLifetimeCodec("p5/particle_lifetime"));
        var field14 = codecBuilder.field(initializeCodec());
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var count = values.get(field2);
            var totalLifetime = values.get(field3);
            var period = values.get(field4);
            var delay = values.get(field5);
            var positionAttachMode = values.get(field6);
            var rotationAttachMode = values.get(field7);
            var capturedVariables = values.get(field8);
            var initialPosition = values.get(field9);
            var motion = values.get(field10);
            var color = values.get(field11);
            var alpha = values.get(field12);
            var particleLifetime = values.get(field13);
            var initialize = values.get(field14);
            return new CustomParticleEmitterMotionAction(type, activation, multiTargets, count, totalLifetime, period, delay, positionAttachMode, rotationAttachMode, capturedVariables, initialPosition, motion, color, alpha, particleLifetime, initialize);
        });
    }

    public static CustomParticleEmitterMotionAction make(Object activation, Object multiTargets, DynamicCtxVar<Integer> count, DynamicCtxVar<Integer> totalLifetime, DynamicCtxVar<Integer> period, DynamicCtxVar<Integer> delay, CustomParticleAttachMode positionAttachMode, CustomParticleAttachMode rotationAttachMode, List<String> capturedVariables, String initialPosition, String motion, String color, String alpha, String particleLifetime, List<CustomParticleInitEntry> initialize)
    {
        return make(activation, multiTargets, count, totalLifetime, period, delay, attachMode(positionAttachMode), attachMode(rotationAttachMode), capturedVariables, initialPosition, motion, color, alpha, particleLifetime, initialize);
    }

    public static CustomParticleEmitterMotionAction make(Object activation, Object multiTargets, DynamicCtxVar<Integer> count, DynamicCtxVar<Integer> totalLifetime, DynamicCtxVar<Integer> period, DynamicCtxVar<Integer> delay, DynamicCtxVar<String> positionAttachMode, DynamicCtxVar<String> rotationAttachMode, List<String> capturedVariables, String initialPosition, String motion, String color, String alpha, String particleLifetime, List<CustomParticleInitEntry> initialize)
    {
        return new CustomParticleEmitterMotionAction(SpellActionTypes.CUSTOM_PARTICLE_EMITTER_MOTION.get(), activation.toString(), multiTargets.toString(), count, totalLifetime, period, delay, positionAttachMode, rotationAttachMode, capturedVariables, initialPosition, motion, color, alpha, particleLifetime, initialize);
    }

    public static CustomParticleEmitterMotionAction make(Object activation, Object multiTargets, DynamicCtxVar<Integer> count, DynamicCtxVar<Integer> totalLifetime, DynamicCtxVar<Integer> period, CustomParticleAttachMode positionAttachMode, CustomParticleAttachMode rotationAttachMode, List<String> capturedVariables, String initialPosition, String motion, String color, String alpha)
    {
        return make(activation, multiTargets, count, totalLifetime, period, CtxVarTypes.INT.get().immediate(0), positionAttachMode, rotationAttachMode, capturedVariables, initialPosition, motion, color, alpha, "", List.of());
    }

    protected String initialPosition;
    protected String motion;

    public CustomParticleEmitterMotionAction(SpellActionType<?> type)
    {
        super(type);
    }

    public CustomParticleEmitterMotionAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Integer> count, DynamicCtxVar<Integer> totalLifetime, DynamicCtxVar<Integer> period, DynamicCtxVar<Integer> delay, DynamicCtxVar<String> positionAttachMode, DynamicCtxVar<String> rotationAttachMode, List<String> capturedVariables, String initialPosition, String motion, String color, String alpha, String particleLifetime, List<CustomParticleInitEntry> initialize)
    {
        super(type, activation, multiTargets, count, totalLifetime, period, delay, positionAttachMode, rotationAttachMode, capturedVariables, color, alpha, particleLifetime, initialize);
        this.initialPosition = initialPosition;
        this.motion = motion;
    }

    public String getInitialPosition()
    {
        return initialPosition;
    }

    public String getMotion()
    {
        return motion;
    }

    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, PositionTarget target)
    {
        count.getValue(ctx).ifPresent(countValue -> totalLifetime.getValue(ctx).ifPresent(totalLifetimeValue -> period.getValue(ctx).ifPresent(periodValue -> delay.getValue(ctx).ifPresent(delayValue ->
        {
            List<CtxVar<?>> captured = captureVariables(ctx);
            sendEmitter(ctx, target, (positionMode, rotationMode) -> new CustomParticleEmitterClientAction(entityId(target), target.getPosition(), positionMode, rotationMode, countValue, totalLifetimeValue, periodValue, delayValue, initialPosition, motion, "", color, alpha, particleLifetime, captured, initialize));
        }))));
    }
}
