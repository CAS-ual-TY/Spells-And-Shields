package de.cas_ual_ty.spells.progression;

import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.requirement.Requirement;
import de.cas_ual_ty.spells.requirement.RequirementType;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.SpellOverrides;
import net.minecraft.network.codec.ByteBufCodecs;
import de.cas_ual_ty.spells.spell.icon.SpellIcon;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.registers.SpellsCodecs;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedList;
import java.util.List;

public class SpellTreeSerializer
{
    private static byte TYPE_FINISH = 0;
    private static byte TYPE_SPELL = 1;
    private static byte TYPE_UP = 2;
    
    public static void encodeTree(SpellTree spellTree, RegistryFriendlyByteBuf buf)
    {
        Registry<Spell> spellsRegistry = Spells.getRegistry(buf.registryAccess());

        // spellTree here is always one of ProgressionHelper's stripped copies, never the registry-held
        // instance itself - getId(registry) does a reverse lookup by identity and would return null for
        // a copy. getClientId() is the id ProgressionHelper.stripSpellTrees stamped onto it directly.
        buf.writeResourceLocation(spellTree.getClientId());
        ComponentSerialization.STREAM_CODEC.encode(buf, spellTree.getTitle());
        SpellIcon.iconToBuf(buf, spellTree.getIcon());
        encodeRequirements(spellTree.getHiddenRequirements(), buf);
        encodeRequirements(spellTree.getLearnRequirements(), buf);
        
        // every root ends with TYPE_UP, so the builder starts the next one as another root
        for(SpellNode root : spellTree.getRoots())
        {
            encodeTreeRec(root, spellsRegistry, buf);
        }
        buf.writeByte(TYPE_FINISH);
    }
    
    private static void encodeTreeRec(SpellNode spellNode, Registry<Spell> registry, RegistryFriendlyByteBuf buf)
    {
        buf.writeByte(TYPE_SPELL);
        encodeNode(spellNode, registry, buf);
        
        for(SpellNode child : spellNode.getChildren())
        {
            encodeTreeRec(child, registry, buf);
        }
        
        buf.writeByte(TYPE_UP);
    }
    
    private static void encodeRequirements(List<Requirement> list, RegistryFriendlyByteBuf buf)
    {
        buf.writeInt(list.size());
        list.forEach(requirement -> RequirementType.writeToBuf(buf, requirement));
    }
    
    private static void encodeNode(SpellNode spellNode, Registry<Spell> registry, RegistryFriendlyByteBuf buf)
    {
        buf.writeResourceLocation(spellNode.getSpellInstance().getSpell().unwrap().map(ResourceKey::location, registry::getKey));
        buf.writeInt(spellNode.getLevelCost());
        encodeRequirements(spellNode.getHiddenRequirements(), buf);
        encodeRequirements(spellNode.getLearnRequirements(), buf);
        buf.writeResourceLocation(spellNode.getNodeId());
        buf.writeByte(spellNode.getFrame());
        encodeOverrides(spellNode.getSpellInstance().getOverrides(), buf);
    }
    
    /**
     * Node overrides (title, icon, tooltip, parameters), synced so the client shows the node's version of the spell.
     */
    public static void encodeOverrides(SpellOverrides overrides, RegistryFriendlyByteBuf buf)
    {
        ByteBufCodecs.fromCodecWithRegistries(SpellsCodecs.SPELL_OVERRIDES_SYNC).encode(buf, overrides);
    }
    
    public static SpellOverrides decodeOverrides(RegistryFriendlyByteBuf buf)
    {
        return ByteBufCodecs.fromCodecWithRegistries(SpellsCodecs.SPELL_OVERRIDES_SYNC).decode(buf);
    }
    
    public static SpellTree decodeTree(Registry<Spell> registry, RegistryFriendlyByteBuf buf)
    {
        ResourceLocation id = buf.readResourceLocation();
        Component title = ComponentSerialization.STREAM_CODEC.decode(buf);
        SpellIcon icon = SpellIcon.iconFromBuf(buf);
        List<Requirement> hiddenRequirements = decodeRequirements(buf);
        List<Requirement> learnRequirements = decodeRequirements(buf);
        
        SpellTree.Builder builder = SpellTree.builder(title)
                .treeHiddenRequirements(hiddenRequirements.toArray(Requirement[]::new))
                .treeLearnRequirements(learnRequirements.toArray(Requirement[]::new));
        
        byte next;
        
        while((next = buf.readByte()) != TYPE_FINISH)
        {
            if(next == TYPE_SPELL)
            {
                builder.add(decodeNode(registry, buf));
            }
            else if(next == TYPE_UP)
            {
                builder.leaf();
            }
            else
            {
                throw new IllegalStateException();
            }
        }

        SpellTree tree = builder.icon(icon).finish().setClientId(id);

        return tree;
    }
    
    private static List<Requirement> decodeRequirements(RegistryFriendlyByteBuf buf)
    {
        int size = buf.readInt();
        List<Requirement> list = new LinkedList<>();
        
        for(int i = 0; i < size; i++)
        {
            list.add(RequirementType.readFromBuf(buf));
        }
        
        return list;
    }
    
    public static SpellNode decodeNode(Registry<Spell> registry, RegistryFriendlyByteBuf buf)
    {
        Holder<Spell> spell = registry.getHolderOrThrow(ResourceKey.create(Spells.REGISTRY_KEY, buf.readResourceLocation()));
        int levelCost = buf.readInt();
        List<Requirement> hiddenRequirements = decodeRequirements(buf);
        List<Requirement> learnRequirements = decodeRequirements(buf);
        ResourceLocation id = buf.readResourceLocation();
        int frame = buf.readByte();
        SpellOverrides overrides = decodeOverrides(buf);
        
        return new SpellNode(id, SpellInstance.direct(spell, overrides), levelCost, hiddenRequirements, learnRequirements, frame);
    }
}
