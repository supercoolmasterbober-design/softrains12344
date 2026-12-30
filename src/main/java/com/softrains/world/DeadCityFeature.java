package com.softrains.world;

import com.mojang.serialization.Codec;
import com.softrains.SoftRains;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Мёртвый мегаполис. Каждый чанк — квартал: разбитая улица по западному
 * и северному краю, тротуар и участок 10x10. Всё строится внутри чанка.
 */
public class DeadCityFeature extends Feature<NoneFeatureConfiguration> {
    private static final int GROUND = 63;
    private static final int SIZE = 9;
    private static final int FLOOR = 4;

    private static final ResourceKey<LootTable> KITCHEN = loot("chests/kitchen");
    private static final ResourceKey<LootTable> BEDROOM = loot("chests/bedroom");
    private static final ResourceKey<LootTable> GARAGE = loot("chests/garage");
    private static final ResourceKey<LootTable> TECH = loot("chests/tech");

    private enum Style { OFFICE, APARTMENTS, TECH_CORP }

    public DeadCityFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static ResourceKey<LootTable> loot(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, SoftRains.id(path));
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int chunkX = context.origin().getX() >> 4;
        int chunkZ = context.origin().getZ() >> 4;
        BlockPos base = new BlockPos(chunkX << 4, GROUND, chunkZ << 4);
        boolean spawnChunk = chunkX == 0 && chunkZ == 0;

        buildStreets(level, random, base, spawnChunk);
        buildLot(level, random, base);

