package com.alicezee.foodmod.datagen;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.registry.ModBlocks;
import com.alicezee.foodmod.worldgen.ModFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ModWorldgen extends DatapackBuiltinEntriesProvider {
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModWorldgen::configured)
            .add(Registries.PLACED_FEATURE, ModWorldgen::placed)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldgen::modifiers);

    public ModWorldgen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, BUILDER, Set.of(FoodMod.MODID));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, name));
    }

    private static void configured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(configuredKey("wild_plants"), new ConfiguredFeature<>(ModFeatures.WILD_CROP.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(configuredKey("lemon_tree"), tree(ModBlocks.LEMON_LOG.get(), ModBlocks.LEMON_LEAVES.get()));
        context.register(configuredKey("orange_tree"), tree(ModBlocks.ORANGE_LOG.get(), ModBlocks.ORANGE_LEAVES.get()));
        context.register(configuredKey("cinnamon_tree"), tree(ModBlocks.CINNAMON_LOG.get(), ModBlocks.CINNAMON_LEAVES.get()));
    }

    private static ConfiguredFeature<?, ?> tree(net.minecraft.world.level.block.Block log, net.minecraft.world.level.block.Block leaves) {
        return new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(log),
                new StraightTrunkPlacer(4, 1, 0),
                BlockStateProvider.simple(leaves),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1)
        ).build());
    }

    private static void placed(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        List<PlacementModifier> plant = List.of(RarityFilter.onAverageOnceEvery(8), InSquarePlacement.spread(), net.minecraft.world.level.levelgen.placement.HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome());
        List<PlacementModifier> tree = List.of(RarityFilter.onAverageOnceEvery(12), InSquarePlacement.spread(), net.minecraft.world.level.levelgen.placement.HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome());
        context.register(placedKey("wild_plants"), new PlacedFeature(configured.getOrThrow(configuredKey("wild_plants")), plant));
        context.register(placedKey("lemon_tree"), new PlacedFeature(configured.getOrThrow(configuredKey("lemon_tree")), tree));
        context.register(placedKey("orange_tree"), new PlacedFeature(configured.getOrThrow(configuredKey("orange_tree")), tree));
        context.register(placedKey("cinnamon_tree"), new PlacedFeature(configured.getOrThrow(configuredKey("cinnamon_tree")), tree));
    }

    private static void modifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);
        context.register(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, "wild_plants")),
                new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(BiomeTags.IS_OVERWORLD), net.minecraft.core.HolderSet.direct(placed.getOrThrow(placedKey("wild_plants"))), net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, "lemon_trees")),
                new BiomeModifiers.AddFeaturesBiomeModifier(net.minecraft.core.HolderSet.direct(biomes.getOrThrow(Biomes.PLAINS), biomes.getOrThrow(Biomes.FOREST), biomes.getOrThrow(Biomes.SAVANNA)), net.minecraft.core.HolderSet.direct(placed.getOrThrow(placedKey("lemon_tree"))), net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, "orange_trees")),
                new BiomeModifiers.AddFeaturesBiomeModifier(net.minecraft.core.HolderSet.direct(biomes.getOrThrow(Biomes.PLAINS), biomes.getOrThrow(Biomes.SAVANNA)), net.minecraft.core.HolderSet.direct(placed.getOrThrow(placedKey("orange_tree"))), net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, "cinnamon_trees")),
                new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(BiomeTags.IS_JUNGLE), net.minecraft.core.HolderSet.direct(placed.getOrThrow(placedKey("cinnamon_tree"))), net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION));
    }
}
