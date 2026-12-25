package de.cas_ual_ty.spells.datagen;

import de.cas_ual_ty.spells.client.particle.CustomParticleAttachMode;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.SpellFunctions;
import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.spell.SpellFunction;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.animation.PlayAnimationAction;
import de.cas_ual_ty.spells.spell.action.control.*;
import de.cas_ual_ty.spells.spell.action.delayed.AddDelayedSpellAction;
import de.cas_ual_ty.spells.spell.action.delayed.CheckHasDelayedSpellAction;
import de.cas_ual_ty.spells.spell.action.delayed.RemoveDelayedSpellAction;
import de.cas_ual_ty.spells.spell.action.entity.GetIsCreativeAction;
import de.cas_ual_ty.spells.spell.action.entity.GetPositionAction;
import de.cas_ual_ty.spells.spell.action.item.GetItemAttributesAction;
import de.cas_ual_ty.spells.spell.action.item.MainhandItemTargetAction;
import de.cas_ual_ty.spells.spell.action.item.OffhandItemTargetAction;
import de.cas_ual_ty.spells.spell.action.item.OverrideItemAction;
import de.cas_ual_ty.spells.spell.action.level.GetBlockAction;
import de.cas_ual_ty.spells.spell.action.level.GetBlockAttributesAction;
import de.cas_ual_ty.spells.spell.action.level.OffsetBlockAction;
import de.cas_ual_ty.spells.spell.action.target.ClearTargetsAction;
import de.cas_ual_ty.spells.spell.action.target.CopyTargetsAction;
import de.cas_ual_ty.spells.spell.action.target.LookAtTargetAction;
import de.cas_ual_ty.spells.spell.action.target.FilterPlayerTargetsAction;
import de.cas_ual_ty.spells.spell.action.team.FilterAlliedTargetsAction;
import de.cas_ual_ty.spells.spell.action.team.GetTeamAction;
import de.cas_ual_ty.spells.spell.action.target.GetTargetGroupSizeAction;
import de.cas_ual_ty.spells.spell.action.target.PickTargetAction;
import de.cas_ual_ty.spells.spell.action.variable.PutVarAction;
import de.cas_ual_ty.spells.spell.action.cooldown.HasCooldownAction;
import de.cas_ual_ty.spells.spell.action.cooldown.SetCooldownAction;
import de.cas_ual_ty.spells.spell.action.cooldown.HasSlotLockAction;
import de.cas_ual_ty.spells.spell.action.cooldown.LockSlotsAction;
import de.cas_ual_ty.spells.spell.action.cooldown.UnlockSlotsAction;
import de.cas_ual_ty.spells.spell.action.entity.GetIsSilencedAction;
import de.cas_ual_ty.spells.spell.action.attribute.AddAttributeModifierAction;
import de.cas_ual_ty.spells.spell.action.attribute.RemoveAttributeModifierAction;
import de.cas_ual_ty.spells.registers.PlayerAnimations;
import de.cas_ual_ty.spells.SpellsUtil;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import de.cas_ual_ty.spells.spell.action.fx.CustomParticleEmitterMotionAction;
import de.cas_ual_ty.spells.spell.action.fx.CustomParticleEmitterPositionAction;
import de.cas_ual_ty.spells.spell.action.fx.CustomParticleInitEntry;
import de.cas_ual_ty.spells.spell.action.item.PlayerHasItemsAction;
import de.cas_ual_ty.spells.spell.action.item.TryConsumePlayerItemsAction;
import de.cas_ual_ty.spells.spell.action.mana.BurnManaAction;
import de.cas_ual_ty.spells.spell.action.mana.HasManaAction;
import de.cas_ual_ty.spells.spell.action.mana.TryBurnManaAction;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import static de.cas_ual_ty.spells.spell.context.BuiltinEvents.ACTIVE;
import static de.cas_ual_ty.spells.spell.context.BuiltinTargetGroups.OWNER;
import static de.cas_ual_ty.spells.spell.context.BuiltinValues.MAX_BLOCK_HEIGHT;
import static de.cas_ual_ty.spells.spell.context.BuiltinValues.MIN_BLOCK_HEIGHT;
import static de.cas_ual_ty.spells.spell.context.BuiltinVariables.DELAY_FORCED;
import static de.cas_ual_ty.spells.spell.context.BuiltinVariables.DELAY_UUID;
import static de.cas_ual_ty.spells.spell.context.BuiltinEvents.LIVING_DAMAGE_POST_VICTIM;
import static de.cas_ual_ty.spells.spell.context.BuiltinVariables.SPELL_SLOT;

/**
 * Reusable "pay a cost" functions covering every non-empty combination of the mod's 3 cost types (mana, items,
 * cooldown). Each function is entered/exited on its own internal {@link #ACTIVE_INTERNAL} activation, working against its
 * own internal {@link #OWNER_INTERNAL} target group - both purely internal names (underscore-prefixed) with no
 * meaning to any host, translated via {@link SpellFunction#getDefaultActivations()}/{@link SpellFunction#getDefaultTargets()}
 * ({@link #DEFAULT_ACTIVATIONS}/{@link #DEFAULT_TARGETS}, attached to every function by {@link #addFunction}) -
 * a caller who supplies no {@code activations}/{@code targets} map of their own gets these defaults instead,
 * which map the conventional host names ({@code active}, {@code owner}) onto the function's internal ones. If
 * every relevant cost can be paid, {@link #ACTIVE_INTERNAL} stays active for the whole run and the costs are actually
 * deducted; if any one of them can't be paid, {@link #ACTIVE_INTERNAL} gets deactivated partway through and nothing further
 * in the function runs - including any not-yet-reached consume step - so a failed combined check never partially
 * consumes one cost while failing on another.
 * <p>
 * Item costs specifically also respect the {@code item_costs} config toggle (see {@code SpellsConfig#GLOBAL_ITEM_COSTS}):
 * when it's off, the effective item amount required/consumed is substituted down to {@code 0} (both
 * {@code PlayerHasItemsAction} and {@code TryConsumePlayerItemsAction} treat "need/consume 0 items" as an
 * unconditional no-op pass, verified against their own matching logic), rather than skipping either action
 * outright - this mod's control flow only supports jumping backward to an already-visited label, so a
 * conditional skip-ahead is not available and isn't needed here anyway.
 * <p>
 * Every function runs in its own, isolated scope (see
 * {@link de.cas_ual_ty.spells.spell.context.SpellContext#runFunction}): it only sees what is mapped in, the builtin
 * variables (eg. {@code spell_slot}) and its declared parameters. A declared parameter's default applies wherever
 * nothing was mapped in under that name; a caller's explicit {@code call_function} {@code parameters} always win.
 * Mana costs work against {@link #MANA_COST_INTERNAL}, a purely internal name like
 * {@link #ACTIVE_INTERNAL}/{@link #OWNER_INTERNAL} - {@link #DEFAULT_VARIABLES_MANA} maps the spell's
 * {@code mana_cost} parameter onto it, so a normal spell call never needs to map or override anything (a caller's
 * own maps are merged on top of the defaults). There's deliberately no declared parameter/default for it.
 * The cooldown slot is hardcoded straight into the relevant actions as the builtin {@code spell_slot} variable,
 * with no internal name, no mapping and no parameter - nothing ever needs to override it. Item costs
 * ({@link #ITEM}/{@link #ITEM_AMOUNT}/{@link #MUST_BE_IN_HAND}) and {@link #DURATION} (cooldown length) have
 * defaults ({@link #DEFAULT_ITEM}, {@link #DEFAULT_ITEM_AMOUNT}, {@link #DEFAULT_MUST_BE_IN_HAND},
 * {@link #DEFAULT_COOLDOWN_DURATION}) that apply unless a caller maps in or passes its own - {@link #ITEM} in
 * particular is expected to always be overridden by real spells.
 * <p>
 * Besides the atomic check-and-pay combinations above, {@link #addSpellFunctions()} also registers single-step
 * check-only ({@code has_*_cost}) and consume-only ({@code burn_mana_cost}/{@code consume_item_cost}/
 * {@code set_cooldown_cost}) functions for spells that check a cost up front (on their own "active"-mapped
 * activation) but only actually spend it later, on a different activation (eg. a projectile that only burns
 * mana/consumes its reagent once it actually hits something) - the combined functions above pay everything
 * atomically in one call and don't fit that split-timing pattern.
 */
public class SpellFunctionsGen
{
    public static final String ACTIVE_INTERNAL = "_active";
    public static final String OWNER_INTERNAL = "_owner";
    /** the spell parameter holding the mana cost of built-in spells */
    public static final String MANA_COST = "mana_cost";
    public static final String MANA_COST_INTERNAL = "_mana_cost";

