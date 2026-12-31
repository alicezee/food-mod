package com.alicezee.foodmod.datagen;

import com.alicezee.foodmod.block.FoodCropBlock;
import com.alicezee.foodmod.block.HarvestBushBlock;
import com.alicezee.foodmod.registry.ModBlocks;
import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Set;

public class ModBlockLoot extends BlockLootSubProvider {
    public ModBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        crop(ModBlocks.JALAPENO_CROP.get(), ModItems.JALAPENO.get(), ModItems.JALAPENO_SEEDS.get());
        crop(ModBlocks.COFFEE_CROP.get(), ModItems.COFFEE_BEANS.get(), ModItems.COFFEE_SEEDS.get());
        crop(ModBlocks.TOMATO_CROP.get(), ModItems.TOMATO.get(), ModItems.TOMATO_SEEDS.get());
        crop(ModBlocks.LETTUCE_CROP.get(), ModItems.LETTUCE.get(), ModItems.LETTUCE_SEEDS.get());
        crop(ModBlocks.GARLIC_CROP.get(), ModItems.GARLIC.get(), ModItems.GARLIC_CLOVE.get());
        crop(ModBlocks.ONION_CROP.get(), ModItems.ONION.get(), ModItems.ONION_SEEDS.get());
        crop(ModBlocks.SOYBEAN_CROP.get(), ModItems.SOYBEANS.get(), ModItems.SOYBEAN_SEEDS.get());
        crop(ModBlocks.OAT_CROP.get(), ModItems.OATS.get(), ModItems.OAT_SEEDS.get());
        crop(ModBlocks.RICE_CROP.get(), ModItems.RICE_PANICLE.get(), ModItems.RICE_SEEDS.get());
        crop(ModBlocks.BASIL_CROP.get(), ModItems.BASIL.get(), ModItems.BASIL_SEEDS.get());

        dropSelf(ModBlocks.WILD_PEPPER_BUSH.get());
        dropSelf(ModBlocks.PEPPERCORN_BUSH.get());
        dropSelf(ModBlocks.TEA_BUSH.get());
        dropSelf(ModBlocks.STRAWBERRY_BUSH.get());
        dropSelf(ModBlocks.MINT_PLANT.get());
        add(ModBlocks.MINT_PLANT.get(), LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.MINT.get()))));
        dropSelf(ModBlocks.VANILLA_ORCHID.get());
        add(ModBlocks.VANILLA_ORCHID.get(), LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.VANILLA_POD.get()))));

        dropSelf(ModBlocks.WATER_FILTER.get());
        dropSelf(ModBlocks.SAND_GRAVEL_COLUMN.get());
        dropSelf(ModBlocks.PURIFIER_TANK.get());
        dropSelf(ModBlocks.MILLSTONE.get());
        dropSelf(ModBlocks.COFFEE_GRINDER.get());
        dropSelf(ModBlocks.ROASTER.get());
        dropSelf(ModBlocks.SALT_EVAPORATOR.get());
        dropSelf(ModBlocks.CARBONATOR.get());
        dropSelf(ModBlocks.BUTTER_CHURN.get());
        dropSelf(ModBlocks.CHEESE_PRESS.get());
        dropSelf(ModBlocks.DRYING_RACK.get());
        dropSelf(ModBlocks.ICE_BOX.get());
        dropSelf(ModBlocks.LEMON_LOG.get());
        dropSelf(ModBlocks.ORANGE_LOG.get());
        add(ModBlocks.CINNAMON_LOG.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModBlocks.CINNAMON_LOG.get())))
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.CINNAMON_BARK.get()))));
        dropSelf(ModBlocks.LEMON_SAPLING.get());
        dropSelf(ModBlocks.ORANGE_SAPLING.get());
        dropSelf(ModBlocks.CINNAMON_SAPLING.get());
        add(ModBlocks.LEMON_LEAVES.get(), leaves(ModBlocks.LEMON_SAPLING.get().asItem(), ModItems.LEMON.get()));
        add(ModBlocks.ORANGE_LEAVES.get(), leaves(ModBlocks.ORANGE_SAPLING.get().asItem(), ModItems.ORANGE.get()));
        add(ModBlocks.CINNAMON_LEAVES.get(), leaves(ModBlocks.CINNAMON_SAPLING.get().asItem(), ModItems.CINNAMON_BARK.get()));
    }

    private void crop(Block block, Item fruit, Item seed) {
        add(block, LootTable.lootTable()
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(seed)))
                .withPool(LootPool.lootPool()
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, block instanceof CropBlock crop ? crop.getMaxAge() : 7)))
                        .add(LootItem.lootTableItem(fruit).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))));
    }

    private LootTable.Builder leaves(Item sapling, Item fruit) {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(fruit)))
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(sapling)));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(e -> (Block) e.get()).toList();
    }
}
