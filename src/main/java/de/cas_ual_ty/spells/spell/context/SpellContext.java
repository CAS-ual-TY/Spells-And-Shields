package de.cas_ual_ty.spells.spell.context;

import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.SpellsConfig;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellActionTypes;
import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.registers.TargetTypes;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellFunction;
import de.cas_ual_ty.spells.spell.SpellInstance;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Consumer;

public class SpellContext
{
    public final Level level;
    @Nullable
    public final Player owner;
    public final SpellInstance spell;
    
    protected List<String> activationsList;
    protected Map<String, TargetGroup> targetGroups;
    protected Map<String, CtxVar<?>> ctxVars;
    protected boolean terminated;
    
    protected int index;
    protected Map<String, Label> labels;
    protected int jumpLimit;
    protected int nestLimit;

    public SpellContext(Level level, @Nullable Player owner, SpellInstance spell)
    {
        this.level = level;
        this.owner = owner;
        this.spell = spell;
        activationsList = new LinkedList<>();
        targetGroups = new HashMap<>();
        ctxVars = new HashMap<>();
        terminated = false;
        index = 0;
        labels = new HashMap<>();
        jumpLimit = SpellsConfig.ACTION_JUMP_LIMIT.get();
        nestLimit = SpellsConfig.FUNCTION_NEST_LIMIT.get();
    }
    
    public Level getLevel()
    {
        return level;
    }

    /**
     * Set on delayed runs (which have no {@link #owner}): the UUID of the player whose spell originally created
     * the delayed spell, so delayed spells added from this run (eg. renewals) keep the same origin player.
     */
    @Nullable
    protected UUID delayedOwnerUuid;

    public void setDelayedOwnerUuid(@Nullable UUID delayedOwnerUuid)
    {
        this.delayedOwnerUuid = delayedOwnerUuid;
    }

    /**
     * The player this run originates from: the {@link #owner} for equipped/command runs, or the player that
     * started the delayed spell chain for delayed runs. {@code null} if unknown (eg. delayed spells saved
     * before this was tracked).
     */
    @Nullable
    public UUID getOriginPlayerUuid()
    {
        return owner != null ? owner.getUUID() : delayedOwnerUuid;
    }
    
    public void activate(String activation)
    {
        if(!activation.isEmpty() && !activationsList.contains(activation))
        {
            activationsList.add(activation);
        }
    }
    
    public void activate(List<String> activations)
    {
        activations.forEach(this::activate);
    }
    
    public void activate(String... activations)
    {
        Arrays.stream(activations).forEach(this::activate);
    }
    
    public void deactivate(String activation)
    {
        if(!activation.isEmpty())
        {
            activationsList.remove(activation);
        }
    }
    
    public void deactivate(List<String> activations)
    {
        activations.forEach(this::deactivate);
    }
    
    public void deactivate(String... activations)
    {
        Arrays.stream(activations).forEach(this::deactivate);
    }
    
    public boolean isActivated(String activation)
    {
        return activation.isEmpty() || activationsList.stream().anyMatch(s -> s.equals(activation));
    }

    /**
     * Moves activation status from {@code from} to {@code to} (only if {@code from} was actually active) - used to
     * translate names across a {@code call_function} boundary. A no-op if either name is empty, if they are equal,
     * or if {@code from} was not active to begin with.
     */
    public void renameActivation(String from, String to)
    {
        if(from.isEmpty() || to.isEmpty() || from.equals(to))
        {
            return;
        }

        if(isActivated(from))
        {
            deactivate(from);
            activate(to);
        }
    }

    public boolean hasTargetGroup(String id)
    {
        return id.isEmpty() || targetGroups.containsKey(id);
    }
    
    public TargetGroup getTargetGroup(String id)
    {
        return id.isEmpty() ? TargetGroup.EMPTY : targetGroups.getOrDefault(id, TargetGroup.EMPTY);
    }
    
    public TargetGroup getOrCreateTargetGroup(String id)
    {
        TargetGroup tg = getTargetGroup(id);
        
        if(!id.isEmpty() && tg == TargetGroup.EMPTY)
        {
            tg = new TargetGroup(id);
            targetGroups.put(id, tg);
        }
        
        return tg;
    }
    
    public void forTargetGroup(String id, Consumer<TargetGroup> consumer)
    {
        TargetGroup tg = targetGroups.get(id);
        
        if(tg != null)
        {
            consumer.accept(tg);
        }
    }