        if (chunkX == 1 && chunkZ == 0) {
            buildLastHouse(level, random, base);
            return true;
        }
        int roll = random.nextInt(20);
        if (roll < 2) {
            buildCrater(level, random, base);
        } else if (roll < 5) {
            buildCollapsed(level, random, base);
        } else if (roll < 7) {
            CityExtras.gasStation(level, random, base);
        } else if (roll < 9) {
            CityExtras.park(level, random, base);
        } else if (roll < 11) {
            CityExtras.supermarket(level, random, base);
        } else if (roll < 12) {
            CityExtras.parking(level, random, base);
        } else {
            buildTower(level, random, base, Style.values()[random.nextInt(Style.values().length)]);
        }
        if (random.nextBoolean()) {
            CityExtras.palm(level, random, base.offset(5, 0, 14));
        }
        if (random.nextBoolean()) {
            CityExtras.palm(level, random, base.offset(14, 0, 5));
        }
        return true;
    }

    // ---------------------------------------------------------------- улицы

    private static boolean isRoad(int x, int z) {
        return x >= 0 && z >= 0 && x < 16 && z < 16 && (x < 5 || z < 5);
    }

    /** Перекрёсток в точке появления не разрушаем, чтобы игрок не упал в яму. */
    private static boolean isProtected(boolean spawnChunk, int x, int z) {
        return spawnChunk && x < 5 && z < 5;
    }

    private void buildStreets(WorldGenLevel level, RandomSource random, BlockPos base, boolean spawnChunk) {
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (isRoad(x, z)) {
                    boolean line = (x == 2 && z >= 5 && z % 3 != 0) || (z == 2 && x >= 5 && x % 3 != 0);
                    Block block = line ? Blocks.YELLOW_TERRACOTTA : Blocks.GRAY_CONCRETE;
                    int roll = random.nextInt(100);
                    if (roll < 12) {
                        block = Blocks.GRAVEL;
                    } else if (roll < 22) {
                        block = Blocks.TUFF;
                    } else if (roll < 30) {
                        block = Blocks.COBBLED_DEEPSLATE;
                    } else if (roll < 36) {
                        block = Blocks.COARSE_DIRT;
                    } else if (roll < 42) {
                        block = Blocks.BLACK_CONCRETE;
                    }
                    set(level, base.offset(x, 0, z), block);
                    if (!isProtected(spawnChunk, x, z) && random.nextInt(18) == 0) {
                        set(level, base.offset(x, 1, z),
                                random.nextBoolean() ? Blocks.COBBLED_DEEPSLATE_SLAB : Blocks.ANDESITE_SLAB);
                    }
                } else if (x == 5 || z == 5) {
                    int roll = random.nextInt(6);
                    set(level, base.offset(x, 0, z), roll == 0 ? Blocks.GRAVEL
                            : roll < 3 ? Blocks.CRACKED_STONE_BRICKS : Blocks.SMOOTH_STONE);
                }
            }
        }

        // Трещины в асфальте
        for (int i = 0; i < 4; i++) {
            boolean alongZ = i % 2 == 0;
            int x = alongZ ? random.nextInt(5) : 6 + random.nextInt(8);
            int z = alongZ ? 6 + random.nextInt(8) : random.nextInt(5);
            for (int step = 0; step < 7; step++) {
                if (isRoad(x, z) && !isProtected(spawnChunk, x, z)) {
                    set(level, base.offset(x, 0, z), Blocks.AIR);
                    set(level, base.offset(x, 1, z), Blocks.AIR);
                    set(level, base.offset(x, -1, z), Blocks.BLACKSTONE);
                }
                if (random.nextBoolean()) {
                    x += random.nextBoolean() ? 1 : -1;
                } else {
                    z += random.nextBoolean() ? 1 : -1;
                }
            }
        }

        // Воронки прямо на дороге
        int holes = 1 + random.nextInt(2);
        for (int i = 0; i < holes; i++) {
            boolean alongZ = random.nextBoolean();
            int cx = alongZ ? 2 : 8 + random.nextInt(5);
            int cz = alongZ ? 8 + random.nextInt(5) : 2;
            dig(level, random, base, cx, cz, 2.0 + random.nextDouble(), true);
        }

        if (random.nextInt(8) == 0) {
            CityExtras.bus(level, random, base);
        } else if (random.nextInt(3) != 0) {
            buildCar(level, random, base, true);
        }
        if (random.nextInt(3) == 0) {
            buildCar(level, random, base, false);
        }
        buildLamp(level, random, base);
    }

    private void dig(WorldGenLevel level, RandomSource random, BlockPos base,
                     int cx, int cz, double radius, boolean roadOnly) {
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                double distance = Math.sqrt((x - cx) * (x - cx) + (z - cz) * (z - cz));
                if (distance >= radius || (roadOnly && !isRoad(x, z))) {
                    continue;
                }
                if (roadOnly && base.getX() == 0 && base.getZ() == 0 && x < 5 && z < 5) {
                    continue;
                }
                int depth = Math.max(1, (int) Math.ceil((radius - distance) * 0.8));
                for (int y = -depth + 1; y <= 2; y++) {
                    set(level, base.offset(x, y, z), Blocks.AIR);
                }
                int roll = random.nextInt(10);
                set(level, base.offset(x, -depth, z), roll == 0 ? Blocks.MAGMA_BLOCK
                        : roll < 5 ? Blocks.BLACKSTONE : Blocks.TUFF);
            }
        }
    }

    private void buildCar(WorldGenLevel level, RandomSource random, BlockPos base, boolean alongZ) {
        Block[] paint = {Blocks.BLACK_CONCRETE, Blocks.GRAY_CONCRETE, Blocks.RED_TERRACOTTA,
                Blocks.BROWN_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.CYAN_TERRACOTTA};
        Block body = paint[random.nextInt(paint.length)];
        int side = random.nextBoolean() ? 0 : 3;
        int start = 7 + random.nextInt(5);
        for (int length = 0; length < 4; length++) {
            for (int width = 0; width < 2; width++) {
                int x = alongZ ? side + width : start + length;
                int z = alongZ ? start + length : side + width;
                boolean wheel = length == 0 || length == 3;
                set(level, base.offset(x, 0, z), Blocks.COBBLED_DEEPSLATE);
                set(level, base.offset(x, 1, z), wheel ? Blocks.POLISHED_BLACKSTONE : body);
                Block top = Blocks.AIR;
                if (!wheel) {
                    top = random.nextInt(3) == 0 ? Blocks.AIR : Blocks.TINTED_GLASS;
                }
                set(level, base.offset(x, 2, z), top);
            }
        }
    }

    private void buildLamp(WorldGenLevel level, RandomSource random, BlockPos base) {
        if (random.nextBoolean()) {
            int height = 3 + random.nextInt(4);
            for (int y = 1; y <= height; y++) {
                set(level, base.offset(5, y, 5), Blocks.POLISHED_BLACKSTONE_WALL);
            }
            if (height > 4) {
                set(level, base.offset(5, height + 1, 5), Blocks.SEA_LANTERN);
            }
        } else {
            // Поваленный столб
            BlockState pole = Blocks.CHAIN.defaultBlockState()
                    .setValue(BlockStateProperties.AXIS, Direction.Axis.X);
            for (int x = 6; x < 12; x++) {
                level.setBlock(base.offset(x, 1, 5), pole, Block.UPDATE_CLIENTS);
            }
        }
    }

    // -------------------------------------------------------------- участок

    private void buildLot(WorldGenLevel level, RandomSource random, BlockPos base) {
        for (int x = 6; x < 16; x++) {
            for (int z = 6; z < 16; z++) {
                int roll = random.nextInt(20);
                set(level, base.offset(x, 0, z), roll < 7 ? Blocks.GRAVEL
                        : roll < 11 ? Blocks.TUFF
                        : roll < 13 ? Blocks.COBBLESTONE : Blocks.COARSE_DIRT);
                if (random.nextInt(14) == 0) {
                    set(level, base.offset(x, 1, z),
                            random.nextInt(3) == 0 ? Blocks.COBBLESTONE_SLAB : Blocks.STONE_SLAB);
                }
            }
        }
    }

    private Block rubble(RandomSource random) {
        Block[] blocks = {Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.TUFF, Blocks.COBBLED_DEEPSLATE,
                Blocks.CRACKED_STONE_BRICKS, Blocks.LIGHT_GRAY_CONCRETE, Blocks.STONE_SLAB};
        return blocks[random.nextInt(blocks.length)];
    }

    private void buildTower(WorldGenLevel level, RandomSource random, BlockPos base, Style style) {
        BlockPos corner = base.offset(6, 0, 6);
        int floors = switch (style) {
            case OFFICE -> 6 + random.nextInt(7);
            case APARTMENTS -> 4 + random.nextInt(5);
            case TECH_CORP -> 5 + random.nextInt(6);
        };
        int full = floors * FLOOR;
        int cut = (int) (full * (0.35 + random.nextDouble() * 0.45));

        // Пробоины в фасаде: {x, y, z, радиус}
        int[][] holes = new int[2 + random.nextInt(3)][];
        for (int i = 0; i < holes.length; i++) {
            holes[i] = new int[]{random.nextBoolean() ? 0 : random.nextInt(SIZE),
                    4 + random.nextInt(full), random.nextInt(SIZE), 2 + random.nextInt(2)};
        }

        // Излом: северо-западный угол (со стороны взрыва) ниже всего
        int[][] top = new int[SIZE][SIZE];
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                top[x][z] = Math.min(full, cut + full * (x + z) / 40 + random.nextInt(4));
            }
        }

        Block floorBlock = style == Style.APARTMENTS ? Blocks.SPRUCE_PLANKS : Blocks.SMOOTH_STONE;
        Block frame = switch (style) {
            case OFFICE -> Blocks.LIGHT_GRAY_CONCRETE;
            case APARTMENTS -> Blocks.BRICKS;
            case TECH_CORP -> Blocks.WHITE_CONCRETE;
        };
        Block trim = switch (style) {
            case OFFICE -> Blocks.POLISHED_ANDESITE;
            case APARTMENTS -> Blocks.STONE_BRICKS;
            case TECH_CORP -> Blocks.POLISHED_DIORITE;
        };

        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                boolean edge = x == 0 || x == SIZE - 1 || z == 0 || z == SIZE - 1;
                boolean column = x % 4 == 0 && z % 4 == 0;
                set(level, corner.offset(x, 0, z), floorBlock);
                for (int y = 1; y <= top[x][z]; y++) {
                    if (!(x == 4 && z == 4) && isHole(holes, x, y, z)) {
                        continue;
                    }
                    boolean slab = y % FLOOR == 0;
                    BlockPos pos = corner.offset(x, y, z);
                    if (column) {
                        set(level, pos, frame);
                    } else if (edge) {
                        // Копоть у основания
                        if (random.nextInt(y < 8 ? 6 : 16) == 0) {
                            set(level, pos, random.nextBoolean() ? Blocks.BLACK_CONCRETE : Blocks.BASALT);
                        } else if (slab) {
                            set(level, pos, trim);
                        } else {
                            facade(level, random, pos, style, x == 0 || x == SIZE - 1 ? z : x, y);
                        }
                    } else if (slab) {
                        if (random.nextInt(9) != 0) {
                            set(level, pos, floorBlock);
                        }
                    } else if (y % FLOOR == 1 && style != Style.APARTMENTS) {
                        interior(level, random, pos);
                    }
                }
                // Торчащая арматура
                if (top[x][z] < full && (column || random.nextInt(7) == 0)) {
                    int length = 1 + random.nextInt(column ? 4 : 2);
                    for (int y = 1; y <= length; y++) {
                        set(level, corner.offset(x, top[x][z] + y, z), Blocks.IRON_BARS);
                    }
                } else if (top[x][z] == full && random.nextInt(4) == 0) {
                    set(level, corner.offset(x, full + 1, z), Blocks.DAYLIGHT_DETECTOR); // солнечные панели
                }
            }
        }

        // Антенна на уцелевшей крыше
        if (top[7][7] == full) {
            for (int y = 1; y <= 6; y++) {
                set(level, corner.offset(7, full + y, 7), Blocks.IRON_BARS);
            }
            set(level, corner.offset(7, full + 7, 7), Blocks.LIGHTNING_ROD);
        }

        if (style == Style.APARTMENTS) {
            new Apartments(level, random, corner, top, holes).furnish(floors);
        }

        // Входы с улиц
        for (int y = 1; y <= 2; y++) {
            set(level, corner.offset(0, y, 4), Blocks.AIR);
            set(level, corner.offset(1, y, 4), Blocks.AIR);
            set(level, corner.offset(4, y, 0), Blocks.AIR);
            set(level, corner.offset(4, y, 1), Blocks.AIR);
        }

        // Лестница на центральной колонне
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
        for (int y = 1; y <= top[4][4]; y++) {
            level.setBlock(corner.offset(4, y, 5), ladder, Block.UPDATE_CLIENTS);
        }

        if (style == Style.TECH_CORP && top[0][4] >= 10) {
            buildScreen(level, random, corner);
        }

        // Скромный лут: внизу всегда, выше — редко, не больше трёх
        int placed = 0;
        for (int f = 0; f < floors && placed < 3; f++) {
            int y = f * FLOOR + 1;
            if (y < top[7][7] && (f == 0 || random.nextInt(4) == 0)) {
                set(level, corner.offset(7, y - 1, 7), floorBlock);
                ResourceKey<LootTable> table = switch (style) {
                    case OFFICE -> random.nextBoolean() ? TECH : BEDROOM;
                    case APARTMENTS -> BEDROOM;
                    case TECH_CORP -> random.nextInt(3) == 0 ? GARAGE : TECH;
                };
                chest(level, random, corner.offset(7, y, 7), Direction.WEST, table);
                placed++;
            }
        }
    }

    static boolean isHole(int[][] holes, int x, int y, int z) {
        for (int[] hole : holes) {
            int dx = x - hole[0];
            int dy = y - hole[1];
            int dz = z - hole[2];
            if (dx * dx + dy * dy + dz * dz <= hole[3] * hole[3]) {
                return true;
            }
        }
        return false;
    }

    private void facade(WorldGenLevel level, RandomSource random, BlockPos pos, Style style, int along, int y) {
        switch (style) {
            case OFFICE -> {
                if (random.nextInt(100) < 45) {
                    set(level, pos, Blocks.LIGHT_BLUE_STAINED_GLASS);
                }
            }
            case APARTMENTS -> {
                if ((along == 2 || along == 6) && y % FLOOR >= 2) {
                    if (random.nextInt(5) == 0) {
                        set(level, pos, Blocks.GLASS);
                    }
                } else {
                    set(level, pos, random.nextInt(4) == 0 ? Blocks.BROWN_TERRACOTTA : Blocks.TERRACOTTA);
                }
            }
            case TECH_CORP -> {
                if (y % FLOOR == 3 && random.nextInt(20) == 0) {
                    set(level, pos, Blocks.SEA_LANTERN); // аварийный свет ещё горит
                } else if (random.nextInt(100) < 55) {
                    set(level, pos, Blocks.CYAN_STAINED_GLASS);
                }
            }
        }
    }

    private void interior(WorldGenLevel level, RandomSource random, BlockPos pos) {
        int roll = random.nextInt(100);
        if (roll < 6) {
            set(level, pos, rubble(random));
        } else if (roll < 13) {
            // Серверные стойки и мёртвые мониторы
            set(level, pos, roll < 10 ? Blocks.OBSERVER : Blocks.BLACK_STAINED_GLASS);
        }
    }

    /** Разбитый рекламный экран на фасаде, обращённом к улице. */
    private void buildScreen(WorldGenLevel level, RandomSource random, BlockPos corner) {
        for (int z = 1; z <= 7; z++) {
            for (int y = 6; y <= 9; y++) {
                if (random.nextInt(6) == 0) {
                    continue;
                }
                Block block = Blocks.BLACK_CONCRETE;
                if (z > 1 && z < 7 && y > 6 && y < 9) {
                    int roll = random.nextInt(8);
                    block = roll == 0 ? Blocks.SEA_LANTERN
                            : roll < 4 ? Blocks.CYAN_STAINED_GLASS
                            : roll < 6 ? Blocks.PURPLE_STAINED_GLASS : Blocks.BLACK_STAINED_GLASS;
                }
                set(level, corner.offset(-1, y, z), block);
            }
        }
    }

    private void buildCollapsed(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockPos corner = base.offset(6, 0, 6);
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                double distance = Math.sqrt((x - 4) * (x - 4) + (z - 4) * (z - 4));
                int height = Math.max(0, (int) (6 - distance) + random.nextInt(3) - 1);
                for (int y = 1; y <= height; y++) {
                    Block block = rubble(random);
                    // Внутри кучи только полные блоки
                    if (block == Blocks.STONE_SLAB && y < height) {
                        block = Blocks.COBBLESTONE;
                    }
                    set(level, corner.offset(x, y, z), block);
                }
                // Остатки каркаса
                if (x % 4 == 0 && z % 4 == 0) {
                    int frame = 6 + random.nextInt(10);
                    for (int y = 1; y <= frame; y++) {
                        set(level, corner.offset(x, y, z),
                                y > frame - 3 ? Blocks.IRON_BARS : Blocks.LIGHT_GRAY_CONCRETE);
                    }
                }
            }
        }
        // Дымящийся очаг
        set(level, corner.offset(2, 7, 2), Blocks.CAMPFIRE);
        set(level, corner.offset(2, 6, 2), Blocks.COBBLESTONE);
        set(level, corner.offset(8, 0, 4), Blocks.COBBLESTONE);
        BlockPos barrel = corner.offset(8, 1, 4);
        set(level, barrel, Blocks.BARREL);
        RandomizableContainer.setBlockEntityLootTable(level, random, barrel,
                random.nextBoolean() ? GARAGE : TECH);
    }

    private void buildCrater(WorldGenLevel level, RandomSource random, BlockPos base) {
        dig(level, random, base, 11, 11, 4.9, false);
        for (int i = 0; i < 14; i++) {
            int x = random.nextBoolean() ? 6 : 15;
            int z = 6 + random.nextInt(10);
            set(level, base.offset(x, 1, z), rubble(random));
        }
    }

    /**
     * Последний уцелевший дом из мультфильма: обугленная западная стена
     * с тенями людей и мяча. Всегда стоит в чанке (1, 0).
     */
    private void buildLastHouse(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockPos corner = base.offset(7, 0, 7);
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                boolean wall = x == 0 || x == 7 || z == 0 || z == 7;
                set(level, corner.offset(x, 0, z), Blocks.SMOOTH_QUARTZ);
                for (int y = 1; y <= 5; y++) {
                    boolean window = y == 2 && x != 0 && (x == 2 || x == 5 || z == 2 || z == 5);
                    Block block = Blocks.AIR;
                    if (y == 5) {
                        block = Blocks.DEEPSLATE_TILES;
                    } else if (wall && !window) {
                        block = Blocks.WHITE_CONCRETE;
                    }
                    set(level, corner.offset(x, y, z), block);
                }
            }
        }
        // Дверь в южной стене
        set(level, corner.offset(4, 1, 7), Blocks.AIR);
        set(level, corner.offset(4, 2, 7), Blocks.AIR);

        // Тени на западной стене: {z, y}
        int[][] shadows = {
                {1, 1}, {1, 2}, {1, 3},
                {3, 1}, {3, 2}, {3, 3},
                {4, 1},
                {5, 1}, {5, 2},
                {6, 4}
        };
        for (int[] shadow : shadows) {
            set(level, corner.offset(0, shadow[1], shadow[0]), Blocks.BLACK_CONCRETE);
        }

        set(level, corner.offset(3, 4, 3), Blocks.AIR);
        set(level, corner.offset(1, 1, 1), Blocks.BOOKSHELF);
        set(level, corner.offset(1, 2, 1), Blocks.BOOKSHELF);
        set(level, corner.offset(5, 1, 1), Blocks.SMOKER);
        set(level, corner.offset(3, 1, 3), Blocks.DARK_OAK_FENCE);
        set(level, corner.offset(3, 2, 3), Blocks.DARK_OAK_PRESSURE_PLATE);

        chest(level, random, corner.offset(6, 1, 1), Direction.SOUTH, KITCHEN);
        chest(level, random, corner.offset(6, 1, 5), Direction.WEST, BEDROOM);
    }

    // ------------------------------------------------------------- утилиты

    private void chest(WorldGenLevel level, RandomSource random, BlockPos pos,
                       Direction facing, ResourceKey<LootTable> table) {
        BlockState state = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        set(level, pos.above(), Blocks.AIR);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, table);
    }

    private void set(WorldGenLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
    }
}
