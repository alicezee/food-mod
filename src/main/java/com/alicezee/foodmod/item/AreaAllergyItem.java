package com.alicezee.foodmod.item;

import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.player.NutritionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class AreaAllergyItem extends NutritionItem {
    private final boolean lingering;

    public AreaAllergyItem(Properties properties, boolean lingering) {
        super(properties);
        this.lingering = lingering;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && FoodModConfig.ALLERGIES_ENABLED.get()) {
            double radius = lingering ? 4.0 : 3.0;
            AABB box = player.getBoundingBox().inflate(radius);
            for (ServerPlayer target : level.getEntitiesOfClass(ServerPlayer.class, box)) {
                NutritionEvents.data(target).gainRandomAllergy(target.getRandom());
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
