package de.cas_ual_ty.spells.requirement;

import com.mojang.serialization.Codec;
import de.cas_ual_ty.spells.SpellsConfig;
import de.cas_ual_ty.spells.capability.SpellProgressionHolder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerLevelAccess;

import java.util.List;

/**
 * Met if the "debugSpellTrees" config option is on. For test content of data pack creators.
 */
public class DebugRequirement extends Requirement
{
    public static Codec<DebugRequirement> makeCodec(RequirementType<DebugRequirement> type)
    {
        return Codec.unit(() -> new DebugRequirement(type));
    }

    public DebugRequirement(RequirementType<?> type)
    {
        super(type);
    }

    @Override
    protected boolean doesPlayerPass(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return SpellsConfig.DEBUG_SPELL_TREES.get();
    }

    @Override
    public boolean creativeModePasses()
    {
        return false;
    }

    @Override
    public void makeDescription(List<Component> tooltip, SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        tooltip.add(formatComponent(spellProgressionHolder, access, Component.translatable(descriptionId)));
    }

    @Override
    public void writeToBuf(RegistryFriendlyByteBuf buf)
    {
    }

    @Override
    public void readFromBuf(RegistryFriendlyByteBuf buf)
    {
    }
}