    // attached to every function via addFunction() - a caller who leaves its own activations/targets map empty
    // falls back to these, translating the conventional host names onto this class's internal ones
    public static final Map<String, String> DEFAULT_ACTIVATIONS = Map.of(ACTIVE.toString(), ACTIVE_INTERNAL);
    public static final Map<String, String> DEFAULT_TARGETS = Map.of(OWNER.toString(), OWNER_INTERNAL);
    // only attached to functions that actually use mana - see addFunction(key, parameters, defaultVariables, actions)
    public static final Map<String, String> DEFAULT_VARIABLES_MANA = Map.of(MANA_COST, MANA_COST_INTERNAL);
    /** the spell parameter holding the cooldown (ticks) of built-in spells, mapped onto the cooldown functions' {@link #DURATION} */
    public static final String COOLDOWN = "cooldown";
    public static final Map<String, String> DEFAULT_VARIABLES_COOLDOWN = Map.of(COOLDOWN, "duration");
    public static final Map<String, String> DEFAULT_VARIABLES_MANA_AND_COOLDOWN = Map.of(MANA_COST, MANA_COST_INTERNAL, COOLDOWN, "duration");
    // toggle/permanent compute the uuid of the renew loop, renew (called by the spell afterwards) schedules the loop under it
    public static final String LOOP_UUID = "_loop_uuid";
    public static final Map<String, String> LOOP_UUID_MAP = Map.of(LOOP_UUID, LOOP_UUID);
    // casting: the spell parameter holding the cast time (ticks), and the activations the cast's delayed spell comes back with
    public static final String CAST_TIME = "cast_time";
    public static final String CAST_TIME_INTERNAL = "_cast_time";
    public static final String CAST_FINISHED = "cast";
    public static final String CAST_INTERRUPTED = "interrupted";
    // a tag carried along with the cast: the spell's own data (packed in before start_cast) plus the cast's own keys below
    public static final String CAST_DATA_INTERNAL = "_cast_data";
    public static final String CAST_DATA_END_ANIMATION = "cast_end_animation";
    public static final String CAST_DATA_END_ANIMATION_1P = "cast_end_animation_1p";

    public static final CtxVarType<Integer> INT = CtxVarTypes.INT.get();
    public static final CtxVarType<Double> DOUBLE = CtxVarTypes.DOUBLE.get();
    public static final CtxVarType<Boolean> BOOLEAN = CtxVarTypes.BOOLEAN.get();
    public static final CtxVarType<CompoundTag> TAG = CtxVarTypes.TAG.get();
    public static final CtxVarType<String> STRING = CtxVarTypes.STRING.get();
    public static final CtxVarType<Vec3> VEC3 = CtxVarTypes.VEC3.get();

    public static final DynamicCtxVar<Boolean> TRUE = BOOLEAN.immediate(true);
    public static final DynamicCtxVar<Boolean> FALSE = BOOLEAN.immediate(false);

    // parameter names - what the caller's `variables`/`activations` input maps translate into internally
    public static final String ITEM = "item";
    public static final String ITEM_AMOUNT = "item_amount";
    public static final String ITEM_TAG = "item_tag";
    public static final String MUST_BE_IN_HAND = "must_be_in_hand";
    public static final String DURATION = "duration";

    // default cost parameters - declared on the SpellFunction itself, applied after any caller rename-in
    public static final int DEFAULT_COOLDOWN_DURATION = 100; // 5 seconds
    public static final String DEFAULT_ITEM = "minecraft:lapis_lazuli";
    public static final int DEFAULT_ITEM_AMOUNT = 1;
    public static final boolean DEFAULT_MUST_BE_IN_HAND = true;

    // fx functions: the target the particles are put on, and their parameters (prefixed, see fxBurst)
    public static final String FX_TARGET = "_target";
    public static final Map<String, String> DEFAULT_TARGETS_FX = Map.of(OWNER.toString(), FX_TARGET);
    public static final String FX_COLOR_FROM = "fx_color_from";
    public static final String FX_COLOR_TO = "fx_color_to";
    public static final String FX_COUNT = "fx_count";
    public static final String FX_LIFETIME = "fx_lifetime";
    public static final String FX_SPEED = "fx_speed";
    public static final String FX_Y_OFFSET = "fx_y_offset";
    public static final String FX_GRAVITY = "fx_gravity";
    public static final String FX_RADIUS = "fx_radius";
    public static final String FX_DRIFT = "fx_drift";
    public static final String FX_RISE = "fx_rise";
    // "absolute" (stays where it was put) or "relative" (follows the target entity), see CustomParticleAttachMode
    public static final String FX_POSITION_ATTACH_MODE = "fx_position_attach_mode";
    public static final String FX_ROTATION_ATTACH_MODE = "fx_rotation_attach_mode";

    // formula building blocks for particle emitters
    // a particle's age as 0 (spawn) to 1 (death) - requires a particle lifetime
    public static final String FX_AGE = "(to_double(age) / to_double(particle_max_age))";
    public static final String FX_FADE_OUT = "1.0 - " + FX_AGE;
    public static final String FX_RANDOM_DIR = "normalize(vec3(random_double() - 0.5, random_double() - 0.5, random_double() - 0.5))";
    // a random shade between both fx colors, per particle (needs a "shade" init var)
    public static final String FX_COLOR = "hex_to_vec3(fx_color_from) + (hex_to_vec3(fx_color_to) - hex_to_vec3(fx_color_from)) * shade";

    protected String modId;
    protected final BootstrapContext<SpellFunction> context;

    public SpellFunctionsGen(String modId, BootstrapContext<SpellFunction> context)
    {
        this.modId = modId;
        this.context = context;
        addSpellFunctions();
    }

    public void addFunction(ResourceLocation key, List<CtxVar<?>> parameters, Map<String, String> defaultVariables, List<SpellAction> actions)
    {
        context.register(ResourceKey.create(SpellFunctions.REGISTRY_KEY, key), new SpellFunction(parameters, actions, DEFAULT_ACTIVATIONS, defaultVariables, DEFAULT_TARGETS));
    }

    public void addFunction(ResourceLocation key, List<CtxVar<?>> parameters, List<SpellAction> actions)
    {
        addFunction(key, parameters, Map.of(), actions);
    }

    public void addFunction(ResourceLocation key, Map<String, String> defaultVariables, List<SpellAction> actions)
    {
        addFunction(key, new LinkedList<>(), defaultVariables, actions);
    }

    public void addFunction(ResourceLocation key, List<SpellAction> actions)
    {
        addFunction(key, new LinkedList<>(), actions);
    }

    public void addFxFunction(ResourceLocation key, List<CtxVar<?>> parameters, List<SpellAction> actions)
    {
        context.register(ResourceKey.create(SpellFunctions.REGISTRY_KEY, key), new SpellFunction(parameters, actions, DEFAULT_ACTIVATIONS, Map.of(), DEFAULT_TARGETS_FX));
    }

    public void addSpellFunctions()
    {
        addFunction(SpellFunctions.CHECK_MANA_COST, DEFAULT_VARIABLES_MANA, checkManaCost());
        addFunction(SpellFunctions.CHECK_ITEM_COST, itemCostDefault(), checkItemCost());
        addFunction(SpellFunctions.CHECK_COOLDOWN_COST, cooldownDurationDefault(), DEFAULT_VARIABLES_COOLDOWN, checkCooldownCost());
        addFunction(SpellFunctions.CHECK_MANA_AND_ITEM_COST, itemCostDefault(), DEFAULT_VARIABLES_MANA, checkManaAndItemCost());
        addFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST, cooldownDurationDefault(), DEFAULT_VARIABLES_MANA_AND_COOLDOWN, checkManaAndCooldownCost());
        addFunction(SpellFunctions.CHECK_ITEM_AND_COOLDOWN_COST, combine(itemCostDefault(), cooldownDurationDefault()), DEFAULT_VARIABLES_COOLDOWN, checkItemAndCooldownCost());
        addFunction(SpellFunctions.CHECK_MANA_AND_ITEM_AND_COOLDOWN_COST, combine(itemCostDefault(), cooldownDurationDefault()), DEFAULT_VARIABLES_MANA_AND_COOLDOWN, checkManaAndItemAndCooldownCost());

        // single-step check-only / consume-only functions, for spells that check a cost up front but only
        // actually spend it later on a different activation
        addFunction(SpellFunctions.HAS_MANA_COST, DEFAULT_VARIABLES_MANA, hasManaCost());
        addFunction(SpellFunctions.BURN_MANA_COST, DEFAULT_VARIABLES_MANA, burnManaCost());
        addFunction(SpellFunctions.HAS_ITEM_COST, itemCostDefault(), hasItemCost());
        addFunction(SpellFunctions.CONSUME_ITEM_COST, itemCostDefault(), consumeItemCost());
        addFunction(SpellFunctions.HAS_COSTS, itemCostDefault(), DEFAULT_VARIABLES_MANA, hasCosts());
        addFunction(SpellFunctions.PAY_COSTS, itemCostDefault(), DEFAULT_VARIABLES_MANA, payCosts());
        addFunction(SpellFunctions.HAS_COOLDOWN_COST, hasCooldownCost());
        addFunction(SpellFunctions.SET_COOLDOWN_COST, cooldownDurationDefault(), DEFAULT_VARIABLES_COOLDOWN, setCooldownCost());

