package de.cas_ual_ty.spells.progression;

import de.cas_ual_ty.spells.capability.SpellProgressionHolder;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.requirement.Requirement;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.SpellOverrides;
import de.cas_ual_ty.spells.spell.icon.SpellIcon;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.ContainerLevelAccess;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;
import java.util.function.Consumer;

public class SpellTree
{
    private List<SpellNode> roots;
    private Component title;
    private SpellIcon icon;
    private List<Requirement> hiddenRequirements;
    private List<Requirement> learnRequirements;

    private ResourceLocation clientId;

    // same order as the json keys (t1/title ... t5/learn_requirements)
    public SpellTree(Component title, SpellIcon icon, List<SpellNode> roots, List<Requirement> hiddenRequirements, List<Requirement> learnRequirements)
    {
        this.title = title;
        this.icon = icon;
        this.roots = roots;
        this.hiddenRequirements = hiddenRequirements;
        this.learnRequirements = learnRequirements;
    }

    public SpellTree()
    {
        // only to be used by the codecs
        this(null, null, new LinkedList<>(), new LinkedList<>(), new LinkedList<>());
    }
    
    public ResourceLocation getId(Registry<SpellTree> registry)
    {
        return registry.getKey(this);
    }

    public ResourceLocation getClientId()
    {
        return clientId;
    }

    public SpellTree setClientId(ResourceLocation clientId)
    {
        this.clientId = clientId;
        return this;
    }
    
    public List<SpellNode> getRoots()
    {
        return roots;
    }
    
    public Component getTitle()
    {
        return title;
    }
    
    /**
     * Title plus the tree's own requirements, shown when hovering the tree tab.
     */
    public List<Component> getTooltip(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        List<Component> tooltips = new LinkedList<>();
        tooltips.add(getTitle());
        hiddenRequirements.forEach(requirement -> requirement.makeDescription(tooltips, spellProgressionHolder, access));
        learnRequirements.forEach(requirement -> requirement.makeDescription(tooltips, spellProgressionHolder, access));
        return tooltips;
    }
    
    public SpellIcon getIcon()
    {
        return icon;
    }
    
    /**
     * Not met: the tree is not shown at all.
     */
    public List<Requirement> getHiddenRequirements()
    {
        return hiddenRequirements;
    }
    
    /**
     * Not met: the tree tab is shown, but without any nodes.
     */
    public List<Requirement> getLearnRequirements()
    {
        return learnRequirements;
    }
    
    public void setHiddenRequirements(List<Requirement> requirements)
    {
        hiddenRequirements = requirements;
    }
    
    public void setLearnRequirements(List<Requirement> requirements)
    {
        learnRequirements = requirements;
    }
    
    public boolean passesHidden(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return hiddenRequirements.stream().allMatch(requirement -> requirement.passes(spellProgressionHolder, access));
    }
    
    public boolean passesLearn(SpellProgressionHolder spellProgressionHolder, ContainerLevelAccess access)
    {
        return learnRequirements.stream().allMatch(requirement -> requirement.passes(spellProgressionHolder, access));
    }

    @Nullable
    public SpellNode findNode(ResourceLocation id)
    {
        Stack<SpellNode> stack = new Stack<>();
        roots.forEach(stack::push);
        
        while(!stack.isEmpty())
        {
            SpellNode node = stack.pop();
            
            if(node.nodeId.equals(id))
            {
                return node;
            }
            
            node.getChildren().forEach(stack::push);
        }
        
        return null;
    }
    
    public void forEach(Consumer<SpellNode> consumer)
    {
        for(SpellNode root : roots)
        {
            innerForEach(root, consumer);
        }
    }
    
    private void innerForEach(SpellNode spellNode, Consumer<SpellNode> consumer)
    {
        consumer.accept(spellNode);
        
        for(SpellNode child : spellNode.getChildren())
        {
            innerForEach(child, consumer);
        }
    }
    
    /**
     * Removes the node (and with it its children) from its parent, or from the roots if it is one.
     */
    public void removeNode(SpellNode spellNode)
    {
        if(spellNode.getParent() != null)
        {
            spellNode.getParent().getChildren().remove(spellNode);
        }
        else
        {
            roots.remove(spellNode);
        }
    }
    
    public SpellTree copy() // deep copy
    {
        List<SpellNode> rootsCopy = new LinkedList<>();
        roots.forEach(root -> rootsCopy.add(innerDeepCopy(root)));
        return new SpellTree(title, icon, rootsCopy, new LinkedList<>(hiddenRequirements), new LinkedList<>(learnRequirements));
    }
    
    /**
     * Same tree, but without any nodes.
     */
    public SpellTree copyWithoutNodes()
    {
        return new SpellTree(title, icon, new LinkedList<>(), new LinkedList<>(hiddenRequirements), new LinkedList<>(learnRequirements));
    }
    
    private SpellNode innerDeepCopy(SpellNode original)
    {
        SpellNode copy = original.copy();
        
        for(SpellNode child : original.getChildren())
        {
            connect(copy, innerDeepCopy(child));
        }
        
        return copy;
    }
    
    public static void connect(SpellNode parent, SpellNode child)
    {
        parent.addChild(child);
        child.setParent(parent);
    }
    
