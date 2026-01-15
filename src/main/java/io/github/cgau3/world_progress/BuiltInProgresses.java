package io.github.cgau3.world_progress;

import io.github.cgau3.world_progress.api.WorldProgressAPI;
import io.github.cgau3.world_progress.core.WorldProgressData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.warden.Warden;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

@EventBusSubscriber(modid = WorldProgress.MOD_ID)
public class BuiltInProgresses {

    public static final ResourceLocation DOWNED_ENDER_DRAGON =
        ResourceLocation.fromNamespaceAndPath(
            WorldProgress.MOD_ID,
            "downed_ender_dragon"
        );
    public static final ResourceLocation DOWNED_WITHER_BOSS =
        ResourceLocation.fromNamespaceAndPath(
            WorldProgress.MOD_ID,
            "downed_wither_boss"
        );
    public static final ResourceLocation DOWNED_WARDEN =
        ResourceLocation.fromNamespaceAndPath(
            WorldProgress.MOD_ID,
            "downed_warden"
        );
    public static final ResourceLocation DOWNED_ELDER_GUARDIAN =
        ResourceLocation.fromNamespaceAndPath(
            WorldProgress.MOD_ID,
            "downed_elder_guardian"
        );

    @SubscribeEvent
    public static void onDownedBosses(LivingDeathEvent event) {
        MinecraftServer server = event.getEntity().getServer();
        if (server == null) return;
        if (event.getEntity() instanceof EnderDragon) {
            WorldProgressAPI.achieveProgress(server, BuiltInProgresses.DOWNED_ENDER_DRAGON);
        }
        if (event.getEntity() instanceof WitherBoss) {
            WorldProgressAPI.achieveProgress(server, BuiltInProgresses.DOWNED_WITHER_BOSS);
        }
        if (event.getEntity() instanceof Warden) {
            WorldProgressAPI.achieveProgress(server, BuiltInProgresses.DOWNED_WARDEN);
        }
        if (event.getEntity() instanceof ElderGuardian) {
            WorldProgressAPI.achieveProgress(server, BuiltInProgresses.DOWNED_ELDER_GUARDIAN);
        }
    }
}
