package com.alicezee.foodmod.player;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.machine.MachineBlockEntity;
import com.alicezee.foodmod.network.ModNetworking;
import com.alicezee.foodmod.nutrition.Allergen;
import com.alicezee.foodmod.nutrition.DailyValues;
import com.alicezee.foodmod.nutrition.Nutrition;
import com.alicezee.foodmod.nutrition.NutritionRegistry;
import com.alicezee.foodmod.registry.ModAttachments;
import com.alicezee.foodmod.registry.ModBlockEntities;
import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

public final class NutritionEvents {
    private static long lastDayTime = -1;
    private static final AttributeModifier CAFFEINE_SPEED = new AttributeModifier(id("caffeine"), 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final AttributeModifier BODY_SPEED = new AttributeModifier(id("body"), 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final AttributeModifier BODY_DAMAGE = new AttributeModifier(id("body_damage"), 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final AttributeModifier SUGAR_ATTACK = new AttributeModifier(id("sugar"), -0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private NutritionEvents() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        registerMachine(event, ModBlockEntities.MILLSTONE.get());
        registerMachine(event, ModBlockEntities.COFFEE_GRINDER.get());
        registerMachine(event, ModBlockEntities.ROASTER.get());
        registerMachine(event, ModBlockEntities.CARBONATOR.get());
        registerMachine(event, ModBlockEntities.CHEESE_PRESS.get());
        registerMachine(event, ModBlockEntities.DRYING_RACK.get());
        registerMachine(event, ModBlockEntities.ICE_BOX.get());
        registerMachine(event, ModBlockEntities.SALT_EVAPORATOR.get());
        registerMachine(event, ModBlockEntities.BUTTER_CHURN.get());
        registerMachine(event, ModBlockEntities.SAND_GRAVEL_COLUMN.get());
        registerMachine(event, ModBlockEntities.PURIFIER_TANK.get());
    }

    private static void registerMachine(RegisterCapabilitiesEvent event, net.minecraft.world.level.block.entity.BlockEntityType<MachineBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, com.alicezee.foodmod.machine.MachineItemHandler::new);
    }

    public static PlayerNutrition data(Player player) {
        return player.getData(ModAttachments.NUTRITION);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PlayerNutrition data = data(player);
        if (!data.allergiesRolled && FoodModConfig.ALLERGIES_ENABLED.get()) {
            int count = data.rollStartingAllergies(player.getRandom());
            player.sendSystemMessage(Component.translatable("message.foodmod.allergies", count));
        }
        data.lastSeenDay = currentDay(player.server.getLevel(Level.OVERWORLD) != null ? player.server.getLevel(Level.OVERWORLD) : player.serverLevel());
        ModNetworking.sync(player);
        ModNetworking.syncBody(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetworking.sync(player);
            ModNetworking.syncBody(player);
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetworking.sync(player);
            ModNetworking.syncBody(player);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer tracker && event.getTarget() instanceof ServerPlayer target) {
            ModNetworking.syncBodyTo(tracker, target);
        }
    }

    @SubscribeEvent
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        ServerLevel overworld = event.getServer().getLevel(Level.OVERWORLD);
        if (overworld == null) {
            return;
        }
        long time = overworld.getDayTime();
        boolean dawn = DayClock.crossedDawn(lastDayTime, time);
        lastDayTime = time;
        if (!dawn || !overworld.getGameRules().getBoolean(FoodMod.DAY_ROLLOVER)) {
            return;
        }
        long day = currentDay(overworld);
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            PlayerNutrition data = data(player);
            if (DayClock.shouldRollover(data.lastSeenDay, day)) {
                data.rolloverDay();
                ModNetworking.syncBody(player);
            }
            data.lastSeenDay = day;
            data.markDirty();
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            event.getEntity().setData(ModAttachments.NUTRITION, PlayerNutrition.copyOf(event.getOriginal().getData(ModAttachments.NUTRITION)));
        }
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        PlayerNutrition data = data(player);
        data.decayCaffeine();
        applyEffects(serverPlayer, data);
        blockVeryHeavyGaps(serverPlayer, data);
        skipOfflineDays(serverPlayer, data);
        if (data.bodyTier != data.lastSyncedBody) {
            ModNetworking.syncBody(serverPlayer);
        }
        if (data.dirty) {
            ModNetworking.sync(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof com.alicezee.foodmod.item.NutritionItem) {
            return;
        }
        Nutrition nutrition = NutritionRegistry.get(stack);
        if (nutrition == Nutrition.EMPTY) {
            return;
        }
        event.getToolTip().add(net.minecraft.network.chat.Component.translatable("tooltip.foodmod.nutrition",
                nutrition.kcal(), nutrition.carbs(), nutrition.protein(), nutrition.fat(), nutrition.sugar(), nutrition.fiber())
                .withStyle(net.minecraft.ChatFormatting.GRAY));
        if (nutrition.hydrationMl() > 0) {
            event.getToolTip().add(net.minecraft.network.chat.Component.translatable("tooltip.foodmod.hydration", nutrition.hydrationMl())
                    .withStyle(net.minecraft.ChatFormatting.AQUA));
        }
    }

    @SubscribeEvent
    public static void onEat(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack stack = event.getItem();
        PlayerNutrition data = data(player);
        Nutrition nutrition = NutritionRegistry.get(stack);
        if (stack.is(Items.POTION) && nutrition.hydrationMl() <= 0) {
            var contents = stack.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY);
            if (contents.is(net.minecraft.world.item.alchemy.Potions.WATER)) {
                nutrition = Nutrition.food(0, 0, 0, 0, 0, 0).drink(500, 0);
            }
        }
        boolean dirtyDrink = stack.is(ModItems.DIRTY_WATER_BOTTLE.get());
        if (nutrition != Nutrition.EMPTY || dirtyDrink || stack.getFoodProperties(player) != null) {
            data.addIntake(nutrition.kcal(), nutrition.carbs(), nutrition.protein(), nutrition.fat(), nutrition.sugar(), nutrition.fiber(), nutrition.hydrationMl(), nutrition.caffeineMg());
        }
        if (dirtyDrink && FoodModConfig.DIRTY_WATER_ENABLED.get() && player.getRandom().nextFloat() < 0.30f) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 0));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600, 0));
        }
        if (FoodModConfig.ALLERGIES_ENABLED.get()) {
            if (data.reactsTo(nutrition.allergens())) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 0));
            }
            if (data.prevFat < DailyValues.FAT * 0.50f && stack.getFoodProperties(player) != null) {
                float sat = player.getFoodData().getSaturationLevel();
                player.getFoodData().setSaturation(Math.max(0, sat * 0.75f));
            }
            if (stack.is(Items.PUFFERFISH) && player.getRandom().nextFloat() < 0.10f) {
                data.gainRandomAllergy(player.getRandom());
            }
            if (stack.is(Items.ROTTEN_FLESH) && player.getRandom().nextFloat() < 0.02f) {
                data.gainRandomAllergy(player.getRandom());
            }
            if (stack.is(ModItems.ALLERGY_RELIEF.get())) {
                data.cureRandomAllergy(player.getRandom());
            }
            if (stack.is(ModItems.ALLERGEN_POTION.get())) {
                data.gainRandomAllergy(player.getRandom());
            }
        }
        if (nutrition.heat() >= 2) {
            data.spicyMealsCount++;
            data.daysSinceSpicyMeal = 0;
            data.spiceTolerance = Math.min(5, 1 + data.spicyMealsCount / 5);
            data.markDirty();
        }
        if (FoodModConfig.SPICE_FIRE_ENABLED.get() && nutrition.heat() >= data.spiceTolerance + 2) {
            player.setRemainingFireTicks(80);
        }
        ModNetworking.sync(player);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (stack.is(Items.GLASS_BOTTLE) || stack.is(Items.BUCKET)) {
            HitResult hit = player.pick(5.0, 0, true);
            if (hit instanceof BlockHitResult blockHit && player.level().getFluidState(blockHit.getBlockPos()).is(Fluids.WATER)) {
                if (player.level().isClientSide) {
                    return;
                }
                boolean dirty = FoodModConfig.DIRTY_WATER_ENABLED.get();
                if (stack.is(Items.GLASS_BOTTLE)) {
                    ItemStack result = new ItemStack(dirty ? ModItems.DIRTY_WATER_BOTTLE.get() : ModItems.CLEAN_WATER_BOTTLE.get());
                    replaceFilled(player, event.getHand(), stack, result);
                    event.setCanceled(true);
                } else if (stack.is(Items.BUCKET)) {
                    boolean ocean = player.level().getBiome(blockHit.getBlockPos()).is(BiomeTags.IS_OCEAN);
                    ItemStack result = new ItemStack(ocean ? ModItems.SEA_WATER_BUCKET.get() : dirty ? ModItems.DIRTY_WATER_BUCKET.get() : Items.WATER_BUCKET);
                    replaceFilled(player, event.getHand(), stack, result);
                    event.setCanceled(true);
                }
            }
        }
        if (stack.is(Items.MILK_BUCKET)) {
            player.clearFire();
        }
        tryDrinkFromWater(player, stack);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level level = player.level();
        BlockPos pos = event.getPos();
        if (level.getBlockState(pos).is(Blocks.WATER_CAULDRON) && event.getItemStack().is(Items.GLASS_BOTTLE) && !level.isClientSide) {
            boolean dirty = FoodModConfig.DIRTY_WATER_ENABLED.get() && CauldronPurity.isDirty(level, pos);
            ItemStack result = new ItemStack(dirty ? ModItems.DIRTY_WATER_BOTTLE.get() : ModItems.CLEAN_WATER_BOTTLE.get());
            replaceFilled(player, event.getHand(), event.getItemStack(), result);
            var cauldron = level.getBlockState(pos);
            int levelValue = cauldron.getValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL);
            if (levelValue <= 1) {
                level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), 3);
                CauldronPurity.clear(level, pos);
            } else {
                level.setBlock(pos, cauldron.setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, levelValue - 1), 3);
            }
            event.setCanceled(true);
        }
        if (event.getItemStack().is(ModItems.DIRTY_WATER_BOTTLE.get()) && level.getBlockState(pos).is(Blocks.CAULDRON) && !level.isClientSide) {
            CauldronPurity.setDirty(level, pos, true);
        }
    }

    private static void tryDrinkFromWater(Player player, ItemStack stack) {
        if (!(player instanceof ServerPlayer serverPlayer) || player.level().isClientSide) {
            return;
        }
        if (stack.is(Items.GLASS_BOTTLE) || stack.is(Items.BUCKET)) {
            return;
        }
        HitResult hit = player.pick(5.0, 0, true);
        if (!(hit instanceof BlockHitResult blockHit) || !player.level().getFluidState(blockHit.getBlockPos()).is(Fluids.WATER)) {
            return;
        }
        PlayerNutrition data = data(serverPlayer);
        data.addIntake(0, 0, 0, 0, 0, 0, 250, 0);
        if (FoodModConfig.DIRTY_WATER_ENABLED.get() && serverPlayer.getRandom().nextFloat() < 0.30f) {
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 0));
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600, 0));
        }
        data.markDirty();
    }

    @SubscribeEvent
    public static void breakSpeed(PlayerEvent.BreakSpeed event) {
        PlayerNutrition data = data(event.getEntity());
        if (!FoodModConfig.CAFFEINE_EFFECTS_ENABLED.get()) {
            return;
        }
        if (data.caffeineMg >= DailyValues.CAFFEINE_SWEET_MIN && data.caffeineMg <= DailyValues.CAFFEINE_LIMIT) {
            event.setNewSpeed(event.getNewSpeed() * 1.10f);
        }
    }

    private static void blockVeryHeavyGaps(ServerPlayer player, PlayerNutrition data) {
        if (!FoodModConfig.BODY_EFFECTS_ENABLED.get() || data.bodyTier != Fitness.BodyTier.VERY_HEAVY) {
            return;
        }
        var level = player.level();
        var pos = player.blockPosition();
        boolean ns = level.getBlockState(pos.north()).isSolidRender(level, pos.north()) && level.getBlockState(pos.south()).isSolidRender(level, pos.south());
        boolean ew = level.getBlockState(pos.east()).isSolidRender(level, pos.east()) && level.getBlockState(pos.west()).isSolidRender(level, pos.west());
        boolean door = level.getBlockState(pos).is(net.minecraft.tags.BlockTags.DOORS) || level.getBlockState(pos).is(net.minecraft.tags.BlockTags.FENCE_GATES);
        if (ns || ew || door) {
            player.setDeltaMovement(player.getDeltaMovement().multiply(-0.4, 1.0, -0.4));
            player.hurtMarked = true;
        }
    }

    private static void skipOfflineDays(ServerPlayer player, PlayerNutrition data) {
        ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            return;
        }
        long day = currentDay(overworld);
        if (data.lastSeenDay < 0) {
            data.lastSeenDay = day;
        } else if (DayClock.skippedOfflineDays(data.lastSeenDay, day, DayClock.crossedDawn(lastDayTime, overworld.getDayTime()))) {
            data.lastSeenDay = day;
        }
    }

    private static long currentDay(ServerLevel level) {
        return level.getDayTime() / 24000L;
    }

    private static void applyEffects(ServerPlayer player, PlayerNutrition data) {
        player.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(id("body"));
        player.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(id("body_damage"));
        player.getAttribute(Attributes.ATTACK_SPEED).removeModifier(id("sugar"));
        player.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(id("caffeine"));
        player.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(id("swim"));

        if (data.hydrationMl < DailyValues.HYDRATION_ML * 0.25f) {
            player.setSprinting(false);
        }
        if (data.carbs < DailyValues.CARBS * 0.25f) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 0, true, false, true));
        }
        if (data.prevProtein < DailyValues.PROTEIN * 0.50f) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, true, false, true));
        }
        if (data.prevSugar < DailyValues.SUGAR * 0.50f) {
            player.getAttribute(Attributes.ATTACK_SPEED).addTransientModifier(SUGAR_ATTACK);
        }
        if (FoodModConfig.CAFFEINE_EFFECTS_ENABLED.get()) {
            if (data.caffeineMg >= DailyValues.CAFFEINE_SWEET_MIN && data.caffeineMg <= DailyValues.CAFFEINE_LIMIT) {
                player.getAttribute(Attributes.MOVEMENT_SPEED).addTransientModifier(CAFFEINE_SPEED);
                if (player.isSwimming()) {
                    player.setDeltaMovement(player.getDeltaMovement().multiply(1.10, 1.0, 1.10));
                }
            }
            if (data.caffeineMg > DailyValues.CAFFEINE_LIMIT) {
                data.caffeineHurtTimer++;
                if (data.caffeineHurtTimer >= 600) {
                    data.caffeineHurtTimer = 0;
                    if (player.getHealth() > 2.0f) {
                        player.setHealth(Math.max(2.0f, player.getHealth() - 1.0f));
                    }
                }
            } else {
                data.caffeineHurtTimer = 0;
            }
        }
        if (FoodModConfig.BODY_EFFECTS_ENABLED.get()) {
            switch (data.bodyTier) {
                case VERY_HEAVY -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, true, false, true));
                case HEAVY -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false, true));
                case VERY_FIT -> {
                    player.getAttribute(Attributes.MOVEMENT_SPEED).addTransientModifier(BODY_SPEED);
                    player.getAttribute(Attributes.ATTACK_DAMAGE).addTransientModifier(BODY_DAMAGE);
                }
                case UNDERWEIGHT -> player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, true, false, true));
                case VERY_UNDERWEIGHT -> {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, true, false, true));
                    player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, true, false, true));
                }
                default -> {
                }
            }
        }
    }

    private static net.minecraft.resources.ResourceLocation id(String path) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, path);
    }

    private static void replaceFilled(Player player, net.minecraft.world.InteractionHand hand, ItemStack stack, ItemStack result) {
        if (player.getAbilities().instabuild) {
            if (!player.getInventory().add(result)) {
                player.drop(result, false);
            }
            return;
        }
        stack.shrink(1);
        if (stack.isEmpty()) {
            player.setItemInHand(hand, result);
        } else if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
    }

    private record MachineInv(MachineBlockEntity be) implements net.minecraft.world.WorldlyContainer {
        @Override public int[] getSlotsForFace(net.minecraft.core.Direction side) { return be.slotsFor(side); }
        @Override public boolean canPlaceItemThroughFace(int index, ItemStack stack, net.minecraft.core.Direction direction) { return be.canPlace(index, stack); }
        @Override public boolean canTakeItemThroughFace(int index, ItemStack stack, net.minecraft.core.Direction direction) { return index >= be.kind().firstOutput(); }
        @Override public int getContainerSize() { return be.items().getSlots(); }
        @Override public boolean isEmpty() { return false; }
        @Override public ItemStack getItem(int slot) { return be.items().getStackInSlot(slot); }
        @Override public ItemStack removeItem(int slot, int amount) { return be.items().extractItem(slot, amount, false); }
        @Override public ItemStack removeItemNoUpdate(int slot) { ItemStack s = be.items().getStackInSlot(slot); be.items().setStackInSlot(slot, ItemStack.EMPTY); return s; }
        @Override public void setItem(int slot, ItemStack stack) { be.items().setStackInSlot(slot, stack); }
        @Override public void setChanged() { be.setChanged(); }
        @Override public boolean stillValid(Player player) { return true; }
        @Override public void clearContent() {}
    }

    public static class MachineItemHandler extends net.neoforged.neoforge.items.wrapper.InvWrapper {
        public MachineItemHandler(MachineBlockEntity be, net.minecraft.core.Direction side) {
            super(new MachineInv(be));
        }
    }
}
