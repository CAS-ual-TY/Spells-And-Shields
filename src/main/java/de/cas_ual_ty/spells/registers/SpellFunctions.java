package de.cas_ual_ty.spells.registers;

import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.spell.SpellFunction;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

import static de.cas_ual_ty.spells.SpellsAndShields.MOD_ID;

public class SpellFunctions
{
    public static final ResourceKey<Registry<SpellFunction>> REGISTRY_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(MOD_ID, "spell_functions"));

    public static Registry<SpellFunction> getRegistry(LevelAccessor level)
    {
        return getRegistry(level.registryAccess());
    }

    public static Registry<SpellFunction> getRegistry(RegistryAccess access)
    {
        return access.registryOrThrow(REGISTRY_KEY);
    }

    public static final ResourceLocation CHECK_MANA_COST = rl("check_mana_cost");
    public static final ResourceLocation CHECK_ITEM_COST = rl("check_item_cost");
    public static final ResourceLocation CHECK_COOLDOWN_COST = rl("check_cooldown_cost");
    public static final ResourceLocation CHECK_MANA_AND_ITEM_COST = rl("check_mana_and_item_cost");
    public static final ResourceLocation CHECK_MANA_AND_COOLDOWN_COST = rl("check_mana_and_cooldown_cost");
    public static final ResourceLocation CHECK_ITEM_AND_COOLDOWN_COST = rl("check_item_and_cooldown_cost");
    public static final ResourceLocation CHECK_MANA_AND_ITEM_AND_COOLDOWN_COST = rl("check_mana_and_item_and_cooldown_cost");

    public static final ResourceLocation HAS_MANA_COST = rl("has_mana_cost");
    public static final ResourceLocation BURN_MANA_COST = rl("burn_mana_cost");
    public static final ResourceLocation HAS_ITEM_COST = rl("has_item_cost");
    public static final ResourceLocation CONSUME_ITEM_COST = rl("consume_item_cost");
    public static final ResourceLocation HAS_COSTS = rl("has_costs");
    public static final ResourceLocation PAY_COSTS = rl("pay_costs");
    public static final ResourceLocation HAS_COOLDOWN_COST = rl("has_cooldown_cost");
    public static final ResourceLocation SET_COOLDOWN_COST = rl("set_cooldown_cost");
    
    // reusable particle effects (custom particle emitters), see SpellFunctionsGen
    public static final ResourceLocation FX_BURST = rl("fx_burst");
    public static final ResourceLocation FX_SHOCKWAVE = rl("fx_shockwave");
    public static final ResourceLocation FX_IMPLODE = rl("fx_implode");
    public static final ResourceLocation FX_TRAIL = rl("fx_trail");
    public static final ResourceLocation FX_HELIX = rl("fx_helix");
    public static final ResourceLocation FX_AURA = rl("fx_aura");
    public static final ResourceLocation FX_CORE = rl("fx_core");
    
    // utilities shared by several spells
    public static final ResourceLocation FIND_TELEPORT_POSITION = rl("find_teleport_position");
    public static final ResourceLocation REQUIRE_TARGETS = rl("require_targets");
    public static final ResourceLocation FIND_HAND_ITEM = rl("find_hand_item");
    public static final ResourceLocation ALTERNATE_HAND_ANIMATION = rl("alternate_hand_animation");
    public static final ResourceLocation TOGGLE = rl("toggle");
    public static final ResourceLocation PERMANENT = rl("permanent");
    public static final ResourceLocation RENEW = rl("renew");
    public static final ResourceLocation CONSUME_ITEM_WITH_REMAINDER = rl("consume_item_with_remainder");
    public static final ResourceLocation FILTER_PVP_TARGETS = rl("filter_pvp_targets");
    public static final ResourceLocation FILTER_TEAM_TARGETS = rl("filter_team_targets");
    public static final ResourceLocation FILTER_PROTECTED_TARGETS = rl("filter_protected_targets");
    public static final ResourceLocation POTION_COLOR = rl("potion_color");

    // whether the spell may be cast at all: not silenced, slot not locked (eg. while casting)
    public static final ResourceLocation CHECK_CAN_CAST = rl("check_can_cast");

    // casting: a cast time before the spell takes effect, interrupted by damage
    public static final ResourceLocation START_CAST = rl("start_cast");
    public static final ResourceLocation END_CAST = rl("end_cast");
    public static final ResourceLocation INTERRUPT_CAST = rl("interrupt_cast");
    public static final ResourceLocation FINISH_CAST = rl("finish_cast");

    public static void register(IEventBus modEventBus)
    {
        modEventBus.addListener(SpellFunctions::newDataPackRegistry);
    }

    private static void newDataPackRegistry(DataPackRegistryEvent.NewRegistry event)
    {
        // unsynced - functions are pure server-side execution helpers, never referenced client-side
        event.dataPackRegistry(REGISTRY_KEY, SpellsCodecs.SPELL_FUNCTION_CONTENTS);
    }

    private static ResourceLocation rl(String path)
    {
        return ResourceLocation.fromNamespaceAndPath(SpellsAndShields.MOD_ID, path);
    }
}
