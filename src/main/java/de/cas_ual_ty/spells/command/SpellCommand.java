package de.cas_ual_ty.spells.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import de.cas_ual_ty.spells.capability.ProgressHolder;
import de.cas_ual_ty.spells.capability.SpellHolder;
import de.cas_ual_ty.spells.capability.SpellProgressionHolder;
import de.cas_ual_ty.spells.progression.FullSpellNodeId;
import de.cas_ual_ty.spells.progression.SpellNode;
import de.cas_ual_ty.spells.progression.SpellStatus;
import de.cas_ual_ty.spells.progression.SpellTree;
import de.cas_ual_ty.spells.registers.SpellTrees;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.requirement.ProgressRequirement;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.context.BuiltinEvents;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class SpellCommand
{
    public static final String SPELLS_PROGRESSION_LEARN_SINGLE = "spells.progression.learn.success.single";
    public static final String SPELLS_PROGRESSION_LEARN_SINGLE_FAILED = "spells.progression.learn.failed.single";
    public static final String SPELLS_PROGRESSION_LEARN_MULTIPLE = "spells.progression.learn.success.multiple";
    public static final String SPELLS_PROGRESSION_LEARN_TREE_SINGLE = "spells.progression.learn_tree.success.single";
    public static final String SPELLS_PROGRESSION_LEARN_TREE_SINGLE_FAILED = "spells.progression.learn_tree.failed.single";
    public static final String SPELLS_PROGRESSION_LEARN_TREE_MULTIPLE = "spells.progression.learn_tree.success.multiple";
    public static final String SPELLS_PROGRESSION_LEARN_ALL_SINGLE = "spells.progression.learn_all.success.single";
    public static final String SPELLS_PROGRESSION_LEARN_ALL_SINGLE_FAILED = "spells.progression.learn_all.failed.single";
    public static final String SPELLS_PROGRESSION_LEARN_ALL_MULTIPLE = "spells.progression.learn_all.success.multiple";
    public static final String SPELLS_PROGRESSION_FORGET_SINGLE = "spells.progression.forget.success.single";
    public static final String SPELLS_PROGRESSION_FORGET_SINGLE_FAILED = "spells.progression.forget.failed.single";
    public static final String SPELLS_PROGRESSION_FORGET_MULTIPLE = "spells.progression.forget.success.multiple";
    public static final String SPELLS_PROGRESSION_FORGET_TREE_SINGLE = "spells.progression.forget_tree.success.single";
    public static final String SPELLS_PROGRESSION_FORGET_TREE_SINGLE_FAILED = "spells.progression.forget_tree.failed.single";
    public static final String SPELLS_PROGRESSION_FORGET_TREE_MULTIPLE = "spells.progression.forget_tree.success.multiple";
    public static final String SPELLS_PROGRESSION_FORGET_ALL_SINGLE = "spells.progression.forget_all.success.single";
    public static final String SPELLS_PROGRESSION_FORGET_ALL_SINGLE_FAILED = "spells.progression.forget_all.failed.single";
    public static final String SPELLS_PROGRESSION_FORGET_ALL_MULTIPLE = "spells.progression.forget_all.success.multiple";
    public static final String SPELLS_PROGRESSION_RESET_SINGLE = "spells.progression.reset.success.single";
    public static final String SPELLS_PROGRESSION_RESET_MULTIPLE = "spells.progression.reset.success.multiple";
    public static final String SPELLS_SLOT_REMOVE_SINGLE = "spells.slot.remove.success.single";
    public static final String SPELLS_SLOT_REMOVE_MULTIPLE = "spells.slot.remove.success.multiple";
    public static final String SPELLS_SLOT_SET_DIRECT_SINGLE = "spells.slot.set.direct.success.single";
    public static final String SPELLS_SLOT_SET_DIRECT_MULTIPLE = "spells.slot.set.direct.success.multiple";
    public static final String SPELLS_SLOT_SET_SINGLE = "spells.slot.set.success.single";
    public static final String SPELLS_SLOT_SET_MULTIPLE = "spells.slot.set.success.multiple";
    public static final String SPELLS_SLOT_CLEAR_SINGLE = "spells.slot.clear.success.single";
    public static final String SPELLS_SLOT_CLEAR_MULTIPLE = "spells.slot.clear.success.multiple";
    public static final String SPELLS_CAST_DIRECT = "spells.cast.direct.success";
    public static final String SPELLS_CAST = "spells.cast.success";
    public static final String UNKNOWN_NODE = "spells.node.failed";
    public static final String SPELLS_PROGRESS_LIST = "spells.progress.list";
    public static final String SPELLS_PROGRESS_LIST_EMPTY = "spells.progress.list.empty";
    public static final String SPELLS_PROGRESS_LIST_ENTRY = "spells.progress.list.entry";
    public static final String SPELLS_PROGRESS_GET = "spells.progress.get";
    public static final String SPELLS_PROGRESS_SET_SINGLE = "spells.progress.set.success.single";
    public static final String SPELLS_PROGRESS_SET_MULTIPLE = "spells.progress.set.success.multiple";
    public static final String SPELLS_PROGRESS_ADD_SINGLE = "spells.progress.add.success.single";
    public static final String SPELLS_PROGRESS_ADD_MULTIPLE = "spells.progress.add.success.multiple";
    public static final String SPELLS_PROGRESS_RESET_SINGLE = "spells.progress.reset.success.single";
    public static final String SPELLS_PROGRESS_RESET_MULTIPLE = "spells.progress.reset.success.multiple";
    public static final String SPELLS_PROGRESS_RESET_ALL_SINGLE = "spells.progress.reset_all.success.single";
    public static final String SPELLS_PROGRESS_RESET_ALL_MULTIPLE = "spells.progress.reset_all.success.multiple";
    
    public static final String ARG_TARGETS = "targets";
    public static final String ARG_SPELL = "spell";
    public static final String ARG_SPELL_TREE = "spell_tree";
    public static final String ARG_NODE_ID = "node_id";
    public static final String ARG_SLOT = "slot";
    public static final String ARG_PROGRESS = "progress";
    public static final String ARG_AMOUNT = "amount";
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext cbx)
    {
        dispatcher.register(Commands.literal("spells").requires(css -> css.hasPermission(2))
                .then(Commands.literal("progression")
                        .then(Commands.literal("learn")
                                .then(Commands.argument(ARG_TARGETS, EntityArgument.players())
                                        .then(Commands.argument(ARG_SPELL_TREE, SpellTreeArgument.spellTree(cbx))
                                                // no node: the whole tree, same as "all"
                                                .executes(SpellCommand::spellsProgressionLearnTree)
                                                .then(Commands.argument(ARG_NODE_ID, ResourceLocationArgument.id()).suggests(SpellCommand::suggestNodes)
                                                        .executes(SpellCommand::spellsProgressionLearn)
                                                )
                                                .then(Commands.literal("all")
                                                        .executes(SpellCommand::spellsProgressionLearnTree)
                                                )
                                        )
                                        .then(Commands.literal("all")
                                                .executes(SpellCommand::spellsProgressionLearnAll)
                                        )
                                )
                        )
                        .then(Commands.literal("forget")
                                .then(Commands.argument(ARG_TARGETS, EntityArgument.players())
                                        .then(Commands.argument(ARG_SPELL_TREE, SpellTreeArgument.spellTree(cbx))
                                                // no node: the whole tree, same as "all"
                                                .executes(SpellCommand::spellsProgressionForgetTree)
                                                .then(Commands.argument(ARG_NODE_ID, ResourceLocationArgument.id()).suggests(SpellCommand::suggestNodes)
                                                        .executes(SpellCommand::spellsProgressionForget)
                                                )
                                                .then(Commands.literal("all")
                                                        .executes(SpellCommand::spellsProgressionForgetTree)
                                                )
                                        )
                                        .then(Commands.literal("all")
                                                .executes(SpellCommand::spellsProgressionForgetAll)
                                        )
                                )
                        )
                        .then(Commands.literal("reset").then(Commands.argument(ARG_TARGETS, EntityArgument.players()).executes(SpellCommand::spellsProgressionReset)))
                )
                .then(Commands.literal("slots")
                        .then(Commands.literal("set")
                                .then(Commands.argument(ARG_TARGETS, EntityArgument.players())
                                        .then(Commands.argument(ARG_SLOT, IntegerArgumentType.integer(0, SpellHolder.SPELL_SLOTS - 1))
                                                .then(Commands.literal("direct").then(Commands.argument(ARG_SPELL, SpellArgument.spell(cbx)).executes(SpellCommand::spellsSlotSetDirect)))
                                                .then(Commands.argument(ARG_SPELL_TREE, SpellTreeArgument.spellTree(cbx)).then(Commands.argument(ARG_NODE_ID, ResourceLocationArgument.id()).suggests(SpellCommand::suggestNodes).executes(SpellCommand::spellsSlotSet)))
                                        )
                                )
                        )
                        .then(Commands.literal("remove").then(Commands.argument(ARG_TARGETS, EntityArgument.players()).then(Commands.argument(ARG_SLOT, IntegerArgumentType.integer(0, SpellHolder.SPELL_SLOTS - 1)).executes(SpellCommand::spellsSlotRemove))))
                        .then(Commands.literal("clear").then(Commands.argument(ARG_TARGETS, EntityArgument.players()).executes(SpellCommand::spellsSlotClear)))
                )
                .then(Commands.literal("cast")
                        .then(Commands.argument(ARG_TARGETS, EntityArgument.player())
                                .then(Commands.literal("direct").then(Commands.argument(ARG_SPELL, SpellArgument.spell(cbx)).executes(SpellCommand::spellsCastDirect)))
                                .then(Commands.argument(ARG_SPELL_TREE, SpellTreeArgument.spellTree(cbx)).then(Commands.argument(ARG_NODE_ID, ResourceLocationArgument.id()).suggests(SpellCommand::suggestNodes).executes(SpellCommand::spellsCast)))
                        )
                )
                .then(Commands.literal("progress")
                        .then(Commands.literal("list").then(Commands.argument(ARG_TARGETS, EntityArgument.player()).executes(SpellCommand::spellsProgressList)))
                        .then(Commands.literal("get").then(Commands.argument(ARG_TARGETS, EntityArgument.player()).then(Commands.argument(ARG_PROGRESS, ResourceLocationArgument.id()).suggests(SpellCommand::suggestProgress).executes(SpellCommand::spellsProgressGet))))
                        .then(Commands.literal("set").then(Commands.argument(ARG_TARGETS, EntityArgument.players()).then(Commands.argument(ARG_PROGRESS, ResourceLocationArgument.id()).suggests(SpellCommand::suggestProgress).then(Commands.argument(ARG_AMOUNT, IntegerArgumentType.integer(0)).executes(SpellCommand::spellsProgressSet)))))
                        .then(Commands.literal("add").then(Commands.argument(ARG_TARGETS, EntityArgument.players()).then(Commands.argument(ARG_PROGRESS, ResourceLocationArgument.id()).suggests(SpellCommand::suggestProgress).then(Commands.argument(ARG_AMOUNT, IntegerArgumentType.integer()).executes(SpellCommand::spellsProgressAdd)))))
                        .then(Commands.literal("reset").then(Commands.argument(ARG_TARGETS, EntityArgument.players())
                                .executes(SpellCommand::spellsProgressResetAll)
                                .then(Commands.argument(ARG_PROGRESS, ResourceLocationArgument.id()).suggests(SpellCommand::suggestProgress).executes(SpellCommand::spellsProgressReset))))
                )
        );
    }
    
    /**
     * Sets the status of one node, returns whether it changed. Forgetting only affects learned nodes, so locked
     * (possibly hidden) nodes are not revealed as forgotten.
     */
    private static boolean applyStatus(SpellProgressionHolder spellProgressionHolder, FullSpellNodeId nodeId, SpellStatus status)
    {
        SpellStatus current = spellProgressionHolder.getSpellStatus(nodeId);
        
        if(current == status || (status == SpellStatus.FORGOTTEN && current != SpellStatus.LEARNED))
        {
            return false;
        }
        
        spellProgressionHolder.setSpellStatus(nodeId, status);
        return true;
    }
    
    /**
     * Suggests the node IDs of the spell tree argument entered before.
     */
    private static CompletableFuture<Suggestions> suggestNodes(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder)
    {
        try
        {
            SpellTree spellTree = SpellTreeArgument.getSpellTree(context, ARG_SPELL_TREE);
            List<ResourceLocation> ids = new LinkedList<>();
            spellTree.forEach(node -> ids.add(node.getNodeId()));
            return SharedSuggestionProvider.suggestResource(ids, builder);
        }
        catch(IllegalArgumentException e)
        {
            return builder.buildFuture();
        }
    }
    
    /**
     * Suggests the counters the target players already have, and those the spell trees ask for.
     */
    private static CompletableFuture<Suggestions> suggestProgress(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException
    {
        Set<ResourceLocation> ids = new TreeSet<>();
        
        for(ServerPlayer player : EntityArgument.getPlayers(context, ARG_TARGETS))
        {
            ProgressHolder.getHolder(player).ifPresent(holder -> ids.addAll(holder.getAll().keySet()));
        }
        
        SpellTrees.getRegistry(context.getSource().registryAccess()).forEach(tree -> tree.forEach(node ->
                Stream.concat(node.getHiddenRequirements().stream(), node.getLearnRequirements().stream()).forEach(requirement ->
                {
                    if(requirement instanceof ProgressRequirement progressRequirement)
                    {
                        ids.add(progressRequirement.getProgress());
                    }
                })));
        
        return SharedSuggestionProvider.suggestResource(ids, builder);
    }
    
    private static int setOneOfTree(CommandContext<CommandSourceStack> context, SpellStatus status, String singleKey, String singleFailedKey, String multipleKey) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        SpellTree spellTree = SpellTreeArgument.getSpellTree(context, ARG_SPELL_TREE);
        ResourceLocation treeId = spellTree.getId(SpellTrees.getRegistry(context.getSource().registryAccess()));
        ResourceLocation nodeId = ResourceLocationArgument.getId(context, ARG_NODE_ID);
        
        SpellNode node = spellTree.findNode(nodeId);
        
        if(node == null)
        {
            context.getSource().sendFailure(Component.translatable(UNKNOWN_NODE, spellTree.getTitle(), nodeId));
            return 0;
        }
        
        boolean single = players.size() == 1;
        AtomicBoolean changed = new AtomicBoolean(false);
        
        players.stream().map(SpellProgressionHolder::getSpellProgressionHolder).forEach(lazyOptional ->
        {
            lazyOptional.ifPresent(spellProgressionHolder ->
            {
                if(applyStatus(spellProgressionHolder, node.getFullNodeId(treeId), status))
                {
                    changed.set(true);
                }
            });
        });
        
        if(players.size() == 1)
        {
            if(changed.get())
            {
                context.getSource().sendSuccess(() -> Component.translatable(singleKey, node.getSpellDirect().getTitle(), players.iterator().next().getDisplayName()), true);
            }
            else
            {
                context.getSource().sendFailure(Component.translatable(singleFailedKey, node.getSpellDirect().getTitle(), players.iterator().next().getDisplayName()));
            }
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(multipleKey, node.getSpellDirect().getTitle(), players.size()), true);
        }
        
        return players.size();
    }
    
    private static int setAllOfTree(CommandContext<CommandSourceStack> context, SpellStatus status, String singleKey, String singleFailedKey, String multipleKey) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        SpellTree spellTree = SpellTreeArgument.getSpellTree(context, ARG_SPELL_TREE);
        ResourceLocation treeId = spellTree.getId(SpellTrees.getRegistry(context.getSource().registryAccess()));

        boolean single = players.size() == 1;
        AtomicInteger changed = new AtomicInteger(0);
        
        players.stream().map(SpellProgressionHolder::getSpellProgressionHolder).forEach(lazyOptional ->
        {
            lazyOptional.ifPresent(spellProgressionHolder ->
            {
                spellTree.forEach(node ->
                {
                    if(applyStatus(spellProgressionHolder, node.getFullNodeId(treeId), status))
                    {
                        changed.getAndIncrement();
                    }
                });
            });
        });
        
        if(players.size() == 1)
        {
            if(changed.get() > 0)
            {
                context.getSource().sendSuccess(() -> Component.translatable(singleKey, spellTree.getTitle(), players.iterator().next().getDisplayName()), true);
            }
            else
            {
                context.getSource().sendFailure(Component.translatable(singleFailedKey, spellTree.getTitle(), players.iterator().next().getDisplayName()));
            }
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(multipleKey, spellTree.getTitle(), players.size()), true);
        }
        
        return players.size();
    }
    
    private static int setForAllTrees(CommandContext<CommandSourceStack> context, SpellStatus status, String singleKey, String singleFailedKey, String multipleKey) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        Registry<SpellTree> registry = SpellTrees.getRegistry(context.getSource().getLevel());
        
        int totalTrees = registry.size();
        AtomicInteger totalSpells = new AtomicInteger(0);
        registry.forEach(tree -> tree.forEach(node -> totalSpells.getAndIncrement()));
        
        boolean single = players.size() == 1;
        AtomicInteger learned = new AtomicInteger(0);
        
        players.stream().map(SpellProgressionHolder::getSpellProgressionHolder).forEach(lazyOptional ->
        {
            lazyOptional.ifPresent(spellProgressionHolder ->
            {
                registry.forEach(spellTree ->
                {
                    ResourceLocation treeId = spellTree.getId(SpellTrees.getRegistry(context.getSource().registryAccess()));

                    spellTree.forEach(spellNode ->
                    {
                        if(applyStatus(spellProgressionHolder, spellNode.getFullNodeId(treeId), status))
                        {
                            learned.getAndIncrement();
                        }
                    });
                });
            });
        });
        
        if(single)
        {
            if(learned.get() > 0)
            {
                context.getSource().sendSuccess(() -> Component.translatable(singleKey, learned.get(), totalTrees, players.iterator().next().getDisplayName()), true);
            }
            else
            {
                context.getSource().sendFailure(Component.translatable(singleFailedKey, players.iterator().next().getDisplayName(), totalSpells.get(), totalTrees));
            }
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(multipleKey, totalSpells.get(), totalTrees, players.size()), true);
        }
        
        return players.size();
    }
    
    private static int spellsProgressionLearn(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        return setOneOfTree(context, SpellStatus.LEARNED, SPELLS_PROGRESSION_LEARN_SINGLE, SPELLS_PROGRESSION_LEARN_SINGLE_FAILED, SPELLS_PROGRESSION_LEARN_MULTIPLE);
    }
    
    private static int spellsProgressionLearnTree(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        return setAllOfTree(context, SpellStatus.LEARNED, SPELLS_PROGRESSION_LEARN_TREE_SINGLE, SPELLS_PROGRESSION_LEARN_TREE_SINGLE_FAILED, SPELLS_PROGRESSION_LEARN_TREE_MULTIPLE);
    }
    
    private static int spellsProgressionLearnAll(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        return setForAllTrees(context, SpellStatus.LEARNED, SPELLS_PROGRESSION_LEARN_ALL_SINGLE, SPELLS_PROGRESSION_LEARN_ALL_SINGLE_FAILED, SPELLS_PROGRESSION_LEARN_ALL_MULTIPLE);
    }
    
    private static int spellsProgressionForget(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        return setOneOfTree(context, SpellStatus.FORGOTTEN, SPELLS_PROGRESSION_FORGET_SINGLE, SPELLS_PROGRESSION_FORGET_SINGLE_FAILED, SPELLS_PROGRESSION_FORGET_MULTIPLE);
    }
    
    private static int spellsProgressionForgetTree(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        return setAllOfTree(context, SpellStatus.FORGOTTEN, SPELLS_PROGRESSION_FORGET_TREE_SINGLE, SPELLS_PROGRESSION_FORGET_TREE_SINGLE_FAILED, SPELLS_PROGRESSION_FORGET_TREE_MULTIPLE);
    }
    
    private static int spellsProgressionForgetAll(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        return setForAllTrees(context, SpellStatus.FORGOTTEN, SPELLS_PROGRESSION_FORGET_ALL_SINGLE, SPELLS_PROGRESSION_FORGET_ALL_SINGLE_FAILED, SPELLS_PROGRESSION_FORGET_ALL_MULTIPLE);
    }
    
    private static int spellsProgressionReset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        players.stream().map(SpellProgressionHolder::getSpellProgressionHolder).forEach(lazyOptional ->
        {
            lazyOptional.ifPresent(spellProgressionHolder ->
            {
                spellProgressionHolder.getProgression().clear();
                
                SpellHolder.getSpellHolder(spellProgressionHolder.getPlayer()).ifPresent(spellHolder ->
                {
                    spellHolder.clear();
                    spellHolder.sendSync();
                });
            });
        });
        
        if(players.size() == 1)
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_PROGRESSION_RESET_SINGLE, players.iterator().next().getDisplayName()), true);
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_PROGRESSION_RESET_MULTIPLE, players.size()), true);
        }
        
        return players.size();
    }
    
    private static int spellsSlotSetDirect(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        int slot = IntegerArgumentType.getInteger(context, ARG_SLOT);
        Spell spell = SpellArgument.getSpell(context, ARG_SPELL);
        
        players.stream().map(SpellHolder::getSpellHolder).forEach(lazyOptional ->
        {
            lazyOptional.ifPresent(spellHolder ->
            {
                spellHolder.overrideSpell(slot, SpellInstance.direct(Holder.direct(spell)));
                spellHolder.sendSync();
            });
        });
        
        if(players.size() == 1)
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_SLOT_SET_DIRECT_SINGLE, slot, players.iterator().next().getDisplayName(), spell.getTitle()), true);
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_SLOT_SET_DIRECT_MULTIPLE, slot, players.size(), spell.getTitle()), true);
        }
        
        return players.size();
    }
    
    private static SpellInstance getNodeInstance(CommandContext<CommandSourceStack> context, SpellTree spellTree, SpellNode spellNode)
    {
        ResourceLocation treeId = spellTree.getId(SpellTrees.getRegistry(context.getSource().registryAccess()));
        return SpellInstance.treeNode(spellNode.getFullNodeId(treeId), spellNode.getSpellInstance());
    }
    
    private static int spellsSlotSet(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        int slot = IntegerArgumentType.getInteger(context, ARG_SLOT);
        SpellTree spellTree = SpellTreeArgument.getSpellTree(context, ARG_SPELL_TREE);
        ResourceLocation nodeId = ResourceLocationArgument.getId(context, ARG_NODE_ID);
        
        SpellNode spellNode = spellTree.findNode(nodeId);
        
        if(spellNode == null)
        {
            context.getSource().sendFailure(Component.translatable(UNKNOWN_NODE, spellTree.getTitle(), nodeId));
            return 0;
        }
        
        // a reference to the node, like equipping it in the menu: only its id is saved
        SpellInstance spellInstance = getNodeInstance(context, spellTree, spellNode);
        
        players.stream().map(SpellHolder::getSpellHolder).forEach(lazyOptional ->
        {
            lazyOptional.ifPresent(spellHolder ->
            {
                spellHolder.overrideSpell(slot, spellInstance);
                spellHolder.sendSync();
            });
        });
        
        Spell spell = spellNode.getSpellDirect();
        
        if(players.size() == 1)
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_SLOT_SET_SINGLE, slot, players.iterator().next().getDisplayName(), spell.getTitle(), spellTree.getTitle()), true);
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_SLOT_SET_MULTIPLE, slot, players.size(), spell.getTitle(), spellTree.getTitle()), true);
        }
        
        return players.size();
    }
    
    private static int spellsSlotRemove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        int slot = IntegerArgumentType.getInteger(context, ARG_SLOT);
        
        players.stream().map(SpellHolder::getSpellHolder).forEach(lazyOptional ->
        {
            lazyOptional.ifPresent(spellHolder ->
            {
                spellHolder.overrideSpell(slot, null);
                spellHolder.sendSync();
            });
        });
        
        if(players.size() == 1)
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_SLOT_REMOVE_SINGLE, slot, players.iterator().next().getDisplayName()), true);
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_SLOT_REMOVE_MULTIPLE, slot, players.size()), true);
        }
        
        return players.size();
    }
    
    private static int spellsSlotClear(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        players.stream().map(SpellHolder::getSpellHolder).forEach(lazyOptional ->
        {
            lazyOptional.ifPresent(spellHolder ->
            {
                spellHolder.clear();
                spellHolder.sendSync();
            });
        });
        
        if(players.size() == 1)
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_SLOT_CLEAR_SINGLE, players.iterator().next().getDisplayName()), true);
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_SLOT_CLEAR_MULTIPLE, players.size()), true);
        }
        
        return players.size();
    }
    
    private static int spellsCastDirect(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        ServerPlayer player = players.iterator().next();
        
        Spell spell = SpellArgument.getSpell(context, ARG_SPELL);
        SpellInstance spellInstance = SpellInstance.direct(Holder.direct(spell));
        
        spellInstance.runCommand(player.level(), player, BuiltinEvents.ACTIVE.event);
        
        context.getSource().sendSuccess(() -> Component.translatable(SPELLS_CAST_DIRECT, players.iterator().next().getDisplayName(), spell.getTitle()), true);
        
        return players.size();
    }
    
    private static int spellsCast(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        
        if(players.isEmpty())
        {
            return 0;
        }
        
        ServerPlayer player = players.iterator().next();
        
        SpellTree spellTree = SpellTreeArgument.getSpellTree(context, ARG_SPELL_TREE);
        ResourceLocation nodeId = ResourceLocationArgument.getId(context, ARG_NODE_ID);
        
        SpellNode spellNode = spellTree.findNode(nodeId);
        
        if(spellNode == null)
        {
            context.getSource().sendFailure(Component.translatable(UNKNOWN_NODE, spellTree.getTitle(), nodeId));
            return 0;
        }
        
        getNodeInstance(context, spellTree, spellNode).runCommand(player.level(), player, BuiltinEvents.ACTIVE.event);
        
        Spell spell = spellNode.getSpellDirect();
        context.getSource().sendSuccess(() -> Component.translatable(SPELLS_CAST, players.iterator().next().getDisplayName(), spell.getTitle(), spellTree.getTitle()), true);
        
        return players.size();
    }

    private static int spellsProgressList(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        ServerPlayer player = EntityArgument.getPlayer(context, ARG_TARGETS);
        ProgressHolder holder = ProgressHolder.getHolder(player).orElseThrow();

        if(holder.getAll().isEmpty())
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_PROGRESS_LIST_EMPTY, player.getDisplayName()), false);
            return 0;
        }

        context.getSource().sendSuccess(() -> Component.translatable(SPELLS_PROGRESS_LIST, player.getDisplayName()), false);
        holder.getAll().forEach((id, amount) -> context.getSource().sendSuccess(() -> Component.translatable(SPELLS_PROGRESS_LIST_ENTRY, id.toString(), amount), false));
        return holder.getAll().size();
    }

    private static int spellsProgressGet(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        ServerPlayer player = EntityArgument.getPlayer(context, ARG_TARGETS);
        ResourceLocation id = ResourceLocationArgument.getId(context, ARG_PROGRESS);
        int amount = ProgressHolder.getHolder(player).map(holder -> holder.get(id)).orElse(0);
        context.getSource().sendSuccess(() -> Component.translatable(SPELLS_PROGRESS_GET, player.getDisplayName(), id.toString(), amount), false);
        return amount;
    }

    private static int spellsProgressSet(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        int amount = IntegerArgumentType.getInteger(context, ARG_AMOUNT);
        return changeProgress(context, holder -> holder.set(ResourceLocationArgument.getId(context, ARG_PROGRESS), amount), SPELLS_PROGRESS_SET_SINGLE, SPELLS_PROGRESS_SET_MULTIPLE, amount);
    }

    private static int spellsProgressAdd(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        int amount = IntegerArgumentType.getInteger(context, ARG_AMOUNT);
        return changeProgress(context, holder -> holder.add(ResourceLocationArgument.getId(context, ARG_PROGRESS), amount), SPELLS_PROGRESS_ADD_SINGLE, SPELLS_PROGRESS_ADD_MULTIPLE, amount);
    }

    private static int spellsProgressReset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        return changeProgress(context, holder -> holder.reset(ResourceLocationArgument.getId(context, ARG_PROGRESS)), SPELLS_PROGRESS_RESET_SINGLE, SPELLS_PROGRESS_RESET_MULTIPLE, 0);
    }

    private static int spellsProgressResetAll(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        players.forEach(player -> ProgressHolder.modify(player, ProgressHolder::resetAll));

        if(players.size() == 1)
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_PROGRESS_RESET_ALL_SINGLE, players.iterator().next().getDisplayName()), true);
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(SPELLS_PROGRESS_RESET_ALL_MULTIPLE, players.size()), true);
        }

        return players.size();
    }

    /**
     * Applies {@code change} to the progress of every target player; messages get (progress id, player or player count, amount).
     */
    private static int changeProgress(CommandContext<CommandSourceStack> context, Consumer<ProgressHolder> change, String singleKey, String multipleKey, int amount) throws CommandSyntaxException
    {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, ARG_TARGETS);
        String id = ResourceLocationArgument.getId(context, ARG_PROGRESS).toString();
        players.forEach(player -> ProgressHolder.modify(player, change));

        if(players.size() == 1)
        {
            context.getSource().sendSuccess(() -> Component.translatable(singleKey, id, players.iterator().next().getDisplayName(), amount), true);
        }
        else
        {
            context.getSource().sendSuccess(() -> Component.translatable(multipleKey, id, players.size(), amount), true);
        }

        return players.size();
    }
}
