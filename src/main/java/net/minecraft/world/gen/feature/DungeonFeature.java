package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootInventoryBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.StructurePiece;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DungeonFeature extends Feature<FlowerConfiguration> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final EntityType<?>[] TYPES = new EntityType[]{EntityType.SKELETON, EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SPIDER};
    private static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultState();

    public DungeonFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        int i = 3;
        int j = random.nextInt(2) + 2;
        int k = -j - 1;
        int l = j + 1;
        int m = -1;
        int n = 4;
        int o = random.nextInt(2) + 2;
        int p = -o - 1;
        int q = o + 1;
        int r = 0;

        for (int s = k; s <= l; s++) {
            for (int t = -1; t <= 4; t++) {
                for (int u = p; u <= q; u++) {
                    BlockPos blockPos2 = blockPos.add(s, t, u);
                    Material material = worldAccess.getBlockState(blockPos2).getMaterial();
                    boolean bl = material.isSolid();
                    if (t == -1 && !bl) {
                        return false;
                    }

                    if (t == 4 && !bl) {
                        return false;
                    }

                    if ((s == k || s == l || u == p || u == q) && t == 0 && worldAccess.isAir(blockPos2) && worldAccess.isAir(blockPos2.up())) {
                        r++;
                    }
                }
            }
        }

        if (r >= 1 && r <= 5) {
            for (int v = k; v <= l; v++) {
                for (int w = 3; w >= -1; w--) {
                    for (int x = p; x <= q; x++) {
                        BlockPos blockPos3 = blockPos.add(v, w, x);
                        if (v != k && w != -1 && x != p && v != l && w != 4 && x != q) {
                            if (worldAccess.getBlockState(blockPos3).getBlock() != Blocks.CHEST) {
                                worldAccess.setBlockState(blockPos3, CAVE_AIR, 2);
                            }
                        } else if (blockPos3.getY() >= 0 && !worldAccess.getBlockState(blockPos3.down()).getMaterial().isSolid()) {
                            worldAccess.setBlockState(blockPos3, CAVE_AIR, 2);
                        } else if (worldAccess.getBlockState(blockPos3).getMaterial().isSolid()
                            && worldAccess.getBlockState(blockPos3).getBlock() != Blocks.CHEST) {
                            if (w == -1 && random.nextInt(4) != 0) {
                                worldAccess.setBlockState(blockPos3, Blocks.MOSSY_COBBLESTONE.defaultState(), 2);
                            } else {
                                worldAccess.setBlockState(blockPos3, Blocks.COBBLESTONE.defaultState(), 2);
                            }
                        }
                    }
                }
            }

            for (int y = 0; y < 2; y++) {
                for (int z = 0; z < 3; z++) {
                    int ab = blockPos.getX() + random.nextInt(j * 2 + 1) - j;
                    int bb = blockPos.getY();
                    int cb = blockPos.getZ() + random.nextInt(o * 2 + 1) - o;
                    BlockPos blockPos4 = new BlockPos(ab, bb, cb);
                    if (worldAccess.isAir(blockPos4)) {
                        int db = 0;

                        for (Direction direction : Direction.Plane.HORIZONTAL) {
                            if (worldAccess.getBlockState(blockPos4.offset(direction)).getMaterial().isSolid()) {
                                db++;
                            }
                        }

                        if (db == 1) {
                            worldAccess.setBlockState(blockPos4, StructurePiece.orientBonusChest(worldAccess, blockPos4, Blocks.CHEST.defaultState()), 2);
                            LootInventoryBlockEntity.setLootTable(worldAccess, random, blockPos4, BuiltInLootTables.SIMPLE_DUNGEON_CHEST);
                            break;
                        }
                    }
                }
            }

            worldAccess.setBlockState(blockPos, Blocks.MOB_SPAWNER.defaultState(), 2);
            BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
            if (blockEntity instanceof MobSpawnerBlockEntity) {
                ((MobSpawnerBlockEntity)blockEntity).getSpawner().setEntityId(this.pickDungeonType(random));
            } else {
                LOGGER.error("Failed to fetch mob spawner entity at ({}, {}, {})", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }

            return true;
        } else {
            return false;
        }
    }

    private EntityType<?> pickDungeonType(Random random) {
        return TYPES[random.nextInt(TYPES.length)];
    }
}