    /**
     * Moves the target group stored under {@code from} to {@code to} (only if one is present under {@code from}) -
     * used to translate names across a {@code call_function} boundary. A no-op if either name is empty, if they
     * are equal, or if there was no target group under {@code from} to begin with.
     */
    public void renameTargetGroup(String from, String to)
    {
        if(from.isEmpty() || to.isEmpty() || from.equals(to))
        {
            return;
        }

        TargetGroup tg = targetGroups.remove(from);

        if(tg != null)
        {
            targetGroups.put(to, tg);
        }
    }

    @Nullable
    public CtxVar<?> getCtxVar(String name)
    {
        return name.isEmpty() ? null : ctxVars.get(name);
    }
    
    public <T> boolean initCtxVar(CtxVar<T> variable)
    {
        ctxVars.put(variable.getName(), variable.copy());
        return true;
    }

    /**
     * Like {@link #initCtxVar(CtxVar)}, but only if nothing is already stored under {@link CtxVar#getName()} -
     * used for {@link SpellFunction} parameter defaults, so a default doesn't clobber a value the caller mapped in
     * under the same name (see {@link #runFunction}).
     */
    public <T> boolean initCtxVarIfAbsent(CtxVar<T> variable)
    {
        ctxVars.putIfAbsent(variable.getName(), variable.copy());
        return true;
    }
    
    public <T> Optional<T> getCtxVar(CtxVarType<T> type, String name)
    {
        CtxVar<?> ctxVar = getCtxVar(name);
        
        if(ctxVar != null)
        {
            return ctxVar.tryGetAs(type);
        }
        
        return Optional.empty();
    }
    
    public <T> boolean setCtxVar(CtxVarType<T> type, String name, T value)
    {
        if(name.isEmpty())
        {
            return false;
        }
        
        CtxVar<?> ctxVar = getCtxVar(name);
        
        if(ctxVar != null)
        {
            return ctxVar.trySet(type, value);
        }
        else
        {
            initCtxVar(new CtxVar<>(type, name, value));
            return true;
        }
    }

    /**
     * Moves the variable stored under {@code from} to {@code to} (only if one is present under {@code from}) -
     * used to translate names across a {@code call_function} boundary. A no-op if either name is empty, if they
     * are equal, or if there was no variable under {@code from} to begin with.
     * The variable is re-created under the new name: a {@link CtxVar} carries its own name, which is what gets
     * sent/captured (eg. particle emitter captured variables), so it must match the key it is stored under.
     */
    public void renameCtxVar(String from, String to)
    {
        if(from.isEmpty() || to.isEmpty() || from.equals(to))
        {
            return;
        }

        CtxVar<?> var = ctxVars.remove(from);

        if(var != null)
        {
            ctxVars.put(to, withName(var, to));
        }
    }

    private static <T> CtxVar<T> withName(CtxVar<T> var, String name)
    {
        return new CtxVar<>(var.getType(), name, var.getValue());
    }

    public void addLabel(String label, SpellAction spellAction)
    {
        addLabel(index, label, spellAction);
    }
    
    public void addLabel(int index, String label, SpellAction spellAction)
    {
        if(label.isEmpty())
        {
            return;
        }
        
        labels.put(label, new Label(index, label, spellAction));
    }
    
    public void jumpToLabel(String label)
    {
        Label l = labels.get(label);
        
        if(l != null)
        {
            setIndex(l.getIndex());
        }
    }
    
    public void terminate()
    {
        terminated = true;
    }
    
    public boolean isTerminated()
    {
        return terminated;
    }
    
    public void setIndex(int index)
    {
        if(jumpLimit-- > 0)
        {
            this.index = index;
        }
        else if(SpellsConfig.DEBUG_SPELLS.get())
        {
            SpellsAndShields.LOGGER.info("Hard jump limit reached! Skipping jump...");
        }
    }
    
    public int getIndex()
    {
        return index;
    }
    
