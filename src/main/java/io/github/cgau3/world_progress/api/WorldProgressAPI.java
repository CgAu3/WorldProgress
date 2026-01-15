package io.github.cgau3.world_progress.api;

import io.github.cgau3.world_progress.core.WorldProgressData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;

public class WorldProgressAPI {
    /**
     * 测试指定世界进度是否已完成
     *
     * @param server Minecraft服务器实例，用于获取世界进度数据
     * @param progress 要测试的进度资源位置标识符
     * @return 如果指定进度已完成则返回true，否则返回false
     */
    public static boolean testProgress(MinecraftServer server, ResourceLocation progress) {
        WorldProgressData wpd = WorldProgressData.get(server);
        return wpd.test(progress);
    }

    /**
     * 完成指定世界进度
     *
     * @param server Minecraft服务器实例，用于获取世界进度数据
     * @param progress 要完成进度的资源位置标识符
     */
    public static boolean achieveProgress(MinecraftServer server, ResourceLocation progress) {
        WorldProgressData wpd = WorldProgressData.get(server);
        boolean r = wpd.achieve(progress);
        wpd.setDirty();
        return r;
    }

    /**
     * 删除指定世界进度
     *
     * @param server Minecraft服务器实例，用于获取世界进度数据
     * @param progress 要删除的进度资源位置标识符
     */
    public static boolean removeProgress(MinecraftServer server, ResourceLocation progress) {
        WorldProgressData wpd = WorldProgressData.get(server);
        boolean r = wpd.remove(progress);
        wpd.setDirty();
        return r;
    }

    /**
     * 获取所有世界进度的列表
     *
     * @param server Minecraft服务器实例，用于获取世界进度数据
     * @return 所有进度列表
     */
    public static List<ResourceLocation> getProgressList(MinecraftServer server) {
        WorldProgressData wpd = WorldProgressData.get(server);
        return new ArrayList<>(wpd.progress);
    }

    /**
     * 根据资源位置获取世界进度名称字符串
     * 需要在资源包中，以“progress_name.命名空间.路径”为key，写上名称，才能自定义世界进度的显示名称
     * 否则会直接显示“命名空间:路径”
     *
     * @param progress 资源位置对象，用于构建翻译键并获取对应的进度名称
     * @return 返回翻译后的进度字符串，如果找不到对应翻译则返回资源位置的默认字符串表示
     */
    public static String getProgressString(ResourceLocation progress) {
        String key = "progress_name." + progress.getNamespace() + "." + progress.getPath();
        return Component.translatableWithFallback(key, progress.toString()).getString();
    }
}
