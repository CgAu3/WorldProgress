package io.github.cgau3.world_progress.core;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

public class WorldProgressData extends SavedData {
    public static final String NAME = "world_progress";
    public final Set<ResourceLocation> progress = new HashSet<>();

    public boolean test(ResourceLocation progress_id) {
        return progress.contains(progress_id);
    }

    public boolean achieve(ResourceLocation progress_id) {
        return progress.add(progress_id);
    }

    public boolean remove(ResourceLocation progress_id){
        return progress.remove(progress_id);
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag compoundTag, HolderLookup.@NotNull Provider provider) {
        ListTag list = new ListTag();
        for (ResourceLocation id : progress) {
            list.add(StringTag.valueOf(id.toString()));
        }
        compoundTag.put("progress", list);
        return compoundTag;
    }

    public static WorldProgressData load(
        CompoundTag tag,
        HolderLookup.Provider provider
    ) {
        WorldProgressData data = new WorldProgressData();
        ListTag list = tag.getList("progress", Tag.TAG_STRING);

        for (Tag t : list) {
            ResourceLocation id = ResourceLocation.tryParse(t.getAsString());
            if (id != null) {
                data.progress.add(id);
            }
        }
        return data;
    }

    public static final SavedData.Factory<WorldProgressData> FACTORY =
        new SavedData.Factory<> (
            WorldProgressData::new,   // 新建默认实例
            WorldProgressData::load // 从 NBT 加载
        );

    public static WorldProgressData get(MinecraftServer server) {
        return server.overworld()
            .getDataStorage()
            .computeIfAbsent(
                WorldProgressData.FACTORY,
                WorldProgressData.NAME
            );
    }
}
