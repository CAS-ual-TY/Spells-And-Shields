package de.cas_ual_ty.spells.spell.action.fx;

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
import de.cas_ual_ty.spells.spell.target.PositionTarget;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class PlaySoundAction extends AffectTypeAction<PositionTarget>
{
    public static Codec<PlaySoundAction> makeCodec(SpellActionType<PlaySoundAction> type)
    {
        ActionCodecBuilder<PlaySoundAction> codecBuilder = new ActionCodecBuilder<>();
        var field0 = codecBuilder.field(activationCodec());
        var field1 = codecBuilder.field(multiTargetsCodec());
        var field2 = codecBuilder.field(CtxVarTypes.STRING.get().refCodec().fieldOf(ParamNames.paramString("sound_event")), PlaySoundAction::getSoundEvent);
        var field3 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("volume"), CtxVarTypes.DOUBLE.get().immediate(1D), PlaySoundAction::getVolume);
        var field4 = codecBuilder.optionalField(CtxVarTypes.DOUBLE.get().refCodec(), ParamNames.paramDouble("pitch"), CtxVarTypes.DOUBLE.get().immediate(1D), PlaySoundAction::getPitch);
        return codecBuilder.build(values ->
        {
            var activation = values.get(field0);
            var multiTargets = values.get(field1);
            var particle = values.get(field2);
            var count = values.get(field3);
            var spread = values.get(field4);
            return new PlaySoundAction(type, activation, multiTargets, particle, count, spread);
        });
    }
    
    public static PlaySoundAction make(Object activation, Object multiTargets, DynamicCtxVar<String> soundEvent, DynamicCtxVar<Double> volume, DynamicCtxVar<Double> pitch)
    {
        return new PlaySoundAction(SpellActionTypes.PLAY_SOUND.get(), activation.toString(), multiTargets.toString(), soundEvent, volume, pitch);
    }
    
    public static PlaySoundAction make(Object activation, Object multiTargets, SoundEvent soundEvent, DynamicCtxVar<Double> volume, DynamicCtxVar<Double> pitch)
    {
        return new PlaySoundAction(SpellActionTypes.PLAY_SOUND.get(), activation.toString(), multiTargets.toString(), SpellsUtil.objectToString(soundEvent, BuiltInRegistries.SOUND_EVENT), volume, pitch);
    }
    
    protected DynamicCtxVar<String> soundEvent;
    protected DynamicCtxVar<Double> volume;
    protected DynamicCtxVar<Double> pitch;
    
    public PlaySoundAction(SpellActionType<?> type)
    {
        super(type);
    }
    
    public PlaySoundAction(SpellActionType<?> type, String activation, String multiTargets, DynamicCtxVar<String> soundEvent, DynamicCtxVar<Double> volume, DynamicCtxVar<Double> pitch)
    {
        super(type, activation, multiTargets);
        this.soundEvent = soundEvent;
        this.volume = volume;
        this.pitch = pitch;
    }
    
    public DynamicCtxVar<String> getSoundEvent()
    {
        return soundEvent;
    }
    
    public DynamicCtxVar<Double> getVolume()
    {
        return volume;
    }
    
    public DynamicCtxVar<Double> getPitch()
    {
        return pitch;
    }
    
    @Override
    public ITargetType<PositionTarget> getAffectedType()
    {
        return TargetTypes.POSITION.get();
    }
    
    @Override
    public void affectTarget(SpellContext ctx, TargetGroup group, PositionTarget positionTarget)
    {
        volume.getValue(ctx).ifPresent(volume ->
        {
            pitch.getValue(ctx).ifPresent(pitch ->
            {
                SpellsUtil.stringToObject(ctx, soundEvent, BuiltInRegistries.SOUND_EVENT).ifPresent(soundEvent ->
                {
                    if(positionTarget.getLevel() instanceof ServerLevel level)
                    {
                        level.playSound(
                                null,
                                positionTarget.getPosition().x(),
                                positionTarget.getPosition().y(),
                                positionTarget.getPosition().z(),
                                soundEvent,
                                SoundSource.PLAYERS,
                                volume.floatValue(),
                                pitch.floatValue()
                        );
                    }
                });
            });
        });
    }
}
