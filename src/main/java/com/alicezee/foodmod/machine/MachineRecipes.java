package com.alicezee.foodmod.machine;

import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

public final class MachineRecipes {
    private MachineRecipes() {}

    public record Match(List<ItemStack> consume, List<ItemStack> produce, int time) {}

    public static Match find(MachineKind kind, ItemStackHandler items, boolean sunlit, boolean heated) {
        return switch (kind) {
            case MILLSTONE -> millstone(items);
            case COFFEE_GRINDER -> oneToOne(items, ModItems.ROASTED_COFFEE_BEANS.get(), new ItemStack(ModItems.GROUND_COFFEE.get()), 80, 2);
            case ROASTER -> roast(items);
            case CARBONATOR -> carbonator(items);
            case CHEESE_PRESS -> cheese(items);
            case DRYING_RACK -> drying(items, sunlit);
            case ICE_BOX -> ice(items);
            case SALT_EVAPORATOR -> salt(items, sunlit, heated);
            case BUTTER_CHURN -> churn(items);
            case SAND_GRAVEL_COLUMN -> purifyBottles(items);
            case PURIFIER_TANK -> purifyTank(items);
        };
    }

    private static Match millstone(ItemStackHandler items) {
        ItemStack in = items.getStackInSlot(0);
        if (in.is(Items.WHEAT)) return consumeOne(in, new ItemStack(ModItems.FLOUR.get()), 200);
        if (in.is(ModItems.RICE_PANICLE.get())) return consumeOne(in, new ItemStack(ModItems.RICE.get(), 3), 200);
        if (in.is(ItemTags.VILLAGER_PLANTABLE_SEEDS) || Ingredient.of(ItemTags.VILLAGER_PLANTABLE_SEEDS).test(in) || in.is(ModItems.OAT_SEEDS.get()) || in.is(Items.WHEAT_SEEDS) || in.is(Items.BEETROOT_SEEDS) || in.is(Items.MELON_SEEDS) || in.is(Items.PUMPKIN_SEEDS)) {
            return consumeOne(in, new ItemStack(ModItems.OIL.get()), 200);
        }
        if (in.is(ModItems.CINNAMON_BARK.get())) return consumeOne(in, new ItemStack(ModItems.CINNAMON.get()), 200);
        if (in.is(ModItems.DRIED_TEA.get())) return consumeOne(in, new ItemStack(ModItems.MATCHA_POWDER.get()), 200);
        if (in.is(ModItems.DRIED_GARLIC.get())) return consumeOne(in, new ItemStack(ModItems.GARLIC_POWDER.get(), 2), 200);
        return null;
    }

    private static Match roast(ItemStackHandler items) {
        ItemStack in = items.getStackInSlot(0);
        if (in.is(ModItems.COFFEE_BEANS.get())) return consumeOne(in, new ItemStack(ModItems.ROASTED_COFFEE_BEANS.get()), 300);
        if (in.is(Items.COCOA_BEANS)) return consumeOne(in, new ItemStack(ModItems.ROASTED_COCOA.get()), 300);
        return null;
    }

    private static Match carbonator(ItemStackHandler items) {
        ItemStack bottle = items.getStackInSlot(0);
        ItemStack cartridge = items.getStackInSlot(1);
        if (isCleanWater(bottle) && cartridge.is(ModItems.CO2_CARTRIDGE.get())) {
            return new Match(List.of(bottle.copyWithCount(1), ItemStack.EMPTY), List.of(new ItemStack(ModItems.CARBONATED_WATER.get())), 100);
        }
        return null;
    }

    private static Match cheese(ItemStackHandler items) {
        ItemStack milk = items.getStackInSlot(0);
        ItemStack salt = items.getStackInSlot(1);
        if (milk.is(Items.MILK_BUCKET) && salt.is(ModItems.SALT.get())) {
            return new Match(List.of(milk.copyWithCount(1), salt.copyWithCount(1)), List.of(new ItemStack(ModItems.CHEESE.get(), 3), new ItemStack(Items.BUCKET)), 2400);
        }
        return null;
    }

    private static Match drying(ItemStackHandler items, boolean sunlit) {
        int time = sunlit ? 2400 : 4800;
        for (int i = 0; i < 3; i++) {
            ItemStack in = items.getStackInSlot(i);
            if (in.is(ModItems.JALAPENO.get()) && in.getCount() >= 2) {
                return new Match(slotConsume(3, i, 2), List.of(new ItemStack(ModItems.CHILI_FLAKES.get())), time);
            }
            if (in.is(ModItems.TEA_LEAVES.get()) && in.getCount() >= 4) {
                return new Match(slotConsume(3, i, 4), List.of(new ItemStack(ModItems.DRIED_TEA.get())), time);
            }
            if (in.is(ModItems.GARLIC.get())) {
                return new Match(slotConsume(3, i, 1), List.of(new ItemStack(ModItems.DRIED_GARLIC.get())), time);
            }
        }
        return null;
    }

