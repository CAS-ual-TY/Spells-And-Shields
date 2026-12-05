package de.cas_ual_ty.spells.spell.action;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.cas_ual_ty.spells.network.RunActionOnClientMessage;
import de.cas_ual_ty.spells.registers.SpellsCodecs;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public abstract class SpellAction
{
    public static <T extends SpellAction> RecordCodecBuilder<T, SpellActionType<?>> makeTypeCodec()
    {
        return SpellsCodecs.SPELL_ACTION_TYPE.fieldOf(ParamNames.actionType()).forGetter(SpellAction::getType);
    }
    
    public static <T extends SpellAction> RecordCodecBuilder<T, String> activationCodec()
    {
        return Codec.STRING.fieldOf(ParamNames.activation()).forGetter(SpellAction::getActivation);
    }
    
    public final SpellActionType<?> type;
    
    protected String activation;
    
    public SpellAction(SpellActionType<?> type)
    {
        this.type = type;
    }
    
    public SpellAction(SpellActionType<?> type, String activation)
    {
        this(type);
        this.activation = activation;
    }
    
    public SpellActionType<?> getType()
    {
        return type;
    }
    
    public String getActivation()
    {
        return activation;
    }
    
    public void doAction(SpellContext ctx)
    {
        wasActivated(ctx);
    }
    
    public boolean doActivate(SpellContext ctx)
    {
        return activation.isEmpty() || ctx.isActivated(activation);
    }
    
    protected abstract void wasActivated(SpellContext ctx);
    
    public void sendClientAction(Entity trackingEntity, IClientAction clientAction)
    {
        if(getType() instanceof SyncedSpellActionType<?, ?> syncedType)
        {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(trackingEntity, new RunActionOnClientMessage(syncedType, clientAction));
        }
    }
    
    /**
     * Like {@link #sendClientAction(Entity, IClientAction)}, but for a plain position without an entity - sent to every
     * player that has the chunk containing it loaded (the chunk equivalent of tracking an entity).
     */
    public void sendClientAction(ServerLevel level, Vec3 position, IClientAction clientAction)
    {
        if(getType() instanceof SyncedSpellActionType<?, ?> syncedType)
        {
            PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(BlockPos.containing(position)), new RunActionOnClientMessage(syncedType, clientAction));
        }
    }
}
