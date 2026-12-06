package de.cas_ual_ty.spells.datagen;

import de.cas_ual_ty.spells.SpellsAndShields;
import de.cas_ual_ty.spells.registers.SpellFunctions;
import de.cas_ual_ty.spells.registers.SpellTrees;
import de.cas_ual_ty.spells.registers.Spells;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Set;

public class DataGen
{
    public static void register(IEventBus modEventBus)
    {
        modEventBus.addListener(DataGen::gatherData);
    }

    private static void gatherData(GatherDataEvent event)
    {
        event.getGenerator().addProvider(event.includeClient(), new LangGen(event.getGenerator(), "en_us"));
        event.getGenerator().addProvider(event.includeClient(), new PlayerAnimationsGen(event.getGenerator().getPackOutput()));

        PackOutput packOutput = event.getGenerator().getPackOutput();

        DatapackBuiltinEntriesProvider datapackProvider = event.getGenerator().addProvider(
                event.includeServer(),
                new DatapackBuiltinEntriesProvider(
                        packOutput,
                        event.getLookupProvider(),
                        // The objects to generate
                        new RegistrySetBuilder()
                                .add(Registries.ENCHANTMENT, EnchantmentsGen::bootstrap)
                                .add(Spells.REGISTRY_KEY, context -> {
                                    new SpellsGen(SpellsAndShields.MOD_ID, context);
                                })
                                .add(SpellTrees.REGISTRY_KEY, context -> {
                                    new SpellTreesGen(SpellsAndShields.MOD_ID, context);
                                })
                                .add(SpellFunctions.REGISTRY_KEY, context -> {
                                    new SpellFunctionsGen(SpellsAndShields.MOD_ID, context);
                                }),
                        // Generate dynamic registry objects for this mod
                        Set.of(SpellsAndShields.MOD_ID)
                )
        );

        // wiki docs (src/generated/docs/actions.json), needs the built-in spells/functions for usages + examples
        event.getGenerator().addProvider(event.includeServer(), new DocsGen(packOutput, datapackProvider.getRegistryProvider()));
    }
}
