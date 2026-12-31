package com.alicezee.foodmod.gametest;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.block.WaterFilterBlock;
import com.alicezee.foodmod.machine.MachineBlockEntity;
import com.alicezee.foodmod.machine.MachineItemHandler;
import com.alicezee.foodmod.machine.MachineRecipes;
import com.alicezee.foodmod.player.CauldronPurity;
import com.alicezee.foodmod.registry.ModBlocks;
import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FoodMod.MODID)
@PrefixGameTestTemplate(false)
public final class FoodModGameTests {
    private FoodModGameTests() {}

    @GameTest(template = "empty", timeoutTicks = 260)
    public static void millstoneFlour(GameTestHelper helper) {
        MachineBlockEntity machine = place(helper, ModBlocks.MILLSTONE.get());
        machine.items().setStackInSlot(0, new ItemStack(Items.WHEAT));
        helper.succeedWhen(() -> helper.assertTrue(machine.items().getStackInSlot(1).is(ModItems.FLOUR.get()), "flour"));
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void grinderRejectsRawBeans(GameTestHelper helper) {
        MachineBlockEntity machine = place(helper, ModBlocks.COFFEE_GRINDER.get());
        machine.items().setStackInSlot(0, new ItemStack(ModItems.COFFEE_BEANS.get(), 2));
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(machine.items().getStackInSlot(1).isEmpty(), "raw beans must not grind");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void grinderNeedsTwoRoasted(GameTestHelper helper) {
        helper.assertTrue(MachineRecipes.find(com.alicezee.foodmod.machine.MachineKind.COFFEE_GRINDER, handler(new ItemStack(ModItems.ROASTED_COFFEE_BEANS.get(), 1)), true, false) == null, "one bean");
        helper.assertTrue(MachineRecipes.find(com.alicezee.foodmod.machine.MachineKind.COFFEE_GRINDER, handler(new ItemStack(ModItems.ROASTED_COFFEE_BEANS.get(), 2)), true, false) != null, "two beans");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void saltSeaAndFresh(GameTestHelper helper) {
        var sea = MachineRecipes.find(com.alicezee.foodmod.machine.MachineKind.SALT_EVAPORATOR, handler(new ItemStack(ModItems.SEA_WATER_BUCKET.get())), true, false);
        var fresh = MachineRecipes.find(com.alicezee.foodmod.machine.MachineKind.SALT_EVAPORATOR, handler(new ItemStack(Items.WATER_BUCKET)), true, false);
        var shade = MachineRecipes.find(com.alicezee.foodmod.machine.MachineKind.SALT_EVAPORATOR, handler(new ItemStack(Items.WATER_BUCKET)), false, false);
        helper.assertTrue(sea != null && sea.produce().getFirst().getCount() == 4, "sea salt");
        helper.assertTrue(fresh != null && fresh.produce().getFirst().getCount() == 2, "fresh salt");
        helper.assertTrue(shade != null && shade.time() == 2400, "shade slowdown");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void carbonatorRules(GameTestHelper helper) {
        var dirty = new net.neoforged.neoforge.items.ItemStackHandler(3);
        dirty.setStackInSlot(0, new ItemStack(ModItems.DIRTY_WATER_BOTTLE.get()));
        dirty.setStackInSlot(1, new ItemStack(ModItems.CO2_CARTRIDGE.get()));
        helper.assertTrue(MachineRecipes.find(com.alicezee.foodmod.machine.MachineKind.CARBONATOR, dirty, true, false) == null, "dirty refused");
        var clean = new net.neoforged.neoforge.items.ItemStackHandler(3);
        clean.setStackInSlot(0, new ItemStack(ModItems.CLEAN_WATER_BOTTLE.get()));
        clean.setStackInSlot(1, new ItemStack(ModItems.CO2_CARTRIDGE.get()));
        helper.assertTrue(MachineRecipes.find(com.alicezee.foodmod.machine.MachineKind.CARBONATOR, clean, true, false) != null, "clean accepted");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void churnAndPressBuckets(GameTestHelper helper) {
        var churn = handler(new ItemStack(Items.MILK_BUCKET));
        var churnMatch = MachineRecipes.find(com.alicezee.foodmod.machine.MachineKind.BUTTER_CHURN, churn, true, false);
        helper.assertTrue(churnMatch != null && churnMatch.produce().stream().anyMatch(s -> s.is(Items.BUCKET)), "churn bucket");
        var press = new net.neoforged.neoforge.items.ItemStackHandler(4);
        press.setStackInSlot(0, new ItemStack(Items.MILK_BUCKET));
        press.setStackInSlot(1, new ItemStack(ModItems.SALT.get()));
        var pressMatch = MachineRecipes.find(com.alicezee.foodmod.machine.MachineKind.CHEESE_PRESS, press, true, false);
        helper.assertTrue(pressMatch != null && pressMatch.produce().getFirst().getCount() == 3 && pressMatch.produce().stream().anyMatch(s -> s.is(Items.BUCKET)), "press");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void hopperSidesAndComparator(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.MILLSTONE.get());
        MachineBlockEntity machine = (MachineBlockEntity) helper.getBlockEntity(pos);
        MachineItemHandler top = new MachineItemHandler(machine, Direction.UP);
        MachineItemHandler bottom = new MachineItemHandler(machine, Direction.DOWN);
        helper.assertTrue(top.insertItem(0, new ItemStack(Items.WHEAT), false).isEmpty(), "top insert");
        helper.assertTrue(!bottom.insertItem(0, new ItemStack(Items.WHEAT), true).isEmpty(), "bottom rejects insert");
        machine.items().setStackInSlot(1, new ItemStack(ModItems.FLOUR.get()));
        helper.assertTrue(!bottom.extractItem(1, 1, true).isEmpty(), "bottom extract");
        helper.assertTrue(bottom.extractItem(0, 1, true).isEmpty(), "bottom cannot extract input");
        helper.assertTrue(machine.comparator() > 0, "comparator");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void outputFullBlocks(GameTestHelper helper) {
        MachineBlockEntity machine = place(helper, ModBlocks.MILLSTONE.get());
        machine.items().setStackInSlot(0, new ItemStack(Items.WHEAT));
        machine.items().setStackInSlot(1, new ItemStack(ModItems.FLOUR.get(), 64));
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(machine.items().getStackInSlot(0).is(Items.WHEAT), "input kept while output full");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void breakDropsContents(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.MILLSTONE.get());
        MachineBlockEntity machine = (MachineBlockEntity) helper.getBlockEntity(pos);
        machine.items().setStackInSlot(0, new ItemStack(Items.WHEAT));
        helper.setBlock(pos, Blocks.AIR);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(Items.WHEAT, pos, 2.0));
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void waterFilterRules(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos.below(), Blocks.WATER);
        helper.assertTrue(WaterFilterBlock.nextToWater(helper.getLevel(), helper.absolutePos(pos)), "adjacent water");
        helper.setBlock(pos, ModBlocks.WATER_FILTER.get().defaultBlockState().setValue(WaterFilterBlock.USES, 16));
        helper.assertTrue(helper.getBlockState(pos).getValue(WaterFilterBlock.USES) == 16, "durability");
        helper.setBlock(pos.below(), Blocks.AIR);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(helper.getBlockState(pos).isAir(), "filter breaks without water");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 260)
    public static void boilDirtyWater(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.FURNACE);
        AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity) helper.getBlockEntity(new BlockPos(1, 2, 1));
        furnace.setItem(0, new ItemStack(ModItems.DIRTY_WATER_BOTTLE.get()));
        furnace.setItem(1, new ItemStack(Items.COAL));
        helper.succeedWhen(() -> helper.assertTrue(furnace.getItem(2).is(ModItems.CLEAN_WATER_BOTTLE.get()), "furnace boil"));
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void smokerAndCampfireRecipesExist(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        boolean smoker = recipes.getAllRecipesFor(RecipeType.SMOKING).stream().anyMatch(r -> r.value().getIngredients().getFirst().test(new ItemStack(ModItems.DIRTY_WATER_BOTTLE.get())));
        boolean campfire = recipes.getAllRecipesFor(RecipeType.CAMPFIRE_COOKING).stream().anyMatch(r -> r.value().getIngredients().getFirst().test(new ItemStack(ModItems.DIRTY_WATER_BOTTLE.get())));
        helper.assertTrue(smoker && campfire, "smoker and campfire boiling");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void cauldronPurity(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
        helper.assertTrue(!CauldronPurity.isDirty(helper.getLevel(), pos), "rain cauldron starts clean");
        CauldronPurity.setDirty(helper.getLevel(), pos, true);
        helper.assertTrue(CauldronPurity.isDirty(helper.getLevel(), pos), "dirty preserved");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void boneMealCrops(GameTestHelper helper) {
        CropBlock[] crops = {
                ModBlocks.JALAPENO_CROP.get(), ModBlocks.COFFEE_CROP.get(), ModBlocks.TOMATO_CROP.get(),
                ModBlocks.LETTUCE_CROP.get(), ModBlocks.GARLIC_CROP.get(), ModBlocks.ONION_CROP.get(),
                ModBlocks.SOYBEAN_CROP.get(), ModBlocks.OAT_CROP.get(), ModBlocks.RICE_CROP.get(), ModBlocks.BASIL_CROP.get()
        };
        for (int i = 0; i < crops.length; i++) {
            BlockPos pos = new BlockPos(1 + i % 5, 2, 1 + i / 5);
            helper.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7));
            helper.setBlock(pos, crops[i].defaultBlockState());
            helper.assertTrue(crops[i].isValidBonemealTarget(helper.getLevel(), helper.absolutePos(pos), helper.getBlockState(pos)), crops[i].toString());
            crops[i].performBonemeal(helper.getLevel(), helper.getLevel().random, helper.absolutePos(pos), helper.getBlockState(pos));
            helper.assertTrue(crops[i].getAge(helper.getBlockState(pos)) > 0, "grew");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void nutritionSpiceAllergyLogic(GameTestHelper helper) {
        var data = new com.alicezee.foodmod.player.PlayerNutrition();
        data.calories = 0;
        data.addIntake(5000, 400, 80, 100, 80, 40, 4000, 0);
        helper.assertTrue(data.calories == 4000 && data.carbs == 275 && data.hydrationMl == 2560, "caps");
        data.drainFromExhaustion(1000, 25);
        helper.assertTrue(data.calories == 0 && data.hydrationMl == 0, "floors");
        var jalapeno = com.alicezee.foodmod.nutrition.NutritionRegistry.get(new ItemStack(ModItems.JALAPENO.get()));
        helper.assertTrue(jalapeno.heat() == 1, "raw jalapeno is heat 1");
        helper.assertTrue(!data.catchesFire(jalapeno.heat()), "raw jalapeno does not set fire");
        helper.assertTrue(data.catchesFire(3), "heat 3 fires at tolerance 1");
        for (int i = 0; i < 5; i++) data.recordSpicyMeal();
        helper.assertTrue(data.spiceTolerance == 2 && !data.catchesFire(3), "tolerance gain");
        var rolled = new com.alicezee.foodmod.player.PlayerNutrition();
        int count = rolled.rollStartingAllergies(helper.getLevel().random);
        helper.assertTrue(count == rolled.allergies.size() && count <= 2, "allergy roll");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void grinderEvaporatorChurnGuis(GameTestHelper helper) {
        checkMachineGui(helper, ModBlocks.COFFEE_GRINDER.get(), new ItemStack(ModItems.ROASTED_COFFEE_BEANS.get(), 2), 1);
        checkMachineGui(helper, ModBlocks.SALT_EVAPORATOR.get(), new ItemStack(Items.WATER_BUCKET), 2);
        checkMachineGui(helper, ModBlocks.BUTTER_CHURN.get(), new ItemStack(Items.MILK_BUCKET), 3);
        helper.succeed();
    }

    private static void checkMachineGui(GameTestHelper helper, net.minecraft.world.level.block.Block block, ItemStack input, int outputs) {
        MachineBlockEntity machine = place(helper, block);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var menu = new com.alicezee.foodmod.machine.MachineMenu(1, player.getInventory(), machine, machine.data());
        helper.assertTrue(menu.slots.size() == machine.kind().slotCount() + 36, block + " gui slots");
        helper.assertTrue(machine.kind().outputs == outputs, block + " outputs");
        MachineItemHandler top = new MachineItemHandler(machine, Direction.UP);
        MachineItemHandler bottom = new MachineItemHandler(machine, Direction.DOWN);
        helper.assertTrue(top.insertItem(0, input, false).isEmpty(), block + " top insert");
        helper.assertTrue(!bottom.insertItem(0, input.copy(), true).isEmpty(), block + " bottom rejects insert");
        machine.items().setStackInSlot(machine.kind().firstOutput(), new ItemStack(Items.BUCKET));
        helper.assertTrue(!bottom.extractItem(machine.kind().firstOutput(), 1, true).isEmpty(), block + " bottom extract");
        helper.assertTrue(machine.comparator() > 0, block + " comparator");
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.AIR);
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void noGridShortcuts(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager().getRecipes();
        boolean shortcut = recipes.stream().anyMatch(holder -> {
            var result = holder.value().getResultItem(helper.getLevel().registryAccess());
            boolean food = result.is(ModItems.FLOUR.get()) || result.is(ModItems.BUTTER.get()) || result.is(ModItems.CHEESE.get()) || result.is(ModItems.SALT.get());
            String type = holder.value().getType().toString();
            return food && (holder.value().getType() == RecipeType.CRAFTING || holder.value().getType() == RecipeType.SMELTING);
        });
        helper.assertTrue(!shortcut, "no crafting or smelting shortcuts");
        helper.succeed();
    }

    private static MachineBlockEntity place(GameTestHelper helper, net.minecraft.world.level.block.Block block) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block);
        return (MachineBlockEntity) helper.getBlockEntity(pos);
    }

    private static net.neoforged.neoforge.items.ItemStackHandler handler(ItemStack stack) {
        var handler = new net.neoforged.neoforge.items.ItemStackHandler(2);
        handler.setStackInSlot(0, stack);
        return handler;
    }
}
