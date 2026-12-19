package de.cas_ual_ty.spells.requirement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.cas_ual_ty.spells.capability.ProgressHolder;
import de.cas_ual_ty.spells.capability.SpellProgressionHolder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ContainerLevelAccess;

import java.util.List;

/**
 * Passes if a progress counter of the player (see {@link ProgressHolder}) is at least {@code amount}. The counter is
 * only checked, not consumed. The counter's name in the tooltip comes from the lang key
 * {@code progress.<namespace>.<path>}, falling back to the ID itself.
 */
public class ProgressRequirement extends Requirement
{
    public static Codec<ProgressRequirement> makeCodec(RequirementType<ProgressRequirement> type)
    {
        return RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("progress").forGetter(ProgressRequirement::getProgress),
                Codec.INT.fieldOf("amount").forGetter(ProgressRequirement::getAmount)
        ).apply(instance, (progress, amount) -> new ProgressRequirement(type, progress, amount)));
    }

    protected ResourceLocation progress;
    protected int amount;

    public ProgressRequirement(RequirementType<?> type)
    {
        super(type);
    }

    public ProgressRequirement(RequirementType<?> type, ResourceLocation progress, int amount)
    {
        this(type);
        this.progress = progress;
        this.amount = amount;
    }

    public ResourceLocation getProgress()
    {
        return progress;
    }

    public int getAmount()
    {
        return amount;
    }

    @Override
    protected boolean doesPlayerPass(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return getCurrent(spellProgressionHolder) >= amount;
    }

    protected int getCurrent(SpellProgressionHolder spellProgressionHolder)
    {
        return ProgressHolder.getHolder(spellProgressionHolder.getPlayer()).map(holder -> holder.get(progress)).orElse(0);
    }

    @Override
    public void makeDescription(List<Component> tooltip, SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        Component name = Component.translatableWithFallback("progress." + progress.getNamespace() + "." + progress.getPath(), progress.toString());
        tooltip.add(formatComponent(spellProgressionHolder, access, Component.translatable(descriptionId, name, Math.min(getCurrent(spellProgressionHolder), amount), amount)));
    }

    @Override
    public void writeToBuf(RegistryFriendlyByteBuf buf)
    {
        buf.writeResourceLocation(progress);
        buf.writeInt(amount);
    }

    @Override
    public void readFromBuf(RegistryFriendlyByteBuf buf)
    {
        progress = buf.readResourceLocation();
        amount = buf.readInt();
    }
}
