package de.cas_ual_ty.spells.spell;

import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.SpellsConfig;
import de.cas_ual_ty.spells.progression.FullSpellNodeId;
import de.cas_ual_ty.spells.progression.SpellTree;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.spell.action.variable.UnpackTagAction;
import de.cas_ual_ty.spells.spell.context.BuiltinTargetGroups;
import de.cas_ual_ty.spells.spell.context.BuiltinVariables;
import de.cas_ual_ty.spells.spell.context.SpellContext;
import de.cas_ual_ty.spells.spell.target.Target;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * A spell a player can run. Either a {@link Direct} reference straight to a {@link Spell} registry entry,
 * or a {@link TreeNode} reference to a {@link de.cas_ual_ty.spells.progression.SpellNode} - which overrides
 * the referenced spell with whatever that node bakes in ({@link SpellOverrides}). There is no third layer:
 * a {@link TreeNode} is a pure reference to a node's own values, it does not carry further overrides itself.
 */
public abstract class SpellInstance
{
    protected SpellInstance()
    {
    }

    /**
     * The referenced spell as registered, without overrides. Use for identity (registry key, "is this spell X");
     * use {@link #getResolvedSpell()} for anything that is shown or run.
     */
    public abstract Holder<Spell> getSpell();

    /**
     * The spell with this instance's {@link SpellOverrides} applied (title, icon, tooltip, parameters, events, actions).
     */
    public abstract Spell getResolvedSpell();

    public abstract SpellOverrides getOverrides();

    /**
     * Only the overridden parameters, see {@link SpellOverrides#getParameters()}. The full set is in {@link #getResolvedSpell()}.
     */
    public abstract List<CtxVar<?>> getParameters();

    @Nullable
    public abstract FullSpellNodeId getNodeId();

    public abstract SpellInstance copy();

    public abstract void toNbt(CompoundTag nbt, Registry<Spell> spellRegistry);

    public boolean run(Player owner, String event)
    {
        return run(owner.level(), owner, event);
    }

    public boolean run(Level level, @Nullable Player owner, String event)
    {
        return run(level, owner, event, false, (ctx) -> {}, (ctx) -> {});
    }

    public boolean run(Level level, @Nullable Player owner, String event, Consumer<SpellContext> preRun)
    {
        return run(level, owner, event, false, preRun, (ctx) -> {});
    }

    /**
     * Runs the spell starting directly at {@code activation}, skipping the spell's own event map entirely.
     * For callers that already resolved their own activation locally and just need the spell entered at that
     * exact point - currently {@link de.cas_ual_ty.spells.spell.projectile.SpellProjectile}'s hit/timeout
     * callbacks (resolved per-projectile-instance from {@code ShootAction}/{@code ChaseAction}/{@code HomeAction} params) and
     * {@link de.cas_ual_ty.spells.capability.DelayedSpellHolder} (resolved per-delayed-spell via its own
     * {@code eventsMap}). Everything else - direct casts, admin commands, all {@code SpellsEvents} dispatch -
     * goes through the regular {@code run} overloads below and always passes through the spell's event map.
     */
    public boolean forceRun(Level level, @Nullable Player owner, String activation, Consumer<SpellContext> preRun)
    {
        return run(level, owner, activation, true, preRun, (ctx) -> {});
    }

    public boolean run(Player owner, String event, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        return run(owner.level(), owner, event, false, toContext, fromContext);
    }

    /**
     * Sentinel {@link de.cas_ual_ty.spells.spell.context.BuiltinVariables#SPELL_SLOT} value for a run that
     * isn't tied to any real equipped slot (currently: {@link #runCommand}).
     */
    public static final int NO_SLOT = -1;

    /**
     * The three standard ways a spell run gets started, and exactly what each one populates before the
     * spell's own actions run - new call sites should always go through one of these three instead of
     * hand-rolling a {@code toContext}/{@code preRun} lambda, so a future new entry point can't silently
     * forget one of these (this is exactly how {@code spell_slot} went missing from the general hook-event
     * dispatch in {@link de.cas_ual_ty.spells.spell.context.SpellsEvents} for a while).
     * <ul>
     * <li>{@link #runEquipped}: the spell is running because a player has it equipped in a spell slot -
     * either they actively cast it, or a hook event (eg. taking damage) fired for them. Sets the
     * {@code owner} target (via the regular {@code owner} parameter) and the real
     * {@link de.cas_ual_ty.spells.spell.context.BuiltinVariables#SPELL_SLOT}.</li>
     * <li>{@link #runCommand}: the spell is force-cast on a player via {@code /spells cast}, independent of
     * whether they actually have it equipped anywhere. Sets the {@code owner} target the same way, but
     * {@code spell_slot} is left at the {@link #NO_SLOT} sentinel since there's no real slot backing this run.</li>
     * <li>{@link #runDelayed}: the spell is running as a delayed spell instance, detached from any player's
     * equipped slots (the equipping player may be offline, dead, or the holder may not even be a player).
     * Sets only the {@code holder} target plus the {@code delay_time}/{@code delay_uuid} and any captured
     * variables - no {@code owner} target, no {@code spell_slot} at all.</li>
     * </ul>
     */
    public boolean runEquipped(Level level, Player owner, String event, int slot, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        return run(level, owner, event, false, toContext.andThen(ctx -> ctx.setCtxVar(CtxVarTypes.INT.get(), BuiltinVariables.SPELL_SLOT.name, slot)), fromContext);
    }