    public void run()
    {
        Spell spell = this.spell.getResolvedSpell();
        ResourceLocation spellRl = null;

        if(SpellsConfig.DEBUG_SPELLS.get())
        {
            // the resolved spell may be an overridden copy that is not in the registry: key from the reference
            spellRl = this.spell.getSpell().unwrap().map(ResourceKey::location, Spells.getRegistry(level)::getKey);
            SpellsAndShields.LOGGER.info("Running spell " + spellRl);
        }

        runActions(spell.getSpellActions());

        if(SpellsConfig.DEBUG_SPELLS.get())
        {
            SpellsAndShields.LOGGER.info("Finished running spell " + spellRl);
            SpellsAndShields.LOGGER.info("-".repeat(50));
            SpellsAndShields.LOGGER.info("-".repeat(50));
        }

        terminate(); // make sure this context is not run again
    }

    /**
     * Runs {@code function} for a {@code call_function} call in its own, isolated scope: the function only sees
     *
     * <ul>
     *     <li>what the caller mapped in ({@code activations}/{@code variables}/{@code targets}: host name to the
     *     function's internal name),</li>
     *     <li>the {@link BuiltinVariables} (eg. {@code spell_slot}), under their own names,</li>
     *     <li>its own {@link SpellFunction#getParameters()} defaults - applied where nothing was mapped in under that
     *     name - and then the caller's {@code callerParameters} on top (always win).</li>
     * </ul>
     *
     * Once the function is done, only the mapped activations/variables/target groups (renamed back) and the builtin
     * variables are copied back into the caller's scope - a mapping binds both directions (eg. if the function
     * deactivates its internal activation, the caller's mapped one is deactivated too; a mapped variable that the
     * function created shows up in the caller). Everything else the function created is discarded, so nothing leaks
     * into the caller or into the next call.
     * <p>
     * The function also gets its own {@code index}/labels, so jumps can never cross a call boundary.
     * {@link #terminate()} is not contained: it cascades all the way out.
     * <p>
     * Gated by {@link SpellsConfig#FUNCTION_NEST_LIMIT} to prevent unbounded/infinite recursion (eg. a function
     * that calls itself). Returns {@code false} without running anything if the limit is already exhausted.
     */
    public boolean runFunction(SpellFunction function, Map<String, String> activations, Map<String, String> variables, Map<String, String> targets, List<CtxVar<?>> callerParameters)
    {
        if(nestLimit <= 0)
        {
            if(SpellsConfig.DEBUG_SPELLS.get())
            {
                SpellsAndShields.LOGGER.info("Hard function nest limit reached! Skipping function call...");
            }
            return false;
        }

        nestLimit--;

        // the caller's scope
        int savedIndex = index;
        Map<String, Label> savedLabels = labels;
        List<String> savedActivations = activationsList;
        Map<String, CtxVar<?>> savedCtxVars = ctxVars;
        Map<String, TargetGroup> savedTargetGroups = targetGroups;

        // the function's scope, with everything mapped in
        labels = new HashMap<>();
        activationsList = new LinkedList<>();
        ctxVars = new HashMap<>();
        targetGroups = new HashMap<>();

        activations.forEach((host, internal) ->
        {
            if(!host.isEmpty() && savedActivations.contains(host))
            {
                activate(internal);
            }
        });

        variables.forEach((host, internal) -> copyCtxVar(savedCtxVars, host, ctxVars, internal));

        // the same target group object: changes to it inside are changes to the caller's group
        targets.forEach((host, internal) ->
        {
            TargetGroup tg = savedTargetGroups.get(host);

            if(tg != null && !internal.isEmpty())
            {
                targetGroups.put(internal, tg);
            }
        });

        for(BuiltinVariables builtin : BuiltinVariables.values())
        {
            copyCtxVar(savedCtxVars, builtin.name, ctxVars, builtin.name);
        }

        function.getParameters().forEach(this::initCtxVarIfAbsent);
        callerParameters.forEach(this::initCtxVar);

        runActions(function.getActions());

        // back to the caller's scope, with everything mapped copied out
        List<String> functionActivations = activationsList;
        Map<String, CtxVar<?>> functionCtxVars = ctxVars;
        Map<String, TargetGroup> functionTargetGroups = targetGroups;

        activationsList = savedActivations;
        ctxVars = savedCtxVars;
        targetGroups = savedTargetGroups;
        labels = savedLabels;
        index = savedIndex;

        activations.forEach((host, internal) ->
        {
            if(functionActivations.contains(internal))
            {
                activate(host);
            }
            else
            {
                deactivate(host);
            }
        });

        variables.forEach((host, internal) -> copyCtxVar(functionCtxVars, internal, ctxVars, host));

        targets.forEach((host, internal) ->
        {
            TargetGroup tg = functionTargetGroups.get(internal);

            if(tg != null && !host.isEmpty())
            {
                targetGroups.put(host, tg);
            }
        });

        for(BuiltinVariables builtin : BuiltinVariables.values())
        {
            copyCtxVar(functionCtxVars, builtin.name, ctxVars, builtin.name);
        }

        // the limit is on nesting depth, not on the total amount of calls - a returned call frees its level again
        nestLimit++;

        return true;
    }