    private static Match ice(ItemStackHandler items) {
        ItemStack water = items.getStackInSlot(0);
        ItemStack ice = items.getStackInSlot(1);
        boolean iceOk = ice.is(Items.ICE) || ice.is(Items.PACKED_ICE);
        if (!iceOk) return null;
        if (isCleanWater(water) || water.is(Items.POTION)) {
            return new Match(List.of(water.copyWithCount(1), ice.copyWithCount(1)), List.of(new ItemStack(ModItems.ICE_CUBES.get(), 4), new ItemStack(Items.GLASS_BOTTLE)), 600);
        }
        if (water.is(Items.WATER_BUCKET) || water.is(ModItems.CLEAN_WATER_BUCKET.get())) {
            return new Match(List.of(water.copyWithCount(1), ice.copyWithCount(1)), List.of(new ItemStack(ModItems.ICE_CUBES.get(), 12), new ItemStack(Items.BUCKET)), 600);
        }
        return null;
    }

    private static Match salt(ItemStackHandler items, boolean sunlit, boolean heated) {
        ItemStack in = items.getStackInSlot(0);
        int time = heated ? 600 : sunlit ? 1200 : 2400;
        if (in.is(ModItems.SEA_WATER_BUCKET.get())) {
            return new Match(List.of(in.copyWithCount(1)), List.of(new ItemStack(ModItems.SALT.get(), 4), new ItemStack(Items.BUCKET)), time);
        }
        if (in.is(Items.WATER_BUCKET) || in.is(ModItems.DIRTY_WATER_BUCKET.get()) || in.is(ModItems.CLEAN_WATER_BUCKET.get())) {
            return new Match(List.of(in.copyWithCount(1)), List.of(new ItemStack(ModItems.SALT.get(), 2), new ItemStack(Items.BUCKET)), time);
        }
        return null;
    }

    private static Match churn(ItemStackHandler items) {
        ItemStack in = items.getStackInSlot(0);
        if (in.is(Items.MILK_BUCKET)) {
            return new Match(List.of(in.copyWithCount(1)), List.of(new ItemStack(ModItems.BUTTER.get(), 3), new ItemStack(ModItems.BUTTERMILK_BOTTLE.get()), new ItemStack(Items.BUCKET)), 240);
        }
        return null;
    }

    private static Match purifyBottles(ItemStackHandler items) {
        List<ItemStack> consume = new ArrayList<>();
        List<ItemStack> produce = new ArrayList<>();
        boolean any = false;
        for (int i = 0; i < 3; i++) {
            ItemStack in = items.getStackInSlot(i);
            consume.add(in.is(ModItems.DIRTY_WATER_BOTTLE.get()) ? in.copyWithCount(1) : ItemStack.EMPTY);
            if (in.is(ModItems.DIRTY_WATER_BOTTLE.get())) {
                produce.add(new ItemStack(ModItems.CLEAN_WATER_BOTTLE.get()));
                any = true;
            }
        }
        return any ? new Match(consume, produce, 60) : null;
    }

    private static Match purifyTank(ItemStackHandler items) {
        ItemStack in = items.getStackInSlot(0);
        if (in.is(ModItems.DIRTY_WATER_BUCKET.get()) || in.is(Items.WATER_BUCKET) || in.is(ModItems.SEA_WATER_BUCKET.get())) {
            return new Match(List.of(in.copyWithCount(1)), List.of(new ItemStack(ModItems.CLEAN_WATER_BUCKET.get())), 400);
        }
        return null;
    }

    private static Match oneToOne(ItemStackHandler items, net.minecraft.world.item.Item input, ItemStack output, int time, int count) {
        ItemStack in = items.getStackInSlot(0);
        if (in.is(input) && in.getCount() >= count) {
            return new Match(List.of(in.copyWithCount(count)), List.of(output), time);
        }
        return null;
    }

    private static Match consumeOne(ItemStack in, ItemStack out, int time) {
        return new Match(List.of(in.copyWithCount(1)), List.of(out), time);
    }

    private static List<ItemStack> slotConsume(int slots, int index, int count) {
        List<ItemStack> list = new ArrayList<>();
        for (int i = 0; i < slots; i++) {
            list.add(i == index ? new ItemStack(net.minecraft.world.item.Items.AIR, count) : ItemStack.EMPTY);
        }
        list.set(index, new ItemStack(Items.AIR, count));
        return list;
    }

    public static boolean isCleanWater(ItemStack stack) {
        if (stack.is(ModItems.CLEAN_WATER_BOTTLE.get())) return true;
        if (stack.is(Items.POTION)) {
            var contents = stack.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY);
            return contents.is(net.minecraft.world.item.alchemy.Potions.WATER);
        }
        return false;
    }

    public static boolean isDirtyWater(ItemStack stack) {
        return stack.is(ModItems.DIRTY_WATER_BOTTLE.get());
    }
}
