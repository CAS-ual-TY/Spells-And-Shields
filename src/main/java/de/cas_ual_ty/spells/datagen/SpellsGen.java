package de.cas_ual_ty.spells.datagen;

import com.google.common.collect.ImmutableList;
import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.SpellsUtil;
import de.cas_ual_ty.spells.registers.BuiltInRegisters;
import de.cas_ual_ty.spells.registers.CtxVarTypes;
import de.cas_ual_ty.spells.registers.PlayerAnimations;
import de.cas_ual_ty.spells.registers.SpellFunctions;
import de.cas_ual_ty.spells.registers.Spells;
import de.cas_ual_ty.spells.spell.Spell;
import de.cas_ual_ty.spells.spell.SpellFunction;
import de.cas_ual_ty.spells.spell.action.SpellAction;
import de.cas_ual_ty.spells.spell.action.ai.SetMobTargetAction;
import de.cas_ual_ty.spells.spell.action.animation.PlayAnimationAction;
import de.cas_ual_ty.spells.spell.action.attribute.AddAttributeModifierAction;
import de.cas_ual_ty.spells.spell.action.attribute.RemoveAttributeModifierAction;
import de.cas_ual_ty.spells.spell.action.control.*;
import de.cas_ual_ty.spells.spell.action.cooldown.HasCooldownAction;
import de.cas_ual_ty.spells.spell.action.cooldown.SetCooldownAction;
import de.cas_ual_ty.spells.spell.action.delayed.AddDelayedSpellAction;
import de.cas_ual_ty.spells.spell.action.delayed.CheckHasDelayedSpellAction;
import de.cas_ual_ty.spells.spell.action.delayed.RemoveDelayedSpellAction;
import de.cas_ual_ty.spells.spell.action.effect.*;
import de.cas_ual_ty.spells.spell.action.entity.*;
import de.cas_ual_ty.spells.spell.action.function.CallFunctionAction;
import de.cas_ual_ty.spells.client.particle.CustomParticleAttachMode;
import de.cas_ual_ty.spells.spell.action.fx.*;
import de.cas_ual_ty.spells.spell.action.item.*;
import de.cas_ual_ty.spells.spell.action.level.*;
import de.cas_ual_ty.spells.spell.action.mana.BurnManaAction;
import de.cas_ual_ty.spells.spell.action.mana.GetManaAction;
import de.cas_ual_ty.spells.spell.action.mana.ReplenishManaAction;
import de.cas_ual_ty.spells.spell.action.progress.AddProgressAction;
import de.cas_ual_ty.spells.spell.action.mana.TryBurnManaAction;
import de.cas_ual_ty.spells.spell.action.target.*;
import de.cas_ual_ty.spells.spell.action.variable.PutVarAction;
import de.cas_ual_ty.spells.spell.icon.*;
import de.cas_ual_ty.spells.spell.variable.CtxVar;
import de.cas_ual_ty.spells.spell.variable.CtxVarType;
import de.cas_ual_ty.spells.spell.variable.DynamicCtxVar;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static de.cas_ual_ty.spells.datagen.SpellFunctionsGen.*;

import static de.cas_ual_ty.spells.spell.context.BuiltinEvents.*;
import static de.cas_ual_ty.spells.spell.context.BuiltinTargetGroups.*;
import static de.cas_ual_ty.spells.spell.context.BuiltinVariables.*;

