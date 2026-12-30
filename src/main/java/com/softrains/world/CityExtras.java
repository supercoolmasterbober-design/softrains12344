package com.softrains.world;

import com.softrains.SoftRains;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Дополнительные кварталы: заправка, парк, супермаркет, парковка,
 * а также пальмы и автобусы. base — угол чанка на уровне земли.
 */
final class CityExtras {
    private CityExtras() {
    }

    static void gasStation(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockPos lot = base.offset(6, 0, 6);
        fill(level, lot, 0, 0, 0, 9, 0, 9, Blocks.GRAY_CONCRETE);
        // Навес, наполовину обрушенный
        for (int x : new int[]{1, 8}) {
            for (int z : new int[]{1, 5}) {
                fill(level, lot, x, 1, z, x, 4, z, Blocks.LIGHT_GRAY_CONCRETE);
            }
        }
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 7; z++) {
                if (x + z > 4 && random.nextInt(6) != 0) {
                    boolean rim = x == 0 || x == 9 || z == 0 || z == 6;
                    set(level, lot.offset(x, 5, z), rim ? Blocks.RED_CONCRETE : Blocks.WHITE_CONCRETE);
                } else if (random.nextInt(3) == 0) {
                    set(level, lot.offset(x, 1, z), Blocks.SMOOTH_STONE_SLAB);
                }
            }
        }
        // Колонки
        for (int x : new int[]{3, 6}) {
            set(level, lot.offset(x, 1, 3), Blocks.RED_CONCRETE);
            set(level, lot.offset(x, 2, 3), Blocks.BLACK_STAINED_GLASS);
        }
        // Ларёк с бочкой
        fill(level, lot, 0, 1, 8, 5, 3, 9, Blocks.TERRACOTTA);
        fill(level, lot, 1, 1, 8, 4, 2, 8, Blocks.AIR);
        barrel(level, random, lot.offset(1, 1, 8), "chests/garage");
        // Стела с ценами
        fill(level, lot, 9, 1, 9, 9, 6, 9, Blocks.IRON_BARS);
        set(level, lot.offset(9, 7, 9), Blocks.YELLOW_CONCRETE);
        set(level, lot.offset(9, 8, 9), Blocks.RED_CONCRETE);
    }

    static void park(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockPos lot = base.offset(6, 0, 6);
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 10; z++) {
                set(level, lot.offset(x, 0, z), random.nextInt(4) == 0 ? Blocks.PODZOL : Blocks.COARSE_DIRT);
                set(level, lot.offset(x, 1, z), random.nextInt(10) == 0 ? Blocks.DEAD_BUSH : Blocks.AIR);
            }
        }
        // Высохший фонтан
        for (int x = 3; x <= 6; x++) {
            for (int z = 3; z <= 6; z++) {
                boolean rim = x == 3 || x == 6 || z == 3 || z == 6;
                set(level, lot.offset(x, 0, z), Blocks.STONE_BRICKS);
                set(level, lot.offset(x, 1, z),
                        rim && random.nextInt(5) != 0 ? Blocks.STONE_BRICK_SLAB : Blocks.AIR);
            }
        }
        set(level, lot.offset(4, 1, 4), Blocks.CHISELED_STONE_BRICKS);
        set(level, lot.offset(4, 2, 4), Blocks.STONE_BRICK_WALL);
        // Качели без сидений
        fill(level, lot, 0, 1, 8, 0, 3, 8, Blocks.OAK_FENCE);
        fill(level, lot, 4, 1, 8, 4, 3, 8, Blocks.OAK_FENCE);
        fill(level, lot, 0, 4, 8, 4, 4, 8, Blocks.SPRUCE_PLANKS);
        fill(level, lot, 1, 2, 8, 1, 3, 8, Blocks.CHAIN);
        fill(level, lot, 3, 3, 8, 3, 3, 8, Blocks.CHAIN);
        // Скамейки и пальмы
        set(level, lot.offset(1, 1, 1), Blocks.OAK_STAIRS);
        set(level, lot.offset(2, 1, 1), Blocks.OAK_STAIRS);
        palm(level, random, lot.offset(8, 0, 1));
        palm(level, random, lot.offset(8, 0, 8));
    }

    static void supermarket(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockPos lot = base.offset(6, 0, 6);
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 10; z++) {
                set(level, lot.offset(x, 0, z), (x + z) % 2 == 0 ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_ANDESITE);
                if (x == 0 || x == 9 || z == 0 || z == 9) {
                    int height = 2 + random.nextInt(4);
                    for (int y = 1; y <= height; y++) {
                        set(level, lot.offset(x, y, z), y == 4 ? Blocks.RED_CONCRETE : Blocks.WHITE_TERRACOTTA);
                    }
                }
            }
        }
        fill(level, lot, 0, 1, 3, 0, 3, 6, Blocks.AIR); // выбитая витрина
        // Стеллажи
        for (int x = 2; x <= 6; x += 2) {
            for (int z = 2; z <= 7; z++) {
                if (random.nextInt(4) != 0) {
                    set(level, lot.offset(x, 1, z), Blocks.SPRUCE_PLANKS);
                    set(level, lot.offset(x, 2, z),
                            random.nextInt(3) == 0 ? Blocks.FLOWER_POT : Blocks.SPRUCE_SLAB);
                }
            }
        }
        barrel(level, random, lot.offset(8, 1, 2), "chests/kitchen");
        barrel(level, random, lot.offset(8, 1, 7), "chests/kitchen");
    }

    static void parking(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockPos lot = base.offset(6, 0, 6);
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 10; z++) {
                boolean line = x % 3 == 2 && z != 4 && z != 5;
                set(level, lot.offset(x, 0, z), random.nextInt(8) == 0 ? Blocks.GRAVEL
                        : line ? Blocks.WHITE_CONCRETE : Blocks.GRAY_CONCRETE);
                set(level, lot.offset(x, 1, z), Blocks.AIR);
            }
        }
        Block[] paint = {Blocks.BLACK_CONCRETE, Blocks.RED_TERRACOTTA, Blocks.BLUE_TERRACOTTA,
                Blocks.WHITE_TERRACOTTA};
        for (int x = 0; x <= 6; x += 3) {
            for (int z = 0; z <= 6; z += 6) {
                if (random.nextInt(4) == 0) {
                    continue;
                }
                Block body = paint[random.nextInt(paint.length)];
                fill(level, lot, x, 1, z, x + 1, 1, z + 3, body);
                fill(level, lot, x, 1, z, x + 1, 1, z, Blocks.POLISHED_BLACKSTONE);
                fill(level, lot, x, 1, z + 3, x + 1, 1, z + 3, Blocks.POLISHED_BLACKSTONE);
                fill(level, lot, x, 2, z + 1, x + 1, 2, z + 2, Blocks.TINTED_GLASS);
            }
        }
        barrel(level, random, lot.offset(9, 1, 4), "chests/garage");
    }

    /** Сгоревший школьный автобус поперёк западной улицы. */
    static void bus(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockPos start = base.offset(1, 0, 7);
        fill(level, start, 0, 0, 0, 2, 0, 7, Blocks.COBBLED_DEEPSLATE);
        fill(level, start, 0, 1, 0, 2, 1, 7, Blocks.YELLOW_TERRACOTTA);
        fill(level, start, 0, 2, 0, 2, 3, 7, Blocks.AIR);
        for (int z = 0; z < 8; z++) {
            for (int x : new int[]{0, 2}) {
                set(level, start.offset(x, 2, z), z % 3 == 0 ? Blocks.YELLOW_TERRACOTTA : Blocks.IRON_BARS);
                set(level, start.offset(x, 3, z), Blocks.YELLOW_CONCRETE);
            }
            if (random.nextInt(3) != 0) {
                set(level, start.offset(1, 3, z), Blocks.YELLOW_CONCRETE);
            }
        }
        set(level, start.offset(0, 1, 1), Blocks.POLISHED_BLACKSTONE);
        set(level, start.offset(2, 1, 1), Blocks.POLISHED_BLACKSTONE);
        set(level, start.offset(0, 1, 6), Blocks.POLISHED_BLACKSTONE);
        set(level, start.offset(2, 1, 6), Blocks.POLISHED_BLACKSTONE);
    }

    /** Обгоревшая калифорнийская пальма. */
    static void palm(WorldGenLevel level, RandomSource random, BlockPos ground) {
        int height = 5 + random.nextInt(4);
        for (int y = 1; y <= height; y++) {
            set(level, ground.above(y), Blocks.STRIPPED_JUNGLE_LOG);
        }
        if (random.nextInt(3) == 0) {
            return; // макушку снесло
        }
        BlockPos top = ground.above(height + 1);
        set(level, top, Blocks.MANGROVE_ROOTS);
        set(level, top.north(), Blocks.MANGROVE_ROOTS);
        set(level, top.south(), Blocks.MANGROVE_ROOTS);
        set(level, top.east(), Blocks.MANGROVE_ROOTS);
        set(level, top.west(), Blocks.MANGROVE_ROOTS);
    }

    private static void barrel(WorldGenLevel level, RandomSource random, BlockPos pos, String table) {
        set(level, pos, Blocks.BARREL);
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, SoftRains.id(table));
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, key);
    }

    private static void fill(WorldGenLevel level, BlockPos origin, int x1, int y1, int z1,
                             int x2, int y2, int z2, Block block) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    set(level, origin.offset(x, y, z), block);
                }
            }
        }
    }

    private static void set(WorldGenLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
    }
}
