package de.cas_ual_ty.spells.spell.action.fx;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.cas_ual_ty.spells.client.particle.CustomParticleAttachMode;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.action.ParamNames;
import de.cas_ual_ty.spells.spell.action.SpellActionType;
import de.cas_ual_ty.spells.spell.action.base.AffectTypeAction;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.target.EntityTarget;
import de.cas_ual_ty.spells.spell.target.ITargetType;
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.server.level.ServerLevel;

import java.util.LinkedList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

/**
 * Shared fields/codec helpers for {@link CustomParticleEmitterMotionAction}/{@link CustomParticleEmitterPositionAction}.
 * {@link #color}/{@link #alpha}/{@link #initialize} are raw DSL formula strings compiled and evaluated
 * client-side, never server-side; {@link #capturedVariables} are resolved once at cast time instead.
 */
public abstract class CustomParticleEmitterActionBase extends AffectTypeAction<PositionTarget>
{
    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, DynamicCtxVar<Integer>> countCodec()
    {
        return CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("count")).forGetter(CustomParticleEmitterActionBase::getCount);
    }

    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, DynamicCtxVar<Integer>> totalLifetimeCodec()
    {
        return CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("total_lifetime")).forGetter(CustomParticleEmitterActionBase::getTotalLifetime);
    }

    /** {@code <= 0} means one-shot. */
    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, DynamicCtxVar<Integer>> periodCodec()
    {
        return CtxVarTypes.INT.get().refCodec().fieldOf(ParamNames.paramInt("period")).forGetter(CustomParticleEmitterActionBase::getPeriod);
    }

    /** Ticks before the first batch spawns; {@code <= 0} means immediately. */
    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, DynamicCtxVar<Integer>> delayCodec()
    {
        return CtxVarTypes.INT.get().refCodec().optionalFieldOf(ParamNames.paramInt("delay"), CtxVarTypes.INT.get().immediate(0)).forGetter(CustomParticleEmitterActionBase::getDelay);
    }

    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, DynamicCtxVar<String>> positionAttachModeCodec()
    {
        return attachModeCodec("position_attach_mode").forGetter(CustomParticleEmitterActionBase::getPositionAttachMode);
    }

    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, DynamicCtxVar<String>> rotationAttachModeCodec()
    {
        return attachModeCodec("rotation_attach_mode").forGetter(CustomParticleEmitterActionBase::getRotationAttachMode);
    }

    /**
     * {@code "absolute"} or {@code "relative"} (see {@link CustomParticleAttachMode}) under {@code d/string/<name>}, so
     * it can come from a variable or formula. Files from before it was dynamic still load: they used the plain key
     * {@code <name>}, read when the new one is missing. Only the new key is written and listed (the wiki's docs read
     * {@link MapCodec#keys}).
     */
    protected static MapCodec<DynamicCtxVar<String>> attachModeCodec(String name)
    {
        String key = ParamNames.paramString(name);
        MapCodec<DynamicCtxVar<String>> current = CtxVarTypes.STRING.get().refCodec().fieldOf(key);
        MapCodec<DynamicCtxVar<String>> legacy = CtxVarTypes.STRING.get().refCodec().fieldOf(name);

        return new MapCodec<>()
        {
            @Override
            public <O> Stream<O> keys(DynamicOps<O> ops)
            {
                return current.keys(ops);
            }

            @Override
            public <O> DataResult<DynamicCtxVar<String>> decode(DynamicOps<O> ops, MapLike<O> input)
            {
                return input.get(key) == null && input.get(name) != null ? legacy.decode(ops, input) : current.decode(ops, input);
            }

            @Override
            public <O> RecordBuilder<O> encode(DynamicCtxVar<String> input, DynamicOps<O> ops, RecordBuilder<O> prefix)
            {
                return current.encode(input, ops, prefix);
            }
        };
    }

    /** A fixed attach mode, as stored in the action. */
    public static DynamicCtxVar<String> attachMode(CustomParticleAttachMode mode)
    {
        return CtxVarTypes.STRING.get().immediate(mode.getSerializedName());
    }

    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, List<String>> capturedVariablesCodec()
    {
        return Codec.STRING.listOf().optionalFieldOf("captured_variables", new LinkedList<>()).forGetter(CustomParticleEmitterActionBase::getCapturedVariables);
    }

    /** {@code key}: callers pick their own {@code p1}/{@code p2}/... slot, field count differs per subclass. */
    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, String> colorCodec(String key)
    {
        return Codec.STRING.fieldOf(key).forGetter(CustomParticleEmitterActionBase::getColor);
    }

    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, String> alphaCodec(String key)
    {
        return Codec.STRING.fieldOf(key).forGetter(CustomParticleEmitterActionBase::getAlpha);
    }

    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, List<CustomParticleInitEntry>> initializeCodec()
    {
        return CustomParticleInitEntry.CODEC.listOf().optionalFieldOf("initialize", new LinkedList<>()).forGetter(CustomParticleEmitterActionBase::getInitialize);
    }

    /** Empty means no per-particle limit. */
    public static <T extends CustomParticleEmitterActionBase> RecordCodecBuilder<T, String> particleLifetimeCodec(String key)
    {
        return Codec.STRING.optionalFieldOf(key, "").forGetter(CustomParticleEmitterActionBase::getParticleLifetime);
    }

    protected DynamicCtxVar<Integer> count;
    protected DynamicCtxVar<Integer> totalLifetime;
    protected DynamicCtxVar<Integer> period;
    protected DynamicCtxVar<Integer> delay;
    protected DynamicCtxVar<String> positionAttachMode;
    protected DynamicCtxVar<String> rotationAttachMode;
    protected List<String> capturedVariables;
    protected String color;
    protected String alpha;
    protected String particleLifetime;
    protected List<CustomParticleInitEntry> initialize;

    public CustomParticleEmitterActionBase(SpellActionType<?> type)
    {
        super(type);
    }

    public CustomParticleEmitterActionBase(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<Integer> count, DynamicCtxVar<Integer> totalLifetime, DynamicCtxVar<Integer> period, DynamicCtxVar<Integer> delay, DynamicCtxVar<String> positionAttachMode, DynamicCtxVar<String> rotationAttachMode, List<String> capturedVariables, String color, String alpha, String particleLifetime, List<CustomParticleInitEntry> initialize)
    {
        super(type, activation, multiTargets);
        this.count = count;
        this.totalLifetime = totalLifetime;
        this.period = period;
        this.delay = delay;
        this.positionAttachMode = positionAttachMode;
        this.rotationAttachMode = rotationAttachMode;
        this.capturedVariables = capturedVariables;
        this.color = color;
        this.alpha = alpha;
        this.particleLifetime = particleLifetime;
        this.initialize = initialize;
    }

    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    /**
     * Sends the emitter to the client: attached to the entity if the target is one (synced to players tracking it),
     * else placed at the plain position (synced to players that have its chunk loaded).
     */
    protected void sendEmitter(PositionTarget target, CustomParticleEmitterClientAction clientAction)
    {
        if(target instanceof EntityTarget entityTarget)
        {
            sendClientAction(entityTarget.getEntity(), clientAction);
        }
        else if(target.getLevel() instanceof ServerLevel level)
        {
            sendClientAction(level, target.getPosition(), clientAction);
        }
    }
    
    /** The id of the entity to attach to, or {@code -1} for a plain position. */
    protected static int entityId(PositionTarget target)
    {
        return target instanceof EntityTarget entityTarget ? entityTarget.getEntity().getId() : -1;
    }

    public DynamicCtxVar<Integer> getCount()
    {
        return count;
    }

    public DynamicCtxVar<Integer> getTotalLifetime()
    {
        return totalLifetime;
    }

    public DynamicCtxVar<Integer> getPeriod()
    {
        return period;
    }

    public DynamicCtxVar<Integer> getDelay()
    {
        return delay;
    }

    public DynamicCtxVar<String> getPositionAttachMode()
    {
        return positionAttachMode;
    }

    public DynamicCtxVar<String> getRotationAttachMode()
    {
        return rotationAttachMode;
    }

    /**
     * Resolves both attach modes and sends the emitter built from them. Nothing is sent if either one is missing or
     * not a valid mode, like any other unresolvable value.
     */
    protected void sendEmitter(SpellContext ctx, PositionTarget target, BiFunction<CustomParticleAttachMode, CustomParticleAttachMode, CustomParticleEmitterClientAction> clientAction)
    {
        positionAttachMode.getValue(ctx).flatMap(CustomParticleAttachMode::byName).ifPresent(position ->
                rotationAttachMode.getValue(ctx).flatMap(CustomParticleAttachMode::byName).ifPresent(rotation ->
                        sendEmitter(target, clientAction.apply(position, rotation))));
    }

    public List<String> getCapturedVariables()
    {
        return capturedVariables;
    }

    public String getColor()
    {
        return color;
    }

    public String getAlpha()
    {
        return alpha;
    }

    public String getParticleLifetime()
    {
        return particleLifetime;
    }

    public List<CustomParticleInitEntry> getInitialize()
    {
        return initialize;
    }

    protected List<CtxVar<?>> captureVariables(SpellContext ctx)
    {
        List<CtxVar<?>> captured = new LinkedList<>();

        for(String name : capturedVariables)
        {
            CtxVar<?> var = ctx.getCtxVar(name);

            if(var != null)
            {
                captured.add(var);
            }
        }

        return captured;
    }
}