    public boolean runEquipped(Level level, Player owner, String event, int slot, Consumer<SpellContext> toContext)
    {
        return runEquipped(level, owner, event, slot, toContext, (ctx) -> {});
    }

    public boolean runEquipped(Player owner, String event, int slot, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        return runEquipped(owner.level(), owner, event, slot, toContext, fromContext);
    }

    public boolean runEquipped(Level level, Player owner, String event, int slot)
    {
        return runEquipped(level, owner, event, slot, (ctx) -> {}, (ctx) -> {});
    }

    public boolean runEquipped(Player owner, String event, int slot)
    {
        return runEquipped(owner.level(), owner, event, slot, (ctx) -> {}, (ctx) -> {});
    }

    public boolean runCommand(Level level, Player owner, String event)
    {
        return runEquipped(level, owner, event, NO_SLOT, (ctx) -> {}, (ctx) -> {});
    }

    /**
     * The {@code holder}-based counterpart to {@link #runEquipped}/{@link #runCommand} - see the class doc
     * above. {@code activation} is a pre-resolved activation (matching {@link #forceRun}), not a raw event id,
     * since a delayed spell instance resolves its own activation locally via its own events map before calling
     * this (see {@link de.cas_ual_ty.spells.capability.DelayedSpellHolder}).
     */
    public boolean runDelayed(Level level, Entity holder, String activation, int delayTime, CompoundTag capturedVariables, @Nullable UUID delayUuid, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        return runDelayed(level, Target.of(holder), activation, delayTime, capturedVariables, delayUuid, toContext, fromContext);
    }

    /**
     * Same as {@link #runDelayed(Level, Entity, String, int, CompoundTag, UUID, Consumer, Consumer)}, but the
     * {@code holder} can be any target - an entity, or a plain position for world attachments
     * ({@link de.cas_ual_ty.spells.capability.ChunkDelayedSpellHolder}).
     */
    public boolean runDelayed(Level level, Target holder, String activation, int delayTime, CompoundTag capturedVariables, @Nullable UUID delayUuid, Consumer<SpellContext> toContext, Consumer<SpellContext> fromContext)
    {
        Consumer<SpellContext> toContextWithDelay = ctx ->
        {
            // restored first, so builtin delay variables and event variables (toContext) take precedence
            UnpackTagAction.unpackCapturedVariables(ctx, capturedVariables);
            ctx.getOrCreateTargetGroup(BuiltinTargetGroups.HOLDER.targetGroup).addTargets(holder);
            ctx.setCtxVar(CtxVarTypes.INT.get(), BuiltinVariables.DELAY_TIME.name, delayTime);

            if(delayUuid != null)
            {
                ctx.setCtxVar(CtxVarTypes.STRING.get(), BuiltinVariables.DELAY_UUID.name, delayUuid.toString());
            }

            toContext.accept(ctx);
        };
        return run(level, null, activation, true, toContextWithDelay, fromContext);
    }

    public boolean run(Level level, @Nullable Player owner, String event, boolean preResolved, Consumer<SpellContext> preRun, Consumer<SpellContext> postRun)
    {
        // when not preResolved, "event" is the raw event id coming from the dispatcher (eg. SpellsEvents) -
        // the spell's own event map decides which activation that turns into, so different event ids can be
        // configured to fire the same activation. A preResolved run (see forceRun above) already passes a
        // real activation directly via this same parameter and skips this lookup entirely.
        String activation = preResolved ? event : getResolvedSpell().getEventActivation(event);

        if(activation != null && !level.isClientSide)
        {
            // a broken spell must never crash the game, no matter what started it (cast, event, delayed spell, projectile)
            try
            {
                SpellContext ctx = initializeContext(level, owner, activation);
                preRun.accept(ctx);
                ctx.run();
                postRun.accept(ctx);
            }
            catch(Exception e)
            {
                String message = "Error when running spell " + getSpell().unwrapKey().map(key -> key.location().toString()).orElse("?") + " (activation: " + activation + ")";

                if(SpellsConfig.DEBUG_SPELLS.get())
                {
                    SpellsAndShields.LOGGER.error(message, e);
                }
                else
                {
                    SpellsAndShields.LOGGER.error(message + ": " + e);
                }
            }

            return true;
        }
        return false;
    }

