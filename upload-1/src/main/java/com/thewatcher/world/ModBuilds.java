package com.thewatcher.world;

import com.thewatcher.TheWatcher;
import com.thewatcher.gen.Builds;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.gen.GenerationStep;

import java.util.Locale;

/** Registers the builds as world-generation features and adds them to every overworld biome. */
public final class ModBuilds {
    private ModBuilds() {}

    public static String id(Builds.Kind k) { return k.name().toLowerCase(Locale.ROOT); }

    public static void register() {
        for (Builds.Kind k : Builds.Kind.values()) {
            var id = TheWatcher.id(id(k));
            Registry.register(Registries.FEATURE, id, new BuildFeature(k));
            BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.SURFACE_STRUCTURES,
                    RegistryKey.of(RegistryKeys.PLACED_FEATURE, id));
        }
    }
}
