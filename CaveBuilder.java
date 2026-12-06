package fr.dragonlord;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * Construction expérimentale de la grotte DRAGON LORD.
 * En jeu : /dragonlord_cave (commande réservée aux opérateurs).
 */
@Mod.EventBusSubscriber(modid = "dragonlord", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CaveBuilder {
    private static final int AIR = 0;

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("dragonlord_cave")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ServerLevel level = player.serverLevel();
                    BlockPos center = player.blockPosition().offset(0, -3, 0);
                    build(level, center);
                    context.getSource().sendSuccess(
                        () -> Component.literal("Grotte DRAGON LORD construite autour de ta position."),
                        true
                    );
                    return Command.SINGLE_SUCCESS;
                })
        );
    }

    private static void put(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }

    private static void ellipsoid(ServerLevel level, BlockPos c, int rx, int ry, int rz,
                                  BlockState state, boolean shell) {
        for (int x = -rx; x <= rx; x++) {
            for (int y = -ry; y <= ry; y++) {
                for (int z = -rz; z <= rz; z++) {
                    double d = (x*x)/(double)(rx*rx) + (y*y)/(double)(ry*ry) + (z*z)/(double)(rz*rz);
                    if (shell ? (d <= 1.0 && d >= 0.88) : d <= 1.0) {
                        put(level, c.offset(x, y, z), state);
                    }
                }
            }
        }
    }

    private static void corridor(ServerLevel level, BlockPos a, BlockPos b, int radius) {
        int steps = Math.max(Math.abs(b.getX()-a.getX()),
                    Math.max(Math.abs(b.getY()-a.getY()), Math.abs(b.getZ()-a.getZ())));
        for (int i = 0; i <= steps; i++) {
            double t = steps == 0 ? 0 : i / (double) steps;
            int x = (int)Math.round(a.getX() + (b.getX()-a.getX())*t);
            int y = (int)Math.round(a.getY() + (b.getY()-a.getY())*t);
            int z = (int)Math.round(a.getZ() + (b.getZ()-a.getZ())*t);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (dx*dx + dy*dy + dz*dz <= radius*radius) {
                            put(level, new BlockPos(x+dx, y+dy, z+dz), Blocks.CAVE_AIR.defaultBlockState());
                        }
                    }
                }
            }
        }
    }

    private static void floor(ServerLevel level, BlockPos c, int rx, int rz, BlockState state) {
        for (int x = -rx; x <= rx; x++) {
            for (int z = -rz; z <= rz; z++) {
                if ((x*x)/(double)(rx*rx) + (z*z)/(double)(rz*rz) <= 1.0) {
                    put(level, c.offset(x, -1, z), state);
                }
            }
        }
    }

    private static void restPlatform(ServerLevel level, BlockPos c, BlockState base, BlockState accent) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -3; z <= 3; z++) {
                put(level, c.offset(x, 0, z), base);
            }
        }
        for (int x = -2; x <= 2; x++) {
            put(level, c.offset(x, 1, -3), accent);
            put(level, c.offset(x, 1, 3), accent);
        }
    }

    private static void crystal(ServerLevel level, BlockPos p, BlockState state, int height) {
        for (int i = 0; i < height; i++) put(level, p.above(i), state);
    }

    public static void build(ServerLevel level, BlockPos center) {
        // Grande salle principale : volume évidé et paroi rocheuse.
        ellipsoid(level, center, 32, 11, 27, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), true);
        ellipsoid(level, center, 31, 10, 26, Blocks.CAVE_AIR.defaultBlockState(), false);

        BlockPos dragon = center.offset(-15, 0, -10);
        BlockPos panther = center.offset(15, 0, -10);
        BlockPos leviathan = center.offset(0, 0, 16);

        // Alcôves des trois formes et passages depuis le cœur de la grotte.
        ellipsoid(level, dragon, 9, 6, 8, Blocks.CAVE_AIR.defaultBlockState(), false);
        ellipsoid(level, panther, 9, 6, 8, Blocks.CAVE_AIR.defaultBlockState(), false);
        ellipsoid(level, leviathan, 10, 6, 9, Blocks.CAVE_AIR.defaultBlockState(), false);
        corridor(level, center, dragon, 3);
        corridor(level, center, panther, 3);
        corridor(level, center, leviathan, 3);

        // Sols des alcôves.
        floor(level, dragon, 8, 7, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        floor(level, panther, 8, 7, Blocks.DEEPSLATE_TILES.defaultBlockState());
        floor(level, leviathan, 9, 8, Blocks.PRISMARINE_BRICKS.defaultBlockState());

        // Plateformes de repos : une pour chaque forme.
        restPlatform(level, dragon, Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
                Blocks.GOLD_BLOCK.defaultBlockState());
        restPlatform(level, panther, Blocks.DEEPSLATE_BRICKS.defaultBlockState(),
                Blocks.PURPLE_STAINED_GLASS.defaultBlockState());

        // Bassin du Léviathan : eau dans toute son alcôve, avec plateforme de repos au milieu.
        for (int x = -8; x <= 8; x++) {
            for (int z = -7; z <= 7; z++) {
                if ((x*x)/64.0 + (z*z)/49.0 <= 1.0) {
                    for (int y = 0; y <= 3; y++) {
                        put(level, leviathan.offset(x, y, z), Blocks.WATER.defaultBlockState());
                    }
                }
            }
        }
        restPlatform(level, leviathan, Blocks.PRISMARINE_BRICKS.defaultBlockState(),
                Blocks.SEA_LANTERN.defaultBlockState());

        // Autel unique au centre de la salle, partagé par les trois zones.
        floor(level, center, 5, 5, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                put(level, center.offset(x, 0, z), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            }
        }
        put(level, center.above(), Blocks.GOLD_BLOCK.defaultBlockState());
        put(level, center.above(2), Blocks.AMETHYST_BLOCK.defaultBlockState());
        for (int[] d : new int[][]{{-4,-4},{4,-4},{-4,4},{4,4}}) {
            crystal(level, center.offset(d[0], 0, d[1]), Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
        }

        // Décor lumineux propre à chaque forme.
        crystal(level, dragon.offset(-6, 0, -4), Blocks.MAGMA_BLOCK.defaultBlockState(), 2);
        crystal(level, dragon.offset(6, 0, 4), Blocks.REDSTONE_BLOCK.defaultBlockState(), 2);
        crystal(level, panther.offset(-6, 0, -4), Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
        crystal(level, panther.offset(6, 0, 4), Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), 3);
        crystal(level, leviathan.offset(-7, 0, -5), Blocks.SEA_LANTERN.defaultBlockState(), 2);
        crystal(level, leviathan.offset(7, 0, 5), Blocks.PRISMARINE.defaultBlockState(), 2);
    }
}