        // particle effects, see the fx section below
        addFxFunction(SpellFunctions.FX_BURST, fxDefaults(SpellFunctions.FX_BURST, FX_SPEED, FX_Y_OFFSET, FX_GRAVITY), fxBurst());
        addFxFunction(SpellFunctions.FX_SHOCKWAVE, fxDefaults(SpellFunctions.FX_SHOCKWAVE, FX_SPEED), fxShockwave());
        addFxFunction(SpellFunctions.FX_IMPLODE, fxDefaults(SpellFunctions.FX_IMPLODE, FX_RADIUS, FX_Y_OFFSET), fxImplode());
        addFxFunction(SpellFunctions.FX_TRAIL, fxDefaults(SpellFunctions.FX_TRAIL, FX_DRIFT, FX_RISE, FX_GRAVITY), fxTrail());
        addFxFunction(SpellFunctions.FX_HELIX, fxDefaults(SpellFunctions.FX_HELIX, FX_RADIUS), fxHelix());
        addFxFunction(SpellFunctions.FX_AURA, fxDefaults(SpellFunctions.FX_AURA, FX_RADIUS), fxAura());
        addFxFunction(SpellFunctions.FX_CORE, fxDefaults(SpellFunctions.FX_CORE, FX_RADIUS), fxCore());

        // utilities, see the utility section below
        addFunction(SpellFunctions.FIND_TELEPORT_POSITION, findTeleportPositionDefaults(), findTeleportPosition());
        addFunction(SpellFunctions.REQUIRE_TARGETS, requireTargets());
        addFunction(SpellFunctions.FIND_HAND_ITEM, List.<CtxVar<?>>of(new CtxVar<>(TAG, "_accepted_items", new CompoundTag()), new CtxVar<>(TAG, "_required_amounts", new CompoundTag())), findHandItem());
        addFunction(SpellFunctions.ALTERNATE_HAND_ANIMATION, alternateHandAnimationDefaults(), alternateHandAnimation());
        // _loop_uuid: the uuid of the renew loop, handed out to the spell and from there into renew (see LOOP_UUID_MAP)
        addFunction(SpellFunctions.TOGGLE, List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", ""), new CtxVar<>(BOOLEAN, "_can_apply", true)), LOOP_UUID_MAP, toggle());
        addFunction(SpellFunctions.PERMANENT, List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", ""), new CtxVar<>(BOOLEAN, "_equipping", true)), LOOP_UUID_MAP, permanent());
        // _time maps onto itself: on a renewal it comes back as a captured variable of the delayed run, in the spell's scope.
        // _loop_uuid comes from toggle/permanent on the first apply (renewals get it as delay_uuid)
        addFunction(SpellFunctions.RENEW, renewDefaults(), Map.of(MANA_COST, MANA_COST_INTERNAL, "_time", "_time", LOOP_UUID, LOOP_UUID), renew());
        addFunction(SpellFunctions.FILTER_PVP_TARGETS, filterPvpTargets());
        addFunction(SpellFunctions.FILTER_TEAM_TARGETS, filterTeamTargets());
        addFunction(SpellFunctions.FILTER_PROTECTED_TARGETS, filterProtectedTargets());
        addFunction(SpellFunctions.CONSUME_ITEM_WITH_REMAINDER, List.<CtxVar<?>>of(new CtxVar<>(STRING, "_remainder", "minecraft:air")), consumeItemWithRemainder());
        addFunction(SpellFunctions.POTION_COLOR, potionColorDefaults(), potionColor());

        addFunction(SpellFunctions.CHECK_CAN_CAST, checkCanCast());

        // casting, see startCast()
        // _cast_data maps onto itself: start_cast hands it back to the spell, and it comes back as a captured variable of the
        // cast's delayed spell; the same goes for _cast_time
        addFunction(SpellFunctions.START_CAST, startCastDefaults(), Map.of(CAST_TIME, CAST_TIME_INTERNAL, "cast_speed", "_cast_speed", CAST_DATA_INTERNAL, CAST_DATA_INTERNAL), startCast());
        addFunction(SpellFunctions.END_CAST, endCast());
        addFunction(SpellFunctions.INTERRUPT_CAST, List.<CtxVar<?>>of(new CtxVar<>(BOOLEAN, "_interrupt_on_zero_damage", false), new CtxVar<>(TAG, CAST_DATA_INTERNAL, new CompoundTag())), Map.of("damage_amount", "_damage_amount", CAST_DATA_INTERNAL, CAST_DATA_INTERNAL), interruptCast());
        addFunction(SpellFunctions.FINISH_CAST, List.<CtxVar<?>>of(new CtxVar<>(TAG, CAST_DATA_INTERNAL, new CompoundTag())), Map.of(CAST_DATA_INTERNAL, CAST_DATA_INTERNAL), finishCast());

        tutorialFunctions();
    }

    public static final ResourceLocation TUTORIAL_STRIKE_TARGET = ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "tutorial_strike_target");

    /**
     * The functions of the wiki's tutorials (Pack Makers > Tutorials). The wiki shows their generated JSON, so keep them
     * readable: raw actions only, no nested function calls.
     */
    public void tutorialFunctions()
    {
        // lesson 7: the targeting and paying part of the lesson 3 spell, as a reusable function.
        // In: _active, _owner, _mana_cost, _range. Out: _target (the entity looked at); _active is off if there is none or the owner can't pay.
        List<SpellAction> actions = new LinkedList<>();
        actions.add(HasManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        actions.add(LookAtTargetAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference("_range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "", "_hit", ""));
        actions.add(CopyTargetsAction.make("_hit", "_target", "entity_hit"));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_no_pvp", BOOLEAN.compile(" !c_pvp "), TRUE, FALSE));
        actions.add(FilterPlayerTargetsAction.make("_no_pvp", "", "_target", TRUE));
        // no team: _allow_friendly_fire stays unset, the formula yields nothing and _protect_allies stays off
        actions.add(GetTeamAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, "", "", "_allow_friendly_fire", "", "", "", ""));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_protect_allies", BOOLEAN.compile(" !_allow_friendly_fire "), TRUE, FALSE));
        actions.add(FilterAlliedTargetsAction.make("_protect_allies", "", "_target", TRUE, OWNER_INTERNAL));
        actions.add(GetTargetGroupSizeAction.make(ACTIVE_INTERNAL, "_target", "_target_count"));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_fail", BOOLEAN.compile(" _target_count <= 0 "), TRUE, FALSE));
        actions.add(DeactivateAction.make("_fail", ACTIVE_INTERNAL));
        actions.add(BurnManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        context.register(ResourceKey.create(SpellFunctions.REGISTRY_KEY, TUTORIAL_STRIKE_TARGET), new SpellFunction(
                List.<CtxVar<?>>of(new CtxVar<>(DOUBLE, "_range", 16D)),
                actions,
                DEFAULT_ACTIVATIONS,
                Map.of(MANA_COST, MANA_COST_INTERNAL, "range", "_range"),
                Map.of(OWNER.toString(), OWNER_INTERNAL, "target", "_target")));
    }

    // ----- mana only -----

    protected List<SpellAction> checkManaCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(TryBurnManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        return actions;
    }

    // ----- items only -----

    protected List<SpellAction> checkItemCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(TryConsumePlayerItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND)));
        return actions;
    }

    // ----- cooldown only -----

