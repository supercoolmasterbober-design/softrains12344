package com.softrains.world;

import com.softrains.SoftRains;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Квартиры в жилом доме 9x9: в центре лестничная площадка, по углам
 * кухня (СЗ), гостиная (СВ), спальня (ЮВ) и ванная (ЮЗ).
 */
final class Apartments {
    private final WorldGenLevel level;
    private final RandomSource random;
    private final BlockPos corner;
    private final int[][] top;
    private final int[][] holes;

    Apartments(WorldGenLevel level, RandomSource random, BlockPos corner, int[][] top, int[][] holes) {
        this.level = level;
        this.random = random;
        this.corner = corner;
        this.top = top;
        this.holes = holes;
    }

    void furnish(int floors) {
        Block[] wallpapers = {Blocks.WHITE_TERRACOTTA, Blocks.YELLOW_TERRACOTTA,
                Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.BIRCH_PLANKS};
        Block[] beds = {Blocks.RED_BED, Blocks.BLUE_BED, Blocks.WHITE_BED, Blocks.GREEN_BED};
        int kitchenLoot = 0;
        for (int f = 0; f < floors; f++) {
            int y = f * 4 + 1;
            walls(y, wallpapers[random.nextInt(wallpapers.length)]);
            kitchen(y);
            livingRoom(y);
            bedroom(y, beds[random.nextInt(beds.length)]);
            bathroom(y);
            balconies(y);
            // Изредка в кухонном шкафу что-то осталось
            if (kitchenLoot < 2 && y < top[3][1] && random.nextInt(4) == 0) {
                BlockPos pos = corner.offset(3, y, 1);
                level.setBlock(pos.below(), Blocks.POLISHED_DIORITE.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.setBlock(pos, Blocks.BARREL.defaultBlockState(), Block.UPDATE_CLIENTS);
                ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE,
                        SoftRains.id("chests/kitchen"));
                RandomizableContainer.setBlockEntityLootTable(level, random, pos, key);
                kitchenLoot++;
            }
        }
    }

    /** Перегородки с проходами к лестнице. */
    private void walls(int y, Block paint) {
        for (int i : new int[]{1, 2, 6, 7}) {
            for (int dy = 0; dy < 3; dy++) {
                put(4, y + dy, i, paint.defaultBlockState());
                put(i, y + dy, 4, paint.defaultBlockState());
            }
        }
    }

    private void kitchen(int y) {
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                floor(x, y, z, (x + z) % 2 == 0 ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_ANDESITE);
            }
        }
        item(1, y, 1, Blocks.SMOKER);          // плита
        item(2, y, 1, Blocks.CAULDRON);        // раковина
        item(3, y, 1, Blocks.SMOOTH_QUARTZ);   // столешница
        item(3, y + 1, 1, Blocks.FLOWER_POT);
        item(1, y, 2, Blocks.QUARTZ_BLOCK);    // холодильник
        item(1, y + 1, 2, Blocks.QUARTZ_BLOCK);
        item(2, y, 3, Blocks.OAK_FENCE);       // стол
        item(2, y + 1, 3, Blocks.OAK_PRESSURE_PLATE);
        chair(1, y, 3, Direction.WEST);
        chair(3, y, 3, Direction.EAST);
    }

    private void livingRoom(int y) {
        chair(7, y, 2, Direction.EAST);        // диван у восточной стены
        chair(7, y, 3, Direction.EAST);
        item(7, y, 1, Blocks.BOOKSHELF);
        item(7, y + 1, 1, Blocks.BOOKSHELF);
        item(5, y, 2, Blocks.DARK_OAK_SLAB);   // тумба и телевизор
        item(5, y + 1, 2, Blocks.BLACK_STAINED_GLASS);
        item(5, y, 3, Blocks.DARK_OAK_SLAB);
        item(5, y + 1, 3, Blocks.BLACK_STAINED_GLASS);
        item(6, y, 2, Blocks.RED_CARPET);
        item(6, y, 3, Blocks.RED_CARPET);
    }

    private void bedroom(int y, Block bed) {
        BlockState state = bed.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST);
        // Кровать ставится только целиком
        if (exists(6, y, 6) && exists(7, y, 6) && random.nextInt(6) != 0) {
            floor(6, y, 6, Blocks.SPRUCE_PLANKS);
            floor(7, y, 6, Blocks.SPRUCE_PLANKS);
            level.setBlock(corner.offset(6, y, 6),
                    state.setValue(BedBlock.PART, BedPart.FOOT), Block.UPDATE_CLIENTS);
            level.setBlock(corner.offset(7, y, 6),
                    state.setValue(BedBlock.PART, BedPart.HEAD), Block.UPDATE_CLIENTS);
        }
        item(5, y, 7, Blocks.SPRUCE_PLANKS);   // комод
        item(5, y + 1, 7, Blocks.CANDLE);
        item(6, y, 7, Blocks.WHITE_CARPET);
        item(7, y, 5, Blocks.STRIPPED_SPRUCE_WOOD); // шкаф
        item(7, y + 1, 5, Blocks.STRIPPED_SPRUCE_WOOD);
    }

    private void bathroom(int y) {
        for (int x = 1; x <= 3; x++) {
            for (int z = 5; z <= 7; z++) {
                floor(x, y, z, Blocks.LIGHT_BLUE_TERRACOTTA);
            }
        }
        item(1, y, 7, Blocks.QUARTZ_SLAB);     // ванна
        item(2, y, 7, Blocks.QUARTZ_SLAB);
        item(3, y, 7, Blocks.CAULDRON);
        chair(1, y, 5, Direction.WEST, Blocks.QUARTZ_STAIRS); // унитаз
        item(3, y + 1, 5, Blocks.COBWEB);
    }

    /** Балконы на фасаде, обращённом к улице. */
    private void balconies(int y) {
        if (y == 1) {
            return;
        }
        for (int z : new int[]{2, 3, 5, 6}) {
            if (y < top[0][z] && random.nextInt(4) != 0) {
                level.setBlock(corner.offset(-1, y - 1, z),
                        Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), Block.UPDATE_CLIENTS);
                if (random.nextInt(3) != 0) {
                    level.setBlock(corner.offset(-1, y, z),
                            Blocks.IRON_BARS.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    private boolean exists(int x, int y, int z) {
        return y < top[x][z] && !DeadCityFeature.isHole(holes, x, y, z);
    }

    private void put(int x, int y, int z, BlockState state) {
        if (exists(x, y, z)) {
            level.setBlock(corner.offset(x, y, z), state, Block.UPDATE_CLIENTS);
        }
    }

    private void floor(int x, int y, int z, Block block) {
        if (exists(x, y, z)) {
            level.setBlock(corner.offset(x, y - 1, z), block.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** Мебель: часть предметов уничтожена взрывом. */
    private void item(int x, int y, int z, Block block) {
        if (random.nextInt(8) != 0) {
            put(x, y, z, block.defaultBlockState());
        }
    }

    private void chair(int x, int y, int z, Direction back) {
        chair(x, y, z, back, Blocks.OAK_STAIRS);
    }

    private void chair(int x, int y, int z, Direction back, Block stairs) {
        if (random.nextInt(8) != 0) {
            put(x, y, z, stairs.defaultBlockState().setValue(StairBlock.FACING, back));
        }
    }
}
