package com.alicezee.foodmod.player;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

public class CauldronPurity extends SavedData {
    private final Set<Long> dirty = new HashSet<>();

    public static boolean isDirty(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) {
            return false;
        }
        return get(server).dirty.contains(pos.asLong());
    }

    public static void setDirty(Level level, BlockPos pos, boolean value) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        CauldronPurity data = get(server);
        if (value) {
            data.dirty.add(pos.asLong());
        } else {
            data.dirty.remove(pos.asLong());
        }
        data.setDirty();
    }

    public static void clear(Level level, BlockPos pos) {
        setDirty(level, pos, false);
    }

    private static CauldronPurity get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(CauldronPurity::new, CauldronPurity::load), "foodmod_cauldrons");
    }

    public static CauldronPurity load(CompoundTag tag, HolderLookup.Provider registries) {
        CauldronPurity data = new CauldronPurity();
        ListTag list = tag.getList("dirty", Tag.TAG_LONG);
        for (int i = 0; i < list.size(); i++) {
            data.dirty.add(((net.minecraft.nbt.LongTag) list.get(i)).getAsLong());
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Long value : dirty) {
            list.add(net.minecraft.nbt.LongTag.valueOf(value));
        }
        tag.put("dirty", list);
        return tag;
    }
}