    public SpellContext initializeContext(Level level, @Nullable Player owner, String activation)
    {
        SpellContext ctx = new SpellContext(level, owner, this);

        ctx.activate(activation);
        ctx.initCtxVar(new CtxVar<>(CtxVarTypes.STRING.get(), BuiltinVariables.SPELL_ID.name, getSpell().unwrapKey().map(key -> key.location().toString()).orElse("")));
        FullSpellNodeId nodeId = getNodeId();
        ctx.initCtxVar(new CtxVar<>(CtxVarTypes.STRING.get(), BuiltinVariables.TREE_ID.name, nodeId != null ? nodeId.treeId().toString() : ""));
        ctx.initCtxVar(new CtxVar<>(CtxVarTypes.STRING.get(), BuiltinVariables.NODE_ID.name, nodeId != null ? nodeId.nodeId().toString() : ""));

        if(owner != null)
        {
            ctx.getOrCreateTargetGroup(BuiltinTargetGroups.OWNER.targetGroup).addTargets(Target.of(owner));
        }

        // already merged: the spell's parameters with the overrides on top
        getResolvedSpell().getParameters().forEach(ctx::initCtxVar);

        return ctx;
    }

    @Nullable
    public static SpellInstance fromNbt(CompoundTag nbt, Registry<SpellTree> spellTreeRegistry, Registry<Spell> spellRegistry)
    {
        FullSpellNodeId nodeId = FullSpellNodeId.fromNbt(nbt);

        if(nodeId != null)
        {
            return nodeId.getSpellInstance(spellTreeRegistry);
        }
        else if(nbt.contains("spellId", Tag.TAG_STRING))
        {
            return spellRegistry.getHolder(ResourceKey.create(Spells.REGISTRY_KEY, ResourceLocation.parse(nbt.getString("spellId"))))
                    .<SpellInstance>map(SpellInstance::direct)
                    .orElse(null);
        }

        return null;
    }

    public static Direct direct(Holder<Spell> spell, SpellOverrides overrides)
    {
        return new Direct(spell, overrides);
    }

    public static Direct direct(Holder<Spell> spell)
    {
        return direct(spell, new SpellOverrides());
    }

    public static TreeNode treeNode(FullSpellNodeId nodeId, Direct resolved)
    {
        return new TreeNode(nodeId, resolved);
    }

    /**
     * References a {@link Spell} registry entry directly. Owns its own {@link SpellOverrides}.
     * This is also what every {@link de.cas_ual_ty.spells.progression.SpellNode} stores internally.
     */
    public static final class Direct extends SpellInstance
    {
        private final Holder<Spell> spell;
        private final SpellOverrides overrides;
        @Nullable
        private Spell resolved;

        private Direct(Holder<Spell> spell, SpellOverrides overrides)
        {
            this.spell = spell;
            this.overrides = overrides;
        }

        public Direct addParameter(CtxVar<?> ctxVar)
        {
            return editOverrides(o -> o.addParameter(ctxVar));
        }

        /**
         * Use this instead of changing {@link #getOverrides()} directly, so the cached resolved spell is rebuilt.
         */
        public Direct editOverrides(Consumer<SpellOverrides> editor)
        {
            editor.accept(overrides);
            resolved = null;
            return this;
        }

        @Override
        public SpellOverrides getOverrides()
        {
            return overrides;
        }

        @Override
        public Holder<Spell> getSpell()
        {
            return spell;
        }

        @Override
        public Spell getResolvedSpell()
        {
            if(overrides.isEmpty())
            {
                return spell.value();
            }

            // lazy: registry holders are not bound yet while spell trees are being parsed
            if(resolved == null)
            {
                resolved = overrides.apply(spell.value());
            }

            return resolved;
        }

        @Override
        public List<CtxVar<?>> getParameters()
        {
            return overrides.getParameters();
        }

        @Override
        @Nullable
        public FullSpellNodeId getNodeId()
        {
            return null;
        }

        @Override
        public Direct copy()
        {
            return new Direct(spell, overrides.copy());
        }

        @Override
        public void toNbt(CompoundTag nbt, Registry<Spell> spellRegistry)
        {
            nbt.putString("spellId", spell.unwrap().map(ResourceKey::location, spellRegistry::getKey).toString());
        }
    }

    /**
     * References a {@link de.cas_ual_ty.spells.progression.SpellNode} by its {@link FullSpellNodeId}, delegating
     * every value to that node's own {@link Direct} instance. Pure reference - no override of its own.
     */
    public static final class TreeNode extends SpellInstance
    {
        private final FullSpellNodeId nodeId;
        private final Direct resolved;

        private TreeNode(FullSpellNodeId nodeId, Direct resolved)
        {
            this.nodeId = nodeId;
            this.resolved = resolved;
        }

        @Override
        public Holder<Spell> getSpell()
        {
            return resolved.getSpell();
        }

        @Override
        public Spell getResolvedSpell()
        {
            return resolved.getResolvedSpell();
        }

        @Override
        public SpellOverrides getOverrides()
        {
            return resolved.getOverrides();
        }

        @Override
        public List<CtxVar<?>> getParameters()
        {
            return resolved.getParameters();
        }

        @Override
        public FullSpellNodeId getNodeId()
        {
            return nodeId;
        }

        @Override
        public TreeNode copy()
        {
            return new TreeNode(nodeId, resolved);
        }

        @Override
        public void toNbt(CompoundTag nbt, Registry<Spell> spellRegistry)
        {
            nodeId.toNbt(nbt);
        }
    }
}