    protected List<SpellAction> checkCooldownCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        addCooldownCheck(actions);
        actions.add(SetCooldownAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, INT.reference(SPELL_SLOT.name), INT.reference(DURATION)));
        return actions;
    }

    // ----- mana + items -----

    protected List<SpellAction> checkManaAndItemCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(HasManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        actions.add(PlayerHasItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND), TRUE));
        actions.add(BurnManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        actions.add(TryConsumePlayerItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND)));
        return actions;
    }

    // ----- mana + cooldown -----

    protected List<SpellAction> checkManaAndCooldownCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(HasManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        addCooldownCheck(actions);
        actions.add(BurnManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        actions.add(SetCooldownAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, INT.reference(SPELL_SLOT.name), INT.reference(DURATION)));
        return actions;
    }

    // ----- items + cooldown -----

    protected List<SpellAction> checkItemAndCooldownCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        addCooldownCheck(actions);
        actions.add(PlayerHasItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND), TRUE));
        actions.add(SetCooldownAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, INT.reference(SPELL_SLOT.name), INT.reference(DURATION)));
        actions.add(TryConsumePlayerItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND)));
        return actions;
    }

    // ----- mana + items + cooldown -----

    protected List<SpellAction> checkManaAndItemAndCooldownCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(HasManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        addCooldownCheck(actions);
        actions.add(PlayerHasItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND), TRUE));
        actions.add(BurnManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        actions.add(SetCooldownAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, INT.reference(SPELL_SLOT.name), INT.reference(DURATION)));
        actions.add(TryConsumePlayerItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND)));
        return actions;
    }

    // ----- single-step: mana only -----

    protected List<SpellAction> hasManaCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(HasManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        return actions;
    }

    protected List<SpellAction> burnManaCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(BurnManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        return actions;
    }

    // ----- single-step: items only -----

    /**
     * Checks only (consume later with {@link #consumeItemCost()}). Respects the {@code item_costs} toggle like every
     * other item cost function: with item costs disabled, no item is needed.
     */
    protected List<SpellAction> hasItemCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(PlayerHasItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND), TRUE));
        return actions;
    }

    protected List<SpellAction> consumeItemCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(TryConsumePlayerItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND)));
        return actions;
    }

    // ----- two-step: mana + items -----

    /**
     * Step 1 of a two-step cost (check at cast, pay later on success): has the mana and the item (if item costs are
     * enabled). Pay with {@link #payCosts()}.
     */
    protected List<SpellAction> hasCosts()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(HasManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        actions.add(PlayerHasItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND), TRUE));
        return actions;
    }

    /**
     * Step 2: burns the mana and consumes the item (if item costs are enabled; never in creative).
     */
    protected List<SpellAction> payCosts()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(BurnManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.reference(MANA_COST_INTERNAL)));
        actions.add(TryConsumePlayerItemsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference(ITEM), effectiveItemAmount(), TAG.reference(ITEM_TAG), BOOLEAN.reference(MUST_BE_IN_HAND)));
        return actions;
    }

    // ----- single-step: cooldown only -----

    /**
     * Call first on "active": leaves {@code _active} on only if the spell may be cast - {@code _owner} is not
     * silenced and the slot is not locked (eg. while casting another spell, see {@link #startCast()}). Not part of the
     * cost functions: those also run outside of casting (eg. toggle renewals). Built-in castable spells get it
     * automatically (SpellsGen.addSpell).
     */
    protected List<SpellAction> checkCanCast()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(HasSlotLockAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, INT.reference(SPELL_SLOT.name)));
        actions.add(GetIsSilencedAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, "_is_silenced"));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, ACTIVE_INTERNAL, BOOLEAN.compile(" !_is_silenced "), FALSE, TRUE));
        return actions;
    }

    protected List<SpellAction> hasCooldownCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        addCooldownCheck(actions);
        return actions;
    }

    protected List<SpellAction> setCooldownCost()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(SetCooldownAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, INT.reference(SPELL_SLOT.name), INT.reference(DURATION)));
        return actions;
    }

    // ----- shared building blocks -----

    /**
     * Appends a check for whether the ambient {@code spell_slot}'s cooldown has run out, deactivating
     * {@link #ACTIVE_INTERNAL} if not. Does not consume anything - pair with a {@code SetCooldownAction} once every other
     * cost has also been confirmed.
     */
    protected void addCooldownCheck(List<SpellAction> actions)
    {
        actions.add(HasCooldownAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, INT.reference(SPELL_SLOT.name)));
    }

    /**
     * Fallback {@link #DURATION} of {@link #DEFAULT_COOLDOWN_DURATION} ticks, declared as a {@link SpellFunction}
     * parameter - applied only if nothing was mapped in under that name (see
     * {@link de.cas_ual_ty.spells.spell.context.SpellContext#runFunction}), so a caller mapping a custom
     * value into {@link #DURATION} via {@code variables} takes precedence over this default automatically.
     */
    protected List<CtxVar<?>> cooldownDurationDefault()
    {
        List<CtxVar<?>> parameters = new LinkedList<>();
        parameters.add(new CtxVar<>(INT, DURATION, DEFAULT_COOLDOWN_DURATION));
        return parameters;
    }

    /**
     * Fallback {@link #ITEM}/{@link #ITEM_AMOUNT}/{@link #MUST_BE_IN_HAND}/{@link #ITEM_TAG} of
     * {@link #DEFAULT_ITEM} (1, in hand, no tag), declared as {@link SpellFunction} parameters - same if-absent
     * semantics as {@link #cooldownDurationDefault()}. Unlike {@code mana_cost}/{@code spell_slot}, none of these
     * have an ambient builtin to fall back to (every spell's required item is entirely spell-specific), so this
     * default is just a sensible placeholder - real spells are expected to always override {@link #ITEM} at
     * minimum via {@code call_function}'s own {@code parameters} list. {@link #ITEM_TAG} defaults to an empty tag
     * rather than being left undeclared, so it actually shows up as a parameter - both {@code PlayerHasItemsAction}
     * and {@code TryConsumePlayerItemsAction} treat an empty tag the same as no tag filter at all.
     */
    protected List<CtxVar<?>> itemCostDefault()
    {
        List<CtxVar<?>> parameters = new LinkedList<>();
        parameters.add(new CtxVar<>(STRING, ITEM, DEFAULT_ITEM));
        parameters.add(new CtxVar<>(INT, ITEM_AMOUNT, DEFAULT_ITEM_AMOUNT));
        parameters.add(new CtxVar<>(BOOLEAN, MUST_BE_IN_HAND, DEFAULT_MUST_BE_IN_HAND));
        parameters.add(new CtxVar<>(TAG, ITEM_TAG, new CompoundTag()));
        return parameters;
    }

    @SafeVarargs
    protected final List<CtxVar<?>> combine(List<CtxVar<?>>... parameterLists)
    {
        List<CtxVar<?>> parameters = new LinkedList<>();
        for(List<CtxVar<?>> parameterList : parameterLists)
        {
            parameters.addAll(parameterList);
        }
        return parameters;
    }

    /**
     * The item amount to actually require/consume: the real {@link #ITEM_AMOUNT} parameter while item costs
     * are globally enabled, or {@code 0} (an unconditional no-op for both the check and the consume side)
     * while they're disabled.
     */
    protected DynamicCtxVar<Integer> effectiveItemAmount()
    {
        return INT.compile(" c_item_costs ? " + ITEM_AMOUNT + " : 0 ");
    }


    // ----- particle effects (fx_*) -----
    // Every fx function puts one custom particle emitter on its target. The emitter's formulas run on the client,
    // so all parameters reach them as captured variables. Parameter names are prefixed with "fx_" since they stay
    // behind in the caller's context after the call and must not clash with the spell's own variables.

    protected List<SpellAction> fxBurst()
    {
        return List.of(CustomParticleEmitterMotionAction.make(
                ACTIVE_INTERNAL, FX_TARGET,
                INT.reference(FX_COUNT),
                INT.reference(FX_LIFETIME),
                INT.immediate(0),
                INT.immediate(0),
                STRING.reference(FX_POSITION_ATTACH_MODE), STRING.reference(FX_ROTATION_ATTACH_MODE),
                List.of(FX_COLOR_FROM, FX_COLOR_TO, FX_SPEED, FX_Y_OFFSET, FX_GRAVITY, FX_LIFETIME),
                "vec3(0.0, fx_y_offset, 0.0) + dir * 0.15",
                "dir * (fx_speed * (1.0 - " + FX_AGE + ")) + vec3(0.0, -fx_gravity * to_double(age), 0.0)",
                FX_COLOR,
                FX_FADE_OUT,
                "fx_lifetime / 2 + next_int(max(1, fx_lifetime / 2))",
                List.of(
                        new CustomParticleInitEntry(VEC3, "dir", FX_RANDOM_DIR),
                        new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                )
        ));
    }

    protected List<SpellAction> fxShockwave()
    {
        return List.of(CustomParticleEmitterMotionAction.make(
                ACTIVE_INTERNAL, FX_TARGET,
                INT.reference(FX_COUNT),
                INT.reference(FX_LIFETIME),
                INT.immediate(0),
                INT.immediate(0),
                STRING.reference(FX_POSITION_ATTACH_MODE), STRING.reference(FX_ROTATION_ATTACH_MODE),
                List.of(FX_COLOR_FROM, FX_COLOR_TO, FX_COUNT, FX_SPEED, FX_LIFETIME),
                "vec3(cos(to_radians(angle)), 0.0, sin(to_radians(angle))) * 0.4 + vec3(0.0, height, 0.0)",
                "vec3(cos(to_radians(angle)), 0.0, sin(to_radians(angle))) * (fx_speed * (1.0 - 0.7 * " + FX_AGE + "))",
                FX_COLOR,
                FX_FADE_OUT,
                "fx_lifetime",
                List.of(
                        new CustomParticleInitEntry(DOUBLE, "angle", "to_double(index) * (360.0 / to_double(fx_count)) + random_double() * 8.0"),
                        new CustomParticleInitEntry(DOUBLE, "height", "0.1 + random_double() * 0.3"),
                        new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                )
        ));
    }

    protected List<SpellAction> fxImplode()
    {
        return List.of(CustomParticleEmitterMotionAction.make(
                ACTIVE_INTERNAL, FX_TARGET,
                INT.reference(FX_COUNT),
                INT.reference(FX_LIFETIME),
                INT.immediate(0),
                INT.immediate(0),
                STRING.reference(FX_POSITION_ATTACH_MODE), STRING.reference(FX_ROTATION_ATTACH_MODE),
                List.of(FX_COLOR_FROM, FX_COLOR_TO, FX_RADIUS, FX_Y_OFFSET, FX_LIFETIME),
                "vec3(0.0, fx_y_offset, 0.0) + dir * fx_radius",
                "dir * (-fx_radius / to_double(fx_lifetime))",
                FX_COLOR,
                "0.3 + 0.7 * " + FX_AGE,
                "fx_lifetime",
                List.of(
                        new CustomParticleInitEntry(VEC3, "dir", FX_RANDOM_DIR),
                        new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                )
        ));
    }

    protected List<SpellAction> fxTrail()
    {
        return List.of(CustomParticleEmitterMotionAction.make(
                ACTIVE_INTERNAL, FX_TARGET,
                INT.reference(FX_COUNT),
                INT.reference(FX_LIFETIME),
                INT.immediate(1),
                INT.immediate(0),
                STRING.reference(FX_POSITION_ATTACH_MODE), STRING.reference(FX_ROTATION_ATTACH_MODE),
                List.of(FX_COLOR_FROM, FX_COLOR_TO, FX_COUNT, FX_DRIFT, FX_RISE, FX_GRAVITY),
                // spread along the stretch travelled since the last tick, so the stream stays seamless at any speed
                "source_motion * (-t) + dir * 0.1",
                "dir * fx_drift + vec3(0.0, fx_rise - fx_gravity * to_double(age), 0.0)",
                FX_COLOR,
                FX_FADE_OUT,
                "10 + next_int(8)",
                List.of(
                        new CustomParticleInitEntry(DOUBLE, "t", "to_double(index) / to_double(fx_count)"),
                        new CustomParticleInitEntry(VEC3, "dir", FX_RANDOM_DIR),
                        new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                )
        ));
    }

    protected List<SpellAction> fxHelix()
    {
        String radius = "fx_radius * (1.0 - 0.5 * " + FX_AGE + ")";
        String angle = "to_radians(angle + to_double(age) * 18.0)";

        return List.of(CustomParticleEmitterPositionAction.make(
                ACTIVE_INTERNAL, FX_TARGET,
                INT.reference(FX_COUNT),
                INT.reference(FX_LIFETIME),
                INT.immediate(0),
                INT.immediate(0),
                STRING.reference(FX_POSITION_ATTACH_MODE), STRING.reference(FX_ROTATION_ATTACH_MODE),
                List.of(FX_COLOR_FROM, FX_COLOR_TO, FX_COUNT, FX_RADIUS, FX_LIFETIME),
                "vec3(cos(" + angle + ") * " + radius + ", height + to_double(age) * 0.1, sin(" + angle + ") * " + radius + ")",
                FX_COLOR,
                FX_FADE_OUT,
                "fx_lifetime",
                List.of(
                        new CustomParticleInitEntry(DOUBLE, "angle", "to_double(index) * (360.0 / to_double(fx_count))"),
                        new CustomParticleInitEntry(DOUBLE, "height", "random_double() * 0.4"),
                        new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                )
        ));
    }

    protected List<SpellAction> fxAura()
    {
        return List.of(CustomParticleEmitterMotionAction.make(
                ACTIVE_INTERNAL, FX_TARGET,
                INT.reference(FX_COUNT),
                INT.reference(FX_LIFETIME),
                INT.immediate(0),
                INT.immediate(0),
                STRING.reference(FX_POSITION_ATTACH_MODE), STRING.reference(FX_ROTATION_ATTACH_MODE),
                List.of(FX_COLOR_FROM, FX_COLOR_TO, FX_RADIUS, FX_LIFETIME),
                "vec3(cos(to_radians(angle)) * fx_radius, height, sin(to_radians(angle)) * fx_radius)",
                "vec3(0.0, 0.05, 0.0)",
                FX_COLOR,
                FX_FADE_OUT,
                "fx_lifetime / 2 + next_int(max(1, fx_lifetime / 2))",
                List.of(
                        new CustomParticleInitEntry(DOUBLE, "angle", "random_double() * 360.0"),
                        new CustomParticleInitEntry(DOUBLE, "height", "random_double() * 1.2"),
                        new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                )
        ));
    }

    protected List<SpellAction> fxCore()
    {
        return List.of(CustomParticleEmitterPositionAction.make(
                ACTIVE_INTERNAL, FX_TARGET,
                INT.reference(FX_COUNT),
                INT.reference(FX_LIFETIME),
                INT.immediate(0),
                INT.immediate(0),
                STRING.reference(FX_POSITION_ATTACH_MODE), STRING.reference(FX_ROTATION_ATTACH_MODE),
                List.of(FX_COLOR_FROM, FX_COLOR_TO, FX_RADIUS),
                "dir * (fx_radius * (1.0 + 0.3 * sin(to_radians(to_double(age * 30) + phase))))",
                FX_COLOR,
                "0.9",
                "",
                List.of(
                        new CustomParticleInitEntry(VEC3, "dir", FX_RANDOM_DIR),
                        new CustomParticleInitEntry(DOUBLE, "phase", "random_double() * 360.0"),
                        new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                )
        ));
    }

    /**
     * Each fx function's own default attach modes {position, rotation}.
     */
    public static final Map<ResourceLocation, CustomParticleAttachMode[]> FX_ATTACH_MODE_DEFAULTS = Map.of(
            SpellFunctions.FX_BURST, new CustomParticleAttachMode[] {CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE},
            SpellFunctions.FX_SHOCKWAVE, new CustomParticleAttachMode[] {CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE},
            SpellFunctions.FX_IMPLODE, new CustomParticleAttachMode[] {CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE},
            SpellFunctions.FX_TRAIL, new CustomParticleAttachMode[] {CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE},
            SpellFunctions.FX_HELIX, new CustomParticleAttachMode[] {CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE},
            // follows the entity, but not its rotation
            SpellFunctions.FX_AURA, new CustomParticleAttachMode[] {CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.ABSOLUTE},
            SpellFunctions.FX_CORE, new CustomParticleAttachMode[] {CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.RELATIVE}
    );

    /**
     * Defaults for the given fx parameters - every fx function only declares the ones it actually reads. The attach
     * modes are the function's own defaults ({@link #FX_ATTACH_MODE_DEFAULTS}), a caller can override them (eg. to make
     * an implosion follow the caster).
     */
    protected List<CtxVar<?>> fxDefaults(ResourceLocation function, String... names)
    {
        CustomParticleAttachMode positionAttachMode = FX_ATTACH_MODE_DEFAULTS.get(function)[0];
        CustomParticleAttachMode rotationAttachMode = FX_ATTACH_MODE_DEFAULTS.get(function)[1];

        List<CtxVar<?>> parameters = new LinkedList<>();
        parameters.add(new CtxVar<>(STRING, FX_COLOR_FROM, "FFFFFF"));
        parameters.add(new CtxVar<>(STRING, FX_COLOR_TO, "FFFFFF"));
        parameters.add(new CtxVar<>(INT, FX_COUNT, 16));
        parameters.add(new CtxVar<>(INT, FX_LIFETIME, 20));
        parameters.add(new CtxVar<>(STRING, FX_POSITION_ATTACH_MODE, positionAttachMode.getSerializedName()));
        parameters.add(new CtxVar<>(STRING, FX_ROTATION_ATTACH_MODE, rotationAttachMode.getSerializedName()));

        for(String name : names)
        {
            switch(name)
            {
                case FX_SPEED -> parameters.add(new CtxVar<>(DOUBLE, FX_SPEED, 0.15D));
                case FX_Y_OFFSET -> parameters.add(new CtxVar<>(DOUBLE, FX_Y_OFFSET, 0D));
                case FX_GRAVITY -> parameters.add(new CtxVar<>(DOUBLE, FX_GRAVITY, 0D));
                case FX_RADIUS -> parameters.add(new CtxVar<>(DOUBLE, FX_RADIUS, 0.5D));
                case FX_DRIFT -> parameters.add(new CtxVar<>(DOUBLE, FX_DRIFT, 0.02D));
                case FX_RISE -> parameters.add(new CtxVar<>(DOUBLE, FX_RISE, 0D));
                default -> throw new IllegalArgumentException(name);
            }
        }

        return parameters;
    }


    // ----- utility functions -----

    /**
     * Searches a random safe spot (solid block below, 2 air blocks above) within {@code _range} around
     * {@code _center}. On success activates {@code _success}, deactivates {@code _active} (so the caller's own
     * "nothing found" branch on its activation is skipped) and puts the spot into {@code _teleport_position}.
     */
    protected List<SpellAction> findTeleportPosition()
    {
        String below = "_below";
        String feet = "_feet";
        String head = "_head";
        Vec3 up = new Vec3(0, 1, 0);

        List<SpellAction> actions = new LinkedList<>();
        actions.add(PutVarAction.makeInt(ACTIVE_INTERNAL, INT.reference("_max_attempts"), "_attempts"));
        actions.add(LabelAction.make(ACTIVE_INTERNAL, "loop"));
        actions.add(ClearTargetsAction.make(ACTIVE_INTERNAL, below));
        actions.add(ClearTargetsAction.make(ACTIVE_INTERNAL, feet));
        actions.add(ClearTargetsAction.make(ACTIVE_INTERNAL, head));
        actions.add(PutVarAction.makeInt(ACTIVE_INTERNAL, INT.reference("_max_inner_attempts"), "_inner_attempts"));
        actions.add(PutVarAction.makeDouble(ACTIVE_INTERNAL, DOUBLE.compile(" random_double() * 2 * _range - _range "), "_x"));
        actions.add(GetPositionAction.make(ACTIVE_INTERNAL, "_center", "_start_pos"));
        actions.add(PutVarAction.makeDouble(ACTIVE_INTERNAL, DOUBLE.compile(" min(" + MAX_BLOCK_HEIGHT + ", max(" + MIN_BLOCK_HEIGHT + ", get_y(_start_pos) + random_double() * 2 * _range - _range)) - get_y(_start_pos) "), "_y"));
        actions.add(PutVarAction.makeDouble(ACTIVE_INTERNAL, DOUBLE.compile(" random_double() * 2 * _range - _range "), "_z"));
        actions.add(OffsetBlockAction.make(ACTIVE_INTERNAL, "_center", below, VEC3.compile(" vec3(_x, _y, _z) ")));
        actions.add(OffsetBlockAction.make(ACTIVE_INTERNAL, below, feet, VEC3.immediate(up)));
        actions.add(OffsetBlockAction.make(ACTIVE_INTERNAL, feet, head, VEC3.immediate(up)));
        actions.add(LabelAction.make(ACTIVE_INTERNAL, "inner_loop"));
        actions.add(GetBlockAttributesAction.make(ACTIVE_INTERNAL, below, "", "", "_below_is_solid"));
        actions.add(GetBlockAction.make(ACTIVE_INTERNAL, feet, "", "", "_feet_is_air"));
        actions.add(GetBlockAction.make(ACTIVE_INTERNAL, head, "", "", "_head_is_air"));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_success", BOOLEAN.compile(" _below_is_solid && _feet_is_air && _head_is_air "), TRUE, TRUE));
        actions.add(DeactivateAction.make("_success", ACTIVE_INTERNAL));
        // not found yet: move the 3 checked blocks one up
        actions.add(ClearTargetsAction.make(ACTIVE_INTERNAL, below));
        actions.add(PickTargetAction.make(ACTIVE_INTERNAL, below, feet, true, false));
        actions.add(PickTargetAction.make(ACTIVE_INTERNAL, feet, head, true, false));
        actions.add(OffsetBlockAction.make(ACTIVE_INTERNAL, feet, head, VEC3.immediate(up)));
        actions.add(PutVarAction.makeInt(ACTIVE_INTERNAL, INT.compile(" _inner_attempts - 1 "), "_inner_attempts"));
        actions.add(BranchAction.make(ACTIVE_INTERNAL, "inner_loop", BOOLEAN.compile(" _inner_attempts > 0 ")));
        actions.add(PutVarAction.makeInt(ACTIVE_INTERNAL, INT.compile(" _attempts - 1 "), "_attempts"));
        actions.add(BranchAction.make(ACTIVE_INTERNAL, "loop", BOOLEAN.compile(" _attempts > 0 ")));
        // stand exactly on top of the block below
        actions.add(GetPositionAction.make("_success", feet, "_feet_pos"));
        actions.add(PutVarAction.makeDouble("_success", DOUBLE.compile(" get_y(_feet_pos) - floor(get_y(_feet_pos)) "), "_feet_pos_floor"));
        actions.add(OffsetBlockAction.make("_success", feet, "_teleport_position", VEC3.compile(" vec3(0, -_feet_pos_floor, 0) ")));
        return actions;
    }

    protected List<CtxVar<?>> findTeleportPositionDefaults()
    {
        List<CtxVar<?>> parameters = new LinkedList<>();
        parameters.add(new CtxVar<>(DOUBLE, "_range", 32D));
        parameters.add(new CtxVar<>(INT, "_max_attempts", 10));
        parameters.add(new CtxVar<>(INT, "_max_inner_attempts", 10));
        return parameters;
    }

    /**
     * Deactivates {@code _active} (and activates {@code _fail}) if the {@code _targets} group is empty - eg. after
     * the pvp filter removed the only target.
     */
    protected List<SpellAction> requireTargets()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(GetTargetGroupSizeAction.make(ACTIVE_INTERNAL, "_targets", "_target_count"));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_fail", BOOLEAN.compile(" _target_count <= 0 "), TRUE, FALSE));
        actions.add(DeactivateAction.make("_fail", ACTIVE_INTERNAL));
        return actions;
    }

    /**
     * Looks for an item in the main hand, else in the off hand, whose id is a key of {@code _accepted_items}. If
     * found, activates {@code _found}, puts the item into {@code _item} and its id into {@code _item_id}.
     * If {@code _required_amounts} has an entry for the id, the hand must also hold at least that many (only while
     * item costs are enabled) - else the other hand is checked. The amount held ends up in {@code _item_amount}.
     */
    protected List<SpellAction> findHandItem()
    {
        // while item costs are enabled, the hand must hold the required amount (if one is given for the item).
        // Split in two: DSL operators evaluate all operands (no short-circuit), and get_nbt_int on a missing key yields
        // no value, which would make a single combined formula empty (= never found). The second formula is only
        // evaluated to a value when the key exists, else it yields nothing and leaves _found untouched.
        String acceptedNoAmount = " nbt_contains(_accepted_items, _item_id) && (!c_item_costs || !nbt_contains(_required_amounts, _item_id)) ";
        String acceptedWithAmount = " nbt_contains(_accepted_items, _item_id) && c_item_costs && _item_amount >= get_nbt_int(_required_amounts, _item_id) ";
        String offhand = "_hand_offhand";

        List<SpellAction> actions = new LinkedList<>();
        actions.add(MainhandItemTargetAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, "_item"));
        actions.add(GetItemAttributesAction.make(ACTIVE_INTERNAL, "_item", "_item_id", "_item_amount", "", ""));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_found", BOOLEAN.compile(acceptedNoAmount), TRUE, FALSE));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_found", BOOLEAN.compile(acceptedWithAmount), TRUE, FALSE));
        actions.add(ActivateAction.make(ACTIVE_INTERNAL, offhand));
        actions.add(DeactivateAction.make("_found", offhand));
        actions.add(ClearTargetsAction.make(offhand, "_item"));
        actions.add(OffhandItemTargetAction.make(offhand, OWNER_INTERNAL, "_item"));
        actions.add(GetItemAttributesAction.make(offhand, "_item", "_item_id", "_item_amount", "", ""));
        actions.add(BooleanActivationAction.make(offhand, "_found", BOOLEAN.compile(acceptedNoAmount), TRUE, FALSE));
        actions.add(BooleanActivationAction.make(offhand, "_found", BOOLEAN.compile(acceptedWithAmount), TRUE, FALSE));
        return actions;
    }

    /**
     * Plays the main hand animation, or the off hand one if the main hand was used last (within
     * {@code _animation_switch_time} ticks) - for spells that are cast in quick succession. Uses a delayed spell
     * on the owner, keyed by {@code _animation_key}, as the "main hand was used last" marker.
     */
    protected List<SpellAction> alternateHandAnimation()
    {
        String main = "_animation_main";
        String offhand = "_animation_offhand";

        List<SpellAction> actions = new LinkedList<>();
        actions.add(PutVarAction.makeString(ACTIVE_INTERNAL, STRING.compile(" uuid_from_string(_animation_key) "), "_animation_uuid"));
        actions.add(ActivateAction.make(ACTIVE_INTERNAL, main));
        actions.add(ActivateAction.make(ACTIVE_INTERNAL, offhand));
        actions.add(CheckHasDelayedSpellAction.make(offhand, OWNER_INTERNAL, STRING.reference("_animation_uuid")));
        actions.add(DeactivateAction.make(offhand, main));
        actions.add(AddDelayedSpellAction.make(main, OWNER_INTERNAL, "", INT.reference("_animation_switch_time"), STRING.reference("_animation_uuid"), Map.of()));
        actions.add(RemoveDelayedSpellAction.make(offhand, OWNER_INTERNAL, STRING.reference("_animation_uuid"), BOOLEAN.immediate(false)));
        actions.add(PlayAnimationAction.make(main, OWNER_INTERNAL, STRING.reference("_animation"), STRING.reference("_animation_1p")));
        actions.add(PlayAnimationAction.make(offhand, OWNER_INTERNAL, STRING.reference("_animation_off"), STRING.reference("_animation_1p_off")));
        return actions;
    }

    protected List<CtxVar<?>> alternateHandAnimationDefaults()
    {
        List<CtxVar<?>> parameters = new LinkedList<>();
        parameters.add(new CtxVar<>(STRING, "_animation", ""));
        parameters.add(new CtxVar<>(STRING, "_animation_1p", ""));
        parameters.add(new CtxVar<>(STRING, "_animation_off", ""));
        parameters.add(new CtxVar<>(STRING, "_animation_1p_off", ""));
        parameters.add(new CtxVar<>(STRING, "_animation_key", "_animation"));
        parameters.add(new CtxVar<>(INT, "_animation_switch_time", 20));
        return parameters;
    }


    // ----- toggle / permanent spells -----
    // Both keep their effect going with a delayed spell on the player that re-runs the spell's "apply" activation
    // every interval (see renew). The delayed spell is identified by a uuid made from a key and the spell slot.

    /**
     * Call on the cast (with {@code _can_apply} true) and on unequip ({@code _can_apply} false). If the spell is
     * currently on, stops it and activates {@code _remove}; else, if allowed, activates {@code _apply}.
     */
    protected List<SpellAction> toggle()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(PutVarAction.makeString(ACTIVE_INTERNAL, STRING.compile(" uuid_from_string(_key + " + SPELL_SLOT + ") "), "_loop_uuid"));
        actions.add(ActivateAction.make(ACTIVE_INTERNAL, "_remove"));
        actions.add(CheckHasDelayedSpellAction.make("_remove", OWNER_INTERNAL, STRING.reference("_loop_uuid")));
        actions.add(RemoveDelayedSpellAction.make("_remove", OWNER_INTERNAL, STRING.reference("_loop_uuid"), BOOLEAN.immediate(false)));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_apply", BOOLEAN.reference("_can_apply"), TRUE, FALSE));
        actions.add(DeactivateAction.make("_remove", "_apply"));
        return actions;
    }

    /**
     * Call on equip (with {@code _equipping} true) to activate {@code _apply}, and on unequip ({@code _equipping}
     * false) to stop the effect and activate {@code _remove}.
     */
    protected List<SpellAction> permanent()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(PutVarAction.makeString(ACTIVE_INTERNAL, STRING.compile(" uuid_from_string(_key + " + SPELL_SLOT + ") "), "_loop_uuid"));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_apply", BOOLEAN.reference("_equipping"), TRUE, FALSE));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_remove", BOOLEAN.compile(" !_equipping "), TRUE, FALSE));
        actions.add(RemoveDelayedSpellAction.make("_remove", OWNER_INTERNAL, STRING.reference("_loop_uuid"), BOOLEAN.immediate(false)));
        return actions;
    }

    /**
     * Call at the start of the spell's "apply" activation (it must be named exactly that: the delayed spell always
     * calls back into "apply"). Burns {@code mana_cost} per {@code _mana_interval} ticks (default 100) if {@code _burn_mana} (stopping - deactivating
     * {@code _active} - if the player can't pay), schedules the next "apply" in {@code _interval} ticks, and
     * activates {@code _started} only when this is the first apply after a cast ({@code _cast}), not a renewal.
     * With {@code _duration} >= 0 it stops after that many ticks instead and activates {@code _expired} on the last
     * apply. {@code _time} holds the ticks passed since the start (carried over as a captured variable). {@code spell_slot} is carried over too - a delayed run has none, so slot based ids (eg. attribute modifier ids) would break on renewals.
     */
    protected List<SpellAction> renew()
    {
        List<SpellAction> actions = new LinkedList<>();
        // a renewal run gets the uuid back as delay_uuid
        actions.add(PutVarAction.moveString(ACTIVE_INTERNAL, DELAY_UUID, "_loop_uuid"));
        actions.add(TryBurnManaAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, DOUBLE.compile(" _burn_mana ? (" + MANA_COST_INTERNAL + " * _interval) / _mana_interval : 0.0 ")));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_schedule", BOOLEAN.compile(" _duration < 0 || _time < _duration "), TRUE, FALSE));
        actions.add(ActivateAction.make(ACTIVE_INTERNAL, "_expired"));
        actions.add(DeactivateAction.make("_schedule", "_expired"));
        actions.add(PutVarAction.makeInt("_schedule", INT.compile(" _time + _interval "), "_time"));
        actions.add(AddDelayedSpellAction.make("_schedule", OWNER_INTERNAL, "apply", INT.reference("_interval"), STRING.reference("_loop_uuid"), Map.of(), List.of("_time", SPELL_SLOT.name)));
        actions.add(ActivateAction.make(ACTIVE_INTERNAL, "_started"));
        actions.add(ActivateAction.make(ACTIVE_INTERNAL, "_renewal"));
        actions.add(DeactivateAction.make("_cast", "_renewal"));
        actions.add(DeactivateAction.make("_renewal", "_started"));
        return actions;
    }

    protected List<CtxVar<?>> renewDefaults()
    {
        List<CtxVar<?>> parameters = new LinkedList<>();
        parameters.add(new CtxVar<>(INT, "_interval", 20));
        parameters.add(new CtxVar<>(BOOLEAN, "_burn_mana", false));
        // mana_cost is burned per this many ticks; spells map their mana_interval parameter onto it so the tooltip shows the real rate
        parameters.add(new CtxVar<>(INT, "_mana_interval", 100));
        parameters.add(new CtxVar<>(INT, "_duration", -1));
        // only the start value: on a renewal it is mapped in (see the default variables)
        parameters.add(new CtxVar<>(INT, "_time", 0));
        return parameters;
    }

    // ----- casting -----

    protected List<CtxVar<?>> startCastDefaults()
    {
        List<CtxVar<?>> parameters = new LinkedList<>();
        parameters.add(new CtxVar<>(INT, CAST_TIME_INTERNAL, 20));
        // movement speed while casting, as a total multiplier: -0.5 = half speed, 0 = unchanged
        parameters.add(new CtxVar<>(DOUBLE, "_cast_speed", 0D));
        // the spell's own data to carry along, see CAST_DATA_INTERNAL
        parameters.add(new CtxVar<>(TAG, CAST_DATA_INTERNAL, new CompoundTag()));
        // played on start (held while casting) and when the cast is interrupted or finished early
        parameters.add(new CtxVar<>(STRING, "_cast_animation", PlayerAnimations.CAST_RAISE.toString()));
        parameters.add(new CtxVar<>(STRING, "_cast_animation_1p", PlayerAnimations.CAST_RAISE_1P.toString()));
        parameters.add(new CtxVar<>(STRING, "_end_animation", PlayerAnimations.CAST_LOWER.toString()));
        parameters.add(new CtxVar<>(STRING, "_end_animation_1p", PlayerAnimations.CAST_LOWER_1P.toString()));
        return parameters;
    }

    /** the cast's delayed spell, one per spell slot */
    protected static DynamicCtxVar<String> castUuid()
    {
        return STRING.compile(" uuid_from_string('cast' + " + SPELL_SLOT + ") ");
    }

    /** the movement speed modifier while casting, one per spell slot */
    protected static DynamicCtxVar<String> castModifier()
    {
        return STRING.compile(" '" + SpellsAndShields.MOD_ID + ":casting_' + " + SPELL_SLOT + " ");
    }

    /** the end animation stored in _cast_data by start_cast, or cast_lower if there is none (eg. on unequip) */
    protected static DynamicCtxVar<String> castEndAnimation(String key, ResourceLocation fallback)
    {
        return STRING.compile(" nbt_contains(" + CAST_DATA_INTERNAL + ", '" + key + "') ? get_nbt_string(" + CAST_DATA_INTERNAL + ", '" + key + "') : '" + fallback + "' ");
    }

    protected static PlayAnimationAction playCastEndAnimation()
    {
        return PlayAnimationAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, castEndAnimation(CAST_DATA_END_ANIMATION, PlayerAnimations.CAST_LOWER), castEndAnimation(CAST_DATA_END_ANIMATION_1P, PlayerAnimations.CAST_LOWER_1P));
    }

    protected static DynamicCtxVar<String> castSpeedAttribute()
    {
        return STRING.immediate(BuiltInRegistries.ATTRIBUTE.getKey(Attributes.MOVEMENT_SPEED.value()).toString());
    }

    /**
     * Call on cast, after paying: starts casting for {@code _cast_time} ticks. Locks every spell slot for the cast time
     * (lock_slots: a counter next to the cooldown, shown as a lock; end_cast lifts it, cooldowns are not touched),
     * applies the {@code _cast_speed} modifier, raises the hands and adds the cast's delayed spell on {@code _owner}.
     * <p>
     * Every way the cast ends goes through "cast": the cast time running out, or {@link #interruptCast()} /
     * {@link #finishCast()}, which remove the delayed spell forcing its activation ({@code delay_forced}). So "cast"
     * runs exactly once per cast: call {@link #endCast()} there first, it cleans up and leaves the activation on only
     * if the cast time really ran out - the spell's effect follows. "interrupted" comes if the player takes damage
     * (call {@link #interruptCast()} there). Both are delayed runs: use {@code holder}, not {@code owner}.
     * {@code _cast_time}, {@code spell_slot} and {@code _cast_data} are carried over.
     * <p>
     * {@code _cast_data} is a tag the spell can pack its own variables into before (pack_tag) and unpack in the
     * later runs (unpack_tag). start_cast adds the end animation to it and hands it back.
     * {@code _cast_animation}/{@code _end_animation} (+ _1p) replace the default raise/lower animations.
     */
    protected List<SpellAction> startCast()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(PutVarAction.makeTag(ACTIVE_INTERNAL, TAG.compile(" put_nbt_string(put_nbt_string(" + CAST_DATA_INTERNAL + ", '" + CAST_DATA_END_ANIMATION + "', _end_animation), '" + CAST_DATA_END_ANIMATION_1P + "', _end_animation_1p) "), CAST_DATA_INTERNAL));
        actions.add(LockSlotsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, INT.reference(CAST_TIME_INTERNAL)));
        // removed first so a modifier left over can't make adding it fail
        actions.add(RemoveAttributeModifierAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, castSpeedAttribute(), castModifier()));
        actions.add(AddAttributeModifierAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, castSpeedAttribute(), castModifier(), DOUBLE.reference("_cast_speed"), STRING.immediate(SpellsUtil.operationToString(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL))));
        actions.add(AddDelayedSpellAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, CAST_FINISHED, INT.reference(CAST_TIME_INTERNAL), castUuid(), Map.of(LIVING_DAMAGE_POST_VICTIM.event, CAST_INTERRUPTED), List.of(CAST_TIME_INTERNAL, SPELL_SLOT.name, CAST_DATA_INTERNAL)));
        actions.add(PlayAnimationAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, STRING.reference("_cast_animation"), STRING.reference("_cast_animation_1p")));
        return actions;
    }

    /**
     * Call first on "cast", mapping the holder onto {@code _owner}: lifts the slot lock and removes the speed modifier. Then leaves {@code _active} on only if the cast time really
     * ran out - not if the cast was ended early by {@link #interruptCast()} / {@link #finishCast()} - so the spell's
     * own effect and animation following it only run on a full cast.
     */
    protected List<SpellAction> endCast()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(UnlockSlotsAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL));
        actions.add(RemoveAttributeModifierAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, castSpeedAttribute(), castModifier()));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, ACTIVE_INTERNAL, BOOLEAN.compile(" !" + DELAY_FORCED + " "), FALSE, TRUE));
        return actions;
    }

    /**
     * Call on "interrupted" (damage while casting, holder mapped onto {@code _owner}) - and on unequip, with the
     * owner. Leaves {@code _active} on only if a cast was really interrupted: there is a cast going on in this slot,
     * and the damage was above 0 (or {@code _interrupt_on_zero_damage}). Then it stops the cast - forcing "cast", where
     * {@link #endCast()} lifts the slot lock and removes the speed modifier - and plays the end animation from
     * {@code _cast_data} (cast_lower without it, eg. on unequip). Costs are not refunded.
     */
    protected List<SpellAction> interruptCast()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(CheckHasDelayedSpellAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, castUuid()));
        // no damage amount (eg. unequip): the formula yields nothing and _active stays on
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, ACTIVE_INTERNAL, BOOLEAN.compile(" _interrupt_on_zero_damage || _damage_amount > 0.0 "), FALSE, TRUE));
        actions.add(RemoveDelayedSpellAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, castUuid(), TRUE));
        actions.add(playCastEndAnimation());
        return actions;
    }

    /**
     * Ends a cast early, successfully, from any run (eg. a projectile hit: capture {@code spell_slot} and
     * {@code _cast_data} on the projectile). Leaves {@code _active} on only if there is a cast going on in this slot.
     * Then it stops the cast - forcing "cast", see {@link #interruptCast()} - and plays the end animation. No damage
     * check, unlike {@link #interruptCast()}.
     */
    protected List<SpellAction> finishCast()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(CheckHasDelayedSpellAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, castUuid()));
        actions.add(RemoveDelayedSpellAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, castUuid(), TRUE));
        actions.add(playCastEndAnimation());
        return actions;
    }

    // ----- targets -----

    /**
     * Removes all players from {@code _targets} if pvp is disabled (see the pvp config).
     */
    protected List<SpellAction> filterPvpTargets()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_no_pvp", BOOLEAN.compile(" !c_pvp "), TRUE, FALSE));
        actions.add(FilterPlayerTargetsAction.make("_no_pvp", "", "_targets", TRUE));
        return actions;
    }

    /**
     * Removes from {@code _targets} everything {@code _source} must not harm because of its scoreboard team, like
     * vanilla friendly fire: if the source's team has friendly fire turned off, its allies are removed - teammates,
     * tamed animals of the source or its teammates, and the source itself. A source without a team can harm everyone.
     */
    protected List<SpellAction> filterTeamTargets()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.addAll(teamFilter(ACTIVE_INTERNAL));
        return actions;
    }

    /**
     * {@link #filterPvpTargets()} and {@link #filterTeamTargets()} in one: removes every target {@code _source} must
     * not harm, by the pvp config or by friendly fire.
     */
    protected List<SpellAction> filterProtectedTargets()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.addAll(filterPvpTargets());
        actions.addAll(teamFilter(ACTIVE_INTERNAL));
        return actions;
    }

    protected static List<SpellAction> teamFilter(String activation)
    {
        List<SpellAction> actions = new LinkedList<>();
        // no team: _allow_friendly_fire stays unset, the formula yields nothing and _protect_allies stays off
        actions.add(GetTeamAction.make(activation, "_source", "", "", "_allow_friendly_fire", "", "", "", ""));
        actions.add(BooleanActivationAction.make(activation, "_protect_allies", BOOLEAN.compile(" !_allow_friendly_fire "), TRUE, FALSE));
        // allied with the source: teammates, their tamed animals and the source itself
        actions.add(FilterAlliedTargetsAction.make("_protect_allies", "", "_targets", TRUE, "_source"));
        return actions;
    }

    // ----- items -----

    /**
     * Turns the {@code _item} into {@code _remainder} (eg. a water bucket into a bucket), keeping its amount and
     * damage - unless item costs are disabled or the {@code _owner} is in creative mode.
     */
    protected List<SpellAction> consumeItemWithRemainder()
    {
        List<SpellAction> actions = new LinkedList<>();
        actions.add(GetIsCreativeAction.make(ACTIVE_INTERNAL, OWNER_INTERNAL, "_is_creative"));
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_consume", BOOLEAN.compile(" c_item_costs && !_is_creative "), TRUE, FALSE));
        actions.add(GetItemAttributesAction.make("_consume", "_item", "", "_amount", "_damage", ""));
        actions.add(OverrideItemAction.make("_consume", "_item", INT.reference("_amount"), INT.reference("_damage"), TAG.immediate(new CompoundTag()), STRING.reference("_remainder")));
        return actions;
    }

    /**
     * Reads the potion of a potion item ({@code _item_tag}, eg. from get_item_attributes) into {@code _potion} (its id,
     * "" if none) and its display color into {@code _color} (vec3, 0-1 per channel): the item's own
     * {@code custom_color} if it has one, else the potion's entry in {@code _potion_colors} (id -> hex string), else
     * {@code _default_color} (hex string).
     * Every step only overwrites when its lookup has a value (formulas yield nothing for a missing nbt key), so no
     * branching is needed.
     */
    protected List<SpellAction> potionColor()
    {
        String contents = " get_nbt_tag(get_nbt_tag(_item_tag, 'components'), 'minecraft:potion_contents') ";
        // custom_color is an RGB int; normalized to 0..0xFFFFFF in case it carries alpha bits (negative int)
        String rgb = " ((_custom_color % 16777216) + 16777216) % 16777216 ";

        List<SpellAction> actions = new LinkedList<>();
        actions.add(PutVarAction.makeString(ACTIVE_INTERNAL, "", "_potion"));
        actions.add(PutVarAction.makeString(ACTIVE_INTERNAL, STRING.compile(" get_nbt_string(" + contents + ", 'potion') "), "_potion"));
        actions.add(PutVarAction.makeVec3(ACTIVE_INTERNAL, VEC3.compile(" hex_to_vec3(_default_color) "), "_color"));
        actions.add(PutVarAction.makeVec3(ACTIVE_INTERNAL, VEC3.compile(" hex_to_vec3(get_nbt_string(_potion_colors, _potion)) "), "_color"));
        // only activated if the item has potion contents at all, and only true if they have a custom color
        actions.add(BooleanActivationAction.make(ACTIVE_INTERNAL, "_has_custom_color", BOOLEAN.compile(" nbt_contains(" + contents + ", 'custom_color') "), TRUE, FALSE));
        actions.add(PutVarAction.makeInt("_has_custom_color", INT.compile(" get_nbt_int(" + contents + ", 'custom_color') "), "_custom_color"));
        actions.add(PutVarAction.makeInt("_has_custom_color", INT.compile(rgb), "_custom_color"));
        actions.add(PutVarAction.makeVec3("_has_custom_color", VEC3.compile(" vec3(to_double(_custom_color / 65536) / 255.0, to_double((_custom_color / 256) % 256) / 255.0, to_double(_custom_color % 256) / 255.0) "), "_color"));
        return actions;
    }

    protected List<CtxVar<?>> potionColorDefaults()
    {
        // generated from the potion registry, so the colors match the game's - datapacks can add/override entries
        CompoundTag colors = new CompoundTag();
        BuiltInRegistries.POTION.holders().forEach(holder -> colors.putString(holder.key().location().toString(), toHex(PotionContents.getColor(holder))));

        List<CtxVar<?>> parameters = new LinkedList<>();
        parameters.add(new CtxVar<>(TAG, "_potion_colors", colors));
        parameters.add(new CtxVar<>(STRING, "_default_color", toHex(PotionContents.getColor(List.of()))));
        return parameters;
    }

    protected static String toHex(int color)
    {
        return "%06X".formatted(color & 0xFFFFFF);
    }

    public String getName()
    {
        return "Spells & Shields Spell Function Files";
    }
}
