package fr.dragonlord;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartedEvent;

@Mod.EventBusSubscriber(modid = "dragonlord")
public class TerritoryHandler {
    // Prototype provisoire : centre sur le point d'apparition partagé.
    // À remplacer plus tard par le véritable centre du territoire DRAGON LORD.
    private static BlockPos center;

    private static boolean inside(BlockPos pos, int radius) {
        if (center == null) return false;
        long dx = pos.getX() - center.getX();
        long dz = pos.getZ() - center.getZ();
        return dx * dx + dz * dz <= (long) radius * radius;
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        ServerLevel overworld = event.getServer().overworld();
        center = overworld.getSharedSpawnPos();
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof Level level
                && level.dimension() == Level.OVERWORLD
                && inside(event.getPos(), 48)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof Level level
                && level.dimension() == Level.OVERWORLD
                && inside(event.getPos(), 48)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().dimension() == Level.OVERWORLD) {
            event.getAffectedBlocks().removeIf(pos -> inside(pos, 48));
        }
    }

    @SubscribeEvent
    public static void onMonsterJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level
                && level.dimension() == Level.OVERWORLD
                && event.getEntity() instanceof Monster
                && inside(event.getEntity().blockPosition(), 128)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player.level() instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD
                || center == null) return;

        if (event.player.tickCount % 40 == 0) {
            int radius = 128;
            for (int angle = 0; angle < 360; angle += 8) {
                double radians = Math.toRadians(angle);
                double x = center.getX() + Math.cos(radians) * radius;
                double z = center.getZ() + Math.sin(radians) * radius;
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                        x, center.getY() + 1.2, z, 1, 0, 0, 0, 0);
            }
        }
    }
}
