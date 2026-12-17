package de.cas_ual_ty.spells.registers;

import net.minecraft.resources.ResourceLocation;

import static de.cas_ual_ty.spells.SpellsAndShields.MOD_ID;

/**
 * Player Animator animation ids - not a Minecraft registry, unlike most other constant-holder classes in this
 * package. These just name the client-only assets Player Animator itself loads from
 * {@code assets/<namespace>/player_animations/*.json} (keyed by the animation's own declared {@code name}, not
 * its filename), see {@link de.cas_ual_ty.spells.compat.playeranimator.PlayerAnimatorHooks}. Kept here purely so
 * datagen/spell code references a named constant instead of a raw string.
 */
public class PlayerAnimations
{
    public static final ResourceLocation STAB = rl("stab");
    public static final ResourceLocation STAB_OFF = rl("stab_off");
    public static final ResourceLocation STAB_1P = rl("stab_1p");
    public static final ResourceLocation STAB_1P_OFF = rl("stab_1p_off");
    // both hands at once, eg. a push
    public static final ResourceLocation STAB_BOTH = rl("stab_both");
    public static final ResourceLocation STAB_BOTH_1P = rl("stab_both_1p");
    // both hands thrust forward and held there for a while, eg. a channeled stream
    public static final ResourceLocation STAB_BOTH_HOLD = rl("stab_both_hold");
    public static final ResourceLocation STAB_BOTH_HOLD_1P = rl("stab_both_hold_1p");

    // both arms up overhead, eg. a self buff or a leap
    public static final ResourceLocation RAISE = rl("raise");
    public static final ResourceLocation RAISE_1P = rl("raise_1p");

    // both arms up, then driven down, eg. hitting the ground
    public static final ResourceLocation SLAM = rl("slam");
    public static final ResourceLocation SLAM_1P = rl("slam_1p");

    // both arms reach forward, then yank back, eg. pulling things in
    public static final ResourceLocation PULL = rl("pull");
    public static final ResourceLocation PULL_1P = rl("pull_1p");

    // both arms flung out to the sides, eg. a blast all around
    public static final ResourceLocation SPREAD = rl("spread");
    public static final ResourceLocation SPREAD_1P = rl("spread_1p");
    /** casting: raise both hands and hold them up (up to 30s), replaced by the cast's own animation when it finishes */
    public static final ResourceLocation CAST_RAISE = rl("cast_raise");
    public static final ResourceLocation CAST_RAISE_1P = rl("cast_raise_1p");
    /** casting interrupted: hands go down from the cast_raise pose */
    public static final ResourceLocation CAST_LOWER = rl("cast_lower");
    public static final ResourceLocation CAST_LOWER_1P = rl("cast_lower_1p");

    public static final ResourceLocation WHIP = rl("whip");
    public static final ResourceLocation WHIP_OFF = rl("whip_off");
    public static final ResourceLocation WHIP_1P = rl("whip_1p");
    public static final ResourceLocation WHIP_1P_OFF = rl("whip_1p_off");
    /** casting: whip strike, then the arm stays extended (up to 30s), eg. while a whip is out */
    public static final ResourceLocation WHIP_HOLD = rl("whip_hold");
    public static final ResourceLocation WHIP_HOLD_1P = rl("whip_hold_1p");
    /** casting over: the arm goes down from the whip_hold pose */
    public static final ResourceLocation WHIP_RELEASE = rl("whip_release");
    public static final ResourceLocation WHIP_RELEASE_1P = rl("whip_release_1p");
    
    public static final ResourceLocation THROW = rl("throw");
    public static final ResourceLocation THROW_OFF = rl("throw_off");
    public static final ResourceLocation THROW_1P = rl("throw_1p");
    public static final ResourceLocation THROW_1P_OFF = rl("throw_1p_off");

    private static ResourceLocation rl(String path)
    {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
