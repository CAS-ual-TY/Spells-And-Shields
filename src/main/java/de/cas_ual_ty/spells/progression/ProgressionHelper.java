package de.cas_ual_ty.spells.progression;

import de.cas_ual_ty.spells.capability.SpellProgressionHolder;
import de.cas_ual_ty.spells.registers.SpellTrees;
import de.cas_ual_ty.spells.requirement.WrappedRequirement;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

public class ProgressionHelper
{
    public static List<SpellTree> stripSpellTrees(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access, Registry<SpellTree> registry)
    {
        List<SpellTree> strippedSkillTrees = new LinkedList<>();
        
        for(Map.Entry<ResourceKey<SpellTree>, SpellTree> entry : registry.entrySet())
        {
            SpellTree spellTree0 = entry.getValue();
            ResourceLocation treeId = entry.getKey().location();
            
            if(!spellTree0.passesHidden(spellProgressionHolder, access))
            {
                continue;
            }
            
            if(!spellTree0.passesLearn(spellProgressionHolder, access))
            {
                // tab with title and requirements, but no nodes
                strippedSkillTrees.add(spellTree0.copyWithoutNodes().setClientId(treeId));
                continue;
            }
            
            SpellTree stripped = spellTree0.copy();
            stripped.setClientId(treeId);

            List<SpellNode> visibleNodes = new LinkedList<>();
            
            // add all active or previously bought spells
            stripped.forEach(spellNode ->
            {
                if(spellProgressionHolder.getSpellStatus(spellNode.getFullNodeId(treeId)).isVisible())
                {
                    visibleNodes.add(spellNode);
                }
            });
            
            // add all spells above any visible spell
            for(SpellNode spellNode : visibleNodes.stream().toList())
            {
                SpellNode parent;
                
                while((parent = spellNode.getParent()) != null && !visibleNodes.contains(parent))
                {
                    visibleNodes.add(parent);
                    spellNode = parent;
                }
            }
            
            List<SpellNode> invisibleNodes = new LinkedList<>();
            
            // remove all nodes that can not be seen (hidden requirements not met) - roots included, they only hide their own branch
            stripped.forEach(spellNode ->
            {
                if(!visibleNodes.contains(spellNode))
                {
                    if(!spellNode.passesHidden(spellProgressionHolder, access))
                    {
                        invisibleNodes.add(spellNode);
                    }
                }
            });
            invisibleNodes.forEach(stripped::removeNode);
            invisibleNodes.clear();
            
            // remove all invisible grandchildren of leaves of the visible tree
            // (roots have no parent, so they are always "fully linked": a root that is not learned yet shows without its children)
            stripped.forEach(spellNode ->
            {
                if(!visibleNodes.contains(spellNode))
                {
                    boolean fullyLinked = ProgressionHelper.isFullyLinked(treeId, spellNode, spellProgressionHolder.getProgression());
                    
                    if(fullyLinked)
                    {
                        spellNode.getChildren().clear();
                    }
                    else
                    {
                        invisibleNodes.add(spellNode);
                    }
                }
            });
            invisibleNodes.forEach(stripped::removeNode);
            
            strippedSkillTrees.add(stripped);
        }
        
        strippedSkillTrees.forEach(tree ->
        {
            tree.setHiddenRequirements(tree.getHiddenRequirements().stream().map(r -> WrappedRequirement.wrap(r, spellProgressionHolder, access, true)).collect(Collectors.toList()));
            tree.setLearnRequirements(tree.getLearnRequirements().stream().map(r -> WrappedRequirement.wrap(r, spellProgressionHolder, access, false)).collect(Collectors.toList()));
            
            tree.forEach(node ->
            {
                node.setHiddenRequirements(node.getHiddenRequirements().stream().map(r -> WrappedRequirement.wrap(r, spellProgressionHolder, access, true)).collect(Collectors.toList()));
                node.setLearnRequirements(node.getLearnRequirements().stream().map(r -> WrappedRequirement.wrap(r, spellProgressionHolder, access, false)).collect(Collectors.toList()));
            });
        });
        
        return strippedSkillTrees;
    }
    
    public static List<SpellTree> getStrippedSpellTrees(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        Registry<SpellTree> registry = SpellTrees.getRegistry(spellProgressionHolder.getPlayer().level());
        return stripSpellTrees(spellProgressionHolder, access, registry);
    }
    
    public static boolean isFullyLinked(ResourceLocation treeId, SpellNode spellNode, Map<FullSpellNodeId, SpellStatus> progression)
    {
        SpellNode parent = spellNode;
        
        while((parent = parent.getParent()) != null)
        {
            if(!progression.getOrDefault(parent.getFullNodeId(treeId), SpellStatus.LOCKED).isAvailable())
            {
                return false;
            }
        }
        
        return true;
    }
    
    public static boolean tryBuySpell(SpellProgressionHolder spellProgressionHolder, SpellProgressionMenu menu, FullSpellNodeId nodeId)
    {
        Player player = menu.player;
        
        AtomicBoolean found = new AtomicBoolean(false);
        
        menu.spellTrees.stream().filter(tree -> tree.getClientId().equals(nodeId.treeId())).findFirst().ifPresent(spellTree ->
        {
            SpellNode spellNode = spellTree.findNode(nodeId.nodeId());
            
            if(spellNode != null && spellNode.canLearn(spellProgressionHolder, menu.access))
            {
                found.set(true);
                
                if(!player.isCreative())
                {
                    player.giveExperienceLevels(-spellNode.getLevelCost());
                }
                
                spellNode.onSpellLearned(spellProgressionHolder, menu.access);
            }
        });
        
        return found.get();
    }
}
