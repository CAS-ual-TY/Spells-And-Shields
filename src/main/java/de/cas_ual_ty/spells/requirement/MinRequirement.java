package de.cas_ual_ty.spells.requirement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.cas_ual_ty.spells.capability.SpellProgressionHolder;
import de.cas_ual_ty.spells.registers.SpellsCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerLevelAccess;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class MinRequirement extends Requirement
{
    public static Codec<MinRequirement> makeCodec(RequirementType<MinRequirement> type)
    {
        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.lazyInitialized(() -> SpellsCodecs.REQUIREMENT.listOf()).fieldOf("requirements").forGetter(MinRequirement::getList),
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("minimum").forGetter(MinRequirement::getMinimum)
        ).apply(instance, (list, minimum) -> new MinRequirement(type, list, minimum)));
    }
    
    public static final String ANY_SUFFIX = ".any";
    public static final String ALL_SUFFIX = ".all";
    
    protected List<Requirement> list;
    protected int minimum;
    
    public MinRequirement(RequirementType<?> type)
    {
        super(type);
    }
    
    public MinRequirement(RequirementType<?> type, List<Requirement> list, int minimum)
    {
        this(type);
        this.list = list;
        this.minimum = minimum;
    }
    
    public List<Requirement> getList()
    {
        return list;
    }
    
    public int getMinimum()
    {
        return minimum;
    }
    
    @Override
    protected boolean doesPlayerPass(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return getPassedAmount(spellProgressionHolder, access) >= minimum;
    }
    
    @Override
    public void onSpellLearned(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        // only as many as needed, in the order of the list
        list.stream().filter(r -> r.doesPlayerPass(spellProgressionHolder, access)).limit(minimum).toList()
                .forEach(r -> r.onSpellLearned(spellProgressionHolder, access));
    }
    
    @Override
    public void makeDescription(List<Component> tooltip, SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        int amount = getPassedAmount(spellProgressionHolder, access);
        
        if(minimum == 1)
        {
            tooltip.add(formatComponent(spellProgressionHolder, access, Component.translatable(getDescriptionId() + ANY_SUFFIX)));
        }
        else if(minimum == list.size())
        {
            tooltip.add(formatComponent(spellProgressionHolder, access, Component.translatable(getDescriptionId() + ALL_SUFFIX)));
        }
        else
        {
            tooltip.add(formatComponent(spellProgressionHolder, access, Component.translatable(getDescriptionId(), amount, minimum)));
        }
        
        List<Component> subTooltip = new LinkedList<>();
        list.forEach(r -> r.makeDescription(subTooltip, spellProgressionHolder, access));
        subTooltip.stream().map(c -> Component.literal("  ").append(c)).forEach(tooltip::add);
    }
    
    protected int getPassedAmount(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return (int) list.stream().filter(r -> r.doesPlayerPass(spellProgressionHolder, access)).count();
    }
    
    @Override
    public void writeToBuf(RegistryFriendlyByteBuf buf)
    {
        buf.writeInt(list.size());
        list.forEach(r -> RequirementType.writeToBuf(buf, r));
        buf.writeInt(minimum);
    }
    
    @Override
    public void readFromBuf(RegistryFriendlyByteBuf buf)
    {
        int size = buf.readInt();
        list = new ArrayList<>(size);
        for(int i = 0; i < size; i++)
        {
            list.add(RequirementType.readFromBuf(buf));
        }
        
        minimum = buf.readInt();
    }
}