    /**
     * Copies the variable {@code fromName} of {@code from} to {@code to} as {@code toName} (if present). Re-created
     * under the new name: a {@link CtxVar} carries its own name, which is what gets sent/captured (eg. particle emitter
     * captured variables), so it must match the key it is stored under.
     */
    private static void copyCtxVar(Map<String, CtxVar<?>> from, String fromName, Map<String, CtxVar<?>> to, String toName)
    {
        if(fromName.isEmpty() || toName.isEmpty())
        {
            return;
        }

        CtxVar<?> var = from.get(fromName);

        if(var != null)
        {
            to.put(toName, withName(var, toName));
        }
    }

    private void runActions(List<SpellAction> actions)
    {
        if(SpellsConfig.DEBUG_SPELLS.get())
        {
            SpellsAndShields.LOGGER.info("-".repeat(50));
            SpellsAndShields.LOGGER.info("Initial state:");
            debugActivations();
            debugTargetGroups();
            debugCtxVars();
            debugLabels();
            SpellsAndShields.LOGGER.info("-".repeat(50));
        }

        for(index = 0; index < actions.size() && index >= 0; index++)
        {
            SpellAction spellAction = actions.get(index);

            if(spellAction.doActivate(this))
            {
                ResourceLocation actionRl = null;

                if(SpellsConfig.DEBUG_SPELLS.get())
                {
                    actionRl = SpellActionTypes.REGISTRY.getKey(spellAction.getType());
                    SpellsAndShields.LOGGER.info("Starting action " + actionRl);
                }

                spellAction.doAction(this);

                if(SpellsConfig.DEBUG_SPELLS.get())
                {
                    SpellsAndShields.LOGGER.info("Finish action " + actionRl);
                    SpellsAndShields.LOGGER.info("-".repeat(50));
                    debugActivations();
                    debugTargetGroups();
                    debugCtxVars();
                    debugLabels();
                    SpellsAndShields.LOGGER.info("-".repeat(50));
                }

                if(isTerminated())
                {
                    break;
                }
            }
        }
    }
    
    public void debugCtxVars()
    {
        SpellsAndShields.LOGGER.info("  Context variables:");
        for(CtxVar<?> v : ctxVars.values())
        {
            SpellsAndShields.LOGGER.info("   - " + CtxVarTypes.REGISTRY.getKey(v.getType()) + " " + v.getName() + " / " + v.getValue().toString());
        }
    }
    
    public void debugTargetGroups()
    {
        SpellsAndShields.LOGGER.info("  Target groups:");
        for(Map.Entry<String, TargetGroup> entry : targetGroups.entrySet())
        {
            SpellsAndShields.LOGGER.info("    " + entry.getKey() + " / " + entry.getValue().size() + ":");
            entry.getValue().forEachTarget(target -> SpellsAndShields.LOGGER.info("      - " + TargetTypes.REGISTRY.getKey(target.type)));
        }
    }
    
    public void debugActivations()
    {
        SpellsAndShields.LOGGER.info("  Activations:");
        for(String a : activationsList)
        {
            SpellsAndShields.LOGGER.info("   - " + a);
        }
    }
    
    public void debugLabels()
    {
        SpellsAndShields.LOGGER.info("  Labels:");
        for(Label l : labels.values())
        {
            SpellsAndShields.LOGGER.info("   - " + l.label);
        }
    }
    
    private static class Label
    {
        private int index;
        public final String label;
        public final SpellAction spellAction;
        
        public Label(int index, String label, SpellAction spellAction)
        {
            this.index = index;
            this.label = label;
            this.spellAction = spellAction;
        }
        
        public int getIndex()
        {
            return index;
        }
        
        public void setIndex(int index)
        {
            this.index = index;
        }
    }
}