    public static Builder builder(Component title)
    {
        return new Builder(title);
    }
    
    public static class Builder
    {
        private Component title;
        private List<SpellNode> roots;
        private SpellIcon icon;
        private List<Requirement> hiddenRequirements;
        private List<Requirement> learnRequirements;
        
        private Stack<SpellNode> stack;
        
        private Builder(Component title)
        {
            this.title = title;

            roots = new LinkedList<>();
            icon = null;
            hiddenRequirements = new LinkedList<>();
            learnRequirements = new LinkedList<>();
            
            stack = new Stack<>();
        }
        
        /**
         * Not met: the whole tree is not shown.
         */
        public Builder treeHiddenRequirements(Requirement... requirements)
        {
            hiddenRequirements.addAll(Arrays.asList(requirements));
            return this;
        }
        
        /**
         * Not met: the tree tab is shown, but without any nodes.
         */
        public Builder treeLearnRequirements(Requirement... requirements)
        {
            learnRequirements.addAll(Arrays.asList(requirements));
            return this;
        }
        
        public Builder icon(SpellIcon spell)
        {
            icon = spell;
            return this;
        }
        
        public Builder add(ResourceLocation nodeId, Holder<Spell> spell)
        {
            return add(new SpellNode(nodeId, SpellInstance.direct(spell)));
        }

        public Builder add(Holder<Spell> spell)
        {
            return add(new SpellNode(spell.unwrapKey().map(ResourceKey::location).orElseThrow(IllegalArgumentException::new), SpellInstance.direct(spell)));
        }
        
        public Builder add(SpellNode spellNode)
        {
            if(!stack.isEmpty())
            {
                for(SpellNode n : stack)
                {
                    if(n.nodeId.equals(spellNode.nodeId))
                    {
                        throw new IllegalStateException();
                    }
                }

                SpellNode parent = stack.peek();
                connect(parent, spellNode);
            }
            else
            {
                // empty stack: every leaf() back to the top starts another root
                roots.add(spellNode);
            }
            stack.push(spellNode);
            return this;
        }
        
        public Builder leaf()
        {
            stack.pop();
            return this;
        }
        
        public Builder levelCost(int levelCost)
        {
            stack.peek().setLevelCost(levelCost);
            return this;
        }
        
        public Builder frame(int frame)
        {
            stack.peek().setFrame(Mth.clamp(frame, 0, 2));
            return this;
        }
        
        /**
         * Overrides the spell's "mana_cost" parameter for this node.
         */
        public Builder manaCost(float manaCost)
        {
            return addParameter(new CtxVar<>(CtxVarTypes.DOUBLE.get(), "mana_cost", (double) manaCost));
        }
        
        public Builder noManaCost()
        {
            return manaCost(0);
        }
        
        public Builder addParameter(CtxVar<?> ctxVar)
        {
            stack.peek().getSpellInstance().addParameter(ctxVar);
            return this;
        }
        
        /**
         * Edits this node's {@link SpellOverrides} directly.
         */
        public Builder overrides(Consumer<SpellOverrides> editor)
        {
            stack.peek().getSpellInstance().editOverrides(editor);
            return this;
        }
        
        public Builder overrideTitle(Component title)
        {
            return overrides(o -> o.setTitle(title));
        }
        
        public Builder overrideIcon(SpellIcon icon)
        {
            return overrides(o -> o.setIcon(icon));
        }
        
        /**
         * Replaces the whole tooltip, including the standard header lines of built-in spells.
         */
        public Builder overrideTooltip(List<Component> tooltip)
        {
            return overrides(o -> o.setTooltip(new LinkedList<>(tooltip)));
        }
        
        /**
         * @param activation the activation to fire, or "" to remove the spell's hook for this event
         */
        public Builder overrideEvent(Object event, Object activation)
        {
            return overrides(o -> o.putEvent(event.toString(), activation.toString()));
        }
        
        public Builder overrideActions(List<SpellAction> actions)
        {
            return overrides(o -> o.setSpellActions(new ArrayList<>(actions)));
        }
        
        public Builder goalFrame()
        {
            return frame(2);
        }
        
        public Builder challengeFrame()
        {
            return frame(1);
        }
        
        public Builder hiddenRequirements(Requirement... requirements)
        {
            Arrays.stream(requirements).forEach(this::hiddenRequirement);
            return this;
        }
        
        private Builder hiddenRequirement(Requirement requirement)
        {
            stack.peek().addHiddenRequirement(requirement);
            return this;
        }
        
        public Builder learnRequirements(Requirement... requirements)
        {
            Arrays.stream(requirements).forEach(this::learnRequirement);
            return this;
        }
        
        private Builder learnRequirement(Requirement requirement)
        {
            stack.peek().addLearnRequirement(requirement);
            return this;
        }
        
        public SpellTree finish()
        {
            if(icon == null && roots.isEmpty())
            {
                throw new IllegalStateException("A spell tree without nodes needs an icon");
            }
            
            return new SpellTree(title, icon != null ? icon : roots.getFirst().getSpellInstance().getResolvedSpell().getIcon(), roots, hiddenRequirements, learnRequirements);
        }
    }
}
