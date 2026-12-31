package com.alicezee.foodmod.player;

import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

public final class WorldLootEvents {
    private WorldLootEvents() {}

    @SubscribeEvent
    public static void loot(LootTableLoadEvent event) {
        ResourceLocation id = event.getName();
        if (id.equals(ResourceLocation.withDefaultNamespace("blocks/short_grass"))
                || id.equals(ResourceLocation.withDefaultNamespace("blocks/tall_grass"))) {
            event.getTable().addPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(0.125f))
                    .add(LootItem.lootTableItem(ModItems.JALAPENO_SEEDS.get()))
                    .build());
        }
        if (id.getNamespace().equals("minecraft") && id.getPath().startsWith("chests/village/")) {
            event.getTable().addPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(0.35f))
                    .add(LootItem.lootTableItem(ModItems.JALAPENO_SEEDS.get()).apply(SetItemCountFunction.setCount(net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(1, 3))))
                    .add(LootItem.lootTableItem(ModItems.COFFEE_SEEDS.get()))
                    .add(LootItem.lootTableItem(ModBlocksSapling.CINNAMON))
                    .add(LootItem.lootTableItem(ModItems.PEPPERCORN.get()))
                    .build());
        }
    }

    @SubscribeEvent
    public static void brewing(RegisterBrewingRecipesEvent event) {
        event.getBuilder().addRecipe(new AllergyBrewing());
    }

    private static final class AllergyBrewing implements net.neoforged.neoforge.common.brewing.IBrewingRecipe {
        @Override
        public boolean isInput(ItemStack input) {
            return input.is(Items.POTION) && input.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY).is(Potions.AWKWARD)
                    || input.is(ModItems.ALLERGY_RELIEF_BASE.get())
                    || input.is(ModItems.ALLERGY_RELIEF.get())
                    || input.is(ModItems.ALLERGEN_POTION.get())
                    || input.is(ModItems.ALLERGEN_SPLASH.get());
        }

        @Override
        public boolean isIngredient(ItemStack ingredient) {
            return ingredient.is(Items.GLOW_BERRIES) || ingredient.is(Items.GLOW_INK_SAC) || ingredient.is(Items.PUFFERFISH) || ingredient.is(Items.GUNPOWDER) || ingredient.is(Items.DRAGON_BREATH);
        }

        @Override
        public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
            if (input.is(Items.POTION) && ingredient.is(Items.GLOW_BERRIES)) {
                return new ItemStack(ModItems.ALLERGY_RELIEF_BASE.get());
            }
            if (input.is(ModItems.ALLERGY_RELIEF_BASE.get()) && ingredient.is(Items.GLOW_INK_SAC)) {
                return new ItemStack(ModItems.ALLERGY_RELIEF.get());
            }
            if (input.is(ModItems.ALLERGY_RELIEF.get()) && ingredient.is(Items.PUFFERFISH)) {
                return new ItemStack(ModItems.ALLERGEN_POTION.get());
            }
            if (input.is(ModItems.ALLERGEN_POTION.get()) && ingredient.is(Items.GUNPOWDER)) {
                return new ItemStack(ModItems.ALLERGEN_SPLASH.get());
            }
            if (input.is(ModItems.ALLERGEN_SPLASH.get()) && ingredient.is(Items.DRAGON_BREATH)) {
                return new ItemStack(ModItems.ALLERGEN_LINGERING.get());
            }
            return ItemStack.EMPTY;
        }
    }

    @SubscribeEvent
    public static void trades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.CLERIC) {
            return;
        }
        VillagerTrades.ItemListing cure = (trader, random) -> new MerchantOffer(
                new ItemCost(Items.EMERALD, 20),
                new ItemStack(ModItems.ALLERGY_RELIEF.get()),
                4, 15, 0.05f);
        event.getTrades().get(4).add(cure);
        event.getTrades().get(5).add(cure);
    }

    private static final class ModBlocksSapling {
        private static final net.minecraft.world.level.ItemLike CINNAMON = com.alicezee.foodmod.registry.ModBlocks.CINNAMON_SAPLING.get();
    }
}