public class SpellsGen
{
    public static final ResourceLocation PERMANENT_ICON_RL = ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "textures/spell/overlay/permanent.png");
    public static final ResourceLocation TEMPORARY_ICON_RL = ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "textures/spell/overlay/temporary.png");
    public static final ResourceLocation TOGGLE_ICON_RL = ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "textures/spell/overlay/toggle.png");
    
    public static final String KEY_HAND_ITEM_REQUIREMENT_TITLE = "spell.generic.title.item_requirement.hand";
    public static final String KEY_HAND_ITEM_COST_TITLE = "spell.generic.title.item_cost.hand";
    public static final String KEY_MAINHAND_ITEM_COST_TITLE = "spell.generic.title.item_cost.mainhand";
    public static final String KEY_OFFHAND_ITEM_COST_TITLE = "spell.generic.title.item_cost.offhand";
    public static final String KEY_INVENTORY_ITEM_COST_TITLE = "spell.generic.title.item_cost.inventory";
    public static final String KEY_ITEM_COST = "spell.generic.item_cost";
    public static final String KEY_ITEM_COST_SINGLE = "spell.generic.item_cost.single";
    public static final String KEY_ITEM_COST_TEXT = "spell.generic.item_cost.text";
    
    protected static final DecimalFormat ATTRIBUTE_MODIFIER_FORMAT = new DecimalFormat("#.##");

    protected String modId;
    protected final BootstrapContext<Spell> context;
    protected final HolderGetter<SpellFunction> spellFunctionGetter;
    
    public static final CtxVarType<Integer> INT = CtxVarTypes.INT.get();
    public static final CtxVarType<Double> DOUBLE = CtxVarTypes.DOUBLE.get();
    public static final CtxVarType<Vec3> VEC3 = CtxVarTypes.VEC3.get();
    public static final CtxVarType<Boolean> BOOLEAN = CtxVarTypes.BOOLEAN.get();
    public static final CtxVarType<CompoundTag> TAG = CtxVarTypes.TAG.get();
    public static final CtxVarType<String> STRING = CtxVarTypes.STRING.get();
    
    public final DynamicCtxVar<Integer> ZERO = INT.immediate(0);
    public final DynamicCtxVar<Integer> ONE = INT.immediate(1);
    public final DynamicCtxVar<Double> ZERO_D = DOUBLE.immediate(0D);
    public final DynamicCtxVar<Double> ONE_D = DOUBLE.immediate(1D);
    public final DynamicCtxVar<Boolean> TRUE = BOOLEAN.immediate(true);
    public final DynamicCtxVar<Boolean> FALSE = BOOLEAN.immediate(false);
    public final DynamicCtxVar<Vec3> ZERO_VEC3 = VEC3.immediate(Vec3.ZERO);
    public final DynamicCtxVar<CompoundTag> EMPTY_TAG = TAG.immediate(new CompoundTag());
    
    public SpellsGen(String modId, BootstrapContext<Spell> context)
    {
        this.modId = modId;
        this.context = context;
        this.spellFunctionGetter = context.lookup(SpellFunctions.REGISTRY_KEY);

        addSpells();
    }

    /**
     * Looks up one of {@code SpellFunctionsGen}'s registered functions (eg. {@link SpellFunctions#HAS_MANA_COST}).
     */
    public Holder<SpellFunction> getFunction(ResourceLocation key)
    {
        return spellFunctionGetter.getOrThrow(ResourceKey.create(SpellFunctions.REGISTRY_KEY, key));
    }

    /** on while a toggle's "apply" runs, see {@link #toggleHasCooldown()}/{@link #addToggleCooldownEnd(Spell)} */
    public static final String TOGGLE_RAN_OUT = "ran_out";

    /**
     * For toggles, right after the toggle call on "active": the cooldown only blocks turning on (turning off always
     * works). Works on "apply" - on in this run only if this cast turns it on - and only runs on a cast ("active"), so
     * renewals of the running loop are never affected. The cooldown itself starts when the toggle turns off, see
     * {@link #addToggleCooldownEnd(Spell)}.
     */
    public SpellAction toggleHasCooldown()
    {
        return CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of("apply", ACTIVE_INTERNAL), Map.of(), Map.of());
    }

    /**
     * For toggles, anywhere before the renew call on "apply": marks the run. Renew deactivates "apply" if the mana ran
     * out, so the mark only stays on (see {@link #addToggleCooldownEnd(Spell)}) if the loop stopped.
     */
    public SpellAction toggleRanOutMark()
    {
        return ActivateAction.make("apply", TOGGLE_RAN_OUT);
    }

    /**
     * For toggles, at the end (after the renew call): starts the cooldown when the toggle turns off - by a cast (not
     * by unequipping: the slot is being emptied) or because the mana ran out (a renewal run; it has the spell slot as
     * renew carries it over). Needs the "player" group (owner on a cast, holder on "apply").
     */
    public Spell addToggleCooldownEnd(Spell spell)
    {
        spell.addAction(DeactivateAction.make("apply", TOGGLE_RAN_OUT))
                // a cast that can't pay for the first apply never turned on: no cooldown for that
                .addAction(DeactivateAction.make(ACTIVE, TOGGLE_RAN_OUT))
                .addAction(CallFunctionAction.make(TOGGLE_RAN_OUT, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(TOGGLE_RAN_OUT, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("remove", ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)));
        return spell;
    }

    public SpellAction checkManaCosts()
    {
        return CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of());
    }

    public SpellAction checkManaItemCosts(Item item)
    {
        return CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_ITEM_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of(), itemCostOverride(item));
    }

    public SpellAction checkManaItemCooldownCosts(Item item)
    {
        return CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_ITEM_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of(), itemCostOverride(item));
    }

    /**
     * A {@code call_function} {@code parameters} override supplying {@code has_item_cost}/{@code consume_item_cost}'s
     * required {@code item}/{@code item_amount}/{@code must_be_in_hand} - all three are mandatory (the underlying
     * actions silently no-op, including skipping the deactivate-on-insufficient check, if any of them is left
     * unset), unlike {@code item_tag} which is safe to just omit for the common no-tag case.
     */
    public List<CtxVar<?>> itemCostOverride(Item item)
    {
        return itemCostOverride(item, 1);
    }

    // ----- FX library: calls of the fx_* spell functions (SpellFunctionsGen), so every spell shares one consistent look -----

    // shared by all ender spells (teleports, ender army) so they look alike - other spells define their colors inline: [from, to] hex pair, every particle picks a random shade in between
    public static final String[] FX_ENDER = {"6A0DAD", "D58CFF"};

    /**
     * Color formula picking a random shade between both colors of the pair, per particle (needs a "shade" init var).
     */
    public static String fxColor(String[] colors)
    {
        return "hex_to_vec3('" + colors[0] + "') + (hex_to_vec3('" + colors[1] + "') - hex_to_vec3('" + colors[0] + "')) * shade";
    }

    public static String fxHex(int rgb)
    {
        return String.format("%06X", rgb & 0xFFFFFF);
    }

    /** Two shades of a single color (eg. a potion effect's color): the color itself and a lighter version of it. */
    public static String[] fxColorOf(int rgb)
    {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int light = ((r + (255 - r) / 2) << 16) | ((g + (255 - g) / 2) << 8) | (b + (255 - b) / 2);
        return new String[] {fxHex(rgb), fxHex(light)};
    }

    /**
     * Calls one of the fx_* spell functions (see {@link SpellFunctionsGen}) on {@code activation}, putting the
     * particles on {@code target}.
     */
    public CallFunctionAction fxCall(ResourceLocation function, Object activation, Object target, String[] colors, int count, int lifetime, CtxVar<?>... extraParameters)
    {
        List<CtxVar<?>> parameters = new LinkedList<>();
        parameters.add(new CtxVar<>(STRING, FX_COLOR_FROM, colors[0]));
        parameters.add(new CtxVar<>(STRING, FX_COLOR_TO, colors[1]));
        parameters.add(new CtxVar<>(INT, FX_COUNT, count));
        parameters.add(new CtxVar<>(INT, FX_LIFETIME, lifetime));
        parameters.addAll(List.of(extraParameters));
        return CallFunctionAction.make(activation, getFunction(function), Map.of(activation.toString(), ACTIVE_INTERNAL), Map.of(), Map.of(target.toString(), FX_TARGET), parameters);
    }

    /** One-shot burst flying outward in random directions; {@code gravity} > 0 makes the particles fall, < 0 rise. */
    public CallFunctionAction fxBurst(Object activation, Object target, String[] colors, int count, double speed, double yOffset, int lifetime, double gravity)
    {
        return fxCall(SpellFunctions.FX_BURST, activation, target, colors, count, lifetime, new CtxVar<>(DOUBLE, FX_SPEED, speed), new CtxVar<>(DOUBLE, FX_Y_OFFSET, yOffset), new CtxVar<>(DOUBLE, FX_GRAVITY, gravity));
    }

    /** One-shot ring expanding flat across the ground. */
    public CallFunctionAction fxShockwave(Object activation, Object target, String[] colors, int count, double speed, int lifetime)
    {
        return fxCall(SpellFunctions.FX_SHOCKWAVE, activation, target, colors, count, lifetime, new CtxVar<>(DOUBLE, FX_SPEED, speed));
    }

    /** One-shot implosion: particles get pulled from a sphere into the target. */
    public CallFunctionAction fxImplode(Object activation, Object target, String[] colors, int count, double radius, double yOffset, int lifetime)
    {
        return fxCall(SpellFunctions.FX_IMPLODE, activation, target, colors, count, lifetime, new CtxVar<>(DOUBLE, FX_RADIUS, radius), new CtxVar<>(DOUBLE, FX_Y_OFFSET, yOffset));
    }

    /** {@link #fxImplode} with its own attach modes, eg. relative position to follow the target entity while it moves. */
    public CallFunctionAction fxImplode(Object activation, Object target, String[] colors, int count, double radius, double yOffset, int lifetime, CustomParticleAttachMode positionAttachMode, CustomParticleAttachMode rotationAttachMode)
    {
        return fxCall(SpellFunctions.FX_IMPLODE, activation, target, colors, count, lifetime, new CtxVar<>(DOUBLE, FX_RADIUS, radius), new CtxVar<>(DOUBLE, FX_Y_OFFSET, yOffset), fxPositionAttachMode(positionAttachMode), fxRotationAttachMode(rotationAttachMode));
    }

    /** Overrides an fx function's default position attach mode, see {@link SpellFunctionsGen#FX_POSITION_ATTACH_MODE}. */
    public static CtxVar<String> fxPositionAttachMode(CustomParticleAttachMode mode)
    {
        return new CtxVar<>(STRING, FX_POSITION_ATTACH_MODE, mode.getSerializedName());
    }

    /** Overrides an fx function's default rotation attach mode, see {@link SpellFunctionsGen#FX_ROTATION_ATTACH_MODE}. */
    public static CtxVar<String> fxRotationAttachMode(CustomParticleAttachMode mode)
    {
        return new CtxVar<>(STRING, FX_ROTATION_ATTACH_MODE, mode.getSerializedName());
    }

    /** Plays a third person + first person animation pair (see {@link PlayerAnimations}) on the target. */
    public PlayAnimationAction playAnimation(Object activation, Object target, ResourceLocation thirdPerson, ResourceLocation firstPerson)
    {
        return PlayAnimationAction.make(activation, target, STRING.immediate(thirdPerson.toString()), STRING.immediate(firstPerson.toString()));
    }

    /**
     * For spells cast in quick succession: casts within a short time alternate between the main and the off hand.
     * {@code key} names the alternation, spells sharing one alternate with each other.
     */
    public CallFunctionAction alternateHandAnimation(Object activation, Object target, String key, ResourceLocation main, ResourceLocation off, ResourceLocation main1p, ResourceLocation off1p)
    {
        return CallFunctionAction.make(activation, getFunction(SpellFunctions.ALTERNATE_HAND_ANIMATION), Map.of(activation.toString(), ACTIVE_INTERNAL), Map.of(), Map.of(target.toString(), OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_animation", main.toString()), new CtxVar<>(STRING, "_animation_1p", main1p.toString()), new CtxVar<>(STRING, "_animation_off", off.toString()), new CtxVar<>(STRING, "_animation_1p_off", off1p.toString()), new CtxVar<>(STRING, "_animation_key", key)));
    }

    public CallFunctionAction alternateStab(Object activation, Object target)
    {
        return alternateHandAnimation(activation, target, "_animation_stab", PlayerAnimations.STAB, PlayerAnimations.STAB_OFF, PlayerAnimations.STAB_1P, PlayerAnimations.STAB_1P_OFF);
    }

    public CallFunctionAction alternateThrow(Object activation, Object target)
    {
        return alternateHandAnimation(activation, target, "_animation_throw", PlayerAnimations.THROW, PlayerAnimations.THROW_OFF, PlayerAnimations.THROW_1P, PlayerAnimations.THROW_1P_OFF);
    }

    /** Continuous stream behind a projectile, {@code perTick} particles per tick; {@code rise} > 0 floats up, < 0 sinks. {@code gravity} > 0 makes them sag increasingly (droplets). */
    public CallFunctionAction fxTrail(Object activation, Object projectile, String[] colors, int perTick, int lifetime, double drift, double rise, double gravity)
    {
        return fxCall(SpellFunctions.FX_TRAIL, activation, projectile, colors, perTick, lifetime, new CtxVar<>(DOUBLE, FX_DRIFT, drift), new CtxVar<>(DOUBLE, FX_RISE, rise), new CtxVar<>(DOUBLE, FX_GRAVITY, gravity));
    }

    /** One-shot spiral column rising around the target. */
    public CallFunctionAction fxHelix(Object activation, Object target, String[] colors, int count, double radius, int lifetime)
    {
        return fxCall(SpellFunctions.FX_HELIX, activation, target, colors, count, lifetime, new CtxVar<>(DOUBLE, FX_RADIUS, radius));
    }

    /** {@link #fxHelix} with its own attach modes, eg. relative position to follow the target entity while it moves. */
    public CallFunctionAction fxHelix(Object activation, Object target, String[] colors, int count, double radius, int lifetime, CustomParticleAttachMode positionAttachMode, CustomParticleAttachMode rotationAttachMode)
    {
        return fxCall(SpellFunctions.FX_HELIX, activation, target, colors, count, lifetime, new CtxVar<>(DOUBLE, FX_RADIUS, radius), fxPositionAttachMode(positionAttachMode), fxRotationAttachMode(rotationAttachMode));
    }

    /** Glowing ball circling a projectile for its whole flight. */
    public CallFunctionAction fxCore(Object activation, Object projectile, String[] colors, int count, double radius, int lifetime)
    {
        return fxCall(SpellFunctions.FX_CORE, activation, projectile, colors, count, lifetime, new CtxVar<>(DOUBLE, FX_RADIUS, radius));
    }

    /** One-shot sparkles rising around an entity, following it. */
    public CallFunctionAction fxAura(Object activation, Object target, String[] colors, int count, double radius, int lifetime)
    {
        return fxCall(SpellFunctions.FX_AURA, activation, target, colors, count, lifetime, new CtxVar<>(DOUBLE, FX_RADIUS, radius));
    }

    /** A tag whose keys are the ids of the given items - the "_accepted_items" of find_hand_item. */
    public CompoundTag acceptedItems(Item... items)
    {
        CompoundTag tag = new CompoundTag();
        for(Item item : items)
        {
            tag.putBoolean(BuiltInRegistries.ITEM.getKey(item).toString(), true);
        }
        return tag;
    }

    public List<CtxVar<?>> itemCostOverride(Item item, int amount)
    {
        return List.of(
                new CtxVar<>(STRING, SpellFunctionsGen.ITEM, BuiltInRegistries.ITEM.getKey(item).toString()),
                new CtxVar<>(INT, SpellFunctionsGen.ITEM_AMOUNT, amount),
                new CtxVar<>(BOOLEAN, SpellFunctionsGen.MUST_BE_IN_HAND, true)
        );
    }
    
    public void dummy(ResourceLocation rl)
    {
        dummy(rl, Spells.key(rl), Spells.descKey(rl));
    }
    
    public void dummy(ResourceLocation rl, String key, String descKey)
    {
        dummy(rl, key, descKey, DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(modId, "textures/spell/" + rl.getPath() + ".png")));
    }
    
    public void dummy(ResourceLocation rl, String key, String descKey, SpellIcon icon)
    {
        markDebug(rl);
        addSpell(rl, new Spell(icon, Component.translatable(key))
                .addTooltip(Component.translatable(descKey))
                .addTooltip(Component.literal("In Development").withStyle(ChatFormatting.RED).withStyle(ChatFormatting.ITALIC))
        );
    }
    
    public void addSpell(String key, Spell spell)
    {
        addSpell(ResourceLocation.fromNamespaceAndPath(modId, key), spell);
    }
    
    public static final String KEY_TOOLTIP_MANA_PER = SpellsAndShields.MOD_ID + ".tooltip.mana_per";
    public static final String KEY_TOOLTIP_DURATION = SpellsAndShields.MOD_ID + ".tooltip.duration";
    public static final String KEY_TOOLTIP_COOLDOWN = SpellsAndShields.MOD_ID + ".tooltip.cooldown";
    public static final String KEY_TOOLTIP_CAST_TIME = SpellsAndShields.MOD_ID + ".tooltip.cast_time";
    public static final String KEY_TOOLTIP_PERMANENT = SpellsAndShields.MOD_ID + ".tooltip.permanent";
    public static final String KEY_TOOLTIP_PASSIVE = SpellsAndShields.MOD_ID + ".tooltip.passive";

    // parameters the standard tooltip header reads (all in ticks)
    public static final String PARAM_DURATION = "duration";
    public static final String PARAM_COOLDOWN = "cooldown";
    public static final int DEFAULT_COOLDOWN = 0;
    public static final String PARAM_MANA_INTERVAL = "mana_interval";
    public static final int DEFAULT_MANA_INTERVAL = 100;

    /**
     * Decides the standard first tooltip lines of built-in spells (see {@link #makeTooltipHeader}). Datagen only -
     * spells themselves know nothing about kinds, it is all plain tooltip text with placeholders.
     */
    public enum SpellKind
    {
        /** cast: key bind, mana per cast, cooldown (if a "cooldown" parameter exists) */
        ACTIVE,
        /** cast, lasts a while: like ACTIVE plus the "duration" parameter */
        TEMPORARY,
        /** cast to turn on/off: key bind, mana per "mana_interval", cooldown (if a "cooldown" parameter exists) */
        TOGGLE,
        /** works while equipped: "Active while equipped" label */
        PERMANENT,
        /** reacts to events: "Passive" label, mana per trigger if it has a mana cost */
        PASSIVE,
        /** no header at all */
        NONE
    }

    /**
     * Kind from the spell's events: castable = {@link SpellKind#ACTIVE}, works on equip = {@link SpellKind#PERMANENT},
     * no events at all = {@link SpellKind#NONE}, anything else = {@link SpellKind#PASSIVE}.
     */
    public void addSpell(ResourceLocation key, Spell spell)
    {
        SpellKind kind;
        if(spell.getEvents().containsKey(ACTIVE.toString()))
        {
            kind = SpellKind.ACTIVE;
        }
        else if(spell.getEvents().containsKey(ON_EQUIP.toString()))
        {
            kind = SpellKind.PERMANENT;
        }
        else if(spell.getEvents().isEmpty())
        {
            kind = SpellKind.NONE;
        }
        else
        {
            kind = SpellKind.PASSIVE;
        }
        addSpell(key, spell, kind);
    }

    public void addSpell(String key, Spell spell, SpellKind kind)
    {
        addSpell(ResourceLocation.fromNamespaceAndPath(modId, key), spell, kind);
    }

    public void addSpell(ResourceLocation key, Spell spell, SpellKind kind)
    {
        // every castable spell has a cooldown, 0 by default (see the cooldown cost functions); debug spells excluded
        boolean castable = kind == SpellKind.ACTIVE || kind == SpellKind.TEMPORARY || kind == SpellKind.TOGGLE;
        if(castable && !debugSpells.contains(key) && !hasParameter(spell, PARAM_COOLDOWN))
        {
            spell.addParameter(INT, PARAM_COOLDOWN, DEFAULT_COOLDOWN);
        }
        // every spell cast by key checks silence and the slot lock first (Java doesn't, spells may choose to ignore them)
        String activeActivation = spell.getEvents().get(ACTIVE.toString());
        if(activeActivation != null && !ownCastCheckSpells.contains(key))
        {
            spell.getSpellActions().add(0, CallFunctionAction.make(activeActivation, getFunction(SpellFunctions.CHECK_CAN_CAST), Map.of(activeActivation, ACTIVE_INTERNAL), Map.of(), Map.of()));
        }
        spell.getTooltip().addAll(0, makeTooltipHeader(spell, kind));
        if(debugSpells.contains(key))
        {
            spell.getTooltip().add(0, Component.literal("DEBUG").withStyle(ChatFormatting.RED));
        }
        if(tutorialSpells.containsKey(key))
        {
            spell.getTooltip().add(0, Component.literal("TUTORIAL " + tutorialSpells.get(key)).withStyle(ChatFormatting.AQUA));
        }
        context.register(ResourceKey.create(Spells.REGISTRY_KEY, key), spell);
    }

    /**
     * Spells for testing/development only. Their tooltip starts with a red "DEBUG" line. Call before {@link #addSpell}.
     */
    protected final Set<ResourceLocation> debugSpells = new HashSet<>();

    /**
     * Castable spells that call check_can_cast themselves (eg. to allow a second cast while casting). Call before {@link #addSpell}.
     */
    protected final Set<ResourceLocation> ownCastCheckSpells = new HashSet<>();

    public void markOwnCastCheck(ResourceLocation key)
    {
        ownCastCheckSpells.add(key);
    }

    public static ListTag floatList(float... values)
    {
        ListTag list = new ListTag();
        for(float value : values)
        {
            list.add(FloatTag.valueOf(value));
        }
        return list;
    }

    public void markDebug(ResourceLocation key)
    {
        debugSpells.add(key);
    }

    public void markDebug(String key)
    {
        markDebug(ResourceLocation.fromNamespaceAndPath(modId, key));
    }

    // spells of the wiki tutorials -> their lesson number, shown as first tooltip line (the wiki strips that line again from the JSON it shows)
    protected final Map<ResourceLocation, Integer> tutorialSpells = new HashMap<>();

    public void markTutorial(String key, int lesson)
    {
        tutorialSpells.put(ResourceLocation.fromNamespaceAndPath(modId, key), lesson);
    }

    /**
     * The standard first tooltip lines, before the description.
     */
    public List<Component> makeTooltipHeader(Spell spell, SpellKind kind)
    {
        List<Component> lines = new LinkedList<>();
        String manaIcons = "{bar:mana:" + MANA_COST + "}{bar_half:mana_half:" + MANA_COST + "}";
        boolean hasMana = getManaCost(spell) > 0;

        switch(kind)
        {
            case ACTIVE, TEMPORARY, TOGGLE ->
            {
                // "Key Binds: <key>" - hidden automatically while the spell is not in a spell slot
                lines.add(Component.translatable("controls.keybinds.title").append(": ").append(Component.literal("{keybind}").withStyle(ChatFormatting.YELLOW)));

                if(hasMana)
                {
                    lines.add(kind == SpellKind.TOGGLE
                            ? Component.translatable(KEY_TOOLTIP_MANA_PER, Component.literal(manaIcons), Component.literal("{icon:clock} {sec:" + PARAM_MANA_INTERVAL + "}s"))
                            : Component.literal(manaIcons));
                }

                if(kind == SpellKind.TEMPORARY && hasParameter(spell, PARAM_DURATION))
                {
                    lines.add(Component.translatable(KEY_TOOLTIP_DURATION, Component.literal("{icon:clock} {sec:" + PARAM_DURATION + "}s")).withStyle(ChatFormatting.GRAY));
                }

                if(hasParameter(spell, CAST_TIME))
                {
                    lines.add(Component.literal("{nonzero:" + CAST_TIME + "}").append(Component.translatable(KEY_TOOLTIP_CAST_TIME, Component.literal("{icon:clock} {sec:" + CAST_TIME + "}s"))).withStyle(ChatFormatting.GRAY));
                }

                if(hasParameter(spell, PARAM_COOLDOWN))
                {
                    // hidden while the cooldown is 0 (the default), a spell tree override can still give it one
                    lines.add(Component.literal("{nonzero:" + PARAM_COOLDOWN + "}").append(Component.translatable(KEY_TOOLTIP_COOLDOWN, Component.literal("{icon:clock} {sec:" + PARAM_COOLDOWN + "}s"))).withStyle(ChatFormatting.GRAY));
                }
            }
            case NONE ->
            {
            }
            case PERMANENT -> lines.add(Component.translatable(KEY_TOOLTIP_PERMANENT).withStyle(ChatFormatting.GRAY));
            case PASSIVE ->
            {
                lines.add(Component.translatable(KEY_TOOLTIP_PASSIVE).withStyle(ChatFormatting.GRAY));

                if(hasMana)
                {
                    lines.add(Component.literal(manaIcons));
                }
            }
        }

        return lines;
    }

    private static double getManaCost(Spell spell)
    {
        return spell.getParameters().stream().filter(p -> p.getName().equals(MANA_COST)).map(CtxVar::getValue).filter(v -> v instanceof Number).mapToDouble(v -> ((Number) v).doubleValue()).findFirst().orElse(0D);
    }

    private static boolean hasParameter(Spell spell, String name)
    {
        return spell.getParameters().stream().anyMatch(p -> p.getName().equals(name));
    }
    
    public void addPermanentEffectSpell(ResourceLocation rl, String key, String descKey, Holder<MobEffect> mobEffect, int duration, int amplifier)
    {
        MutableComponent component = mobEffect.value().getDisplayName().copy();
        if(amplifier > 0)
        {
            component = Component.translatable("potion.withAmplifier", component, Component.translatable("potion.potency." + amplifier));
        }
        ResourceLocation mobEffectRL = BuiltInRegistries.MOB_EFFECT.getKey(mobEffect.value());
        Spell spell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(PERMANENT_ICON_RL), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(mobEffectRL.getNamespace(), "textures/mob_effect/" + mobEffectRL.getPath() + ".png")))), Component.translatable(key, component))
                .addAction(CopyTargetsAction.make(ON_EQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make("apply", "player", HOLDER))
                .addAction(CallFunctionAction.make(ON_EQUIP, getFunction(SpellFunctions.PERMANENT), Map.of(ON_EQUIP.toString(), ACTIVE_INTERNAL, "apply", "_apply"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", "permanent" + mobEffectRL.getPath()), new CtxVar<>(BOOLEAN, "_equipping", true))))
                .addAction(CallFunctionAction.make(ON_UNEQUIP, getFunction(SpellFunctions.PERMANENT), Map.of(ON_UNEQUIP.toString(), ACTIVE_INTERNAL, "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", "permanent" + mobEffectRL.getPath()), new CtxVar<>(BOOLEAN, "_equipping", false))))
                .addAction(fxAura(ON_EQUIP, OWNER, fxColorOf(mobEffect.value().getColor()), 20, 0.6, 24))
                .addAction(fxBurst(ON_UNEQUIP, OWNER, new String[] {"303030", "7A7A7A"}, 12, 0.1, 1.0, 14, -0.01))
                .addAction(CallFunctionAction.make("apply", getFunction(SpellFunctions.RENEW), Map.of("apply", ACTIVE_INTERNAL), Map.of("duration", "_interval"), Map.of("player", OWNER_INTERNAL)))
                .addAction(ApplyMobEffectAction.make("apply", "player", STRING.reference("mob_effect"), INT.compile(" duration + 1 "), INT.reference("amplifier"), BOOLEAN.reference("ambient"), BOOLEAN.reference("visible"), BOOLEAN.reference("show_icon")))
                .addParameter(STRING, "mob_effect", BuiltInRegistries.MOB_EFFECT.getKey(mobEffect.value()).toString())
                .addParameter(INT, "duration", duration)
                .addParameter(INT, "amplifier", amplifier)
                .addParameter(BOOLEAN, "ambient", false)
                .addParameter(BOOLEAN, "visible", false)
                .addParameter(BOOLEAN, "show_icon", true)
                .addEventHook(ON_EQUIP)
                .addEventHook(ON_UNEQUIP)
                .addTooltip(Component.translatable(descKey, component.copy().withStyle(mobEffect.value().getCategory().getTooltipFormatting())));

        Map<Holder<Attribute>, AttributeModifier> attributeModifiers = new HashMap<>();
        mobEffect.value().createModifiers(amplifier, attributeModifiers::put);

        if(!attributeModifiers.isEmpty())
        {
            spell.addTooltip(Component.empty());
            spell.addTooltip(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));

            for(Map.Entry<Holder<Attribute>, AttributeModifier> e : attributeModifiers.entrySet())
            {
                AttributeModifier am = e.getValue();

                AttributeModifier.Operation op = am.operation();
                double value = am.amount();

                double d;
                if(op != AttributeModifier.Operation.ADD_MULTIPLIED_BASE && op != AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                {
                    d = value;
                }
                else
                {
                    d = value * 100;
                }

                if(value > 0)
                {
                    spell.addTooltip(Component.translatable("attribute.modifier.plus." + op.id(), ATTRIBUTE_MODIFIER_FORMAT.format(d), component.copy()).withStyle(ChatFormatting.BLUE));
                }
                else if(value < 0)
                {
                    d *= -1D;
                    spell.addTooltip(Component.translatable("attribute.modifier.take." + op.id(), ATTRIBUTE_MODIFIER_FORMAT.format(d), component.copy()).withStyle(ChatFormatting.RED));
                }
            }
        }

        addSpell(rl, spell, SpellKind.PERMANENT);
    }

    /**
     * The effect's name with its level, eg. "Resistance III".
     */
    public static MutableComponent effectName(Holder<MobEffect> mobEffect, int amplifier)
    {
        MutableComponent component = mobEffect.value().getDisplayName().copy();
        return amplifier > 0 ? Component.translatable("potion.withAmplifier", component, Component.translatable("potion.potency." + amplifier)) : component;
    }

    /**
     * "When Applied:" and the attribute modifiers of the effect, like on potions. Nothing if the effect has none.
     */
    public static void addEffectModifierTooltip(Spell spell, Holder<MobEffect> mobEffect, int amplifier)
    {
        MutableComponent component = effectName(mobEffect, amplifier);

        Map<Holder<Attribute>, AttributeModifier> attributeModifiers = new HashMap<>();
        mobEffect.value().createModifiers(amplifier, attributeModifiers::put);

        if(!attributeModifiers.isEmpty())
        {
            spell.addTooltip(Component.empty());
            spell.addTooltip(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));

            for(Map.Entry<Holder<Attribute>, AttributeModifier> e : attributeModifiers.entrySet())
            {
                AttributeModifier am = e.getValue();

                AttributeModifier.Operation op = am.operation();
                double value = am.amount();

                double d;
                if(op != AttributeModifier.Operation.ADD_MULTIPLIED_BASE && op != AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                {
                    d = value;
                }
                else
                {
                    d = value * 100;
                }

                if(value > 0)
                {
                    spell.addTooltip(Component.translatable("attribute.modifier.plus." + op.id(), ATTRIBUTE_MODIFIER_FORMAT.format(d), component.copy()).withStyle(ChatFormatting.BLUE));
                }
                else if(value < 0)
                {
                    d *= -1D;
                    spell.addTooltip(Component.translatable("attribute.modifier.take." + op.id(), ATTRIBUTE_MODIFIER_FORMAT.format(d), component.copy()).withStyle(ChatFormatting.RED));
                }
            }
        }
    }

    public void addTemporaryEffectSpell(ResourceLocation rl, String key, String descKey, Holder<MobEffect> mobEffect, float manaCost, int duration, int amplifier)
    {
        MutableComponent component = effectName(mobEffect, amplifier);
        ResourceLocation mobEffectRL = BuiltInRegistries.MOB_EFFECT.getKey(mobEffect.value());
        Spell spell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TEMPORARY_ICON_RL), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(mobEffectRL.getNamespace(), "textures/mob_effect/" + mobEffectRL.getPath() + ".png")))), Component.translatable(key, component)).addParameter(DOUBLE, MANA_COST, (double) manaCost)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ApplyMobEffectAction.make(ACTIVE, OWNER, STRING.reference("mob_effect"), INT.compile(" duration + 1 "), INT.reference("amplifier"), BOOLEAN.reference("ambient"), BOOLEAN.reference("visible"), BOOLEAN.reference("show_icon")))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.GENERIC_DRINK, ONE_D, ONE_D))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.SPLASH_POTION_BREAK, ONE_D, ONE_D))
                .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P))
                .addAction(fxAura(ACTIVE, OWNER, fxColorOf(mobEffect.value().getColor()), 20, 0.6, 24))
                .addAction(fxBurst(ACTIVE, OWNER, fxColorOf(mobEffect.value().getColor()), 12, 0.12, 1.0, 14, 0.0))
                .addParameter(STRING, "mob_effect", BuiltInRegistries.MOB_EFFECT.getKey(mobEffect.value()).toString())
                .addParameter(INT, "duration", duration)
                .addParameter(INT, "amplifier", amplifier)
                .addParameter(BOOLEAN, "ambient", false)
                .addParameter(BOOLEAN, "visible", false)
                .addParameter(BOOLEAN, "show_icon", true)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(descKey, component.copy().withStyle(mobEffect.value().getCategory().getTooltipFormatting())));

        addEffectModifierTooltip(spell, mobEffect, amplifier);

        addSpell(rl, spell, SpellKind.TEMPORARY);
    }

    public void addToggleEffectSpell(ResourceLocation rl, String key, String descKey, Holder<MobEffect> mobEffect, float manaCost, int duration, int amplifier)
    {
        MutableComponent component = mobEffect.value().getDisplayName().copy();
        if(amplifier > 0)
        {
            component = Component.translatable("potion.withAmplifier", component, Component.translatable("potion.potency." + amplifier));
        }
        ResourceLocation mobEffectRL = BuiltInRegistries.MOB_EFFECT.getKey(mobEffect.value());
        Spell spell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TOGGLE_ICON_RL), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(mobEffectRL.getNamespace(), "textures/mob_effect/" + mobEffectRL.getPath() + ".png")))), Component.translatable(key, component)).addParameter(DOUBLE, MANA_COST, (double) manaCost)
                .addAction(CopyTargetsAction.make(ACTIVE, "player", OWNER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make("apply", "player", HOLDER))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.TOGGLE), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "apply", "_apply", "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", "toggle" + mobEffectRL.getPath()), new CtxVar<>(BOOLEAN, "_can_apply", true))))
                .addAction(toggleHasCooldown())
                .addAction(toggleRanOutMark())
                .addAction(CallFunctionAction.make(ON_UNEQUIP, getFunction(SpellFunctions.TOGGLE), Map.of(ON_UNEQUIP.toString(), ACTIVE_INTERNAL, "apply", "_apply", "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", "toggle" + mobEffectRL.getPath()), new CtxVar<>(BOOLEAN, "_can_apply", false))))
                .addAction(PlaySoundAction.make("remove", "player", SoundEvents.SPLASH_POTION_BREAK, ONE_D, ONE_D))
                .addAction(fxBurst("remove", "player", new String[] {"303030", "7A7A7A"}, 12, 0.1, 1.0, 14, -0.01))
                .addAction(CallFunctionAction.make("apply", getFunction(SpellFunctions.RENEW), Map.of("apply", ACTIVE_INTERNAL, ACTIVE.toString(), "_cast", "sound", "_started"), Map.of("duration", "_interval", PARAM_MANA_INTERVAL, "_mana_interval"), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(BOOLEAN, "_burn_mana", true))))
                .addAction(ApplyMobEffectAction.make("apply", "player", STRING.reference("mob_effect"), INT.compile(" duration + 1 "), INT.reference("amplifier"), BOOLEAN.reference("ambient"), BOOLEAN.reference("visible"), BOOLEAN.reference("show_icon")))
                .addAction(PlaySoundAction.make("sound", "player", SoundEvents.GENERIC_DRINK, ONE_D, ONE_D))
                .addAction(fxAura("sound", "player", fxColorOf(mobEffect.value().getColor()), 20, 0.6, 24))
                // "sound" only fires when turned on, not on every renew
                .addAction(playAnimation("sound", "player", PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P))
                .addParameter(STRING, "mob_effect", BuiltInRegistries.MOB_EFFECT.getKey(mobEffect.value()).toString())
                .addParameter(INT, "duration", duration)
                .addParameter(INT, PARAM_MANA_INTERVAL, DEFAULT_MANA_INTERVAL)
                .addParameter(INT, "amplifier", amplifier)
                .addParameter(BOOLEAN, "ambient", false)
                .addParameter(BOOLEAN, "visible", false)
                .addParameter(BOOLEAN, "show_icon", true)
                .addEventHook(ACTIVE)
                .addEventHook(ON_UNEQUIP)
                .addTooltip(Component.translatable(descKey, component.copy().withStyle(mobEffect.value().getCategory().getTooltipFormatting())));

        Map<Holder<Attribute>, AttributeModifier> attributeModifiers = new HashMap<>();
        mobEffect.value().createModifiers(amplifier, attributeModifiers::put);

        if(!attributeModifiers.isEmpty())
        {
            spell.addTooltip(Component.empty());
            spell.addTooltip(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));

            for(Map.Entry<Holder<Attribute>, AttributeModifier> e : attributeModifiers.entrySet())
            {
                AttributeModifier am = e.getValue();

                AttributeModifier.Operation op = am.operation();
                double value = am.amount();

                double d;
                if(op != AttributeModifier.Operation.ADD_MULTIPLIED_BASE && op != AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                {
                    d = value;
                }
                else
                {
                    d = value * 100;
                }

                if(value > 0)
                {
                    spell.addTooltip(Component.translatable("attribute.modifier.plus." + op.id(), ATTRIBUTE_MODIFIER_FORMAT.format(d), component.copy()).withStyle(ChatFormatting.BLUE));
                }
                else if(value < 0)
                {
                    d *= -1D;
                    spell.addTooltip(Component.translatable("attribute.modifier.take." + op.id(), ATTRIBUTE_MODIFIER_FORMAT.format(d), component.copy()).withStyle(ChatFormatting.RED));
                }
            }
        }

        addToggleCooldownEnd(spell);
        addSpell(rl, spell, SpellKind.TOGGLE);
    }

    public void addPermanentAttributeSpell(ResourceLocation rl, String key, String descKey, SpellIcon spellIcon, Holder<Attribute> attribute, AttributeModifier.Operation op, double value)
    {
        MutableComponent component = Component.translatable(attribute.value().getDescriptionId());
        ResourceLocation attributeRL = BuiltInRegistries.ATTRIBUTE.getKey(attribute.value());
        String opString = SpellsUtil.operationToString(op);
        String nameCode = " '" + SpellsAndShields.MOD_ID + ":" + attributeRL.getPath() + "_' + " + SPELL_SLOT;

        Spell spell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(PERMANENT_ICON_RL), spellIcon)), Component.translatable(key, component))
                .addAction(AddAttributeModifierAction.make(ON_EQUIP, OWNER, SpellsUtil.objectToString(attribute.value(), BuiltInRegistries.ATTRIBUTE), STRING.compile(nameCode), DOUBLE.reference("value"), STRING.reference("operation")))
                .addAction(RemoveAttributeModifierAction.make(ON_UNEQUIP, OWNER, SpellsUtil.objectToString(attribute.value(), BuiltInRegistries.ATTRIBUTE), STRING.compile(nameCode)))
                .addParameter(DOUBLE, "value", value)
                .addParameter(STRING, "operation", opString)
                .addEventHook(ON_EQUIP)
                .addEventHook(ON_UNEQUIP)
                .addTooltip(Component.translatable(descKey, component.copy().withStyle(ChatFormatting.BLUE)));
        
        spell.addTooltip(Component.empty());
        spell.addTooltip(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));
        
        double d;
        if(op != AttributeModifier.Operation.ADD_MULTIPLIED_BASE && op != AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
        {
            d = value;
        }
        else
        {
            d = value * 100;
        }

        if(value > 0)
        {
            spell.addTooltip(Component.translatable("attribute.modifier.plus." + op.id(), ATTRIBUTE_MODIFIER_FORMAT.format(d), component.copy()).withStyle(ChatFormatting.BLUE));
        }
        else if(value < 0)
        {
            d *= -1D;
            spell.addTooltip(Component.translatable("attribute.modifier.take." + op.id(), ATTRIBUTE_MODIFIER_FORMAT.format(d), component.copy()).withStyle(ChatFormatting.RED));
        }

        addSpell(rl, spell, SpellKind.PERMANENT);
    }

    public void addToggleAttributeSpell(ResourceLocation rl, String key, String descKey, SpellIcon spellIcon, Holder<Attribute> attribute, float manaCost, double value, AttributeModifier.Operation operation, int duration)
    {
        MutableComponent component = Component.translatable(attribute.value().getDescriptionId());
        ResourceLocation attributeRL = BuiltInRegistries.ATTRIBUTE.getKey(attribute.value());
        String modifierIDCode = " '" + SpellsAndShields.MOD_ID + ":" + attributeRL.getPath() + "_' + " + SPELL_SLOT;

        Spell spell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TOGGLE_ICON_RL), DefaultSpellIcon.make(TOGGLE_ICON_RL), spellIcon)), key).addParameter(DOUBLE, MANA_COST, (double) manaCost)
                .addAction(CopyTargetsAction.make(ACTIVE, "player", OWNER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make("apply", "player", HOLDER));

        addToggleAttributeCore(spell, "toggle" + attributeRL.getPath(), modifierIDCode, List.of(ON_UNEQUIP), true);

        spell.addParameter(STRING, "attribute", attributeRL.toString())
                .addParameter(DOUBLE, "value", value)
                .addParameter(STRING, "operation", SpellsUtil.operationToString(operation))
                .addParameter(INT, "duration", duration * 20)
                .addEventHook(ACTIVE)
                .addEventHook(ON_UNEQUIP)
                .addTooltip(Component.translatable(descKey))
                .addTooltip(Component.empty())
                .addTooltip(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE))
                .addTooltip(Component.translatable("attribute.modifier.plus." + AttributeModifier.Operation.ADD_VALUE.id(), ATTRIBUTE_MODIFIER_FORMAT.format(1D), component.copy()).withStyle(ChatFormatting.BLUE));

        addSpell(rl, spell, SpellKind.TOGGLE);
    }

    // shared part of toggle attribute spells (toggle_flight included): cast toggles, every activation in "offActivations" only
    // turns off; while on, mana is burned every "duration" ticks and the modifier is removed as soon as the mana runs out
    private void addToggleAttributeCore(Spell spell, String toggleKey, String modifierIDCode, List<?> offActivations, boolean castCooldown)
    {
        spell.addParameter(INT, PARAM_MANA_INTERVAL, DEFAULT_MANA_INTERVAL);

        spell.addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.TOGGLE), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "apply", "_apply", "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", toggleKey), new CtxVar<>(BOOLEAN, "_can_apply", true))));

        // toggle_flight has its own cooldown handling (a lockout after damage, on or off)
        if(castCooldown)
        {
            spell.addAction(toggleHasCooldown());
            spell.addAction(toggleRanOutMark());
        }

        for(Object off : offActivations)
        {
            spell.addAction(CallFunctionAction.make(off, getFunction(SpellFunctions.TOGGLE), Map.of(off.toString(), ACTIVE_INTERNAL, "apply", "_apply", "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", toggleKey), new CtxVar<>(BOOLEAN, "_can_apply", false))));
        }

        spell.addAction(PutVarAction.makeString("remove", STRING.compile(modifierIDCode), "attribute_mod"))
                .addAction(RemoveAttributeModifierAction.make("remove", "player", STRING.reference("attribute"), STRING.reference("attribute_mod")))
                .addAction(PlaySoundAction.make("remove", "player", SoundEvents.SPLASH_POTION_BREAK, ONE_D, ONE_D))

                .addAction(PutVarAction.makeString("apply", STRING.compile(modifierIDCode), "attribute_mod"))
                // stays active only if renew stops the loop (deactivates "apply") because the mana ran out
                .addAction(ActivateAction.make("apply", "mana_out"))
                .addAction(CallFunctionAction.make("apply", getFunction(SpellFunctions.RENEW), Map.of("apply", ACTIVE_INTERNAL, ACTIVE.toString(), "_cast", "started", "_started"), Map.of("duration", "_interval", PARAM_MANA_INTERVAL, "_mana_interval"), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(BOOLEAN, "_burn_mana", true))))
                .addAction(DeactivateAction.make("apply", "mana_out"))
                .addAction(RemoveAttributeModifierAction.make("mana_out", "player", STRING.reference("attribute"), STRING.reference("attribute_mod")))

                // removed first so a modifier left over can't make adding it fail
                .addAction(RemoveAttributeModifierAction.make("started", "player", STRING.reference("attribute"), STRING.reference("attribute_mod")))
                .addAction(AddAttributeModifierAction.make("started", "player", STRING.reference("attribute"), STRING.reference("attribute_mod"), DOUBLE.reference("value"), STRING.reference("operation")))
                .addAction(PlaySoundAction.make("started", "player", SoundEvents.GENERIC_DRINK, ONE_D, ONE_D))
                .addAction(playAnimation("started", "player", PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P));

        if(castCooldown)
        {
            addToggleCooldownEnd(spell);
        }
    }

    public void addPermanentWalkerSpell(ResourceLocation rl, String key, String descKey, String icon, FluidType from, BlockState to, boolean tick)
    {
        String permanentKey = "permanent_walker" + rl;
        Spell spell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(PERMANENT_ICON_RL), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(modId, "textures/spell/" + icon + ".png")))), key)
                .addAction(CopyTargetsAction.make(ON_EQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make("apply", "player", HOLDER))
                .addAction(CallFunctionAction.make(ON_EQUIP, getFunction(SpellFunctions.PERMANENT), Map.of(ON_EQUIP.toString(), ACTIVE_INTERNAL, "apply", "_apply"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", permanentKey), new CtxVar<>(BOOLEAN, "_equipping", true))))
                .addAction(CallFunctionAction.make(ON_UNEQUIP, getFunction(SpellFunctions.PERMANENT), Map.of(ON_UNEQUIP.toString(), ACTIVE_INTERNAL, "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", permanentKey), new CtxVar<>(BOOLEAN, "_equipping", false))))
                .addAction(PlaySoundAction.make("remove", "player", SoundEvents.SPLASH_POTION_BREAK, ONE_D, ONE_D))
                .addAction(CallFunctionAction.make("apply", getFunction(SpellFunctions.RENEW), Map.of("apply", ACTIVE_INTERNAL, ON_EQUIP.toString(), "_cast", "sound", "_started"), Map.of("refresh_rate", "_interval"), Map.of("player", OWNER_INTERNAL)));

        addWalkerSpellCore(spell, from, to, tick);

        spell.addEventHook(ON_EQUIP)
                .addEventHook(ON_UNEQUIP)
                .addTooltip(Component.translatable(descKey));

        addSpell(rl, spell, SpellKind.PERMANENT);
    }

    public void addTemporaryWalkerSpell(ResourceLocation rl, String key, String descKey, String icon, FluidType from, BlockState to, float manaCost, boolean tick, int duration)
    {
        String uuidCode = " uuid_from_string('temporary_walker' + '%s' + %s) ".formatted(rl.toString(), SPELL_SLOT);
        Spell spell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TEMPORARY_ICON_RL), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(modId, "textures/spell/" + icon + ".png")))), key).addParameter(DOUBLE, MANA_COST, (double) manaCost)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CopyTargetsAction.make(ACTIVE, "player", OWNER))
                .addAction(CopyTargetsAction.make("apply", "player", HOLDER))
                .addAction(PutVarAction.makeString(ACTIVE, STRING.compile(uuidCode), "uuid"))
                .addAction(ActivateAction.make(ACTIVE, "apply"))
                .addAction(CallFunctionAction.make("apply", getFunction(SpellFunctions.RENEW), Map.of("apply", ACTIVE_INTERNAL, ACTIVE.toString(), "_cast", "sound", "_started", "remove", "_expired"), Map.of("uuid", "_loop_uuid", "refresh_rate", "_interval", "duration", "_duration"), Map.of("player", OWNER_INTERNAL)))
                .addAction(PlaySoundAction.make("remove", "player", SoundEvents.SPLASH_POTION_BREAK, ONE_D, ONE_D))
                // here and not in the core, permanent walkers start the loop on equip
                .addAction(playAnimation("sound", "player", PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P))
                .addParameter(INT, "duration", duration);

        addWalkerSpellCore(spell, from, to, tick);

        spell.addEventHook(ACTIVE)
                .addTooltip(Component.translatable(descKey));

        addSpell(rl, spell, SpellKind.TEMPORARY);
    }

    public void addToggleWalkerSpell(ResourceLocation rl, String key, String descKey, String icon, FluidType from, BlockState to, float manaCost, boolean tick)
    {
        String toggleKey = "toggle_walker" + rl;
        Spell spell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TOGGLE_ICON_RL), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(modId, "textures/spell/" + icon + ".png")))), key).addParameter(DOUBLE, MANA_COST, (double) manaCost)
                .addAction(CopyTargetsAction.make(ACTIVE, "player", OWNER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make("apply", "player", HOLDER))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.TOGGLE), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "apply", "_apply", "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", toggleKey), new CtxVar<>(BOOLEAN, "_can_apply", true))))
                .addAction(toggleHasCooldown())
                .addAction(toggleRanOutMark())
                .addAction(CallFunctionAction.make(ON_UNEQUIP, getFunction(SpellFunctions.TOGGLE), Map.of(ON_UNEQUIP.toString(), ACTIVE_INTERNAL, "apply", "_apply", "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", toggleKey), new CtxVar<>(BOOLEAN, "_can_apply", false))))
                .addAction(PlaySoundAction.make("remove", "player", SoundEvents.SPLASH_POTION_BREAK, ONE_D, ONE_D))
                .addAction(CallFunctionAction.make("apply", getFunction(SpellFunctions.RENEW), Map.of("apply", ACTIVE_INTERNAL, ACTIVE.toString(), "_cast", "sound", "_started"), Map.of("refresh_rate", "_interval", PARAM_MANA_INTERVAL, "_mana_interval"), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(BOOLEAN, "_burn_mana", true))))
                // right after renew: the core also stops "apply" inside of blocks, which does not count as ran out
                .addAction(DeactivateAction.make("apply", TOGGLE_RAN_OUT))
                // here and not in the core, permanent walkers start the loop on equip
                .addAction(playAnimation("sound", "player", PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P));

        addWalkerSpellCore(spell, from, to, tick);

        spell.addEventHook(ACTIVE)
                .addEventHook(ON_UNEQUIP)
                .addTooltip(Component.translatable(descKey));

        spell.addParameter(INT, PARAM_MANA_INTERVAL, DEFAULT_MANA_INTERVAL);

        addToggleCooldownEnd(spell);
        addSpell(rl, spell, SpellKind.TOGGLE);
    }

    // shared part of all walker spells: on "apply", turn fluid source blocks below the player into the target block.
    // The loop itself (renew function, called before this) activates "sound" on the first apply after the start
    private void addWalkerSpellCore(Spell spell, FluidType from, BlockState to, boolean tick)
    {
        ResourceLocation fromRL = NeoForgeRegistries.FLUID_TYPES.getKey(from);
        ResourceLocation toRL = BuiltInRegistries.BLOCK.getKey(to.getBlock());

        spell.addAction(OffsetBlockAction.make("apply", "player", "above", ZERO_VEC3))
                .addAction(GetBlockAction.make("apply", "above", "", "", "is_air"))
                .addAction(BooleanActivationAction.make("apply", "apply", BOOLEAN.reference(" is_air "), BOOLEAN.immediate(false), BOOLEAN.immediate(true)))

                .addAction(OffsetBlockAction.make("apply", "player", "below", VEC3.immediate(new Vec3(0, -1, 0))))
                .addAction(CubeBlockTargetsAction.make("apply", "below", "blocks", VEC3.compile(" vec3(-rect_radius, 0, -rect_radius) "), VEC3.compile(" vec3(rect_radius, 0, rect_radius) ")))

                .addAction(LabelAction.make("apply", "loop"))
                .addAction(ClearTargetsAction.make("apply", "block"))
                .addAction(PickTargetAction.make("apply", "block", "blocks", true, false))

                .addAction(GetFluidAction.make("apply", "block", "fluid_id", "", "", "is_source"))
                .addAction(BooleanActivationAction.make("apply", "do_apply", BOOLEAN.reference(" is_source && fluid_id == fluid_from "), BOOLEAN.immediate(true), BOOLEAN.immediate(true)))
                .addAction(SetBlockAction.make("do_apply", "block", STRING.reference("block_to"), TAG.reference("block_state_to")));

        if(tick)
        {
            spell.addAction(TickBlockAction.make("do_apply", "block", INT.compile(" next_int(60) + 60 ")));
        }

        spell.addAction(GetTargetGroupSizeAction.make("apply", "blocks", "size"))
                .addAction(BranchAction.make("apply", "loop", BOOLEAN.compile(" size > 0 ")))

                .addAction(PlaySoundAction.make("sound", "player", SoundEvents.GENERIC_DRINK, ONE_D, ONE_D))
                .addAction(fxShockwave("sound", "player", from == Fluids.LAVA.getFluidType() ? new String[] {"FF6A00", "FFD23F"} : new String[] {"BFF4FF", "FFFFFF"}, 24, 0.25, 14))
                .addAction(fxAura("sound", "player", from == Fluids.LAVA.getFluidType() ? new String[] {"FF6A00", "FFD23F"} : new String[] {"BFF4FF", "FFFFFF"}, 12, 0.5, 20))
                .addParameter(INT, "refresh_rate", 2)
                .addParameter(STRING, "fluid_from", fromRL.toString())
                .addParameter(STRING, "block_to", toRL.toString())
                .addParameter(TAG, "block_state_to", SpellsUtil.stateToTag(to))
                .addParameter(INT, "rect_radius", 3);
    }

    public void addSummonSpell(ResourceLocation rl, String key, String descKey, String entityType, SoundEvent spawnSound, float manaCost)
    {
        addSummonSpell(rl, key, descKey, entityType, spawnSound, manaCost, 60 * 20);
    }

    public void addSummonSpell(ResourceLocation rl, String key, String descKey, String entityType, SoundEvent spawnSound, float manaCost, int duration)
    {
        addSpell(rl, new Spell(modId, rl.getPath(), key).addParameter(DOUBLE, MANA_COST, (double) manaCost)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(SpawnEntityAction.make(ACTIVE, "summoned", STRING.immediate(entityType), OWNER, ZERO_VEC3, ZERO_VEC3))
                .addAction(PlaySoundAction.make(ACTIVE, "summoned", spawnSound, ONE_D, ONE_D))
                .addAction(fxHelix(ACTIVE, "summoned", new String[] {"3FD0FF", "B070FF"}, 28, 0.9, 24))
                .addAction(AddDelayedSpellAction.make(ACTIVE, "summoned", "on_remove", INT.immediate(duration), STRING.immediate(""), eventHookMap(LIVING_CHANGE_TARGET.event, LIVING_CHANGE_TARGET.event, OWNER_LEFT_DIMENSION.event, "on_remove")))
                .addAction(GetTargetGroupSizeAction.make(LIVING_CHANGE_TARGET, "new_target", "initial_size"))
                .addAction(FilterPlayerTargetsAction.make(LIVING_CHANGE_TARGET, "", "new_target", TRUE))
                .addAction(GetTargetGroupSizeAction.make(LIVING_CHANGE_TARGET, "new_target", "remaining_size"))
                .addAction(PutVarAction.makeBoolean(LIVING_CHANGE_TARGET, BOOLEAN.compile(" event_is_canceled || (initial_size > 0 && remaining_size == 0) "), EVENT_IS_CANCELED))
                .addAction(ActivateAction.make(OWNER_LEFT_DIMENSION, "on_remove"))
                .addAction(fxBurst("on_remove", HOLDER, new String[] {"303030", "7A7A7A"}, 20, 0.15, 0.8, 18, -0.01))
                .addAction(KillEntityAction.make("on_remove", HOLDER))
                .addEventHook(ACTIVE)
                .addEventHook(LIVING_CHANGE_TARGET)
                .addEventHook(OWNER_LEFT_DIMENSION)
                .addTooltip(Component.translatable(descKey))
        );
    }

    protected void addSpells()
    {
        dummy(Spells.DUMMY);
        
        addSpell(Spells.LEAP, new Spell(modId, "leap", Spells.KEY_LEAP).addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(DOUBLE, "speed", 2.5)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ResetFallDistanceAction.make(ACTIVE, OWNER))
                .addAction(GetEntityPositionDirectionMotionAction.make(ACTIVE, OWNER, "", "look", ""))
                .addAction(PutVarAction.makeVec3(ACTIVE, VEC3.compile(" (normalize(look + vec3(0, -get_y(look), 0))) * speed "), "direction"))
                .addAction(SetMotionAction.make(ACTIVE, OWNER, VEC3.compile(" vec3(get_x(direction), max(0.5, get_y(look) + 0.5), get_z(direction)) ")))
                .addAction(fxShockwave(ACTIVE, OWNER, new String[] {"C8D6DE", "FFFFFF"}, 20, 0.25, 12))
                .addAction(fxBurst(ACTIVE, OWNER, new String[] {"C8D6DE", "FFFFFF"}, 12, 0.15, 0.2, 14, 0.0))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.ENDER_DRAGON_FLAP, ONE_D, ONE_D))
                .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_LEAP_DESC))
        );
        
        CompoundTag childTag = new CompoundTag();
        childTag.putInt("Age", -24000);
        CompoundTag animalsTag = new CompoundTag();
        animalsTag.putString(BuiltInRegistries.ITEM.getKey(Items.BEEF).toString(), BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.COW).toString());
        animalsTag.putString(BuiltInRegistries.ITEM.getKey(Items.CHICKEN).toString(), BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.CHICKEN).toString());
        animalsTag.putString(BuiltInRegistries.ITEM.getKey(Items.PORKCHOP).toString(), BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.PIG).toString());
        animalsTag.putString(BuiltInRegistries.ITEM.getKey(Items.MUTTON).toString(), BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.SHEEP).toString());
        CompoundTag amountsTag = new CompoundTag();
        amountsTag.putInt(BuiltInRegistries.ITEM.getKey(Items.BEEF).toString(), 8);
        amountsTag.putInt(BuiltInRegistries.ITEM.getKey(Items.CHICKEN).toString(), 8);
        amountsTag.putInt(BuiltInRegistries.ITEM.getKey(Items.PORKCHOP).toString(), 8);
        amountsTag.putInt(BuiltInRegistries.ITEM.getKey(Items.MUTTON).toString(), 8);
        addSpell(Spells.SUMMON_ANIMAL, new Spell(modId, "summon_animal", Spells.KEY_SUMMON_ANIMAL).addParameter(DOUBLE, MANA_COST, 4D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FIND_HAND_ITEM), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "spawn", "_found"), Map.of("item_id", "_item_id", "animals", "_accepted_items", "amounts", "_required_amounts"), Map.of(OWNER.toString(), OWNER_INTERNAL, "item", "_item")))
                .addAction(GetEntityPositionDirectionMotionAction.make("spawn", OWNER, "", "direction", ""))
                .addAction(SpawnEntityAction.make("spawn", "baby", STRING.compile(" get_nbt_string(animals, item_id) "), OWNER, VEC3.compile(" -direction "), ZERO_VEC3, TAG.immediate(childTag)))
                .addAction(CallFunctionAction.make("spawn", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("spawn", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(BooleanActivationAction.make("spawn", "consume", BOOLEAN.compile(" c_item_costs "), TRUE, FALSE))
                .addAction(ConsumeItemAction.make("consume", "item", INT.compile(" get_nbt_int(amounts, item_id) ")))
                .addAction(SpawnParticlesAction.make("spawn", OWNER, ParticleTypes.EXPLOSION, INT.immediate(3), DOUBLE.immediate(0.4)))
                .addAction(PlaySoundAction.make("spawn", OWNER, SoundEvents.CHICKEN_EGG, ONE_D, ONE_D))
                .addAction(playAnimation("spawn", OWNER, PlayerAnimations.THROW, PlayerAnimations.THROW_1P))
                .addParameter(TAG, "animals", animalsTag)
                .addParameter(TAG, "amounts", amountsTag)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_SUMMON_ANIMAL_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.BEEF, 8)))
                .addTooltip(itemCostComponent(new ItemStack(Items.CHICKEN, 8)))
                .addTooltip(itemCostComponent(new ItemStack(Items.PORKCHOP, 8)))
                .addTooltip(itemCostComponent(new ItemStack(Items.MUTTON, 8)))
        );


        addSpell(Spells.FIRE_BALL, new Spell(modId, "fire_ball", Spells.KEY_FIRE_BALL).addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(DOUBLE, "speed", 2.5)
                .addParameter(DOUBLE, "damage", 4D)
                .addParameter(INT, "fire_seconds", 2)
                // hits needed for fire_ball_master, only shown in the tooltip (the master node sets it to 0: line hidden)
                .addParameter(INT, "master_hits", Spells.FIRE_BALL_MASTER_HITS)
                .addParameter(STRING, ITEM, BuiltInRegistries.ITEM.getKey(Items.BLAZE_POWDER).toString())
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_ITEM_AND_COOLDOWN_COST), Map.of(), Map.of(ITEM, ITEM), Map.of()))
                .addAction(ActivateAction.make(ACTIVE, "shoot"))
                .addAction(ShootAction.make("shoot", OWNER, DOUBLE.reference("speed"), ZERO_D, INT.immediate(200), "", "on_entity_hit", "", "projectile", null, List.of(), "fx"))
                .addAction(alternateStab("shoot", OWNER))

                .addAction(PlaySoundAction.make("shoot", OWNER, SoundEvents.BLAZE_SHOOT, ONE_D, ONE_D))
                .addAction(ParticleEmitterAction.make("shoot", "projectile", INT.immediate(200), INT.immediate(2), INT.immediate(3), DOUBLE.immediate(0.2D), TRUE, ZERO_VEC3, ParticleTypes.LARGE_SMOKE))
                .addAction(ParticleEmitterAction.make("shoot", "projectile", INT.immediate(200), INT.immediate(4), ONE, ZERO_D, TRUE, ZERO_VEC3, ParticleTypes.LAVA))
                .addAction(ParticleEmitterAction.make("shoot", "projectile", INT.immediate(200), INT.immediate(4), INT.immediate(2), DOUBLE.immediate(0.1D), TRUE, ZERO_VEC3, ParticleTypes.SMOKE))
                .addAction(ParticleEmitterAction.make("shoot", "projectile", INT.immediate(200), INT.immediate(4), INT.immediate(2), DOUBLE.immediate(0.1D), TRUE, ZERO_VEC3, ParticleTypes.FLAME))
                // glowing, slightly pulsing core of the fireball itself
                .addAction(CustomParticleEmitterPositionAction.make(
                        "shoot", "projectile",
                        INT.immediate(24),
                        INT.immediate(200),
                        INT.immediate(0),
                        INT.immediate(0),
                        CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.RELATIVE,
                        List.of(),
                        "dir * (0.25 + 0.08 * sin(to_radians(to_double(age * 30) + phase)))",
                        "vec3(1.0, 0.35 + 0.5 * shade, 0.05)",
                        "0.9",
                        "",
                        List.of(
                                new CustomParticleInitEntry(VEC3, "dir", "normalize(vec3(random_double() - 0.5, random_double() - 0.5, random_double() - 0.5))"),
                                new CustomParticleInitEntry(DOUBLE, "phase", "random_double() * 360.0"),
                                new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                        )
                ))
                // embers left behind along the flight path: rise, cool down from yellow-orange to dark red and fade
                .addAction(CustomParticleEmitterMotionAction.make(
                        "shoot", "projectile",
                        INT.immediate(6),
                        INT.immediate(200),
                        INT.immediate(1),
                        INT.immediate(0),
                        CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE,
                        List.of(),
                        "source_motion * (-t) + dir * 0.2",
                        "dir * 0.02 + vec3(0.0, 0.015, 0.0)",
                        "vec3(1.0 - 0.4 * to_double(age) / to_double(particle_max_age), (0.75 - 0.65 * to_double(age) / to_double(particle_max_age)) * (0.8 + 0.2 * shade), 0.05)",
                        "1.0 - to_double(age) / to_double(particle_max_age)",
                        "10 + next_int(10)",
                        List.of(
                                new CustomParticleInitEntry(DOUBLE, "t", "to_double(index) / 6.0"),
                                new CustomParticleInitEntry(VEC3, "dir", "normalize(vec3(random_double() - 0.5, random_double() - 0.5, random_double() - 0.5))"),
                                new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                        )
                ))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), PROJECTILE))
                .addAction(SetOnFireAction.make("on_entity_hit", ENTITY_HIT, INT.reference("fire_seconds")))
                // every living entity hit counts toward fire_ball_master
                .addAction(FilterLivingTargetsAction.make("on_entity_hit", "hit_living", ENTITY_HIT, FALSE))
                .addAction(GetTargetGroupSizeAction.make("on_entity_hit", "hit_living", "hits"))
                .addAction(AddProgressAction.make("on_entity_hit", OWNER, STRING.immediate(Spells.PROGRESS_FIRE_BALL_HITS.toString()), INT.reference("hits")))
                .addAction(PlaySoundAction.make("fx", HIT_POSITION, SoundEvents.BLAZE_SHOOT, ONE_D, ONE_D))
                .addAction(fxBurst("fx", HIT_POSITION, new String[] {"FF6A00", "FFD23F"}, 24, 0.2, 0.0, 16, 0.02))
                .addAction(SpawnParticlesAction.make("fx", HIT_POSITION, ParticleTypes.LARGE_SMOKE, INT.immediate(3), DOUBLE.immediate(0.2)))
                .addAction(SpawnParticlesAction.make("fx", HIT_POSITION, ParticleTypes.LAVA, ONE, DOUBLE.immediate(0.2)))
                .addAction(SpawnParticlesAction.make("fx", HIT_POSITION, ParticleTypes.SMOKE, INT.immediate(2), DOUBLE.immediate(0.1)))
                .addAction(SpawnParticlesAction.make("fx", HIT_POSITION, ParticleTypes.FLAME, INT.immediate(2), DOUBLE.immediate(0.1)))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_FIRE_BALL_DESC))
                .addTooltip(Component.translatable(Spells.KEY_FIRE_BALL_PROGRESS).withStyle(ChatFormatting.GOLD))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.BLAZE_POWDER)))
        );
        
        CompoundTag blastRecipes = blastFurnaceRecipes();
        addSpell(Spells.BLAST_SMELT, new Spell(modId, "blast_smelt", Spells.KEY_BLAST_SMELT).addParameter(DOUBLE, MANA_COST, 4D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FIND_HAND_ITEM), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "smelt", "_found"), Map.of("item_id", "_item_id", "recipes", "_accepted_items"), Map.of(OWNER.toString(), OWNER_INTERNAL, "item", "_item"), List.of()))
                .addAction(CallFunctionAction.make("smelt", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("smelt", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(BooleanActivationAction.make("smelt", "consume", BOOLEAN.compile(" c_item_costs "), TRUE, FALSE))
                .addAction(ConsumeItemAction.make("consume", "item", ONE))
                .addAction(GiveItemAction.make("smelt", OWNER, ONE, ZERO, null, STRING.compile(" get_nbt_string(recipes, item_id) ")))
                .addAction(fxBurst("smelt", OWNER, new String[] {"FF6A00", "FFD23F"}, 14, 0.12, 1.2, 16, -0.01))
                .addAction(PlaySoundAction.make("smelt", OWNER, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, ONE_D, ONE_D))
                .addParameter(TAG, "recipes", blastRecipes)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_BLAST_SMELT_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(textItemCostComponent(Component.translatable(Spells.KEY_BLAST_SMELT_DESC_COST), 1))
        );

        addSpell(Spells.TRANSFER_MANA, new Spell(modId, "transfer_mana", Spells.KEY_TRANSFER_MANA).addParameter(DOUBLE, MANA_COST, 4D)
                .addParameter(DOUBLE, "speed", 2.5)
                .addParameter(DOUBLE, "range", 25D)
                .addAction(checkManaCosts())
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.SOURCE_ONLY, "looked_at_block", "looked_at_entity", "looked_at_nothing"))
                .addAction(ChaseAction.make("looked_at_entity", OWNER, ENTITY_HIT, DOUBLE.immediate(3D), INT.immediate(200), "", "on_entity_hit", "", "", null, List.of(), "fx"))
                .addAction(PlaySoundAction.make("looked_at_entity", OWNER, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, ONE_D, ONE_D))
                .addAction(playAnimation("looked_at_entity", OWNER, PlayerAnimations.STAB, PlayerAnimations.STAB_1P))
                .addAction(ReplenishManaAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference(MANA_COST)))
                .addAction(PlaySoundAction.make("fx", HIT_POSITION, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, ONE_D, ONE_D))
                .addAction(SpawnParticlesAction.make("fx", HIT_POSITION, ParticleTypes.BUBBLE, INT.immediate(3), DOUBLE.immediate(0.2)))
                .addAction(SpawnParticlesAction.make("fx", HIT_POSITION, ParticleTypes.POOF, INT.immediate(2), DOUBLE.immediate(0.2)))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_TRANSFER_MANA_DESC))
        );
        
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("crit", true);
        addSpell(Spells.BLOW_ARROW, new Spell(modId, "blow_arrow", Spells.KEY_BLOW_ARROW).addParameter(DOUBLE, MANA_COST, 5D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(PutVarAction.makeTag(ACTIVE, tag, "tag"))
                // 1 = everybody can pick the arrow up, 2 = creative only: for shots that do not consume an arrow
                .addAction(GetIsCreativeAction.make(ACTIVE, OWNER, "is_creative"))
                .addAction(PutVarAction.makeInt(ACTIVE, INT.compile(" c_item_costs && !is_creative ? 1 : 2 "), "pickup"))
                .addAction(PutVarAction.makeTag(ACTIVE, TAG.compile(" put_nbt_int(tag, 'pickup', pickup) "), "tag"))
                .addAction(GetEntityUUIDAction.make(ACTIVE, OWNER, "uuid"))
                .addAction(PutVarAction.makeTag(ACTIVE, TAG.compile(" put_nbt_uuid(tag, 'Owner', uuid) "), "tag"))
                .addAction(GetEntityPositionDirectionMotionAction.make(ACTIVE, OWNER, "", "direction", ""))
                .addAction(GetEntityEyePositionAction.make(ACTIVE, OWNER, "position"))
                .addAction(MainhandItemTargetAction.make(ACTIVE, OWNER, "item"))
                .addAction(ActivateAction.make(ACTIVE, "shoot"))
                .addAction(ActivateAction.make(ACTIVE, "potion"))
                .addAction(ActivateAction.make(ACTIVE, "spectral"))
                .addAction(ItemEqualsAction.make("shoot", "item", new ItemStack(Items.ARROW), TRUE, ONE, INT.immediate(-1)))
                .addAction(ItemEqualsAction.make("potion", "item", new ItemStack(Items.TIPPED_ARROW), TRUE, ONE, INT.immediate(-1)))
                .addAction(GetItemTagAction.make("potion", "item", "potion_tag"))
                // the arrow gives this item back on pickup: only 1, not the whole stack in the hand
                .addAction(PutVarAction.makeTag("potion", TAG.compile(" put_nbt_tag(tag, 'item', put_nbt_int(potion_tag, 'count', 1)) "), "tag"))
                .addAction(ActivateAction.make("potion", "shoot"))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(SpawnEntityAction.make("shoot", "arrow", SpellsUtil.objectToString(EntityType.ARROW, BuiltInRegistries.ENTITY_TYPE), "position", VEC3.reference("direction"), VEC3.compile(" 3 * direction "), TAG.reference("tag")))
                .addAction(PlaySoundAction.make("shoot", OWNER, SoundEvents.ARROW_SHOOT, ONE_D, ONE_D))
                .addAction(fxBurst("shoot", "position", new String[] {"C8D6DE", "FFFFFF"}, 8, 0.12, 0.0, 10, 0.0))
                .addAction(fxTrail("shoot", "arrow", new String[] {"C8D6DE", "FFFFFF"}, 2, 60, 0.01, 0.0, 0.0))
                .addAction(ItemEqualsAction.make("spectral", "item", new ItemStack(Items.SPECTRAL_ARROW), TRUE, ONE, INT.immediate(-1)))
                .addAction(CallFunctionAction.make("spectral", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("spectral", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(SpawnEntityAction.make("spectral", "arrow", SpellsUtil.objectToString(EntityType.SPECTRAL_ARROW, BuiltInRegistries.ENTITY_TYPE), "position", VEC3.reference("direction"), VEC3.compile(" 3 * direction "), TAG.reference("tag")))
                .addAction(PlaySoundAction.make("spectral", OWNER, SoundEvents.ARROW_SHOOT, ONE_D, ONE_D))
                .addAction(fxBurst("spectral", "position", new String[] {"FFE45C", "FFF8C8"}, 8, 0.12, 0.0, 10, 0.0))
                .addAction(fxTrail("spectral", "arrow", new String[] {"FFE45C", "FFF8C8"}, 2, 60, 0.01, 0.0, 0.0))
                .addAction(ActivateAction.make("shoot", "consume"))
                .addAction(ActivateAction.make("spectral", "consume"))
                // "consume" is on after any of the arrow shots
                .addAction(playAnimation("consume", OWNER, PlayerAnimations.STAB, PlayerAnimations.STAB_1P))
                .addAction(BooleanActivationAction.make("consume", "consume", BOOLEAN.compile(" c_item_costs "), FALSE, TRUE))
                .addAction(ConsumeItemAction.make("consume", "item", ONE))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_BLOW_ARROW_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.ARROW)))
                .addTooltip(itemCostComponent(Items.TIPPED_ARROW))
                .addTooltip(itemCostComponent(new ItemStack(Items.SPECTRAL_ARROW)))
        );
        
        addPermanentAttributeSpell(Spells.HEALTH_BOOST, Spells.KEY_HEALTH_BOOST, Spells.KEY_HEALTH_BOOST_DESC, DefaultSpellIcon.make(ResourceLocation.parse("textures/mob_effect/" + BuiltInRegistries.MOB_EFFECT.getKey(MobEffects.HEALTH_BOOST.value()).getPath() + ".png")), Attributes.MAX_HEALTH, AttributeModifier.Operation.ADD_VALUE, 4D);
        
        addPermanentAttributeSpell(Spells.MANA_BOOST, Spells.KEY_MANA_BOOST, Spells.KEY_MANA_BOOST_DESC, DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, "textures/mob_effect/" + BuiltInRegisters.MANA_BOOST_EFFECT.getId().getPath() + ".png")), BuiltInRegisters.MAX_MANA_ATTRIBUTE, AttributeModifier.Operation.ADD_VALUE, 4D);
        
        addSpell(Spells.WATER_LEAP, new Spell(modId, "water_leap", Spells.KEY_WATER_LEAP).addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(DOUBLE, "speed", 2.5)
                .addAction(GetEntityEyePositionAction.make(ACTIVE, OWNER, "eye_pos"))
                .addAction(GetBlockAction.make(ACTIVE, OWNER, "feet_block", "", ""))
                .addAction(GetBlockAction.make(ACTIVE, "eye_pos", "eye_block", "", ""))
                .addAction(BooleanActivationAction.make(ACTIVE, ACTIVE, BOOLEAN.compile(" feet_block == '" + BuiltInRegistries.BLOCK.getKey(Blocks.WATER).toString() + "' && eye_block == '" + BuiltInRegistries.BLOCK.getKey(Blocks.WATER).toString() + "' "), FALSE, TRUE))
                .addAction(checkManaCosts())
                .addAction(ResetFallDistanceAction.make(ACTIVE, OWNER))
                .addAction(GetEntityPositionDirectionMotionAction.make(ACTIVE, OWNER, "", "look", ""))
                .addAction(PutVarAction.makeVec3(ACTIVE, VEC3.compile(" (normalize(look + vec3(0, -get_y(look), 0))) * speed "), "direction"))
                .addAction(SetMotionAction.make(ACTIVE, OWNER, VEC3.compile(" vec3(get_x(direction), max(0.5, get_y(look) + 0.5), get_z(direction)) ")))
                .addAction(fxShockwave(ACTIVE, OWNER, new String[] {"2E7DFF", "9AD8FF"}, 24, 0.3, 14))
                .addAction(fxBurst(ACTIVE, OWNER, new String[] {"2E7DFF", "9AD8FF"}, 20, 0.2, 0.5, 16, 0.02))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.ENDER_DRAGON_FLAP, ONE_D, ONE_D))
                .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_WATER_LEAP_DESC))
        );
        
        ResourceLocation resistanceRL = BuiltInRegistries.MOB_EFFECT.getKey(MobEffects.DAMAGE_RESISTANCE.value());
        ResourceLocation waterBreathingRL = BuiltInRegistries.MOB_EFFECT.getKey(MobEffects.WATER_BREATHING.value());
        addSpell(Spells.PERMANENT_AQUA_RESISTANCE, new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(waterBreathingRL.getNamespace(), "textures/mob_effect/" + waterBreathingRL.getPath() + ".png")), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(resistanceRL.getNamespace(), "textures/mob_effect/" + resistanceRL.getPath() + ".png")))), Spells.KEY_PERMANENT_AQUA_RESISTANCE)
                .addAction(ConditionalDeactivationAction.make(LIVING_INCOMING_DAMAGE_VICTIM, BOOLEAN.compile(" damage_type == '" + DamageTypes.MOB_ATTACK.location() + "' ")))
                .addAction(GetEntityEyePositionAction.make(LIVING_INCOMING_DAMAGE_VICTIM, OWNER, "eye_pos"))
                .addAction(GetFluidAction.make(LIVING_INCOMING_DAMAGE_VICTIM, "eye_pos", "fluid_type", "", "", ""))
                .addAction(ConditionalDeactivationAction.make(LIVING_INCOMING_DAMAGE_VICTIM, BOOLEAN.compile(" fluid_type == '" + NeoForgeRegistries.FLUID_TYPES.getKey(Fluids.WATER.getFluidType()) + "' ")))
                .addAction(PutVarAction.makeDouble(LIVING_INCOMING_DAMAGE_VICTIM, DOUBLE.compile(" damage_amount * factor "), "damage_amount"))
                .addAction(fxBurst(LIVING_INCOMING_DAMAGE_VICTIM, OWNER, new String[] {"2E7DFF", "9AD8FF"}, 10, 0.12, 1.0, 12, 0.0))
                .addParameter(DOUBLE, "factor", 0.75D)
                .addEventHook(LIVING_INCOMING_DAMAGE_VICTIM)
                .addTooltip(Component.translatable(Spells.KEY_PERMANENT_AQUA_RESISTANCE_DESC))
        );

        addSpell(Spells.WATER_WHIP, new Spell(modId, "water_whip", Spells.KEY_WATER_WHIP).addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(DOUBLE, "damage", 10.0)
                .addParameter(DOUBLE, "speed", 2.0)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FIND_HAND_ITEM), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "shoot", "_found"), Map.of("item_id", "_item_id"), Map.of(OWNER.toString(), OWNER_INTERNAL, "item", "_item"), List.<CtxVar<?>>of(new CtxVar<>(TAG, "_accepted_items", acceptedItems(Items.WATER_BUCKET)))))
                .addAction(GetItemAttributesAction.make("shoot", "item", "item", "amount", "item_damage", "item_tag"))
                // only a bucket that was actually used up may be refilled on return - else casting with item costs off (or in creative) would turn empty buckets into free water buckets
                .addAction(GetIsCreativeAction.make("shoot", OWNER, "is_creative"))
                .addAction(PutVarAction.makeBoolean("shoot", BOOLEAN.compile(" c_item_costs && !is_creative "), "refill_allowed"))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.CONSUME_ITEM_WITH_REMAINDER), Map.of("shoot", ACTIVE_INTERNAL), Map.of(), Map.of(OWNER.toString(), OWNER_INTERNAL, "item", "_item"), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_remainder", BuiltInRegistries.ITEM.getKey(Items.BUCKET).toString()))))
                .addAction(GetEntityUUIDAction.make("shoot", OWNER, "owner_uuid_return"))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                // the whip is a cast: it lasts while the water is out (at most 50 ticks out + 100 back) and ends when it is back in the bucket
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.START_CAST), Map.of("shoot", ACTIVE_INTERNAL), Map.of(), Map.of(), List.<CtxVar<?>>of(
                        new CtxVar<>(INT, CAST_TIME_INTERNAL, 155),
                        new CtxVar<>(STRING, "_cast_animation", PlayerAnimations.WHIP_HOLD.toString()),
                        new CtxVar<>(STRING, "_cast_animation_1p", PlayerAnimations.WHIP_HOLD_1P.toString()),
                        new CtxVar<>(STRING, "_end_animation", PlayerAnimations.WHIP_RELEASE.toString()),
                        new CtxVar<>(STRING, "_end_animation_1p", PlayerAnimations.WHIP_RELEASE_1P.toString()))))
                // guided by the caster's line of sight on the way out (same reach as before: 50 ticks * 2.0 = 100 blocks)
                .addAction(ShootLosAction.make("shoot", OWNER, DOUBLE.reference("speed"), DOUBLE.immediate(15D), DOUBLE.immediate(64D), DOUBLE.immediate(180D), INT.immediate(50), "", "on_entity_hit", "", "projectile", null, List.of("owner_uuid_return", "refill_allowed", SPELL_SLOT.name, CAST_DATA_INTERNAL), "return", ""))
                .addAction(fxTrail("shoot", "projectile", new String[] {"2673F2", "66BFFF"}, 10, 70, 0.02, 0.0, 0.01))
                .addAction(fxCore("shoot", "projectile", new String[] {"2673F2", "66BFFF"}, 20, 0.18, 50))
                .addAction(fxBurst("shoot", OWNER, new String[] {"2673F2", "66BFFF"}, 12, 0.12, 1.4, 14, 0.04))
                .addAction(PlaySoundAction.make("shoot", OWNER, SoundEvents.BUCKET_EMPTY, ONE_D, ONE_D))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), PROJECTILE))
                .addAction(CopyTargetsAction.make("return", "position", HIT_POSITION))
                .addAction(SpawnParticlesAction.make("return", "position", ParticleTypes.SPLASH, INT.immediate(20), DOUBLE.immediate(0.3)))
                .addAction(fxBurst("return", "position", new String[] {"2673F2", "66BFFF"}, 20, 0.2, 0.0, 16, 0.05))
                .addAction(EntityUUIDTargetAction.make("return", "return_target", STRING.reference("owner_uuid_return")))
                // the way back is not guided; any end other than reaching the caster loses the water
                .addAction(HomeAction.make("return", "position", "return_target", DOUBLE.reference("speed"), DOUBLE.immediate(15D), INT.immediate(100), "stream_lost", "on_entity_hit_return", "stream_lost", "", "projectile", null, List.of("owner_uuid_return", "refill_allowed", SPELL_SLOT.name, CAST_DATA_INTERNAL), ""))
                .addAction(fxTrail("return", "projectile", new String[] {"2673F2", "66BFFF"}, 10, 120, 0.02, 0.0, 0.01))
                .addAction(fxCore("return", "projectile", new String[] {"2673F2", "66BFFF"}, 20, 0.18, 100))
                .addAction(GetEntityTypeAction.make("on_entity_hit_return", ENTITY_HIT, "", "", "is_player"))
                .addAction(GetEntityUUIDAction.make("on_entity_hit_return", ENTITY_HIT, "hit_uuid"))
                .addAction(BooleanActivationAction.make("on_entity_hit_return", "returned", BOOLEAN.compile(" is_player && hit_uuid == owner_uuid_return "), TRUE, FALSE))
                .addAction(BooleanActivationAction.make("on_entity_hit_return", "stream_lost", BOOLEAN.compile(" !is_player || hit_uuid != owner_uuid_return "), TRUE, FALSE))
                // the return projectile has no owner: find the caster by UUID
                .addAction(EntityUUIDTargetAction.make("returned", "player", STRING.reference("owner_uuid_return")))
                .addAction(EntityUUIDTargetAction.make("stream_lost", "player", STRING.reference("owner_uuid_return")))
                // back in the bucket: the cast is done - unless it was interrupted in the meantime, then the water is just gone
                .addAction(CallFunctionAction.make("returned", getFunction(SpellFunctions.FINISH_CAST), Map.of("returned", ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make("returned", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("returned", ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(BooleanActivationAction.make("returned", "refill", BOOLEAN.compile(" refill_allowed "), TRUE, FALSE))
                // the water ran out or hit something else on the way back: interrupted (any cast still going on, no damage needed)
                .addAction(CallFunctionAction.make("stream_lost", getFunction(SpellFunctions.INTERRUPT_CAST), Map.of("stream_lost", ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(BOOLEAN, "_interrupt_on_zero_damage", true))))
                .addAction(CallFunctionAction.make("stream_lost", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("stream_lost", ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(PlaySoundAction.make("stream_lost", "player", SoundEvents.GLASS_BREAK, ONE_D, ONE_D))
                .addAction(fxBurst("stream_lost", "player", new String[] {"2673F2", "66BFFF"}, 10, 0.1, 1.2, 12, 0.04))
                // where the water was lost
                .addAction(SpawnParticlesAction.make("stream_lost", HIT_POSITION, ParticleTypes.SPLASH, INT.immediate(20), DOUBLE.immediate(0.3)))
                .addAction(fxBurst("stream_lost", HIT_POSITION, new String[] {"2673F2", "66BFFF"}, 20, 0.2, 0.0, 16, 0.05))
                // damage while the water is out (delayed run: holder, not owner); the water keeps flying, but is not caught anymore
                .addAction(CopyTargetsAction.make(CAST_INTERRUPTED, "player", HOLDER))
                .addAction(CallFunctionAction.make(CAST_INTERRUPTED, getFunction(SpellFunctions.INTERRUPT_CAST), Map.of(CAST_INTERRUPTED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(CAST_INTERRUPTED, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(CAST_INTERRUPTED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(PlaySoundAction.make(CAST_INTERRUPTED, "player", SoundEvents.GLASS_BREAK, ONE_D, ONE_D))
                .addAction(fxBurst(CAST_INTERRUPTED, "player", new String[] {"2673F2", "66BFFF"}, 10, 0.1, 1.2, 12, 0.04))
                // safety net, the water should be back or lost by now: the cast time ran out
                .addAction(CopyTargetsAction.make(CAST_FINISHED, "player", HOLDER))
                .addAction(CallFunctionAction.make(CAST_FINISHED, getFunction(SpellFunctions.END_CAST), Map.of(CAST_FINISHED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(CAST_FINISHED, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(CAST_FINISHED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(playAnimation(CAST_FINISHED, "player", PlayerAnimations.WHIP_RELEASE, PlayerAnimations.WHIP_RELEASE_1P))
                .addAction(MainhandItemTargetAction.make("refill", ENTITY_HIT, "item"))
                .addAction(ActivateAction.make("refill", "do_refill"))
                .addAction(ItemEqualsAction.make("do_refill", "item", new ItemStack(Items.BUCKET), TRUE, ONE, INT.immediate(-1)))
                .addAction(ActivateAction.make("refill", "refill_offhand"))
                .addAction(DeactivateAction.make("do_refill", "refill_offhand"))
                .addAction(ClearTargetsAction.make("refill_offhand", "item"))
                .addAction(OffhandItemTargetAction.make("refill_offhand", ENTITY_HIT, "item"))
                .addAction(ActivateAction.make("refill_offhand", "do_refill"))
                .addAction(ItemEqualsAction.make("do_refill", "item", new ItemStack(Items.BUCKET), TRUE, ONE, INT.immediate(-1)))
                .addAction(GetItemAttributesAction.make("do_refill", "item", "item", "amount", "item_damage", "item_tag"))
                // like filling a bucket by hand: a single bucket is replaced, from a stack only one is used up and the water bucket goes to the inventory
                .addAction(BooleanActivationAction.make("do_refill", "refill_single", BOOLEAN.compile(" amount == 1 "), TRUE, FALSE))
                .addAction(BooleanActivationAction.make("do_refill", "refill_stack", BOOLEAN.compile(" amount > 1 "), TRUE, FALSE))
                .addAction(OverrideItemAction.make("refill_single", "item", ONE, INT.immediate(-1), TAG.immediate(new CompoundTag()), SpellsUtil.objectToString(Items.WATER_BUCKET, BuiltInRegistries.ITEM)))
                .addAction(ConsumeItemAction.make("refill_stack", "item", ONE))
                .addAction(GiveItemAction.make("refill_stack", "player", ONE, INT.immediate(-1), null, SpellsUtil.objectToString(Items.WATER_BUCKET, BuiltInRegistries.ITEM)))
                .addAction(PlaySoundAction.make("do_refill", "player", SoundEvents.BUCKET_FILL, ONE_D, ONE_D))
                .addAction(fxBurst("do_refill", "player", new String[] {"2673F2", "66BFFF"}, 10, 0.1, 1.2, 12, 0.04))
                // unequip has no cast data: hand over the end animation
                .addAction(CallFunctionAction.make(ON_UNEQUIP, getFunction(SpellFunctions.INTERRUPT_CAST), Map.of(ON_UNEQUIP.toString(), ACTIVE_INTERNAL), Map.of(), Map.of(), List.<CtxVar<?>>of(new CtxVar<>(TAG, CAST_DATA_INTERNAL, net.minecraft.Util.make(new CompoundTag(), t ->
                {
                    t.putString(CAST_DATA_END_ANIMATION, PlayerAnimations.WHIP_RELEASE.toString());
                    t.putString(CAST_DATA_END_ANIMATION_1P, PlayerAnimations.WHIP_RELEASE_1P.toString());
                })))))
                .addEventHook(ACTIVE)
                .addEventHook(ON_UNEQUIP)
                .addTooltip(Component.translatable(Spells.KEY_WATER_WHIP_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.WATER_BUCKET)))
        );


        addSpell(Spells.POTION_SHOT, new Spell(modId, "potion_shot", Spells.KEY_POTION_SHOT).addParameter(DOUBLE, MANA_COST, 5D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FIND_HAND_ITEM), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "shoot", "_found"), Map.of("item_id", "_item_id"), Map.of(OWNER.toString(), OWNER_INTERNAL, "item", "_item"), List.<CtxVar<?>>of(new CtxVar<>(TAG, "_accepted_items", acceptedItems(Items.POTION)))))
                .addAction(GetItemAttributesAction.make("shoot", "item", "item", "amount", "damage", "item_tag"))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.CONSUME_ITEM_WITH_REMAINDER), Map.of("shoot", ACTIVE_INTERNAL), Map.of(), Map.of(OWNER.toString(), OWNER_INTERNAL, "item", "_item"), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_remainder", BuiltInRegistries.ITEM.getKey(Items.GLASS_BOTTLE).toString()))))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.POTION_COLOR), Map.of("shoot", ACTIVE_INTERNAL), Map.of("item_tag", "_item_tag", "potion", "_potion", "potion_color", "_color"), Map.of()))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ShootAction.make("shoot", OWNER, DOUBLE.immediate(2D), ZERO_D, INT.immediate(100), "", "on_entity_hit", "", "projectile", null, List.of("potion", "potion_color"), "impact"))
                // swirling core around the projectile + sparkle trail it leaves behind, both in the potion's color
                .addAction(CustomParticleEmitterPositionAction.make(
                        "shoot", "projectile",
                        INT.immediate(8),
                        INT.immediate(100),
                        INT.immediate(0),
                        CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.RELATIVE,
                        List.of("potion_color"),
                        "vec3(sin(to_radians(to_double(age * 25 + index * 45))), cos(to_radians(to_double(age * 25 + index * 45))), 0.0) * 0.15",
                        "potion_color",
                        "0.9"
                ))
                .addAction(CustomParticleEmitterMotionAction.make(
                        "shoot", "projectile",
                        INT.immediate(3),
                        INT.immediate(100),
                        INT.immediate(1),
                        INT.immediate(0),
                        CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE,
                        List.of("potion_color"),
                        "source_motion * (-t) + dir * 0.1",
                        "dir * 0.015",
                        "potion_color * (0.75 + 0.25 * shade)",
                        "1.0 - to_double(age) / to_double(particle_max_age)",
                        "12 + next_int(6)",
                        List.of(
                                new CustomParticleInitEntry(DOUBLE, "t", "to_double(index) / 3.0"),
                                new CustomParticleInitEntry(VEC3, "dir", "normalize(vec3(random_double() - 0.5, random_double() - 0.5, random_double() - 0.5))"),
                                new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                        )
                ))
                .addAction(PlaySoundAction.make("shoot", OWNER, SoundEvents.BOTTLE_EMPTY, ONE_D, ONE_D))
                .addAction(PlayAnimationAction.make("shoot", OWNER, STRING.immediate(PlayerAnimations.THROW.toString()), STRING.immediate(PlayerAnimations.THROW_1P.toString())))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(ApplyPotionEffectAction.make("on_entity_hit", ENTITY_HIT, STRING.reference("potion")))
                // "impact": any hit or the timeout. Colored burst + splash where it hit
                .addAction(CustomParticleEmitterMotionAction.make(
                        "impact", HIT_POSITION,
                        INT.immediate(20),
                        INT.immediate(20),
                        INT.immediate(0),
                        INT.immediate(0),
                        CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE,
                        List.of("potion_color"),
                        "dir * 0.3",
                        "dir * 0.08 * (1.0 - to_double(age) / to_double(particle_max_age))",
                        "potion_color * (0.75 + 0.25 * shade)",
                        "1.0 - to_double(age) / to_double(particle_max_age)",
                        "15",
                        List.of(
                                new CustomParticleInitEntry(VEC3, "dir", "normalize(vec3(random_double() - 0.5, random_double() - 0.5, random_double() - 0.5))"),
                                new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                        )
                ))
                .addAction(SpawnParticlesAction.make("impact", HIT_POSITION, ParticleTypes.SPLASH, INT.immediate(16), DOUBLE.immediate(0.2)))
                .addAction(PlaySoundAction.make("impact", HIT_POSITION, SoundEvents.SPLASH_POTION_BREAK, ONE_D, ONE_D))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_POTION_SHOT_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(Items.POTION))
        );
        
        addPermanentWalkerSpell(Spells.PERMANENT_FROST_WALKER, Spells.KEY_PERMANENT_FROST_WALKER, Spells.KEY_PERMANENT_FROST_WALKER_DESC, "frost_walker", Fluids.WATER.getFluidType(), Blocks.FROSTED_ICE.defaultBlockState(), true);
        addTemporaryWalkerSpell(Spells.TEMPORARY_FROST_WALKER, Spells.KEY_TEMPORARY_FROST_WALKER, Spells.KEY_TEMPORARY_FROST_WALKER_DESC, "frost_walker", Fluids.WATER.getFluidType(), Blocks.FROSTED_ICE.defaultBlockState(), 16F, true, 400);
        addToggleWalkerSpell(Spells.TOGGLE_FROST_WALKER, Spells.KEY_TOGGLE_FROST_WALKER, Spells.KEY_TOGGLE_FROST_WALKER_DESC, "frost_walker", Fluids.WATER.getFluidType(), Blocks.FROSTED_ICE.defaultBlockState(), 5F, true);
        
        addSpell(Spells.JUMP, new Spell(modId, "jump", Spells.KEY_JUMP).addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(DOUBLE, "speed", 1.5)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ResetFallDistanceAction.make(ACTIVE, OWNER))
                .addAction(GetEntityPositionDirectionMotionAction.make(ACTIVE, OWNER, "", "", "motion"))
                .addAction(SetMotionAction.make(ACTIVE, OWNER, VEC3.compile(" vec3(0, get_y(motion) + speed, 0) ")))
                .addAction(fxShockwave(ACTIVE, OWNER, new String[] {"C8D6DE", "FFFFFF"}, 24, 0.3, 12))
                .addAction(fxBurst(ACTIVE, OWNER, new String[] {"C8D6DE", "FFFFFF"}, 10, 0.1, 0.1, 12, -0.01))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.ENDER_DRAGON_FLAP, ONE_D, ONE_D))
                .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_JUMP_DESC))
        );
        
        addSpell(Spells.MANA_SOLES, new Spell(modId, "mana_soles", Spells.KEY_MANA_SOLES)
                .addAction(BooleanActivationAction.make(LIVING_INCOMING_DAMAGE_VICTIM, "reduce", BOOLEAN.compile(" damage_type == '" + DamageTypes.FALL.location() + "' "), TRUE, TRUE))
                .addAction(GetManaAction.make("reduce", OWNER, "mana", "", ""))
                .addAction(PutVarAction.makeDouble("reduce", DOUBLE.compile(" min(mana, damage_amount) "), "reduce_amount"))
                .addAction(PutVarAction.makeBoolean("reduce", BOOLEAN.compile(" " + EVENT_IS_CANCELED.toString() + " || (reduce_amount >= damage_amount) "), EVENT_IS_CANCELED))
                .addAction(BurnManaAction.make("reduce", OWNER, DOUBLE.reference("reduce_amount")))
                .addAction(PutVarAction.makeDouble("reduce", DOUBLE.compile(" damage_amount - reduce_amount "), "damage_amount"))
                .addAction(fxShockwave("reduce", OWNER, new String[] {"3FD0FF", "B070FF"}, 20, 0.2, 12))
                .addEventHook(LIVING_INCOMING_DAMAGE_VICTIM)
                .addTooltip(Component.translatable(Spells.KEY_MANA_SOLES_DESC))
        );

        addSpell(Spells.FIRE_CHARGE, new Spell(ItemSpellIcon.make(new ItemStack(Items.FIRE_CHARGE)), Spells.KEY_FIRE_CHARGE).addParameter(DOUBLE, MANA_COST, 5D)
                .addAction(checkManaItemCosts(Items.FIRE_CHARGE))
                .addAction(ActivateAction.make(ACTIVE, "shoot"))
                .addAction(GetEntityUUIDAction.make("shoot", OWNER, "uuid"))
                .addAction(GetEntityPositionDirectionMotionAction.make("shoot", OWNER, "", "direction", ""))
                .addAction(PutVarAction.makeTag("shoot", TAG.compile(" put_nbt_uuid(new_tag(), 'Owner', uuid) "), "tag"))
                .addAction(GetEntityEyePositionAction.make("shoot", OWNER, "position"))
                .addAction(SpawnEntityAction.make("shoot", "fire_charge", SpellsUtil.objectToString(EntityType.FIREBALL, BuiltInRegistries.ENTITY_TYPE), "position", VEC3.reference("direction"), VEC3.compile(" direction * 0.2 "), TAG.reference("tag")))
                .addAction(PlaySoundAction.make("shoot", OWNER, SoundEvents.BLAZE_SHOOT, ONE_D, ONE_D))
                .addAction(alternateThrow("shoot", OWNER))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_FIRE_CHARGE_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.FIRE_CHARGE)))
        );
        
        addSpell(Spells.PRESSURIZE, new Spell(modId, "pressurize", Spells.KEY_PRESSURIZE).addParameter(DOUBLE, MANA_COST, 4D)
                .addAction(checkManaCosts())
                .addAction(RangedEntityTargetsAction.make(ACTIVE, "targets", OWNER, DOUBLE.reference("range")))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL), Map.of(), Map.of("targets", "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedKnockbackAction.make(ACTIVE, "targets", DOUBLE.reference("knockback_strength"), OWNER))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.PLAYER_BREATH, ONE_D, ONE_D))
                .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.SPREAD, PlayerAnimations.SPREAD_1P))
                .addAction(fxShockwave(ACTIVE, OWNER, new String[] {"C8D6DE", "FFFFFF"}, 36, 0.5, 14))
                .addAction(fxBurst(ACTIVE, "targets", new String[] {"C8D6DE", "FFFFFF"}, 8, 0.15, 1.0, 10, 0.0))
                .addParameter(DOUBLE, "range", 6D)
                .addParameter(DOUBLE, "knockback_strength", 3D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_PRESSURIZE_DESC))
        );
        
        addSpell(Spells.INSTANT_MINE, new Spell(modId, "instant_mine", Spells.KEY_INSTANT_MINE).addParameter(DOUBLE, MANA_COST, 4D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0F, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, "on_block_hit", "", ""))
                .addAction(GetBlockAction.make("on_block_hit", BLOCK_HIT, "block_before", "", ""))
                .addAction(PlayerHarvestBlockAction.make("on_block_hit", OWNER, BLOCK_HIT, Direction.UP))
                // not "is it air": water can be left behind
                .addAction(GetBlockAction.make("on_block_hit", BLOCK_HIT, "block_after", "", ""))
                .addAction(BooleanActivationAction.make("on_block_hit", "burn_mana", BOOLEAN.compile(" block_after != block_before "), TRUE, FALSE))
                .addAction(CallFunctionAction.make("burn_mana", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("burn_mana", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(fxBurst("burn_mana", BLOCK_HIT, new String[] {"6B4F2A", "B09060"}, 12, 0.12, 0.5, 14, 0.02))
                .addAction(playAnimation("burn_mana", OWNER, PlayerAnimations.WHIP, PlayerAnimations.WHIP_1P))
                .addParameter(DOUBLE, "range", 4D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_INSTANT_MINE_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_REQUIREMENT_TITLE))
                .addTooltip(textItemCostComponent(Component.translatable(Spells.KEY_INSTANT_MINE_DESC_REQUIREMENT), 1))
        );
        
        CompoundTag metalMap = new CompoundTag();
        metalMap.putDouble(BuiltInRegistries.ITEM.getKey(Items.IRON_NUGGET).toString(), Tiers.IRON.getAttackDamageBonus());
        metalMap.putDouble(BuiltInRegistries.ITEM.getKey(Items.GOLD_NUGGET).toString(), Tiers.GOLD.getAttackDamageBonus());
        addSpell(Spells.SPIT_METAL, new Spell(modId, "spit_metal", Spells.KEY_SPIT_METAL).addParameter(DOUBLE, MANA_COST, 4D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FIND_HAND_ITEM), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "shoot", "_found"), Map.of("item_id", "_item_id", "item_damage_map", "_accepted_items"), Map.of(OWNER.toString(), OWNER_INTERNAL, "item", "_item"), List.of()))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("shoot", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(PutVarAction.makeDouble("shoot", DOUBLE.compile(" base_damage + get_nbt_double(item_damage_map, item_id) "), "damage"))
                .addAction(ShootAction.make("shoot", OWNER, DOUBLE.immediate(2D), ZERO_D, INT.immediate(100), "", "on_entity_hit", "", "projectile", null, List.of("damage"), "impact"))
                .addAction(BooleanActivationAction.make("shoot", "consume", BOOLEAN.compile(" c_item_costs "), TRUE, FALSE))
                .addAction(ConsumeItemAction.make("consume", "item", ONE))
                .addAction(PlaySoundAction.make("shoot", OWNER, SoundEvents.LLAMA_SPIT, ONE_D, ONE_D))
                // enough particles to read as one ball: with few random directions they tend to bunch into separate clumps
                .addAction(fxCore("shoot", "projectile", new String[] {"8A8A8A", "E8E8E8"}, 24, 0.12, 100))
                .addAction(fxTrail("shoot", "projectile", new String[] {"8A8A8A", "E8E8E8"}, 2, 100, 0.01, -0.01, 0.0))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), PROJECTILE))
                .addAction(fxBurst("impact", HIT_POSITION, new String[] {"8A8A8A", "E8E8E8"}, 12, 0.15, 0.0, 12, 0.03))
                .addParameter(DOUBLE, "base_damage", 8D)
                .addParameter(TAG, "item_damage_map", metalMap)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_SPIT_METAL_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.IRON_NUGGET)))
                .addTooltip(itemCostComponent(new ItemStack(Items.GOLD_NUGGET)))
        );
        
        addSpell(Spells.FLAMETHROWER, new Spell(modId, "flamethrower", Spells.KEY_FLAMETHROWER).addParameter(DOUBLE, MANA_COST, 7D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.BLAZE_POWDER)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ActivateAction.make(ACTIVE, "success"))
                .addAction(ActivateAction.make("success", "shoot"))
                .addAction(CopyTargetsAction.make("success", "player", OWNER))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.PAY_COSTS), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.BLAZE_POWDER)))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of()))
                // played once, the hold lasts about as long as all repetitions
                .addAction(playAnimation("success", "player", PlayerAnimations.STAB_BOTH_HOLD, PlayerAnimations.STAB_BOTH_HOLD_1P))
                .addAction(CopyTargetsAction.make("on_timeout", "player", HOLDER))
                .addAction(ActivateAction.make("on_timeout", "shoot"))
                .addAction(LabelAction.make("shoot", "loop"))
                .addAction(BooleanActivationAction.make("shoot", "do_shoot", BOOLEAN.compile(" shots_per_repetition > 0 "), TRUE, TRUE))
                .addAction(ShootAction.make("do_shoot", "player", DOUBLE.immediate(2D), DOUBLE.reference("inaccuracy"), INT.immediate(20), "on_block_hit", "on_entity_hit", "", "projectile"))
                .addAction(ParticleEmitterAction.make("do_shoot", "projectile", INT.immediate(20), INT.immediate(4), ONE, ZERO_D, TRUE, ZERO_VEC3, ParticleTypes.LAVA))
                .addAction(ParticleEmitterAction.make("do_shoot", "projectile", INT.immediate(20), ONE, ONE, ZERO_D, TRUE, ZERO_VEC3, ParticleTypes.SMOKE))
                .addAction(fxTrail("do_shoot", "projectile", new String[] {"FF6A00", "FFD23F"}, 3, 20, 0.03, 0.02, 0.0))
                .addAction(PutVarAction.makeInt("do_shoot", INT.compile(" shots_per_repetition - 1 "), "shots_per_repetition"))
                .addAction(JumpAction.make("do_shoot", "loop"))
                .addAction(BooleanActivationAction.make("shoot", "repeat", BOOLEAN.compile(" repetitions > 1 "), TRUE, FALSE))
                .addAction(PlaySoundAction.make("shoot", "player", SoundEvents.BLAZE_SHOOT, ONE_D, ONE_D))
                .addAction(PutVarAction.makeInt("repeat", INT.compile(" repetitions - 1 "), "repetitions"))
                .addAction(AddDelayedSpellAction.make("repeat", "player", "on_timeout", INT.reference("repetition_delay"), STRING.immediate(""), eventHookMap(), List.of("repetitions")))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                // small bursts: many flames hit in a short time
                .addAction(fxBurst("on_block_hit", HIT_POSITION, new String[] {"FF6A00", "FFD23F"}, 6, 0.12, 0.0, 12, 0.02))
                .addAction(fxBurst("on_entity_hit", HIT_POSITION, new String[] {"FF6A00", "FFD23F"}, 6, 0.12, 0.0, 12, 0.02))
                .addAction(SetOnFireAction.make("on_entity_hit", ENTITY_HIT, INT.reference("fire_seconds")))
                .addParameter(INT, "fire_seconds", 10)
                .addParameter(INT, "shots_per_repetition", 3)
                .addParameter(INT, "repetitions", 5)
                .addParameter(INT, "repetition_delay", 4)
                .addParameter(DOUBLE, "inaccuracy", 15D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_FLAMETHROWER_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.BLAZE_POWDER)))
        );
        
        addPermanentWalkerSpell(Spells.PERMANENT_LAVA_WALKER, Spells.KEY_PERMANENT_LAVA_WALKER, Spells.KEY_PERMANENT_LAVA_WALKER_DESC, "lava_walker", Fluids.LAVA.getFluidType(), Blocks.OBSIDIAN.defaultBlockState(), false);
        addTemporaryWalkerSpell(Spells.TEMPORARY_LAVA_WALKER, Spells.KEY_TEMPORARY_LAVA_WALKER, Spells.KEY_TEMPORARY_LAVA_WALKER_DESC, "lava_walker", Fluids.LAVA.getFluidType(), Blocks.OBSIDIAN.defaultBlockState(), 16F, false, 400);
        addToggleWalkerSpell(Spells.TOGGLE_LAVA_WALKER, Spells.KEY_TOGGLE_LAVA_WALKER, Spells.KEY_TOGGLE_LAVA_WALKER_DESC, "lava_walker", Fluids.LAVA.getFluidType(), Blocks.OBSIDIAN.defaultBlockState(), 5F, false);
        
        addSpell(Spells.SILENCE_TARGET, new Spell(DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(BuiltInRegisters.SILENCE_EFFECT.getId().getNamespace(), "textures/mob_effect/" + BuiltInRegisters.SILENCE_EFFECT.getId().getPath() + ".png")), Spells.KEY_SILENCE_TARGET).addParameter(DOUBLE, MANA_COST, 5D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.AMETHYST_SHARD)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "", "on_entity_hit", ""))
                
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.REQUIRE_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets")))
                
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.PAY_COSTS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.AMETHYST_SHARD)))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(ApplyMobEffectAction.make("on_entity_hit", ENTITY_HIT, STRING.immediate(BuiltInRegisters.SILENCE_EFFECT.getId().toString()), INT.compile(" silence_seconds * 20 "), ZERO, FALSE, TRUE, TRUE))
                .addAction(PlaySoundAction.make("on_entity_hit", OWNER, SoundEvents.AMETHYST_CLUSTER_HIT, ONE_D, ONE_D))
                .addAction(playAnimation("on_entity_hit", OWNER, PlayerAnimations.STAB, PlayerAnimations.STAB_1P))
                .addAction(PlaySoundAction.make("on_entity_hit", ENTITY_HIT, SoundEvents.AMETHYST_CLUSTER_BREAK, ONE_D, ONE_D))
                .addAction(fxBurst("on_entity_hit", ENTITY_HIT, new String[] {"8D5BD6", "E3C1FF"}, 18, 0.15, 1.2, 16, 0.0))
                .addEventHook(ACTIVE)
                .addParameter(DOUBLE, "range", 20D)
                .addParameter(INT, "silence_seconds", 15)
                .addTooltip(Component.translatable(Spells.KEY_SILENCE_TARGET_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(Items.AMETHYST_SHARD))
        );
        
        addSpell(Spells.RANDOM_TELEPORT, new Spell(modId, "random_teleport", Spells.KEY_RANDOM_TELEPORT).addParameter(DOUBLE, MANA_COST, 5D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.CHORUS_FRUIT)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FIND_TELEPORT_POSITION), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "success", "_success"), Map.of("range", "_range", "max_attempts", "_max_attempts", "max_inner_attempts", "_max_inner_attempts"), Map.of(OWNER.toString(), "_center", "teleport_position", "_teleport_position")))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.PAY_COSTS), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.CHORUS_FRUIT)))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(PlaySoundAction.make("success", OWNER, SoundEvents.ENDERMAN_TELEPORT, ONE_D, ONE_D))
                .addAction(OffsetBlockAction.make("success", OWNER, "departure", ZERO_VEC3))
                .addAction(fxHelix("success", "departure", FX_ENDER, 24, 0.6, 20))
                .addAction(TeleportToAction.make("success", OWNER, "teleport_position"))
                .addAction(playAnimation("success", OWNER, PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P))
                .addAction(fxHelix("success", OWNER, FX_ENDER, 24, 0.6, 20, CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.ABSOLUTE))
                .addAction(PlaySoundAction.make("success", OWNER, SoundEvents.ENDERMAN_TELEPORT, ONE_D, ONE_D))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.ENDERMAN_SCREAM, ONE_D, ONE_D))
                
                .addParameter(INT, "max_attempts", 10)
                .addParameter(INT, "max_inner_attempts", 10)
                .addParameter(DOUBLE, "range", 32D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_RANDOM_TELEPORT_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.CHORUS_FRUIT)))
        );
        
        addSpell(Spells.FORCED_TELEPORT, new Spell(modId, "forced_teleport", Spells.KEY_FORCED_TELEPORT).addParameter(DOUBLE, MANA_COST, 10D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.CHORUS_FRUIT)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("target_range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "fail", "on_entity_hit", "fail"))
                .addAction(CopyTargetsAction.make("on_entity_hit", "player", ENTITY_HIT))
                
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.REQUIRE_TARGETS), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "fail", "_fail"), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets")))
                
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FIND_TELEPORT_POSITION), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "success", "_success"), Map.of("teleport_range", "_range", "max_attempts", "_max_attempts", "max_inner_attempts", "_max_inner_attempts"), Map.of("player", "_center", "teleport_position", "_teleport_position")))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.PAY_COSTS), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.CHORUS_FRUIT)))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(PlaySoundAction.make("success", "player", SoundEvents.ENDERMAN_TELEPORT, ONE_D, ONE_D))
                .addAction(OffsetBlockAction.make("success", "player", "departure", ZERO_VEC3))
                .addAction(fxHelix("success", "departure", FX_ENDER, 24, 0.6, 20))
                .addAction(TeleportToAction.make("success", "player", "teleport_position"))
                .addAction(playAnimation("success", OWNER, PlayerAnimations.STAB, PlayerAnimations.STAB_1P))
                .addAction(fxHelix("success", "player", FX_ENDER, 24, 0.6, 20, CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.ABSOLUTE))
                .addAction(PlaySoundAction.make("success", "player", SoundEvents.ENDERMAN_TELEPORT, ONE_D, ONE_D))
                .addAction(PlaySoundAction.make("fail", OWNER, SoundEvents.ENDERMAN_SCREAM, ONE_D, ONE_D))
                
                .addParameter(INT, "max_attempts", 10)
                .addParameter(INT, "max_inner_attempts", 10)
                .addParameter(DOUBLE, "teleport_range", 32D)
                .addParameter(DOUBLE, "target_range", 32D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_FORCED_TELEPORT_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.CHORUS_FRUIT)))
        );
        
        addSpell(Spells.TELEPORT, new Spell(modId, "teleport", Spells.KEY_TELEPORT).addParameter(DOUBLE, MANA_COST, 10D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.CHORUS_FRUIT)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ActivateAction.make(ACTIVE, "success"))
                .addAction(LookAtTargetAction.make("success", OWNER, DOUBLE.reference("range"), 0.5F, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, "on_block_hit", "on_entity_hit", "on_miss"))
                .addAction(CopyTargetsAction.make("on_entity_hit", "teleport_position", ENTITY_HIT))
                .addAction(ActivateAction.make("on_entity_hit", "teleport"))
                .addAction(OffsetBlockAction.make("on_block_hit", BLOCK_HIT, "teleport_position", VEC3.immediate(new Vec3(0, 0.5, 0))))
                .addAction(ActivateAction.make("on_block_hit", "teleport"))
                .addAction(CopyTargetsAction.make("on_miss", "teleport_position", HIT_POSITION))
                .addAction(ActivateAction.make("on_miss", "teleport"))
                .addAction(CallFunctionAction.make("teleport", getFunction(SpellFunctions.PAY_COSTS), Map.of("teleport", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.CHORUS_FRUIT)))
                .addAction(CallFunctionAction.make("teleport", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("teleport", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(PlaySoundAction.make("teleport", OWNER, SoundEvents.ENDERMAN_TELEPORT, ONE_D, ONE_D))
                .addAction(OffsetBlockAction.make("teleport", OWNER, "departure", ZERO_VEC3))
                .addAction(fxHelix("teleport", "departure", FX_ENDER, 24, 0.6, 20))
                .addAction(TeleportToAction.make("teleport", OWNER, "teleport_position"))
                .addAction(playAnimation("teleport", OWNER, PlayerAnimations.STAB, PlayerAnimations.STAB_1P))
                .addAction(fxHelix("teleport", OWNER, FX_ENDER, 24, 0.6, 20, CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.ABSOLUTE))
                .addAction(PlaySoundAction.make("teleport", OWNER, SoundEvents.ENDERMAN_TELEPORT, ONE_D, ONE_D))
                .addParameter(DOUBLE, "range", 32D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_TELEPORT_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.CHORUS_FRUIT)))
        );
        
        addSpell(Spells.LIGHTNING_STRIKE, new Spell(modId, "lightning_strike", Spells.KEY_LIGHTNING_STRIKE).addParameter(DOUBLE, MANA_COST, 8D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.COPPER_INGOT)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "on_block_hit", "on_entity_hit", ""))
                
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.REQUIRE_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets")))
                
                .addAction(CopyTargetsAction.make("on_block_hit", "position", BLOCK_HIT))
                .addAction(CopyTargetsAction.make("on_entity_hit", "position", ENTITY_HIT))
                .addAction(ActivateAction.make("on_block_hit", "on_hit"))
                .addAction(ActivateAction.make("on_entity_hit", "on_hit"))
                
                .addAction(CallFunctionAction.make("on_hit", getFunction(SpellFunctions.PAY_COSTS), Map.of("on_hit", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.COPPER_INGOT)))
                .addAction(CallFunctionAction.make("on_hit", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("on_hit", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(SpawnEntityAction.make("on_hit", "", SpellsUtil.objectToString(EntityType.LIGHTNING_BOLT, BuiltInRegistries.ENTITY_TYPE), "position", ZERO_VEC3, ZERO_VEC3, null))
                .addAction(fxShockwave("on_hit", "position", new String[] {"9FD8FF", "FFFFFF"}, 32, 0.4, 12))
                .addAction(playAnimation("on_hit", OWNER, PlayerAnimations.STAB, PlayerAnimations.STAB_1P))
                .addAction(fxBurst("on_hit", "position", new String[] {"9FD8FF", "FFFFFF"}, 24, 0.35, 0.5, 12, 0.0))
                .addParameter(DOUBLE, "range", 200D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_LIGHTNING_STRIKE_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.COPPER_INGOT)))
        );
        
        addSpell(Spells.DRAIN_FLAME, new Spell(modId, "drain_flame", Spells.KEY_DRAIN_FLAME)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0F, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, "on_block_hit", "", ""))
                .addAction(CubeBlockTargetsAction.make("on_block_hit", BLOCK_HIT, "blocks", VEC3.compile(" vec3(-radius, -radius, -radius) "), VEC3.compile(" vec3(radius, radius, radius) ")))
                .addAction(playAnimation("on_block_hit", OWNER, PlayerAnimations.PULL, PlayerAnimations.PULL_1P))
                .addAction(LabelAction.make("on_block_hit", "loop"))
                .addAction(ClearTargetsAction.make("on_block_hit", "block_to_check"))
                .addAction(PickTargetAction.make("on_block_hit", "block_to_check", "blocks", true, true))
                .addAction(GetBlockAction.make("on_block_hit", "block_to_check", "block_type", "", ""))
                .addAction(BooleanActivationAction.make("on_block_hit", "success", BOOLEAN.compile(" block_type == '" + BuiltInRegistries.BLOCK.getKey(Blocks.FIRE).toString() + "' || block_type == '" + BuiltInRegistries.BLOCK.getKey(Blocks.SOUL_FIRE) + "' "), TRUE, FALSE))
                .addAction(DeactivateAction.make("success", "on_block_hit"))
                .addAction(GetTargetGroupSizeAction.make("on_block_hit", "blocks", "size"))
                .addAction(BranchAction.make("on_block_hit", "loop", BOOLEAN.compile(" size > 0 ")))
                .addAction(RemoveBlockAction.make("success", "block_to_check"))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(PlaySoundAction.make("success", OWNER, SoundEvents.FIRE_EXTINGUISH, ONE_D, ONE_D))
                .addAction(PlaySoundAction.make("success", "block_to_check", SoundEvents.FIRE_EXTINGUISH, ONE_D, ONE_D))
                .addAction(ChaseAction.make("success", "block_to_check", OWNER, ONE_D, INT.immediate(100), "", "owner_hit", "", "flame"))
                .addAction(fxBurst("success", "block_to_check", new String[] {"303030", "7A7A7A"}, 10, 0.08, 0.3, 16, -0.02))
                .addAction(fxCore("success", "flame", new String[] {"FF6A00", "FFD23F"}, 24, 0.12, 100))
                .addAction(fxTrail("success", "flame", new String[] {"FF6A00", "FFD23F"}, 3, 100, 0.02, 0.02, 0.0))
                .addAction(ApplyMobEffectAction.make("owner_hit", ENTITY_HIT, SpellsUtil.objectToString(BuiltInRegisters.REPLENISHMENT_EFFECT.value(), BuiltInRegistries.MOB_EFFECT), INT.reference("replenishment_duration"), ZERO, FALSE, TRUE, TRUE))
                .addAction(PlaySoundAction.make("owner_hit", ENTITY_HIT, SoundEvents.FIRE_AMBIENT, ONE_D, ONE_D))
                .addAction(fxAura("owner_hit", ENTITY_HIT, new String[] {"3FD0FF", "B070FF"}, 16, 0.5, 20))
                .addParameter(DOUBLE, "range", 50D)
                .addParameter(INT, "replenishment_duration", 100)
                .addParameter(INT, "radius", 1)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_DRAIN_FLAME_DESC))
        );
        
        addSpell(Spells.GROWTH, new Spell(modId, "growth", Spells.KEY_GROWTH).addParameter(DOUBLE, MANA_COST, 4D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.BONE_MEAL)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ActivateAction.make(ACTIVE, "success"))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.PAY_COSTS), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.BONE_MEAL)))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(CubeBlockTargetsAction.make("success", OWNER, "blocks", VEC3.compile(" vec3(-range, -1, -range) "), VEC3.compile(" vec3(range, 1, range) ")))
                .addAction(UseItemOnBlockAction.make("success", OWNER, "blocks", new ItemStack(Items.BONE_MEAL), false, Direction.UP))
                .addAction(SpawnParticlesAction.make("success", "blocks", ParticleTypes.HAPPY_VILLAGER, ONE, DOUBLE.immediate(0.3D)))
                .addAction(fxShockwave("success", OWNER, new String[] {"3DBA2E", "B8F060"}, 32, 0.3, 16))
                .addAction(fxAura("success", OWNER, new String[] {"3DBA2E", "B8F060"}, 16, 0.6, 20))
                .addAction(PlaySoundAction.make("success", OWNER, SoundEvents.BONE_MEAL_USE, ONE_D, ONE_D))
                .addAction(playAnimation("success", OWNER, PlayerAnimations.SLAM, PlayerAnimations.SLAM_1P))
                .addParameter(INT, "range", 3)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_GROWTH_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.BONE_MEAL)))
        );
        
        addSpell(Spells.GHAST, new Spell(AdvancedSpellIcon.make(ResourceLocation.parse("textures/entity/ghast/ghast_shooting.png"), 16, 16, 16, 16, 64, 32), Spells.KEY_GHAST).addParameter(DOUBLE, MANA_COST, 4D)
                .addParameter(INT, CAST_TIME, 20)
                .addParameter(DOUBLE, "cast_speed", -0.5D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.FIRE_CHARGE)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ActivateAction.make(ACTIVE, "success"))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.PAY_COSTS), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.FIRE_CHARGE)))
                // casting: paid now, the fireball comes on "cast" once the cast time is over - unless damage interrupts it
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.START_CAST), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(PlaySoundAction.make("success", OWNER, SoundEvents.GHAST_WARN, ONE_D, ONE_D))
                .addAction(fxImplode("success", OWNER, new String[] {"FF6A00", "FFD23F"}, 24, 1.5, 1.4, 20, CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.ABSOLUTE))

                // the cast's delayed runs (and unequip) all work on "player"
                .addAction(CopyTargetsAction.make(CAST_FINISHED, "player", HOLDER))
                .addAction(CopyTargetsAction.make(CAST_INTERRUPTED, "player", HOLDER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))

                // interrupted: by damage (cooldown starts) or by unequipping (no cooldown, the slot is being emptied)
                .addAction(CallFunctionAction.make(CAST_INTERRUPTED, getFunction(SpellFunctions.INTERRUPT_CAST), Map.of(CAST_INTERRUPTED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(ON_UNEQUIP, getFunction(SpellFunctions.INTERRUPT_CAST), Map.of(ON_UNEQUIP.toString(), ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(CAST_INTERRUPTED, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(CAST_INTERRUPTED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(PlaySoundAction.make(CAST_INTERRUPTED, "player", SoundEvents.GLASS_BREAK, ONE_D, ONE_D))
                .addAction(fxBurst(CAST_INTERRUPTED, "player", new String[] {"303030", "7A7A7A"}, 16, 0.12, 1.4, 14, -0.01))

                // cast time over: the fireball
                .addAction(CallFunctionAction.make(CAST_FINISHED, getFunction(SpellFunctions.END_CAST), Map.of(CAST_FINISHED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(CAST_FINISHED, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(CAST_FINISHED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(GetEntityUUIDAction.make(CAST_FINISHED, "player", "uuid"))
                .addAction(GetEntityPositionDirectionMotionAction.make(CAST_FINISHED, "player", "", "direction", ""))
                .addAction(PutVarAction.makeTag(CAST_FINISHED, TAG.compile(" put_nbt_uuid(new_tag(), 'Owner', uuid) "), "tag"))
                .addAction(GetEntityEyePositionAction.make(CAST_FINISHED, "player", "position"))
                .addAction(SpawnEntityAction.make(CAST_FINISHED, "fire_charge", SpellsUtil.objectToString(EntityType.FIREBALL, BuiltInRegistries.ENTITY_TYPE), "position", VEC3.reference("direction"), VEC3.compile(" direction * 0.2 "), TAG.reference("tag")))
                .addAction(PlaySoundAction.make(CAST_FINISHED, "player", SoundEvents.GHAST_SHOOT, ONE_D, ONE_D))
                .addAction(playAnimation(CAST_FINISHED, "player", PlayerAnimations.STAB_BOTH, PlayerAnimations.STAB_BOTH_1P))
                .addAction(fxBurst(CAST_FINISHED, "position", new String[] {"FF6A00", "FFD23F"}, 16, 0.2, 0.0, 12, 0.0))
                .addAction(fxTrail(CAST_FINISHED, "fire_charge", new String[] {"FF6A00", "FFD23F"}, 3, 100, 0.03, 0.02, 0.0))
                .addEventHook(ACTIVE)
                .addEventHook(ON_UNEQUIP)
                .addTooltip(Component.translatable(Spells.KEY_GHAST_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.FIRE_CHARGE)))
        );
        
        addSpell(Spells.ENDER_ARMY, new Spell(modId, "ender_army", Spells.KEY_ENDER_ARMY).addParameter(DOUBLE, MANA_COST, 20D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.DRAGON_HEAD)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ActivateAction.make(ACTIVE, "success"))
                .addAction(LookAtTargetAction.make("success", OWNER, DOUBLE.reference("target_range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "", "on_entity_hit", ""))
                
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.REQUIRE_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets")))
                
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.PAY_COSTS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.DRAGON_HEAD)))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(RangedEntityTargetsAction.make("on_entity_hit", "targets", ENTITY_HIT, DOUBLE.reference("enderman_range")))
                .addAction(playAnimation("on_entity_hit", OWNER, PlayerAnimations.STAB, PlayerAnimations.STAB_1P))
                .addAction(LabelAction.make("on_entity_hit", "loop"))
                .addAction(ClearTargetsAction.make("on_entity_hit", "to_check"))
                .addAction(PickTargetAction.make("on_entity_hit", "to_check", "targets", true, false))
                .addAction(GetEntityTypeAction.make("on_entity_hit", "to_check", "type", "", ""))
                .addAction(BooleanActivationAction.make("on_entity_hit", "move_entity", BOOLEAN.compile(" type == '" + BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.ENDERMAN).toString() + "' "), TRUE, FALSE))
                .addAction(CopyTargetsAction.make("move_entity", "endermen", "to_check"))
                .addAction(DeactivateAction.make("move_entity", "move_entity"))
                .addAction(GetTargetGroupSizeAction.make("on_entity_hit", "targets", "size"))
                .addAction(BranchAction.make("on_entity_hit", "loop", BOOLEAN.compile(" size > 0 ")))
                .addAction(SetMobTargetAction.make("on_entity_hit", ENTITY_HIT, "endermen"))
                .addAction(PlaySoundAction.make("on_entity_hit", OWNER, SoundEvents.ENDERMAN_SCREAM, ONE_D, ONE_D))
                .addAction(PlaySoundAction.make("on_entity_hit", ENTITY_HIT, SoundEvents.ENDERMAN_SCREAM, ONE_D, ONE_D))
                .addAction(fxHelix("on_entity_hit", ENTITY_HIT, FX_ENDER, 32, 0.8, 24))
                .addAction(fxBurst("on_entity_hit", OWNER, FX_ENDER, 16, 0.12, 1.2, 16, 0.0))
                .addAction(fxBurst("on_entity_hit", "endermen", FX_ENDER, 8, 0.1, 2.0, 14, 0.0))
                .addParameter(DOUBLE, "target_range", 50D)
                .addParameter(DOUBLE, "enderman_range", 40D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_ENDER_ARMY_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(new ItemStack(Items.DRAGON_HEAD)))
        );
        
        addSpell(Spells.EVOKER_FANGS, new Spell(LayeredSpellIcon.make(ImmutableList.of(
                        AdvancedSpellIcon.make(ResourceLocation.parse("textures/entity/illager/evoker.png"), 26, 2, 2, 4, 64, 64, 0, 2),
                        AdvancedSpellIcon.make(ResourceLocation.parse("textures/entity/illager/evoker.png"), 6, 44, 8, 4, 64, 64, 0, 5),
                        AdvancedSpellIcon.make(ResourceLocation.parse("textures/entity/illager/evoker.png"), 22, 26, 8, 4, 64, 64, 0, 5),
                        AdvancedSpellIcon.make(ResourceLocation.parse("textures/entity/illager/evoker.png"), 8, 8, 8, 10, 64, 64, 0, -2)
                )), Spells.KEY_EVOKER_FANGS).addParameter(DOUBLE, MANA_COST, 6D)
                        .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                        .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                        .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "", "", ""))
                        .addAction(GetEntityUUIDAction.make(ACTIVE, OWNER, "owner_uuid"))
                        .addAction(PutVarAction.makeTag(ACTIVE, TAG.compile(" put_nbt_uuid(new_tag(), 'Owner', owner_uuid) "), "tag"))
                        
                        .addAction(GetPositionAction.make(ACTIVE, HIT_POSITION, "target_pos"))
                        .addAction(GetEntityEyePositionAction.make(ACTIVE, OWNER, "eye_position"))
                        .addAction(GetPositionAction.make(ACTIVE, "eye_position", "player_pos1"))
                        .addAction(GetPositionAction.make(ACTIVE, OWNER, "player_pos2"))
                        .addAction(GetEntityPositionDirectionMotionAction.make(ACTIVE, OWNER, "", "look", ""))
                        .addAction(PutVarAction.makeVec3(ACTIVE, VEC3.compile(" get_y(look) >= 0 ? player_pos2 : player_pos1 "), "player_pos"))
                        .addAction(PutVarAction.makeInt(ACTIVE, INT.compile(" ceil(max(get_y(player_pos), get_y(target_pos))) + 1 "), "max_y"))
                        .addAction(PutVarAction.makeInt(ACTIVE, INT.compile(" floor(min(get_y(player_pos), get_y(target_pos))) - 2 "), "min_y"))
                        .addAction(PutVarAction.makeVec3(ACTIVE, VEC3.compile(" target_pos - player_pos "), "vector"))
                        .addAction(PutVarAction.makeInt(ACTIVE, INT.compile(" max(1, ceil(2 * sqrt(length(vector)))) "), "fangs"))
                        .addAction(PutVarAction.makeInt(ACTIVE, 0, "fangs_spawned"))
                        
                        .addAction(PutVarAction.makeInt(ACTIVE, 1, "fang"))
                        .addAction(LabelAction.make(ACTIVE, "outer_loop"))
                        
                        .addAction(ClearTargetsAction.make(ACTIVE, "position"))
                        .addAction(PutVarAction.makeVec3(ACTIVE, VEC3.compile(" (vector * fang) / fangs "), "offset"))
                        
                        .addAction(ClearTargetsAction.make(ACTIVE, "position"))
                        .addAction(OffsetBlockAction.make(ACTIVE, "eye_position", "position", VEC3.reference("offset")))
                        .addAction(GetPositionAction.make(ACTIVE, "position", "position_var"))
                        .addAction(PutVarAction.makeDouble(ACTIVE, DOUBLE.compile(" get_x(position_var) "), "x"))
                        .addAction(PutVarAction.makeDouble(ACTIVE, DOUBLE.compile(" get_z(position_var) "), "z"))
                        .addAction(PutVarAction.moveInt(ACTIVE, "max_y", "y"))
                        
                        .addAction(ActivateAction.make(ACTIVE, "repeat"))
                        .addAction(DeactivateAction.make(ACTIVE, "success"))
                        .addAction(LabelAction.make(ACTIVE, "inner_loop"))
                        
                        .addAction(ClearTargetsAction.make(ACTIVE, "block"))
                        .addAction(PositionToTargetAction.make(ACTIVE, "block", VEC3.compile(" vec3(x, y, z) ")))
                        .addAction(GetBlockAttributesAction.make(ACTIVE, "block", "", "", "has_collider"))
                        .addAction(BooleanActivationAction.make(ACTIVE, "success", BOOLEAN.reference("has_collider"), TRUE, FALSE))
                        
                        .addAction(ClearTargetsAction.make("success", "above"))
                        .addAction(PositionToTargetAction.make("success", "above", VEC3.compile(" vec3(x, y + 1, z) ")))
                        .addAction(PutVarAction.makeTag("success", TAG.compile(" put_nbt_int(tag, 'Warmup', fang) "), "delayed_tag"))
                        .addAction(SpawnEntityAction.make("success", "", STRING.immediate(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.EVOKER_FANGS).toString()), "above", VEC3.reference("look"), ZERO_VEC3, TAG.reference("delayed_tag")))
                        .addAction(PutVarAction.makeInt("success", INT.compile(" fangs_spawned + 1 "), "fangs_spawned"))
                        
                        .addAction(DeactivateAction.make("success", "repeat"))
                        .addAction(PutVarAction.makeInt("repeat", INT.compile(" y - 1 "), "y"))
                        .addAction(BranchAction.make("repeat", "inner_loop", BOOLEAN.compile(" y >= min_y ")))
                        
                        .addAction(PutVarAction.makeInt(ACTIVE, INT.compile(" fang + 1 "), "fang"))
                        .addAction(BranchAction.make(ACTIVE, "outer_loop", BOOLEAN.compile(" fang <= fangs ")))
                        .addAction(BooleanActivationAction.make(ACTIVE, ACTIVE, BOOLEAN.compile(" fangs_spawned > 0 "), FALSE, TRUE))
                        .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                        .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                        .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.SLAM, PlayerAnimations.SLAM_1P))

                        .addParameter(DOUBLE, "range", 20D)
                        .addEventHook(ACTIVE)
                        .addTooltip(Component.translatable(Spells.KEY_EVOKER_FANGS_DESC))
        );
        
        addSpell(Spells.POCKET_ROCKET, new Spell(ItemSpellIcon.make(new ItemStack(Items.FIREWORK_ROCKET)), Spells.KEY_POCKET_ROCKET).addParameter(DOUBLE, MANA_COST, 8D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COSTS), Map.of(), Map.of(), Map.of(), itemCostOverride(Items.GUNPOWDER)))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ActivateAction.make(ACTIVE, "success"))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.PAY_COSTS), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of(), itemCostOverride(Items.GUNPOWDER)))
                .addAction(CallFunctionAction.make("success", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("success", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(LabelAction.make("success", "loop"))
                .addAction(PutVarAction.makeInt("success", INT.compile(" repetitions - 1 "), "repetitions"))
                .addAction(AddDelayedSpellAction.make("success", OWNER, "fire", INT.compile(" repetitions * time_delay_ticks "), STRING.immediate(""), eventHookMap()))
                .addAction(BranchAction.make("success", "loop", BOOLEAN.compile(" repetitions > 1 ")))
                .addAction(CopyTargetsAction.make("success", "player", OWNER))
                .addAction(CopyTargetsAction.make("fire", "player", HOLDER))
                .addAction(ActivateAction.make("success", "fire"))
                .addAction(UseItemAction.make("fire", "player", new ItemStack(Items.FIREWORK_ROCKET), false))
                .addAction(fxBurst("fire", "player", new String[] {"FF6A00", "FFD23F"}, 12, 0.15, 0.5, 14, 0.03))
                .addParameter(INT, "repetitions", 4)
                .addParameter(INT, "time_delay_ticks", 30)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_POCKET_ROCKET_DESC))
                .addTooltip(Component.empty())
                .addTooltip(itemCostTitle(KEY_HAND_ITEM_COST_TITLE))
                .addTooltip(itemCostComponent(Items.GUNPOWDER))
        );
        
        addPermanentEffectSpell(Spells.PERMANENT_REPLENISHMENT, Spells.KEY_PERMANENT_REPLENISHMENT, Spells.KEY_PERMANENT_REPLENISHMENT_DESC, BuiltInRegisters.REPLENISHMENT_EFFECT, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_REPLENISHMENT, Spells.KEY_TEMPORARY_REPLENISHMENT, Spells.KEY_TEMPORARY_REPLENISHMENT_DESC, BuiltInRegisters.REPLENISHMENT_EFFECT, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_REPLENISHMENT, Spells.KEY_TOGGLE_REPLENISHMENT, Spells.KEY_TOGGLE_REPLENISHMENT_DESC, BuiltInRegisters.REPLENISHMENT_EFFECT, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_MAGIC_IMMUNE, Spells.KEY_PERMANENT_MAGIC_IMMUNE, Spells.KEY_PERMANENT_MAGIC_IMMUNE_DESC, BuiltInRegisters.MAGIC_IMMUNE_EFFECT, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_MAGIC_IMMUNE, Spells.KEY_TEMPORARY_MAGIC_IMMUNE, Spells.KEY_TEMPORARY_MAGIC_IMMUNE_DESC, BuiltInRegisters.MAGIC_IMMUNE_EFFECT, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_MAGIC_IMMUNE, Spells.KEY_TOGGLE_MAGIC_IMMUNE, Spells.KEY_TOGGLE_MAGIC_IMMUNE_DESC, BuiltInRegisters.MAGIC_IMMUNE_EFFECT, 7F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_SPEED, Spells.KEY_PERMANENT_SPEED, Spells.KEY_PERMANENT_SPEED_DESC, MobEffects.MOVEMENT_SPEED, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_SPEED, Spells.KEY_TEMPORARY_SPEED, Spells.KEY_TEMPORARY_SPEED_DESC, MobEffects.MOVEMENT_SPEED, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_SPEED, Spells.KEY_TOGGLE_SPEED, Spells.KEY_TOGGLE_SPEED_DESC, MobEffects.MOVEMENT_SPEED, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_JUMP_BOOST, Spells.KEY_PERMANENT_JUMP_BOOST, Spells.KEY_PERMANENT_JUMP_BOOST_DESC, MobEffects.JUMP, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_JUMP_BOOST, Spells.KEY_TEMPORARY_JUMP_BOOST, Spells.KEY_TEMPORARY_JUMP_BOOST_DESC, MobEffects.JUMP, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_JUMP_BOOST, Spells.KEY_TOGGLE_JUMP_BOOST, Spells.KEY_TOGGLE_JUMP_BOOST_DESC, MobEffects.JUMP, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_DOLPHINS_GRACE, Spells.KEY_PERMANENT_DOLPHINS_GRACE, Spells.KEY_PERMANENT_DOLPHINS_GRACE_DESC, MobEffects.DOLPHINS_GRACE, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_DOLPHINS_GRACE, Spells.KEY_TEMPORARY_DOLPHINS_GRACE, Spells.KEY_TEMPORARY_DOLPHINS_GRACE_DESC, MobEffects.DOLPHINS_GRACE, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_DOLPHINS_GRACE, Spells.KEY_TOGGLE_DOLPHINS_GRACE, Spells.KEY_TOGGLE_DOLPHINS_GRACE_DESC, MobEffects.DOLPHINS_GRACE, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_WATER_BREATHING, Spells.KEY_PERMANENT_WATER_BREATHING, Spells.KEY_PERMANENT_WATER_BREATHING_DESC, MobEffects.WATER_BREATHING, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_WATER_BREATHING, Spells.KEY_TEMPORARY_WATER_BREATHING, Spells.KEY_TEMPORARY_WATER_BREATHING_DESC, MobEffects.WATER_BREATHING, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_WATER_BREATHING, Spells.KEY_TOGGLE_WATER_BREATHING, Spells.KEY_TOGGLE_WATER_BREATHING_DESC, MobEffects.WATER_BREATHING, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_SLOW_FALLING, Spells.KEY_PERMANENT_SLOW_FALLING, Spells.KEY_PERMANENT_SLOW_FALLING_DESC, MobEffects.SLOW_FALLING, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_SLOW_FALLING, Spells.KEY_TEMPORARY_SLOW_FALLING, Spells.KEY_TEMPORARY_SLOW_FALLING_DESC, MobEffects.SLOW_FALLING, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_SLOW_FALLING, Spells.KEY_TOGGLE_SLOW_FALLING, Spells.KEY_TOGGLE_SLOW_FALLING_DESC, MobEffects.SLOW_FALLING, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_HASTE, Spells.KEY_PERMANENT_HASTE, Spells.KEY_PERMANENT_HASTE_DESC, MobEffects.DIG_SPEED, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_HASTE, Spells.KEY_TEMPORARY_HASTE, Spells.KEY_TEMPORARY_HASTE_DESC, MobEffects.DIG_SPEED, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_HASTE, Spells.KEY_TOGGLE_HASTE, Spells.KEY_TOGGLE_HASTE_DESC, MobEffects.DIG_SPEED, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_REGENERATION, Spells.KEY_PERMANENT_REGENERATION, Spells.KEY_PERMANENT_REGENERATION_DESC, MobEffects.REGENERATION, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_REGENERATION, Spells.KEY_TEMPORARY_REGENERATION, Spells.KEY_TEMPORARY_REGENERATION_DESC, MobEffects.REGENERATION, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_REGENERATION, Spells.KEY_TOGGLE_REGENERATION, Spells.KEY_TOGGLE_REGENERATION_DESC, MobEffects.REGENERATION, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_FIRE_RESISTANCE, Spells.KEY_PERMANENT_FIRE_RESISTANCE, Spells.KEY_PERMANENT_FIRE_RESISTANCE_DESC, MobEffects.FIRE_RESISTANCE, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_FIRE_RESISTANCE, Spells.KEY_TEMPORARY_FIRE_RESISTANCE, Spells.KEY_TEMPORARY_FIRE_RESISTANCE_DESC, MobEffects.FIRE_RESISTANCE, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_FIRE_RESISTANCE, Spells.KEY_TOGGLE_FIRE_RESISTANCE, Spells.KEY_TOGGLE_FIRE_RESISTANCE_DESC, MobEffects.FIRE_RESISTANCE, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_NIGHT_VISION, Spells.KEY_PERMANENT_NIGHT_VISION, Spells.KEY_PERMANENT_NIGHT_VISION_DESC, MobEffects.NIGHT_VISION, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_NIGHT_VISION, Spells.KEY_TEMPORARY_NIGHT_VISION, Spells.KEY_TEMPORARY_NIGHT_VISION_DESC, MobEffects.NIGHT_VISION, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_NIGHT_VISION, Spells.KEY_TOGGLE_NIGHT_VISION, Spells.KEY_TOGGLE_NIGHT_VISION_DESC, MobEffects.NIGHT_VISION, 4F, 50, 0);

        MutableComponent flightComponent = Component.translatable(NeoForgeMod.CREATIVE_FLIGHT.value().getDescriptionId());
        ResourceLocation flightAttributeRL = BuiltInRegistries.ATTRIBUTE.getKey(NeoForgeMod.CREATIVE_FLIGHT.value());
        String flightModifierIDCode = " '" + SpellsAndShields.MOD_ID + ":" + flightAttributeRL.getPath() + "_' + " + SPELL_SLOT;
        Spell flightSpell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TOGGLE_ICON_RL), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(modId, "textures/spell/flight.png")))), Component.translatable(Spells.KEY_TOGGLE_FLIGHT)).addParameter(DOUBLE, MANA_COST, 8D)
                .addAction(HasCooldownAction.make(ACTIVE, OWNER, INT.reference(SPELL_SLOT)))

                .addAction(CopyTargetsAction.make(ACTIVE, "player", OWNER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make(LIVING_DAMAGE_POST_VICTIM, "player", OWNER))
                .addAction(CopyTargetsAction.make("apply", "player", HOLDER));

        addToggleAttributeCore(flightSpell, "toggle" + flightAttributeRL.getPath(), flightModifierIDCode, List.of(ON_UNEQUIP, LIVING_DAMAGE_POST_VICTIM), false);

        // every damage puts it on cooldown, on or off
        flightSpell.addAction(SetCooldownAction.make(LIVING_DAMAGE_POST_VICTIM, "player", INT.reference(SPELL_SLOT), INT.reference("cooldown")))
                .addParameter(STRING, "attribute", flightAttributeRL.toString())
                .addParameter(DOUBLE, "value", 1D)
                .addParameter(STRING, "operation", SpellsUtil.operationToString(AttributeModifier.Operation.ADD_VALUE))
                .addParameter(INT, "duration", 5 * 20)
                .addParameter(INT, "cooldown", 15 * 20)
                .addEventHook(ACTIVE)
                .addEventHook(ON_UNEQUIP)
                .addEventHook(LIVING_DAMAGE_POST_VICTIM)
                .addTooltip(Component.translatable(Spells.KEY_TOGGLE_FLIGHT_DESC))
                .addTooltip(Component.empty())
                .addTooltip(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE))
                .addTooltip(Component.translatable("attribute.modifier.plus." + AttributeModifier.Operation.ADD_VALUE.id(), ATTRIBUTE_MODIFIER_FORMAT.format(1D), flightComponent.copy()).withStyle(ChatFormatting.BLUE));

        addSpell(Spells.TOGGLE_FLIGHT, flightSpell, SpellKind.TOGGLE);

        addPermanentEffectSpell(Spells.PERMANENT_STRENGTH, Spells.KEY_PERMANENT_STRENGTH, Spells.KEY_PERMANENT_STRENGTH_DESC, MobEffects.DAMAGE_BOOST, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_STRENGTH, Spells.KEY_TEMPORARY_STRENGTH, Spells.KEY_TEMPORARY_STRENGTH_DESC, MobEffects.DAMAGE_BOOST, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_STRENGTH, Spells.KEY_TOGGLE_STRENGTH, Spells.KEY_TOGGLE_STRENGTH_DESC, MobEffects.DAMAGE_BOOST, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_RESISTANCE, Spells.KEY_PERMANENT_RESISTANCE, Spells.KEY_PERMANENT_RESISTANCE_DESC, MobEffects.DAMAGE_RESISTANCE, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_RESISTANCE, Spells.KEY_TEMPORARY_RESISTANCE, Spells.KEY_TEMPORARY_RESISTANCE_DESC, MobEffects.DAMAGE_RESISTANCE, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_RESISTANCE, Spells.KEY_TOGGLE_RESISTANCE, Spells.KEY_TOGGLE_RESISTANCE_DESC, MobEffects.DAMAGE_RESISTANCE, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_INVISIBILITY, Spells.KEY_PERMANENT_INVISIBILITY, Spells.KEY_PERMANENT_INVISIBILITY_DESC, MobEffects.INVISIBILITY, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_INVISIBILITY, Spells.KEY_TEMPORARY_INVISIBILITY, Spells.KEY_TEMPORARY_INVISIBILITY_DESC, MobEffects.INVISIBILITY, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_INVISIBILITY, Spells.KEY_TOGGLE_INVISIBILITY, Spells.KEY_TOGGLE_INVISIBILITY_DESC, MobEffects.INVISIBILITY, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_GLOWING, Spells.KEY_PERMANENT_GLOWING, Spells.KEY_PERMANENT_GLOWING_DESC, MobEffects.GLOWING, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_GLOWING, Spells.KEY_TEMPORARY_GLOWING, Spells.KEY_TEMPORARY_GLOWING_DESC, MobEffects.GLOWING, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_GLOWING, Spells.KEY_TOGGLE_GLOWING, Spells.KEY_TOGGLE_GLOWING_DESC, MobEffects.GLOWING, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_LUCK, Spells.KEY_PERMANENT_LUCK, Spells.KEY_PERMANENT_LUCK_DESC, MobEffects.LUCK, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_LUCK, Spells.KEY_TEMPORARY_LUCK, Spells.KEY_TEMPORARY_LUCK_DESC, MobEffects.LUCK, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_LUCK, Spells.KEY_TOGGLE_LUCK, Spells.KEY_TOGGLE_LUCK_DESC, MobEffects.LUCK, 4F, 50, 0);
        
        addPermanentEffectSpell(Spells.PERMANENT_CONDUIT_POWER, Spells.KEY_PERMANENT_CONDUIT_POWER, Spells.KEY_PERMANENT_CONDUIT_POWER_DESC, MobEffects.CONDUIT_POWER, 50, 0);
        addTemporaryEffectSpell(Spells.TEMPORARY_CONDUIT_POWER, Spells.KEY_TEMPORARY_CONDUIT_POWER, Spells.KEY_TEMPORARY_CONDUIT_POWER_DESC, MobEffects.CONDUIT_POWER, 13F, 400, 0);
        addToggleEffectSpell(Spells.TOGGLE_CONDUIT_POWER, Spells.KEY_TOGGLE_CONDUIT_POWER, Spells.KEY_TOGGLE_CONDUIT_POWER_DESC, MobEffects.CONDUIT_POWER, 4F, 50, 0);

        addSpell(Spells.TREMOR, new Spell(modId, "tremor", Spells.KEY_TREMOR).addParameter(DOUBLE, MANA_COST, 5D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.SLAM, PlayerAnimations.SLAM_1P))
                // the impact waits for the arms to hit the ground in the slam animation
                .addAction(AddDelayedSpellAction.make(ACTIVE, OWNER, "impact", INT.reference("impact_delay"), STRING.immediate(""), eventHookMap()))
                .addAction(RangedEntityTargetsAction.make("impact", "targets", HOLDER, DOUBLE.reference("range")))
                .addAction(CallFunctionAction.make("impact", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("impact", ACTIVE_INTERNAL), Map.of(), Map.of("targets", "_targets", HOLDER.toString(), "_source")))
                .addAction(SourcedKnockbackAction.make("impact", "targets", DOUBLE.reference("knockback_strength"), HOLDER))
                .addAction(fxShockwave("impact", HOLDER, new String[] {"6B4F2A", "B09060"}, 48, 0.6, 16))
                .addAction(fxShockwave("impact", HOLDER, new String[] {"6E6E6E", "B4B4B4"}, 32, 0.45, 16))
                .addAction(fxBurst("impact", HOLDER, new String[] {"6B4F2A", "B09060"}, 20, 0.25, 0.2, 18, 0.04))
                .addAction(PlaySoundAction.make("impact", HOLDER, SoundEvents.GENERIC_EXPLODE.value(), ONE_D, ONE_D))
                .addParameter(INT, "impact_delay", 6)
                .addParameter(DOUBLE, "range", 6D)
                .addParameter(DOUBLE, "knockback_strength", 3D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_TREMOR_DESC))
        );

        addSpell(Spells.MAGNETISM, new Spell(modId, "magnetism", Spells.KEY_MAGNETISM).addParameter(DOUBLE, MANA_COST, 5D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.PULL, PlayerAnimations.PULL_1P))
                // the pull waits for the arms to yank back in the pull animation
                .addAction(AddDelayedSpellAction.make(ACTIVE, OWNER, "pull", INT.reference("pull_delay"), STRING.immediate(""), eventHookMap()))
                .addAction(RangedEntityTargetsAction.make("pull", "pool", HOLDER, DOUBLE.reference("range")))
                .addAction(GetPositionAction.make("pull", HOLDER, "own_pos"))
                .addAction(LabelAction.make("pull", "pull_loop"))
                .addAction(ClearTargetsAction.make("pull", "current"))
                .addAction(PickTargetAction.make("pull", "current", "pool", true, false))
                .addAction(GetEntityTypeAction.make("pull", "current", "cur_type", "", ""))
                .addAction(BooleanActivationAction.make("pull", "do_pull", BOOLEAN.compile(" cur_type == 'minecraft:item' "), TRUE, FALSE))
                .addAction(GetPositionAction.make("do_pull", "current", "cur_pos"))
                .addAction(SetMotionAction.make("do_pull", "current", VEC3.compile(" normalize(own_pos - cur_pos) * pull_speed ")))
                .addAction(GetTargetGroupSizeAction.make("pull", "pool", "pool_size"))
                .addAction(BranchAction.make("pull", "pull_loop", BOOLEAN.compile(" pool_size > 0 ")))
                .addAction(PlaySoundAction.make("pull", HOLDER, SoundEvents.ANVIL_LAND, ONE_D, ONE_D))
                .addAction(fxImplode("pull", HOLDER, new String[] {"8A8A8A", "E8E8E8"}, 40, 4.0, 1.0, 7, CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.ABSOLUTE))
                .addParameter(INT, "pull_delay", 6)
                .addParameter(DOUBLE, "range", 8D)
                .addParameter(DOUBLE, "pull_speed", 2D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_MAGNETISM_DESC))
        );

        // magic missile: lock on to the looked at living entity, a missile rises above the caster, then homes in on it
        String[] missileColors = new String[] {"8A2BE2", "D17BFF"};
        addSpell(Spells.MAGIC_MISSILE, new Spell(ItemSpellIcon.make(new ItemStack(Items.AMETHYST_SHARD)), Spells.KEY_MAGIC_MISSILE).addParameter(DOUBLE, MANA_COST, 4D)
                .addParameter(DOUBLE, "damage", 4D)
                .addParameter(DOUBLE, "range", 64D)
                .addParameter(DOUBLE, "rise_speed", 0.4D)
                .addParameter(INT, "rise_ticks", 20)
                .addParameter(DOUBLE, "speed", 2D)
                .addParameter(DOUBLE, "turn_rate", 15D)
                .addParameter(INT, "home_ticks", 100)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                // lock on: only a living entity counts (no costs otherwise)
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "", "lock", ""))
                .addAction(FilterLivingTargetsAction.make("lock", "target", ENTITY_HIT, FALSE))
                .addAction(GetTargetGroupSizeAction.make("lock", "target", "target_count"))
                .addAction(BooleanActivationAction.make("lock", "launch", BOOLEAN.compile(" target_count > 0 "), TRUE, FALSE))
                .addAction(CallFunctionAction.make("launch", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("launch", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("launch", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(GetEntityUUIDAction.make("launch", "target", "target_uuid"))
                // rise: straight up from the caster's eyes, the target's UUID travels with it
                .addAction(GetEntityEyePositionAction.make("launch", OWNER, "eye"))
                .addAction(ShootAltAction.make("launch", "eye", VEC3.compile(" vec3(0.0, rise_speed, 0.0) "), ZERO_D, INT.reference("rise_ticks"), "", "", "", "riser", null, OWNER, List.of("target_uuid"), "home"))
                // emitter lifetimes cover the whole flight (rise_ticks, home_ticks); they end early with the projectile
                .addAction(fxTrail("launch", "riser", missileColors, 4, 25, 0.02, 0.0, 0.0))
                .addAction(fxCore("launch", "riser", missileColors, 16, 0.15, 25))
                .addAction(PlaySoundAction.make("launch", OWNER, SoundEvents.EVOKER_CAST_SPELL, ONE_D, DOUBLE.immediate(1.5D)))
                .addAction(alternateStab("launch", OWNER))
                // any end of the rise (timeout, or a ceiling): the missile turns and homes in on the target
                .addAction(CopyTargetsAction.make("home", "position", HIT_POSITION))
                .addAction(EntityUUIDTargetAction.make("home", "target", STRING.reference("target_uuid")))
                // the target died or is gone (eg. unloaded) during the rise: fizzle where the missile is
                .addAction(GetTargetGroupSizeAction.make("home", "target", "target_count"))
                .addAction(BooleanActivationAction.make("home", "fizzle", BOOLEAN.compile(" target_count == 0 "), TRUE, FALSE))
                .addAction(HomeAction.make("home", "position", "target", DOUBLE.reference("speed"), DOUBLE.reference("turn_rate"), INT.reference("home_ticks"), "fizzle", "on_entity_hit", "fizzle", "", "missile", null, List.of(), "").withShooter(OWNER))
                .addAction(fxTrail("home", "missile", missileColors, 6, 110, 0.02, 0.0, 0.0))
                .addAction(fxCore("home", "missile", missileColors, 16, 0.15, 110))
                .addAction(PlaySoundAction.make("home", "position", SoundEvents.AMETHYST_BLOCK_CHIME, ONE_D, ONE_D))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), PROJECTILE))
                .addAction(fxBurst("on_entity_hit", HIT_POSITION, missileColors, 16, 0.15, 0.0, 14, 0.0))
                .addAction(PlaySoundAction.make("on_entity_hit", HIT_POSITION, SoundEvents.AMETHYST_BLOCK_BREAK, ONE_D, ONE_D))
                .addAction(fxBurst("fizzle", HIT_POSITION, missileColors, 20, 0.12, 0.0, 16, 0.02))
                .addAction(PlaySoundAction.make("fizzle", HIT_POSITION, SoundEvents.FIRE_EXTINGUISH, DOUBLE.immediate(0.5D), DOUBLE.immediate(1.5D)))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_MAGIC_MISSILE_DESC))
        );

        // stone grip: pull a block out (cast while holding it in front of you), cast again to throw it, it lands as a block again
        CompoundTag gripDisplayTag = new CompoundTag();
        CompoundTag gripTransformation = new CompoundTag();
        gripTransformation.put("translation", floatList(-0.5F, -0.5F, -0.5F));
        gripTransformation.put("left_rotation", floatList(0F, 0F, 0F, 1F));
        gripTransformation.put("right_rotation", floatList(0F, 0F, 0F, 1F));
        gripTransformation.put("scale", floatList(1F, 1F, 1F));
        gripDisplayTag.put("transformation", gripTransformation);
        // the pull-out: one teleport, smoothed over 10 ticks by the client
        gripDisplayTag.putInt("teleport_duration", 10);
        CompoundTag gripHoldTag = new CompoundTag();
        gripHoldTag.putInt("teleport_duration", 3);
        // riding the projectile puts the display 0.5 above it (the projectile's height): lower the block onto the projectile
        CompoundTag gripThrowTag = new CompoundTag();
        CompoundTag gripThrowTransformation = gripTransformation.copy();
        gripThrowTransformation.put("translation", floatList(-0.5F, -0.75F, -0.5F));
        gripThrowTag.put("transformation", gripThrowTransformation);
        String gripKey = " 'stone_grip_' + " + SPELL_SLOT + " ";
        DynamicCtxVar<String> gripLoopUuid = STRING.immediate("");
        Map<String, String> gripLoopEvents = eventHookMap(OWNER_LEFT_DIMENSION.event, "owner_left", HOLDER_UNLOADED.event, "owner_left");
        String[] gripColors = new String[] {"6B4F2A", "8A8A8A"};
        markOwnCastCheck(Spells.STONE_GRIP);
        addSpell(Spells.STONE_GRIP, new Spell(ItemSpellIcon.make(new ItemStack(Items.COBBLESTONE)), Spells.KEY_STONE_GRIP).addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(INT, CAST_TIME, 200)
                .addParameter(DOUBLE, "damage", 5D)
                .addParameter(DOUBLE, "speed", 2D)
                .addParameter(DOUBLE, "gravity", 0.05D)
                .addParameter(DOUBLE, "range", 5D)
                .addParameter(DOUBLE, "pull_distance", 1D)
                .addParameter(DOUBLE, "hold_distance", 2D)
                .addParameter(STRING, "liftable_tag", SpellsAndShields.MOD_ID + ":stone_grip_liftable")

                // already holding a block (= casting): this cast throws it instead (so no slot lock check, see markOwnCastCheck)
                .addAction(ActivateAction.make(ACTIVE, "throw"))
                .addAction(CheckHasDelayedSpellAction.make("throw", OWNER, STRING.compile(" uuid_from_string('cast' + " + SPELL_SLOT + ") ")))
                .addAction(DeactivateAction.make("throw", ACTIVE))
                // silenced: no throwing either, the block stays held
                .addAction(GetIsSilencedAction.make("throw", OWNER, "is_silenced"))
                .addAction(BooleanActivationAction.make("throw", "throw", BOOLEAN.compile(" !is_silenced "), FALSE, TRUE))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_CAN_CAST), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL), Map.of(), Map.of()))

                // grab: the looked at block, if liftable and the player may break it (no drops: it comes back as a block)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "grab", "", "").withBlockFace("face"))
                .addAction(GetBlockAction.make("grab", BLOCK_HIT, "block_id", "", ""))
                .addAction(CheckTagAction.make("grab", BuiltInRegistries.BLOCK.key().location().toString(), STRING.reference("liftable_tag"), STRING.reference("block_id")))
                .addAction(PlayerHarvestBlockAction.make("grab", OWNER, BLOCK_HIT, Direction.UP).withDrops(FALSE))
                // not "is it air": water can be left behind
                .addAction(GetBlockAction.make("grab", BLOCK_HIT, "block_after", "", ""))
                .addAction(BooleanActivationAction.make("grab", "grabbed", BOOLEAN.compile(" block_after != block_id "), TRUE, FALSE))
                .addAction(CallFunctionAction.make("grabbed", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(PutVarAction.makeTag("grabbed", gripDisplayTag, "display_tag"))
                .addAction(SpawnEntityAction.make("grabbed", "display", SpellsUtil.objectToString(EntityType.BLOCK_DISPLAY, BuiltInRegistries.ENTITY_TYPE), BLOCK_HIT, ZERO_VEC3, ZERO_VEC3, TAG.compile(" put_nbt_tag(display_tag, 'block_state', put_nbt_string(new_tag(), 'Name', block_id)) ")))
                .addAction(GetEntityUUIDAction.make("grabbed", "display", "display_uuid"))
                // remembered on the player (per slot), so the next cast can throw it and the cast's end can put it down
                .addAction(ApplyEntityExtraTagAction.make("grabbed", OWNER, TAG.compile(" put_nbt_tag(new_tag(), " + gripKey + ", put_nbt_string(put_nbt_string(new_tag(), 'block', block_id), 'display', display_uuid)) ")))
                .addAction(CallFunctionAction.make("grabbed", getFunction(SpellFunctions.START_CAST), Map.of("grabbed", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(GetPositionAction.make("grabbed", BLOCK_HIT, "block_center"))
                .addAction(PutVarAction.makeVec3("grabbed", VEC3.compile(" block_center + face * pull_distance "), "pull_pos"))
                // next tick, so the client has seen the display at the block's place first and smooths the way out
                .addAction(AddDelayedSpellAction.make("grabbed", OWNER, "pull", INT.immediate(1), gripLoopUuid, gripLoopEvents, List.of(SPELL_SLOT.name, "display_uuid", "pull_pos")))
                .addAction(PlaySoundAction.make("grabbed", BLOCK_HIT, SoundEvents.STONE_BREAK, ONE_D, ONE_D))
                .addAction(fxBurst("grabbed", BLOCK_HIT, gripColors, 14, 0.12, 0.0, 14, 0.02))

                .addAction(EntityUUIDTargetAction.make("pull", "display", STRING.reference("display_uuid")))
                .addAction(PositionToTargetAction.make("pull", "pull_target", VEC3.reference("pull_pos")))
                .addAction(TeleportToAction.make("pull", "display", "pull_target"))
                .addAction(AddDelayedSpellAction.make("pull", HOLDER, "hold", INT.immediate(10), gripLoopUuid, gripLoopEvents, List.of(SPELL_SLOT.name, "display_uuid")))

                // held: every tick, as long as the cast goes on, the block floats in front of the player
                .addAction(CheckHasDelayedSpellAction.make("hold", HOLDER, STRING.compile(" uuid_from_string('cast' + " + SPELL_SLOT + ") ")))
                .addAction(EntityUUIDTargetAction.make("hold", "display", STRING.reference("display_uuid")))
                .addAction(ApplyEntityTagAction.make("hold", "display", TAG.immediate(gripHoldTag)))
                .addAction(GetEntityEyePositionAction.make("hold", HOLDER, "eye"))
                .addAction(GetPositionAction.make("hold", "eye", "eye_pos"))
                .addAction(GetEntityPositionDirectionMotionAction.make("hold", HOLDER, "", "look", ""))
                .addAction(PositionToTargetAction.make("hold", "hold_target", VEC3.compile(" eye_pos + look * hold_distance ")))
                .addAction(TeleportToAction.make("hold", "display", "hold_target"))
                .addAction(AddDelayedSpellAction.make("hold", HOLDER, "hold", INT.immediate(1), gripLoopUuid, gripLoopEvents, List.of(SPELL_SLOT.name, "display_uuid")))

                // throw: ends the cast (forced, so "cast" does not put the block down), the block rides the projectile
                .addAction(GetEntityExtraTagAction.make("throw", OWNER, "extra"))
                .addAction(BooleanActivationAction.make("throw", "throw", BOOLEAN.compile(" nbt_contains(extra, " + gripKey + ") && nbt_contains(get_nbt_tag(extra, " + gripKey + "), 'block') "), FALSE, TRUE))
                .addAction(PutVarAction.makeTag("throw", TAG.compile(" get_nbt_tag(extra, " + gripKey + ") "), "grip"))
                .addAction(PutVarAction.makeString("throw", STRING.compile(" get_nbt_string(grip, 'block') "), "block_id"))
                .addAction(PutVarAction.makeString("throw", STRING.compile(" get_nbt_string(grip, 'display') "), "display_uuid"))
                .addAction(ApplyEntityExtraTagAction.make("throw", OWNER, TAG.compile(" put_nbt_tag(new_tag(), " + gripKey + ", new_tag()) ")))
                .addAction(CallFunctionAction.make("throw", getFunction(SpellFunctions.FINISH_CAST), Map.of("throw", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("throw", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("throw", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(ShootAction.make("throw", OWNER, DOUBLE.reference("speed"), ZERO_D, INT.immediate(100), "", "on_entity_hit", "", "projectile", null, List.of("block_id", "display_uuid"), "landed").withGravity(DOUBLE.reference("gravity")))
                .addAction(EntityUUIDTargetAction.make("throw", "display", STRING.reference("display_uuid")))
                .addAction(ApplyEntityTagAction.make("throw", "display", TAG.immediate(gripThrowTag)))
                .addAction(MountAction.make("throw", "display", "projectile"))
                .addAction(PlaySoundAction.make("throw", OWNER, SoundEvents.PLAYER_ATTACK_SWEEP, ONE_D, ONE_D))
                .addAction(playAnimation("throw", OWNER, PlayerAnimations.STAB_BOTH, PlayerAnimations.STAB_BOTH_1P))

                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), PROJECTILE))

                // any end of the flight: the block goes down a bit before where the projectile stopped
                .addAction(fxBurst("landed", HIT_POSITION, gripColors, 20, 0.2, 0.0, 16, 0.04))
                .addAction(CopyTargetsAction.make("landed", "player", OWNER))
                .addAction(GetPositionAction.make("landed", HIT_POSITION, "place_pos"))
                .addAction(GetEntityPositionDirectionMotionAction.make("landed", PROJECTILE, "", "", "projectile_motion"))
                .addAction(PutVarAction.makeVec3("landed", VEC3.compile(" place_pos - normalize(projectile_motion) * 0.5 "), "place_pos"))
                .addAction(ActivateAction.make("landed", "place_block"))

                // the cast's delayed runs, unequip and leaving work on "player"
                .addAction(CopyTargetsAction.make(CAST_FINISHED, "player", HOLDER))
                .addAction(CopyTargetsAction.make(CAST_INTERRUPTED, "player", HOLDER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make("owner_left", "player", HOLDER))
                // cast time over (not forced by throwing): put the block down where it floats
                .addAction(CallFunctionAction.make(CAST_FINISHED, getFunction(SpellFunctions.END_CAST), Map.of(CAST_FINISHED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(CAST_FINISHED, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(CAST_FINISHED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(ActivateAction.make(CAST_FINISHED, "release"))
                // damage: the block drops where it floats
                .addAction(CallFunctionAction.make(CAST_INTERRUPTED, getFunction(SpellFunctions.INTERRUPT_CAST), Map.of(CAST_INTERRUPTED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(CAST_INTERRUPTED, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(CAST_INTERRUPTED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(PlaySoundAction.make(CAST_INTERRUPTED, "player", SoundEvents.GLASS_BREAK, ONE_D, ONE_D))
                .addAction(ActivateAction.make(CAST_INTERRUPTED, "release"))
                // unequipped or the player left (logout, death, other dimension) while holding: same, without cooldown
                .addAction(CallFunctionAction.make(ON_UNEQUIP, getFunction(SpellFunctions.INTERRUPT_CAST), Map.of(ON_UNEQUIP.toString(), ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(ActivateAction.make(ON_UNEQUIP, "release"))
                .addAction(CallFunctionAction.make("owner_left", getFunction(SpellFunctions.INTERRUPT_CAST), Map.of("owner_left", ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(BOOLEAN, "_interrupt_on_zero_damage", true))))
                .addAction(ActivateAction.make("owner_left", "release"))

                // release: whatever the player still holds goes down where it floats (once: the memory is cleared)
                .addAction(GetEntityExtraTagAction.make("release", "player", "extra"))
                .addAction(BooleanActivationAction.make("release", "release", BOOLEAN.compile(" nbt_contains(extra, " + gripKey + ") && nbt_contains(get_nbt_tag(extra, " + gripKey + "), 'block') "), FALSE, TRUE))
                .addAction(PutVarAction.makeTag("release", TAG.compile(" get_nbt_tag(extra, " + gripKey + ") "), "grip"))
                .addAction(PutVarAction.makeString("release", STRING.compile(" get_nbt_string(grip, 'block') "), "block_id"))
                .addAction(PutVarAction.makeString("release", STRING.compile(" get_nbt_string(grip, 'display') "), "display_uuid"))
                .addAction(ApplyEntityExtraTagAction.make("release", "player", TAG.compile(" put_nbt_tag(new_tag(), " + gripKey + ", new_tag()) ")))
                // where the block floats; the player's eyes if the display is gone (eg. unloaded)
                .addAction(GetEntityEyePositionAction.make("release", "player", "eye"))
                .addAction(GetPositionAction.make("release", "eye", "place_pos"))
                .addAction(EntityUUIDTargetAction.make("release", "display", STRING.reference("display_uuid")))
                .addAction(GetPositionAction.make("release", "display", "place_pos"))
                .addAction(ActivateAction.make("release", "place_block"))

                // place_block: the display goes, the block is placed at place_pos as "player" - or drops as an item if it can't be
                .addAction(EntityUUIDTargetAction.make("place_block", "display", STRING.reference("display_uuid")))
                .addAction(KillEntityAction.make("place_block", "display"))
                .addAction(PositionToTargetAction.make("place_block", "place", VEC3.reference("place_pos")))
                .addAction(GetBlockAction.make("place_block", "place", "block_before", "", ""))
                .addAction(PlayerPlaceBlockAction.make("place_block", "player", "place", STRING.reference("block_id")))
                .addAction(GetBlockAction.make("place_block", "place", "placed_block", "", ""))
                .addAction(BooleanActivationAction.make("place_block", "placed", BOOLEAN.compile(" block_before != block_id && placed_block == block_id "), TRUE, FALSE))
                .addAction(BooleanActivationAction.make("place_block", "drop", BOOLEAN.compile(" block_before == block_id || placed_block != block_id "), TRUE, FALSE))
                .addAction(PlaySoundAction.make("placed", "place", SoundEvents.STONE_PLACE, ONE_D, ONE_D))
                .addAction(fxBurst("placed", "place", gripColors, 12, 0.1, 0.0, 12, 0.02))
                .addAction(SpawnEntityAction.make("drop", "dropped", SpellsUtil.objectToString(EntityType.ITEM, BuiltInRegistries.ENTITY_TYPE), "place", ZERO_VEC3, ZERO_VEC3, TAG.compile(" put_nbt_tag(new_tag(), 'Item', put_nbt_int(put_nbt_string(new_tag(), 'id', block_id), 'count', 1)) ")))
                .addEventHook(ACTIVE)
                .addEventHook(ON_UNEQUIP)
                .addTooltip(Component.translatable(Spells.KEY_STONE_GRIP_DESC))
        );

        // petrify: cast for a temporary stone skin, much less damage taken but slowed
        String[] petrifyColors = new String[] {"6E6E6E", "B4B4B4"};
        int petrifyResistance = 2;
        int petrifySlowness = 0;
        Spell petrifySpell = new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TEMPORARY_ICON_RL), DefaultSpellIcon.make(ResourceLocation.fromNamespaceAndPath(modId, "textures/spell/petrify.png")))), Component.translatable(Spells.KEY_PETRIFY)).addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(INT, PARAM_COOLDOWN, 200)
                .addParameter(INT, "duration", 200)
                .addParameter(INT, "resistance_amplifier", petrifyResistance)
                .addParameter(INT, "slowness_amplifier", petrifySlowness)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ApplyMobEffectAction.make(ACTIVE, OWNER, SpellsUtil.objectToString(MobEffects.DAMAGE_RESISTANCE.value(), BuiltInRegistries.MOB_EFFECT), INT.compile(" duration + 1 "), INT.reference("resistance_amplifier"), FALSE, FALSE, TRUE))
                .addAction(ApplyMobEffectAction.make(ACTIVE, OWNER, SpellsUtil.objectToString(MobEffects.MOVEMENT_SLOWDOWN.value(), BuiltInRegistries.MOB_EFFECT), INT.compile(" duration + 1 "), INT.reference("slowness_amplifier"), FALSE, FALSE, TRUE))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.STONE_PLACE, ONE_D, DOUBLE.immediate(0.8D)))
                .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.RAISE, PlayerAnimations.RAISE_1P))
                .addAction(fxAura(ACTIVE, OWNER, petrifyColors, 24, 0.6, 24))
                .addAction(fxBurst(ACTIVE, OWNER, petrifyColors, 16, 0.12, 1.0, 14, 0.03))
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_PETRIFY_DESC,
                        effectName(MobEffects.DAMAGE_RESISTANCE, petrifyResistance).withStyle(MobEffects.DAMAGE_RESISTANCE.value().getCategory().getTooltipFormatting()),
                        effectName(MobEffects.MOVEMENT_SLOWDOWN, petrifySlowness).withStyle(MobEffects.MOVEMENT_SLOWDOWN.value().getCategory().getTooltipFormatting())));
        addEffectModifierTooltip(petrifySpell, MobEffects.MOVEMENT_SLOWDOWN, petrifySlowness);
        addSpell(Spells.PETRIFY, petrifySpell, SpellKind.TEMPORARY);

        addSpell(Spells.VEIN_MINE, new Spell(modId, "vein_mine", Spells.KEY_VEIN_MINE).addParameter(DOUBLE, MANA_COST, 8D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("look_range"), 0F, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, "on_block_hit", "", ""))
                .addAction(CallFunctionAction.make("on_block_hit", getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("on_block_hit", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(fxBurst("on_block_hit", BLOCK_HIT, new String[] {"6B4F2A", "B09060"}, 24, 0.2, 0.5, 16, 0.03))
                .addAction(playAnimation("on_block_hit", OWNER, PlayerAnimations.WHIP, PlayerAnimations.WHIP_1P))
                .addAction(CubeBlockTargetsAction.make("on_block_hit", BLOCK_HIT, "pool", VEC3.immediate(new Vec3(-1, -1, -1)), VEC3.immediate(new Vec3(1, 1, 1))))
                .addAction(LabelAction.make("on_block_hit", "mine_loop"))
                .addAction(ClearTargetsAction.make("on_block_hit", "current_block"))
                .addAction(PickTargetAction.make("on_block_hit", "current_block", "pool", true, false))
                .addAction(PlayerHarvestBlockAction.make("on_block_hit", OWNER, "current_block", Direction.UP))
                .addAction(GetTargetGroupSizeAction.make("on_block_hit", "pool", "pool_size"))
                .addAction(BranchAction.make("on_block_hit", "mine_loop", BOOLEAN.compile(" pool_size > 0 ")))
                .addParameter(DOUBLE, "look_range", 5D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_VEIN_MINE_DESC))
        );

        ResourceLocation magmaFireResistRL = BuiltInRegistries.MOB_EFFECT.getKey(MobEffects.FIRE_RESISTANCE.value());
        addSpell(Spells.MAGMA_ARMOR, new Spell(modId, "magma_armor", Spells.KEY_MAGMA_ARMOR)
                .addAction(CallFunctionAction.make(LIVING_DAMAGE_POST_VICTIM, getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of(LIVING_DAMAGE_POST_VICTIM.toString(), ACTIVE_INTERNAL), Map.of(), Map.of("attacker", "_targets", OWNER.toString(), "_source")))
                .addAction(SetOnFireAction.make(LIVING_DAMAGE_POST_VICTIM, "attacker", INT.reference("fire_seconds")))
                .addAction(PlaySoundAction.make(LIVING_DAMAGE_POST_VICTIM, "attacker", SoundEvents.GENERIC_EXTINGUISH_FIRE, ONE_D, ONE_D))
                .addAction(fxBurst(LIVING_DAMAGE_POST_VICTIM, "attacker", new String[] {"FF6A00", "FFD23F"}, 16, 0.15, 1.0, 16, -0.01))
                .addAction(fxBurst(LIVING_DAMAGE_POST_VICTIM, OWNER, new String[] {"FF6A00", "FFD23F"}, 10, 0.1, 1.0, 12, -0.01))
                .addParameter(INT, "fire_seconds", 5)
                .addEventHook(LIVING_DAMAGE_POST_VICTIM)
                .addTooltip(Component.translatable(Spells.KEY_MAGMA_ARMOR_DESC))
        );

        addSpell(Spells.ICE_SPIKE, new Spell(modId, "ice_spike", Spells.KEY_ICE_SPIKE).addParameter(DOUBLE, MANA_COST, 5D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ShootAction.make(ACTIVE, OWNER, DOUBLE.immediate(2.5D), ZERO_D, INT.immediate(80), "", "on_entity_hit", "", "projectile", null, List.of(), "impact"))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.ARROW_SHOOT, ONE_D, ONE_D))
                .addAction(alternateStab(ACTIVE, OWNER))
                // the spike itself: a slowly spinning cone around the flight path, tip at +Z (forward). Relative position and
                // rotation keep it on the projectile and turned along its flight direction
                .addAction(CustomParticleEmitterPositionAction.make(
                        ACTIVE, "projectile",
                        INT.immediate(28),
                        INT.immediate(80),
                        INT.immediate(0),
                        INT.immediate(0),
                        CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.RELATIVE,
                        List.of(),
                        "vec3(cos(to_radians(angle + to_double(age) * 15.0)) * radius, sin(to_radians(angle + to_double(age) * 15.0)) * radius, z)",
                        fxColor(new String[] {"BFF4FF", "FFFFFF"}),
                        "0.9",
                        "",
                        List.of(
                                // 0 at the tip, 1 at the wide end
                                new CustomParticleInitEntry(DOUBLE, "t", "to_double(index) / 27.0"),
                                new CustomParticleInitEntry(DOUBLE, "z", "0.5 - t * 0.9"),
                                new CustomParticleInitEntry(DOUBLE, "radius", "t * 0.14"),
                                new CustomParticleInitEntry(DOUBLE, "angle", "random_double() * 360.0"),
                                new CustomParticleInitEntry(DOUBLE, "shade", "random_double()")
                        )
                ))
                .addAction(fxTrail(ACTIVE, "projectile", new String[] {"BFF4FF", "FFFFFF"}, 3, 80, 0.015, -0.005, 0.0))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), PROJECTILE))
                .addAction(ApplyMobEffectAction.make("on_entity_hit", ENTITY_HIT, SpellsUtil.objectToString(MobEffects.MOVEMENT_SLOWDOWN.value(), BuiltInRegistries.MOB_EFFECT), INT.reference("slow_duration"), INT.reference("slow_amplifier"), FALSE, TRUE, TRUE))
                // "impact": any hit or the timeout
                .addAction(SpawnParticlesAction.make("impact", HIT_POSITION, ParticleTypes.SNOWFLAKE, INT.immediate(20), DOUBLE.immediate(0.5D)))
                .addAction(fxBurst("impact", HIT_POSITION, new String[] {"BFF4FF", "FFFFFF"}, 20, 0.2, 0.0, 16, 0.02))
                .addAction(PlaySoundAction.make("impact", HIT_POSITION, SoundEvents.FIRE_EXTINGUISH, ONE_D, ONE_D))
                .addParameter(DOUBLE, "damage", 4D)
                .addParameter(INT, "slow_duration", 100)
                .addParameter(INT, "slow_amplifier", 1)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_ICE_SPIKE_DESC))
        );

        addSpell(Spells.TIDAL_WAVE, new Spell(modId, "tidal_wave", Spells.KEY_TIDAL_WAVE).addParameter(DOUBLE, MANA_COST, 5D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.BUCKET_FILL, ONE_D, ONE_D))
                .addAction(playAnimation(ACTIVE, OWNER, PlayerAnimations.SPREAD, PlayerAnimations.SPREAD_1P))
                .addAction(fxShockwave(ACTIVE, OWNER, new String[] {"2E7DFF", "9AD8FF"}, 32, 0.4, 14))
                .addAction(RangedEntityTargetsAction.make(ACTIVE, "targets", OWNER, DOUBLE.reference("range")))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL), Map.of(), Map.of("targets", "_targets", OWNER.toString(), "_source")))
                .addAction(ChaseAction.make(ACTIVE, OWNER, "targets", ONE_D, INT.immediate(100), "", "on_entity_hit", "", "projectile", null, List.of(), "impact"))
                .addAction(fxTrail(ACTIVE, "projectile", new String[] {"2673F2", "66BFFF"}, 6, 100, 0.01, 0.0, 0.01))
                .addAction(fxCore(ACTIVE, "projectile", new String[] {"2E7DFF", "9AD8FF"}, 24, 0.15, 100))
                .addAction(SourcedKnockbackAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("knockback_strength"), OWNER))
                .addAction(ApplyMobEffectAction.make("on_entity_hit", ENTITY_HIT, SpellsUtil.objectToString(MobEffects.MOVEMENT_SLOWDOWN.value(), BuiltInRegistries.MOB_EFFECT), INT.reference("slow_duration"), INT.reference("slow_amplifier"), FALSE, TRUE, TRUE))
                // "impact": any hit or the timeout
                .addAction(SpawnParticlesAction.make("impact", HIT_POSITION, ParticleTypes.SPLASH, INT.immediate(10), DOUBLE.immediate(0.5D)))
                .addAction(fxBurst("impact", HIT_POSITION, new String[] {"2E7DFF", "9AD8FF"}, 18, 0.2, 0.0, 16, 0.03))
                .addAction(PlaySoundAction.make("impact", HIT_POSITION, SoundEvents.SPLASH_POTION_BREAK, ONE_D, ONE_D))
                .addParameter(DOUBLE, "range", 6D)
                .addParameter(DOUBLE, "knockback_strength", 2D)
                .addParameter(INT, "slow_duration", 80)
                .addParameter(INT, "slow_amplifier", 1)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_TIDAL_WAVE_DESC))
        );

        addSpell(Spells.WIND_BLAST, new Spell(modId, "wind_blast", Spells.KEY_WIND_BLAST).addParameter(DOUBLE, MANA_COST, 4D)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(GetEntityEyePositionAction.make(ACTIVE, OWNER, "eye_pos"))
                .addAction(GetEntityPositionDirectionMotionAction.make(ACTIVE, OWNER, "", "look_dir", ""))
                .addAction(OffsetBlockAction.make(ACTIVE, "eye_pos", "front_pos", VEC3.compile(" look_dir * blast_range ")))
                .addAction(RangedEntityTargetsAction.make(ACTIVE, "targets", "front_pos", DOUBLE.reference("blast_radius")))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL), Map.of(), Map.of("targets", "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedKnockbackAction.make(ACTIVE, "targets", DOUBLE.reference("knockback_strength"), OWNER))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.BURN_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(PlayAnimationAction.make(ACTIVE, OWNER, STRING.immediate(PlayerAnimations.STAB_BOTH.toString()), STRING.immediate(PlayerAnimations.STAB_BOTH_1P.toString())))
                .addAction(CustomParticleEmitterMotionAction.make(ACTIVE, "eye_pos", INT.immediate(30), INT.immediate(20), INT.immediate(0), INT.immediate(0), CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE, List.of("look_dir"), "look_dir * 0.5 + dir * 0.2", "(look_dir * 0.6 + dir * 0.15) * (1.0 - " + FX_AGE + ")", fxColor(new String[] {"C8D6DE", "FFFFFF"}), FX_FADE_OUT, "8 + next_int(6)", List.of(new CustomParticleInitEntry(VEC3, "dir", FX_RANDOM_DIR), new CustomParticleInitEntry(DOUBLE, "shade", "random_double()"))))
                .addAction(fxBurst(ACTIVE, "targets", new String[] {"C8D6DE", "FFFFFF"}, 8, 0.15, 1.0, 10, 0.0))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.PLAYER_BREATH, ONE_D, ONE_D))
                .addParameter(DOUBLE, "blast_range", 5D)
                .addParameter(DOUBLE, "blast_radius", 5D)
                .addParameter(DOUBLE, "knockback_strength", 3D)
                .addEventHook(ACTIVE)
                .addTooltip(Component.translatable(Spells.KEY_WIND_BLAST_DESC))
        );

        addSummonSpell(Spells.SUMMON_BLAZE, Spells.KEY_SUMMON_BLAZE, Spells.KEY_SUMMON_BLAZE_DESC, "minecraft:blaze", SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, 10F);
        addSummonSpell(Spells.SUMMON_GUARDIAN, Spells.KEY_SUMMON_GUARDIAN, Spells.KEY_SUMMON_GUARDIAN_DESC, "minecraft:guardian", SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, 10F);

        // test spells - CustomParticleEmitter demos, throwaway
        ResourceLocation testIconRl = ResourceLocation.fromNamespaceAndPath(modId, "textures/spell/rainbow.png");
        markDebug("rainbow_test_ar");
        markDebug("rainbow_test_aa");
        markDebug("rainbow_test_rr");
        markDebug("rainbow_test_ra");

        addSpell("rainbow_test_ar", new Spell(DefaultSpellIcon.make(testIconRl), Component.literal("Rainbow Test AR"))
                // tooltip tests: odd values, half icons, translation arguments
                .addParameter(new CtxVar<>(INT, "tt_cost", 7))
                .addParameter(new CtxVar<>(DOUBLE, "tt_heal", 4.5D))
                .addTooltip(Component.literal("{bar:mana:tt_cost}{bar_half:mana_half:tt_cost}"))
                .addTooltip(Component.literal("Heals {tt_heal}: {bar:heart:tt_heal}{bar_half:heart_half:tt_heal}"))
                .addTooltip(Component.translatable("Costs %s mana: %s", Component.literal("{tt_cost}"), Component.literal("{bar:mana:tt_cost}{bar_half:mana_half:tt_cost}")).withStyle(ChatFormatting.GRAY))
                .addAction(PutVarAction.makeInt(ACTIVE, 6, "rows"))
                .addAction(PutVarAction.makeDouble(ACTIVE, 2D, "speed"))
                .addAction(PutVarAction.makeDouble(ACTIVE, 0.2D, "v_distance"))
                .addAction(PutVarAction.makeInt(ACTIVE, INT.compile("floor(speed / v_distance)"), "columns"))
                .addAction(PutVarAction.makeDouble(ACTIVE, DOUBLE.compile("speed / columns"), "h_distance"))
                .addAction(ShootAction.make(ACTIVE, OWNER, DOUBLE.reference("speed"), ZERO_D, INT.immediate(200), "", "", "", "projectile"))
                .addAction(CustomParticleEmitterMotionAction.make(
                        ACTIVE, "projectile",
                        INT.compile("rows * columns"),
                        INT.immediate(200),
                        INT.immediate(1),
                        INT.immediate(0),
                        CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.RELATIVE,
                        List.of("rows", "columns", "v_distance", "h_distance"),
                        "vec3(0, v_distance * (r - 2.5), (c * length(source_motion)) / columns)",
                        "vec3(0.0, 0.0, 0.0)",
                        "colour",
                        "1.0",
                        "",
                        List.of(
                                new CustomParticleInitEntry(INT, "r", "index % rows"),
                                new CustomParticleInitEntry(INT, "c", "index / rows"),
                                new CustomParticleInitEntry(VEC3, "colour",
                                        "r == 0 ? hex_to_vec3('E50000') :" +
                                                "r == 1 ? hex_to_vec3('FF8D00') :" +
                                                "r == 2 ? hex_to_vec3('FFEE00') :" +
                                                "r == 3 ? hex_to_vec3('028121') :" +
                                                "r == 4 ? hex_to_vec3('004CFF') :" +
                                                "r == 5 ? hex_to_vec3('770088') :" +
                                                "hex_to_vec3('FFFFFF')")
                        )
                ))
                .addEventHook(ACTIVE)
        );

        addSpell("rainbow_test_aa", new Spell(DefaultSpellIcon.make(testIconRl), Component.literal("Rainbow Test AA"))
                // tooltip tests: line wrapping (27 = 13 full + half, 20 = exactly 10, 21 = 10 + half on a new line)
                .addParameter(new CtxVar<>(INT, "tt_big", 27))
                .addParameter(new CtxVar<>(INT, "tt_food", 20))
                .addParameter(new CtxVar<>(INT, "tt_armor", 21))
                .addTooltip(Component.literal("27: {bar:mana:tt_big}{bar_half:mana_half:tt_big}"))
                .addTooltip(Component.literal("20: {bar:food:tt_food}{bar_half:food_half:tt_food}"))
                .addTooltip(Component.literal("21: {bar:armor:tt_armor}{bar_half:armor_half:tt_armor}"))
                .addAction(PutVarAction.makeInt(ACTIVE, 6, "rows"))
                .addAction(PutVarAction.makeDouble(ACTIVE, 2D, "speed"))
                .addAction(PutVarAction.makeDouble(ACTIVE, 0.2D, "v_distance"))
                .addAction(PutVarAction.makeInt(ACTIVE, INT.compile("floor(speed / v_distance)"), "columns"))
                .addAction(PutVarAction.makeDouble(ACTIVE, DOUBLE.compile("speed / columns"), "h_distance"))
                .addAction(ShootAction.make(ACTIVE, OWNER, DOUBLE.reference("speed"), ZERO_D, INT.immediate(200), "", "", "", "projectile"))
                .addAction(CustomParticleEmitterMotionAction.make(
                        ACTIVE, "projectile",
                        INT.compile("rows * columns"),
                        INT.immediate(200),
                        INT.immediate(1),
                        INT.immediate(0),
                        CustomParticleAttachMode.ABSOLUTE, CustomParticleAttachMode.ABSOLUTE,
                        List.of("rows", "columns", "v_distance", "h_distance"),
                        "(c * source_motion) / columns + " +
                                "vec3(" +
                                "-sin(to_radians(source_pitch)) * sin(to_radians(source_yaw)), " +
                                "cos(to_radians(source_pitch)), " +
                                "sin(to_radians(source_pitch)) * cos(to_radians(source_yaw))" +
                                ") * v_distance * (r - 2.5)",
                        "vec3(0.0, 0.0, 0.0)",
                        "colour",
                        "1.0",
                        "",
                        List.of(
                                new CustomParticleInitEntry(INT, "r", "index % rows"),
                                new CustomParticleInitEntry(INT, "c", "index / rows"),
                                new CustomParticleInitEntry(VEC3, "colour",
                                        "r == 0 ? hex_to_vec3('E50000') :" +
                                        "r == 1 ? hex_to_vec3('FF8D00') :" +
                                        "r == 2 ? hex_to_vec3('FFEE00') :" +
                                        "r == 3 ? hex_to_vec3('028121') :" +
                                        "r == 4 ? hex_to_vec3('004CFF') :" +
                                        "r == 5 ? hex_to_vec3('770088') :" +
                                                "hex_to_vec3('FFFFFF')")
                        )
                ))
                .addEventHook(ACTIVE)
        );

        addSpell("rainbow_test_rr", new Spell(DefaultSpellIcon.make(testIconRl), Component.literal("Rainbow Test RR"))
                // tooltip tests: values, inline icons, unknown placeholders
                .addParameter(new CtxVar<>(DOUBLE, "tt_damage", 6D))
                .addParameter(new CtxVar<>(DOUBLE, "tt_cooldown", 1.333D))
                .addParameter(new CtxVar<>(STRING, "tt_name", "Fire"))
                .addParameter(new CtxVar<>(INT, "tt_air", 9))
                .addTooltip(Component.literal("{icon:sword} {tt_damage} damage  {icon:clock} {tt_cooldown}s  {icon:spyglass} 32 blocks"))
                .addTooltip(Component.literal("Element: {tt_name}").withStyle(ChatFormatting.RED))
                .addTooltip(Component.literal("Air 9: {bar:air:tt_air}{bar_half:air_bursting:tt_air}"))
                .addTooltip(Component.literal("Typos stay: {tt_typo} {icon:nope} {bar:nope:tt_air}").withStyle(ChatFormatting.DARK_GRAY))
                .addAction(PutVarAction.makeInt(ACTIVE, 6, "rows"))
                .addAction(PutVarAction.makeDouble(ACTIVE, 2D, "speed"))
                .addAction(PutVarAction.makeDouble(ACTIVE, 0.2D, "v_distance"))
                .addAction(PutVarAction.makeInt(ACTIVE, INT.compile("floor(speed / v_distance)"), "columns"))
                .addAction(PutVarAction.makeDouble(ACTIVE, DOUBLE.compile("speed / columns"), "h_distance"))
                .addAction(ShootAction.make(ACTIVE, OWNER, DOUBLE.reference("speed"), ZERO_D, INT.immediate(200), "", "", "", "projectile"))
                .addAction(CustomParticleEmitterMotionAction.make(
                        ACTIVE, "projectile",
                        INT.compile("rows * columns"),
                        INT.immediate(200),
                        INT.immediate(0),
                        INT.immediate(0),
                        CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.RELATIVE,
                        List.of("rows", "columns", "v_distance", "h_distance"),
                        "vec3(0, v_distance * (r - 2.5), (c * length(source_motion)) / columns)",
                        "vec3(0.0, 0.0, 0.0)",
                        "colour",
                        "1.0",
                        "",
                        List.of(
                                new CustomParticleInitEntry(INT, "r", "index % rows"),
                                new CustomParticleInitEntry(INT, "c", "index / rows"),
                                new CustomParticleInitEntry(VEC3, "colour",
                                        "r == 0 ? hex_to_vec3('E50000') :" +
                                                "r == 1 ? hex_to_vec3('FF8D00') :" +
                                                "r == 2 ? hex_to_vec3('FFEE00') :" +
                                                "r == 3 ? hex_to_vec3('028121') :" +
                                                "r == 4 ? hex_to_vec3('004CFF') :" +
                                                "r == 5 ? hex_to_vec3('770088') :" +
                                                "hex_to_vec3('FFFFFF')")
                        )
                ))
                .addEventHook(ACTIVE)
        );

        addSpell("rainbow_test_ra", new Spell(DefaultSpellIcon.make(testIconRl), Component.literal("Rainbow Test RA"))
                // tooltip tests: key bind, all icons
                .addTooltip(Component.literal("Cast with {keybind}"))
                .addTooltip(Component.literal("{icon:mana}{icon:mana_half} {icon:heart}{icon:heart_half} {icon:armor}{icon:armor_half} {icon:food}{icon:food_half} {icon:air}{icon:air_bursting}"))
                .addTooltip(Component.literal("{icon:clock} {icon:sword} {icon:spyglass} {icon:xp} {icon:bundle}"))
                .addAction(PutVarAction.makeInt(ACTIVE, 6, "rows"))
                .addAction(PutVarAction.makeDouble(ACTIVE, 2D, "speed"))
                .addAction(PutVarAction.makeDouble(ACTIVE, 0.2D, "v_distance"))
                .addAction(PutVarAction.makeInt(ACTIVE, INT.compile("floor(speed / v_distance)"), "columns"))
                .addAction(PutVarAction.makeDouble(ACTIVE, DOUBLE.compile("speed / columns"), "h_distance"))
                .addAction(ShootAction.make(ACTIVE, OWNER, DOUBLE.reference("speed"), ZERO_D, INT.immediate(200), "", "", "", "projectile"))
                .addAction(CustomParticleEmitterPositionAction.make(
                        ACTIVE, "projectile",
                        INT.compile("rows * columns"),
                        INT.immediate(200),
                        INT.immediate(0),
                        INT.immediate(0),
                        CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.ABSOLUTE,
                        List.of("rows", "columns", "v_distance", "h_distance"),
                        "(c * source_motion) / columns + " +
                                "vec3(" +
                                "-sin(to_radians(source_pitch)) * sin(to_radians(source_yaw)), " +
                                "cos(to_radians(source_pitch)), " +
                                "sin(to_radians(source_pitch)) * cos(to_radians(source_yaw))" +
                                ") * v_distance * (r - 2.5)",
                        "colour",
                        "1.0",
                        "",
                        List.of(
                                new CustomParticleInitEntry(INT, "r", "index % rows"),
                                new CustomParticleInitEntry(INT, "c", "index / rows"),
                                new CustomParticleInitEntry(VEC3, "colour",
                                        "r == 0 ? hex_to_vec3('E50000') :" +
                                                "r == 1 ? hex_to_vec3('FF8D00') :" +
                                                "r == 2 ? hex_to_vec3('FFEE00') :" +
                                                "r == 3 ? hex_to_vec3('028121') :" +
                                                "r == 4 ? hex_to_vec3('004CFF') :" +
                                                "r == 5 ? hex_to_vec3('770088') :" +
                                                "hex_to_vec3('FFFFFF')")
                        )
                ))
                .addEventHook(ACTIVE)
        );

        tutorialSpells();
    }

    /**
     * The spells of the wiki's tutorials (Pack Makers > Tutorials), one per lesson, in the debug "Tutorial" tree.
     * The wiki shows their generated JSON, so keep them simple and readable: plain values where the lesson
     * hasn't introduced formulas yet, and no helpers the lesson doesn't explain.
     * Marked with markTutorial: a "TUTORIAL <lesson>" first tooltip line, which the wiki removes from the JSON it shows.
     */
    public void tutorialSpells()
    {
        markTutorial(TUTORIAL_SWIFT_STEP, 1);
        markTutorial(TUTORIAL_TUNABLE_STEP, 2);
        markTutorial(TUTORIAL_MANA_STRIKE, 3);
        markTutorial(TUTORIAL_MAGIC_BOLT, 4);
        markTutorial(TUTORIAL_FROST_AURA, 5);
        markTutorial(TUTORIAL_LONG_SHOT, 6);
        markTutorial(TUTORIAL_FUNCTION_STRIKE, 7);
        markTutorial(TUTORIAL_POLISHED_BOLT, 8);
        markTutorial(TUTORIAL_CHARGED_BOLT, 9);

        // lesson 1: a spell built (almost) only from function calls
        addSpell(TUTORIAL_SWIFT_STEP, new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TEMPORARY_ICON_RL), DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/speed.png")))), Component.literal("Swift Step"))
                .addParameter(DOUBLE, MANA_COST, 4D)
                .addTooltip(Component.literal("Gives you Speed II for 10 seconds."))
                .addEventHook(ACTIVE)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ApplyMobEffectAction.make(ACTIVE, OWNER, STRING.immediate("minecraft:speed"), INT.immediate(200), INT.immediate(1), BOOLEAN.immediate(false), BOOLEAN.immediate(true), BOOLEAN.immediate(true)))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.BREEZE_JUMP, ONE_D, ONE_D))
                .addAction(fxAura(ACTIVE, OWNER, new String[] {"E0F7FF", "7FD8FF"}, 20, 0.6, 24)), SpellKind.ACTIVE);

        // lesson 2: the same spell with parameters, so spell tree nodes can make stronger versions (see SpellTrees.tutorialTree)
        addSpell(TUTORIAL_TUNABLE_STEP, new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TEMPORARY_ICON_RL), DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/speed.png")))), Component.literal("Swift Step"))
                .addParameter(DOUBLE, MANA_COST, 4D)
                .addParameter(INT, PARAM_DURATION, 200)
                .addParameter(INT, "amplifier", 0)
                .addTooltip(Component.literal("Gives you Speed."))
                .addEventHook(ACTIVE)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ApplyMobEffectAction.make(ACTIVE, OWNER, STRING.immediate("minecraft:speed"), INT.reference(PARAM_DURATION), INT.reference("amplifier"), BOOLEAN.immediate(false), BOOLEAN.immediate(true), BOOLEAN.immediate(true)))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, SoundEvents.BREEZE_JUMP, ONE_D, ONE_D))
                .addAction(fxAura(ACTIVE, OWNER, new String[] {"E0F7FF", "7FD8FF"}, 20, 0.6, 24)), SpellKind.TEMPORARY);

        // lesson 3: target what the caster looks at; check the cost first, pay only once a valid target is found
        addSpell(TUTORIAL_MANA_STRIKE, new Spell(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/instant_damage.png")), Component.literal("Mana Strike"))
                .addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(DOUBLE, "range", 16D)
                .addParameter(DOUBLE, "damage", 6D)
                .addTooltip(Component.literal("Deals {damage} damage to the mob you look at, up to {range} blocks away."))
                .addEventHook(ACTIVE)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "", "on_entity_hit", ""))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.REQUIRE_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets")))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.BURN_MANA_COST), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), OWNER))
                .addAction(PlaySoundAction.make("on_entity_hit", ENTITY_HIT, STRING.immediate("minecraft:entity.illusioner.cast_spell"), ONE_D, ONE_D))
                .addAction(fxBurst("on_entity_hit", ENTITY_HIT, new String[] {"2E6BFF", "A9C8FF"}, 18, 0.15, 1.0, 16, 0.0)), SpellKind.ACTIVE);

        // lesson 4: a projectile; its hit is a later run of the spell, with the projectile's own target groups
        addSpell(TUTORIAL_MAGIC_BOLT, new Spell(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/item/amethyst_shard.png")), Component.literal("Magic Bolt"))
                .addParameter(DOUBLE, MANA_COST, 4D)
                .addParameter(DOUBLE, "speed", 1.5D)
                .addParameter(DOUBLE, "damage", 5D)
                .addTooltip(Component.literal("Shoots a bolt that deals {damage} damage on hit."))
                .addEventHook(ACTIVE)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(ShootAction.make(ACTIVE, OWNER, DOUBLE.reference("speed"), ZERO_D, INT.immediate(100), "", "on_entity_hit", "", "projectile", null, List.of(), "impact"))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, STRING.immediate("minecraft:entity.shulker.shoot"), ONE_D, ONE_D))
                .addAction(fxTrail(ACTIVE, PROJECTILE, new String[] {"9A5CE6", "E0C2FF"}, 2, 100, 0.02, 0.0, 0.0))
                .addAction(fxCore(ACTIVE, PROJECTILE, new String[] {"B57BFF", "F3E6FF"}, 12, 0.2, 100))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), PROJECTILE))
                .addAction(PlaySoundAction.make("impact", HIT_POSITION, STRING.immediate("minecraft:entity.shulker_bullet.hit"), ONE_D, ONE_D))
                .addAction(fxBurst("impact", HIT_POSITION, new String[] {"9A5CE6", "E0C2FF"}, 16, 0.12, 0.0, 14, 0.0)), SpellKind.ACTIVE);

        // lesson 5: a toggle; "apply" runs again and again as a delayed spell on the player until toggled off
        addSpell(TUTORIAL_FROST_AURA, addToggleCooldownEnd(new Spell(LayeredSpellIcon.make(List.of(DefaultSpellIcon.make(TOGGLE_ICON_RL), DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/slowness.png")))), Component.literal("Frost Aura"))
                .addParameter(DOUBLE, MANA_COST, 2D)
                .addParameter(INT, PARAM_MANA_INTERVAL, 100)
                .addParameter(DOUBLE, "radius", 5D)
                .addTooltip(Component.literal("While on, mobs within {radius} blocks are slowed."))
                .addEventHook(ACTIVE)
                .addEventHook(ON_UNEQUIP)
                .addAction(CopyTargetsAction.make(ACTIVE, "player", OWNER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))
                .addAction(CopyTargetsAction.make("apply", "player", HOLDER))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.TOGGLE), Map.of(ACTIVE.toString(), ACTIVE_INTERNAL, "apply", "_apply", "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", "tutorial_frost_aura"), new CtxVar<>(BOOLEAN, "_can_apply", true))))
                .addAction(toggleHasCooldown())
                .addAction(toggleRanOutMark())
                .addAction(CallFunctionAction.make(ON_UNEQUIP, getFunction(SpellFunctions.TOGGLE), Map.of(ON_UNEQUIP.toString(), ACTIVE_INTERNAL, "apply", "_apply", "remove", "_remove"), Map.of(), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(STRING, "_key", "tutorial_frost_aura"), new CtxVar<>(BOOLEAN, "_can_apply", false))))
                .addAction(PlaySoundAction.make("remove", "player", STRING.immediate("minecraft:block.powder_snow.break"), ONE_D, ONE_D))
                .addAction(CallFunctionAction.make("apply", getFunction(SpellFunctions.RENEW), Map.of("apply", ACTIVE_INTERNAL, ACTIVE.toString(), "_cast", "started", "_started"), Map.of(PARAM_MANA_INTERVAL, "_mana_interval"), Map.of("player", OWNER_INTERNAL), List.<CtxVar<?>>of(new CtxVar<>(INT, "_interval", 20), new CtxVar<>(BOOLEAN, "_burn_mana", true))))
                .addAction(PlaySoundAction.make("started", "player", STRING.immediate("minecraft:entity.player.hurt_freeze"), ONE_D, ONE_D))
                .addAction(RangedEntityTargetsAction.make("apply", "nearby", "player", DOUBLE.reference("radius")))
                .addAction(CallFunctionAction.make("apply", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("apply", ACTIVE_INTERNAL), Map.of(), Map.of("nearby", "_targets", "player", "_source")))
                .addAction(ApplyMobEffectAction.make("apply", "nearby", STRING.immediate("minecraft:slowness"), INT.immediate(30), INT.immediate(1), BOOLEAN.immediate(false), BOOLEAN.immediate(true), BOOLEAN.immediate(true)))
                .addAction(fxShockwave("apply", "player", new String[] {"BFEFFF", "FFFFFF"}, 24, 0.25, 12))), SpellKind.TOGGLE);

        // lesson 6: formulas; damage computed from the distance, and a condition for a bonus effect
        addSpell(TUTORIAL_LONG_SHOT, new Spell(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/item/spyglass.png")), Component.literal("Long Shot"))
                .addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(DOUBLE, "range", 32D)
                .addParameter(DOUBLE, "base_damage", 2D)
                .addParameter(DOUBLE, "damage_per_block", 0.5D)
                .addParameter(DOUBLE, "max_damage", 12D)
                .addTooltip(Component.literal("Deals {base_damage} damage to the mob you look at, +{damage_per_block} per block of distance, up to {max_damage}."))
                .addEventHook(ACTIVE)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(LookAtTargetAction.make(ACTIVE, OWNER, DOUBLE.reference("range"), 0.5F, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, "", "on_entity_hit", ""))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.REQUIRE_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets")))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.BURN_MANA_COST), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of()))
                .addAction(GetPositionAction.make("on_entity_hit", OWNER, "own_pos"))
                .addAction(GetPositionAction.make("on_entity_hit", ENTITY_HIT, "target_pos"))
                .addAction(PutVarAction.makeDouble("on_entity_hit", DOUBLE.compile(" min(max_damage, base_damage + length(target_pos - own_pos) * damage_per_block) "), "damage"))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), OWNER))
                .addAction(PlaySoundAction.make("on_entity_hit", ENTITY_HIT, STRING.immediate("minecraft:entity.illusioner.cast_spell"), ONE_D, ONE_D))
                .addAction(BooleanActivationAction.make("on_entity_hit", "max_damage_reached", BOOLEAN.compile(" damage >= max_damage "), TRUE, FALSE))
                .addAction(PlaySoundAction.make("max_damage_reached", OWNER, STRING.immediate("minecraft:entity.experience_orb.pickup"), ONE_D, ONE_D))
                .addAction(fxBurst("max_damage_reached", ENTITY_HIT, new String[] {"FFD23F", "FFF3B0"}, 24, 0.2, 1.0, 16, 0.0)), SpellKind.ACTIVE);

        // lesson 7: lesson 3's spell, with the targeting and paying moved into a function (SpellFunctionsGen#tutorialFunctions)
        addSpell(TUTORIAL_FUNCTION_STRIKE, new Spell(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/mob_effect/instant_damage.png")), Component.literal("Mana Strike"))
                .addParameter(DOUBLE, MANA_COST, 5D)
                .addParameter(DOUBLE, "range", 16D)
                .addParameter(DOUBLE, "damage", 6D)
                .addTooltip(Component.literal("Deals {damage} damage to the mob you look at, up to {range} blocks away."))
                .addEventHook(ACTIVE)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(TUTORIAL_STRIKE_TARGET), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(SourcedDamageAction.make(ACTIVE, "target", DOUBLE.reference("damage"), OWNER))
                .addAction(PlaySoundAction.make(ACTIVE, "target", STRING.immediate("minecraft:entity.illusioner.cast_spell"), ONE_D, ONE_D))
                .addAction(fxBurst(ACTIVE, "target", new String[] {"2E6BFF", "A9C8FF"}, 18, 0.15, 1.0, 16, 0.0)), SpellKind.ACTIVE);

        // lesson 8: lesson 4's bolt with a casting animation and an own particle emitter instead of fx_core
        addSpell(TUTORIAL_POLISHED_BOLT, new Spell(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/item/echo_shard.png")), Component.literal("Magic Bolt"))
                .addParameter(DOUBLE, MANA_COST, 4D)
                .addParameter(DOUBLE, "speed", 1.5D)
                .addParameter(DOUBLE, "damage", 5D)
                .addParameter(STRING, "bolt_color", "9A5CE6")
                .addTooltip(Component.literal("Shoots a bolt that deals {damage} damage on hit."))
                .addEventHook(ACTIVE)
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_AND_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(PlayAnimationAction.make(ACTIVE, OWNER, STRING.immediate(PlayerAnimations.THROW.toString()), STRING.immediate(PlayerAnimations.THROW_1P.toString())))
                .addAction(ShootAction.make(ACTIVE, OWNER, DOUBLE.reference("speed"), ZERO_D, INT.immediate(100), "", "on_entity_hit", "", "projectile", null, List.of(), "impact"))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, STRING.immediate("minecraft:entity.shulker.shoot"), ONE_D, ONE_D))
                .addAction(fxTrail(ACTIVE, PROJECTILE, new String[] {"9A5CE6", "E0C2FF"}, 2, 100, 0.02, 0.0, 0.0))
                // a spinning ring around the bolt: rotation "relative" makes vec3(x, y, 0) a ring facing the flight direction
                .addAction(CustomParticleEmitterPositionAction.make(
                        ACTIVE, PROJECTILE,
                        INT.immediate(12),
                        INT.immediate(100),
                        INT.immediate(0),
                        INT.immediate(0),
                        CustomParticleAttachMode.RELATIVE, CustomParticleAttachMode.RELATIVE,
                        List.of("bolt_color"),
                        "vec3(cos(to_radians(offset + to_double(age) * 24.0)), sin(to_radians(offset + to_double(age) * 24.0)), 0.0) * 0.35",
                        "hex_to_vec3(bolt_color)",
                        "0.9",
                        "",
                        List.of(new CustomParticleInitEntry(DOUBLE, "offset", "to_double(index) * 30.0"))
                ))
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), PROJECTILE))
                .addAction(PlaySoundAction.make("impact", HIT_POSITION, STRING.immediate("minecraft:entity.shulker_bullet.hit"), ONE_D, ONE_D))
                .addAction(fxBurst("impact", HIT_POSITION, new String[] {"9A5CE6", "E0C2FF"}, 16, 0.12, 0.0, 14, 0.0)), SpellKind.ACTIVE);

        // lesson 9: a cast time; paid up front, the bolt comes as a later run ("cast") unless damage interrupts it first
        addSpell(TUTORIAL_CHARGED_BOLT, new Spell(DefaultSpellIcon.make(ResourceLocation.withDefaultNamespace("textures/block/amethyst_cluster.png")), Component.literal("Charged Bolt"))
                .addParameter(DOUBLE, MANA_COST, 6D)
                .addParameter(INT, PARAM_COOLDOWN, 40)
                .addParameter(INT, CAST_TIME, 30)
                .addParameter(DOUBLE, "cast_speed", -0.5D)
                .addParameter(DOUBLE, "speed", 2D)
                .addParameter(DOUBLE, "damage", 10D)
                .addTooltip(Component.literal("Charges up, then shoots a bolt that deals {damage} damage on hit. Taking damage while charging stops it."))
                .addEventHook(ACTIVE)
                .addEventHook(ON_UNEQUIP)
                // the cast and the interrupt are later runs: holder is the player; on unequip it's owner
                .addAction(CopyTargetsAction.make(CAST_FINISHED, "player", HOLDER))
                .addAction(CopyTargetsAction.make(CAST_INTERRUPTED, "player", HOLDER))
                .addAction(CopyTargetsAction.make(ON_UNEQUIP, "player", OWNER))
                // cast: check the cooldown, pay the mana, start casting. The cooldown is started when the cast ends
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.HAS_COOLDOWN_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.CHECK_MANA_COST), Map.of(), Map.of(), Map.of()))
                .addAction(CallFunctionAction.make(ACTIVE, getFunction(SpellFunctions.START_CAST), Map.of(), Map.of(), Map.of()))
                .addAction(PlaySoundAction.make(ACTIVE, OWNER, STRING.immediate("minecraft:entity.evoker.prepare_attack"), ONE_D, ONE_D))
                // cast time over: end the cast, start the cooldown, shoot
                .addAction(CallFunctionAction.make(CAST_FINISHED, getFunction(SpellFunctions.END_CAST), Map.of(CAST_FINISHED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(CAST_FINISHED, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(CAST_FINISHED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(ShootAction.make(CAST_FINISHED, "player", DOUBLE.reference("speed"), ZERO_D, INT.immediate(100), "", "on_entity_hit", "", "projectile", null, List.of(), "impact"))
                .addAction(PlaySoundAction.make(CAST_FINISHED, "player", STRING.immediate("minecraft:entity.shulker.shoot"), ONE_D, ONE_D))
                .addAction(playAnimation(CAST_FINISHED, "player", PlayerAnimations.STAB_BOTH, PlayerAnimations.STAB_BOTH_1P))
                .addAction(fxTrail(CAST_FINISHED, PROJECTILE, new String[] {"9A5CE6", "E0C2FF"}, 2, 100, 0.02, 0.0, 0.0))
                .addAction(fxCore(CAST_FINISHED, PROJECTILE, new String[] {"B57BFF", "F3E6FF"}, 12, 0.2, 100))
                // interrupted: interrupt_cast leaves "interrupted" on only if the cast really was interrupted
                .addAction(CallFunctionAction.make(CAST_INTERRUPTED, getFunction(SpellFunctions.INTERRUPT_CAST), Map.of(CAST_INTERRUPTED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(CallFunctionAction.make(CAST_INTERRUPTED, getFunction(SpellFunctions.SET_COOLDOWN_COST), Map.of(CAST_INTERRUPTED, ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                .addAction(PlaySoundAction.make(CAST_INTERRUPTED, "player", STRING.immediate("minecraft:block.glass.break"), ONE_D, ONE_D))
                // unequipped while casting: stop the cast, no cooldown
                .addAction(CallFunctionAction.make(ON_UNEQUIP, getFunction(SpellFunctions.INTERRUPT_CAST), Map.of(ON_UNEQUIP.toString(), ACTIVE_INTERNAL), Map.of(), Map.of("player", OWNER_INTERNAL)))
                // the hit, same as lesson 4
                .addAction(CallFunctionAction.make("on_entity_hit", getFunction(SpellFunctions.FILTER_PROTECTED_TARGETS), Map.of("on_entity_hit", ACTIVE_INTERNAL), Map.of(), Map.of(ENTITY_HIT.toString(), "_targets", OWNER.toString(), "_source")))
                .addAction(SourcedDamageAction.make("on_entity_hit", ENTITY_HIT, DOUBLE.reference("damage"), PROJECTILE))
                .addAction(PlaySoundAction.make("impact", HIT_POSITION, STRING.immediate("minecraft:entity.shulker_bullet.hit"), ONE_D, ONE_D))
                .addAction(fxBurst("impact", HIT_POSITION, new String[] {"9A5CE6", "E0C2FF"}, 16, 0.12, 0.0, 14, 0.0)), SpellKind.ACTIVE);
    }

    public static final String TUTORIAL_SWIFT_STEP = "tutorial_swift_step";
    public static final String TUTORIAL_TUNABLE_STEP = "tutorial_tunable_step";
    public static final String TUTORIAL_MANA_STRIKE = "tutorial_mana_strike";
    public static final String TUTORIAL_MAGIC_BOLT = "tutorial_magic_bolt";
    public static final String TUTORIAL_FROST_AURA = "tutorial_frost_aura";
    public static final String TUTORIAL_LONG_SHOT = "tutorial_long_shot";
    public static final String TUTORIAL_FUNCTION_STRIKE = "tutorial_function_strike";
    public static final String TUTORIAL_POLISHED_BOLT = "tutorial_polished_bolt";
    public static final String TUTORIAL_CHARGED_BOLT = "tutorial_charged_bolt";

    public String getName()
    {
        return "Spells & Shields Spells Files";
    }
    
    public static Component itemCostTitle(String key)
    {
        return Component.translatable(key).withStyle(ChatFormatting.BLUE);
    }
    
    public static Component itemCostComponent(Item item)
    {
        return itemCostComponent(item, 1);
    }
    
    public static Component itemCostComponent(Item item, int count)
    {
        if(count == 1)
        {
            return Component.translatable(KEY_ITEM_COST_SINGLE, Component.translatable(item.getDescriptionId())).withStyle(ChatFormatting.YELLOW);
        }
        else
        {
            return Component.translatable(KEY_ITEM_COST, count, Component.translatable(item.getDescriptionId())).withStyle(ChatFormatting.YELLOW);
        }
    }
    
    public static Component itemCostComponent(ItemStack itemStack)
    {
        if(itemStack.getCount() == 1)
        {
            return Component.translatable(KEY_ITEM_COST_SINGLE, itemStack.getHoverName()).withStyle(ChatFormatting.YELLOW);
        }
        else
        {
            return Component.translatable(KEY_ITEM_COST, itemStack.getCount(), itemStack.getHoverName()).withStyle(ChatFormatting.YELLOW);
        }
    }
    
    public static Component textItemCostComponent(Component translatable, int count)
    {
        return Component.translatable(KEY_ITEM_COST_TEXT, translatable).withStyle(ChatFormatting.YELLOW);
    }
    
    public static Map<String, String> eventHookMap(String... keyValuePairs)
    {
        assert keyValuePairs.length % 2 == 0;
        Map<String, String> map = new HashMap<>();
        for(int i = 0; i < keyValuePairs.length; i += 2)
        {
            map.put(keyValuePairs[i], keyValuePairs[i + 1]);
        }
        return map;
    }
    
    // yes this is stupid but I do not know how to access these without a level
    // so I print this as code to console and then copy paste it into actual code
    public static void printBlastingRecipes(Level level, RegistryAccess access)
    {
        System.out.println("ABCDEFG=".repeat(50));
        level.getRecipeManager().getAllRecipesFor(RecipeType.BLASTING).stream().map(RecipeHolder::value).forEach(r ->
        {
            String out = BuiltInRegistries.ITEM.getKey(r.getResultItem(access).getItem()).toString();
            r.getIngredients().forEach(i ->
            {
                Arrays.stream(i.getItems()).map(it -> BuiltInRegistries.ITEM.getKey(it.getItem()).toString()).forEach(item ->
                {
                    System.out.printf("blastRecipes.putString(\"%s\", \"%s\");\n", item, out);
                });
            });
        });
    }
    
    public static CompoundTag blastFurnaceRecipes()
    {
        CompoundTag blastRecipes = new CompoundTag();
        blastRecipes.putString("minecraft:golden_pickaxe", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:golden_shovel", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:golden_axe", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:golden_hoe", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:golden_sword", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:golden_helmet", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:golden_chestplate", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:golden_leggings", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:golden_boots", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:golden_horse_armor", "minecraft:gold_nugget");
        blastRecipes.putString("minecraft:deepslate_copper_ore", "minecraft:copper_ingot");
        blastRecipes.putString("minecraft:coal_ore", "minecraft:coal");
        blastRecipes.putString("minecraft:diamond_ore", "minecraft:diamond");
        blastRecipes.putString("minecraft:redstone_ore", "minecraft:redstone");
        blastRecipes.putString("minecraft:deepslate_lapis_ore", "minecraft:lapis_lazuli");
        blastRecipes.putString("minecraft:deepslate_diamond_ore", "minecraft:diamond");
        blastRecipes.putString("minecraft:deepslate_redstone_ore", "minecraft:redstone");
        blastRecipes.putString("minecraft:ancient_debris", "minecraft:netherite_scrap");
        blastRecipes.putString("minecraft:deepslate_iron_ore", "minecraft:iron_ingot");
        blastRecipes.putString("minecraft:copper_ore", "minecraft:copper_ingot");
        blastRecipes.putString("minecraft:deepslate_emerald_ore", "minecraft:emerald");
        blastRecipes.putString("minecraft:raw_gold", "minecraft:gold_ingot");
        blastRecipes.putString("minecraft:iron_pickaxe", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:iron_shovel", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:iron_axe", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:iron_hoe", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:iron_sword", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:iron_helmet", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:iron_chestplate", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:iron_leggings", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:iron_boots", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:iron_horse_armor", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:chainmail_helmet", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:chainmail_chestplate", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:chainmail_leggings", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:chainmail_boots", "minecraft:iron_nugget");
        blastRecipes.putString("minecraft:gold_ore", "minecraft:gold_ingot");
        blastRecipes.putString("minecraft:nether_quartz_ore", "minecraft:quartz");
        blastRecipes.putString("minecraft:iron_ore", "minecraft:iron_ingot");
        blastRecipes.putString("minecraft:nether_gold_ore", "minecraft:gold_ingot");
        blastRecipes.putString("minecraft:deepslate_gold_ore", "minecraft:gold_ingot");
        blastRecipes.putString("minecraft:emerald_ore", "minecraft:emerald");
        blastRecipes.putString("minecraft:raw_iron", "minecraft:iron_ingot");
        blastRecipes.putString("minecraft:lapis_ore", "minecraft:lapis_lazuli");
        blastRecipes.putString("minecraft:raw_copper", "minecraft:copper_ingot");
        blastRecipes.putString("minecraft:deepslate_coal_ore", "minecraft:coal");
        return blastRecipes;
    }
}
