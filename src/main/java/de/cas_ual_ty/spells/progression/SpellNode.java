package de.cas_ual_ty.spells.progression;

import de.cas_ual_ty.spells.capability.SpellProgressionHolder;
import de.cas_ual_ty.spells.requirement.Requirement;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ContainerLevelAccess;

import javax.annotation.Nullable;
import java.util.LinkedList;
import java.util.List;

public class SpellNode
{
    protected ResourceLocation nodeId;

    protected final SpellInstance.Direct spell;
    protected int levelCost;
    protected List<Requirement> hiddenRequirements;
    protected List<Requirement> learnRequirements;
    protected int frame;

    protected SpellNode parent;
    protected List<SpellNode> children;

    public SpellNode(ResourceLocation nodeId, SpellInstance.Direct spell, int levelCost, List<Requirement> hiddenRequirements, List<Requirement> learnRequirements, List<SpellNode> children, int frame)
    {
        this.nodeId = nodeId;
        this.spell = spell;
        this.levelCost = Math.max(0, levelCost);
        this.hiddenRequirements = hiddenRequirements;
        this.learnRequirements = learnRequirements;
        this.children = children;
        this.frame = frame;
    }

    public SpellNode(ResourceLocation nodeId, SpellInstance.Direct spell, int levelCost, List<Requirement> hiddenRequirements, List<Requirement> learnRequirements, int frame)
    {
        this(nodeId, spell, levelCost, hiddenRequirements, learnRequirements, new LinkedList<>(), frame);
    }

    public SpellNode(ResourceLocation nodeId, SpellInstance.Direct spell)
    {
        this(nodeId, spell, 0, new LinkedList<>(), new LinkedList<>(), new LinkedList<>(), 0);
    }

    public ResourceLocation getNodeId()
    {
        return nodeId;
    }

    public SpellInstance.Direct getSpellInstance()
    {
        return spell;
    }
    
    public int getLevelCost()
    {
        return levelCost;
    }
    
    public void setLevelCost(int levelCost)
    {
        this.levelCost = levelCost;
    }
    
    public int getFrame()
    {
        return frame;
    }
    
    public void setFrame(int frame)
    {
        this.frame = frame;
    }
    
    public List<Requirement> getHiddenRequirements()
    {
        return hiddenRequirements;
    }
    
    public List<Requirement> getLearnRequirements()
    {
        return learnRequirements;
    }
    
    public void addHiddenRequirement(Requirement requirement)
    {
        hiddenRequirements.add(requirement);
    }
    
    public void addLearnRequirement(Requirement requirement)
    {
        learnRequirements.add(requirement);
    }
    
    public void setHiddenRequirements(List<Requirement> requirements)
    {
        hiddenRequirements = requirements;
    }
    
    public void setLearnRequirements(List<Requirement> requirements)
    {
        learnRequirements = requirements;
    }
    
    /**
     * The spell with this node's overrides applied.
     */
    public Spell getSpellDirect()
    {
        return spell.getResolvedSpell();
    }
    
    public boolean passesHidden(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return hiddenRequirements.stream().allMatch(requirement -> requirement.passes(spellProgressionHolder, access));
    }
    
    public boolean passesLearn(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return passesHidden(spellProgressionHolder, access) && learnRequirements.stream().allMatch(requirement -> requirement.passes(spellProgressionHolder, access));
    }
    
    public void onSpellLearned(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        hiddenRequirements.forEach(requirement -> requirement.onSpellLearned(spellProgressionHolder, access));
        learnRequirements.forEach(requirement -> requirement.onSpellLearned(spellProgressionHolder, access));
    }
    
    public boolean canSee(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return passesHidden(spellProgressionHolder, access);
    }
    
    public boolean canLearn(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return (spellProgressionHolder.getPlayer().experienceLevel >= levelCost || spellProgressionHolder.getPlayer().isCreative()) && passesLearn(spellProgressionHolder, access);
    }
    
    public List<Component> getTooltip(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        List<Component> tooltips = new LinkedList<>();
        tooltips.add(getSpellDirect().getTitle());
        hiddenRequirements.forEach(requirement -> requirement.makeDescription(tooltips, spellProgressionHolder, access));
        learnRequirements.forEach(requirement -> requirement.makeDescription(tooltips, spellProgressionHolder, access));
        return tooltips;
    }
    
    public void setParent(@Nullable SpellNode parent)
    {
        this.parent = parent;
    }
    
    public void addChild(SpellNode child)
    {
        children.add(child);
    }
    
    public SpellNode copy()
    {
        return new SpellNode(nodeId, spell.copy(), levelCost, hiddenRequirements, learnRequirements, frame);
    }
    
    @Nullable
    public SpellNode getParent()
    {
        return parent;
    }
    
    public List<SpellNode> getChildren()
    {
        return children;
    }
    
    public FullSpellNodeId getFullNodeId(ResourceLocation spellTree)
    {
        return new FullSpellNodeId(spellTree, nodeId);
    }
}
