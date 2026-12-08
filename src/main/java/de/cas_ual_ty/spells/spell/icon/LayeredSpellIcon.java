package de.cas_ual_ty.spells.spell.icon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.cas_ual_ty.spells.registers.SpellIconTypes;
import de.cas_ual_ty.spells.registers.SpellsCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

public class LayeredSpellIcon extends SpellIcon
{
    public static Codec<LayeredSpellIcon> makeCodec(SpellIconType<LayeredSpellIcon> type)
    {
        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.list(Codec.lazyInitialized(() -> SpellsCodecs.SPELL_ICON)).fieldOf("icons_list").forGetter(LayeredSpellIcon::getList)
        ).apply(instance, (list) -> new LayeredSpellIcon(type, list)));
    }
    
    /**
     * @param list the layers, top first: the first entry is drawn in front of all others
     */
    public static LayeredSpellIcon make(List<SpellIcon> list)
    {
        return new LayeredSpellIcon(SpellIconTypes.LAYERED.get(), list);
    }
    
    protected List<SpellIcon> list;
    
    public LayeredSpellIcon(SpellIconType<?> type)
    {
        super(type);
    }
    
    public LayeredSpellIcon(SpellIconType<?> type, List<SpellIcon> list)
    {
        this(type);
        this.list = list;
    }
    
    public List<SpellIcon> getList()
    {
        return list;
    }
    
    @Override
    public void readFromBuf(RegistryFriendlyByteBuf buf)
    {
        int size = buf.readByte();
        list = new ArrayList<>(size);
        for(int i = 0; i < size; i++)
        {
            list.add(SpellIcon.iconFromBuf(buf));
        }
    }
    
    @Override
    public void writeToBuf(RegistryFriendlyByteBuf buf)
    {
        buf.writeByte(list.size());
        for(SpellIcon icon : list)
        {
            SpellIcon.iconToBuf(buf, icon);
        }
    }
}
