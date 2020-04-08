package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MonsterRoomFeature extends Feature<NoneFeatureConfiguration> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final EntityType<?>[] MOBS = new EntityType[]{EntityType.SKELETON, EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SPIDER};
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

    public MonsterRoomFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function) {
        super(function);
    }

    public boolean place(
        LevelAccessor levelAccessor,
        StructureFeatureManager structureFeatureManager,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        NoneFeatureConfiguration noneFeatureConfiguration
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
                    BlockPos blockPos2 = blockPos.offset(s, t, u);
                    Material material = levelAccessor.getBlockState(blockPos2).getMaterial();
                    boolean bl = material.isSolid();
                    if (t == -1 && !bl) {
                        return false;
                    }

                    if (t == 4 && !bl) {
                        return false;
                    }

                    if ((s == k || s == l || u == p || u == q)
                        && t == 0
                        && levelAccessor.isEmptyBlock(blockPos2)
                        && levelAccessor.isEmptyBlock(blockPos2.above())) {
                        r++;
                    }
                }
            }
        }

        if (r >= 1 && r <= 5) {
            for (int v = k; v <= l; v++) {
                for (int w = 3; w >= -1; w--) {
                    for (int x = p; x <= q; x++) {
                        BlockPos blockPos3 = blockPos.offset(v, w, x);
                        if (v != k && w != -1 && x != p && v != l && w != 4 && x != q) {
                            if (levelAccessor.getBlockState(blockPos3).getBlock() != Blocks.CHEST) {
                                levelAccessor.setBlock(blockPos3, AIR, 2);
                            }
                        } else if (blockPos3.getY() >= 0 && !levelAccessor.getBlockState(blockPos3.below()).getMaterial().isSolid()) {
                            levelAccessor.setBlock(blockPos3, AIR, 2);
                        } else if (levelAccessor.getBlockState(blockPos3).getMaterial().isSolid()
                            && levelAccessor.getBlockState(blockPos3).getBlock() != Blocks.CHEST) {
                            if (w == -1 && random.nextInt(4) != 0) {
                                levelAccessor.setBlock(blockPos3, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 2);
                            } else {
                                levelAccessor.setBlock(blockPos3, Blocks.COBBLESTONE.defaultBlockState(), 2);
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
                    if (levelAccessor.isEmptyBlock(blockPos4)) {
                        int db = 0;

                        for (Direction direction : Direction.Plane.HORIZONTAL) {
                            if (levelAccessor.getBlockState(blockPos4.relative(direction)).getMaterial().isSolid()) {
                                db++;
                            }
                        }

                        if (db == 1) {
                            levelAccessor.setBlock(blockPos4, StructurePiece.reorient(levelAccessor, blockPos4, Blocks.CHEST.defaultBlockState()), 2);
                            RandomizableContainerBlockEntity.setLootTable(levelAccessor, random, blockPos4, BuiltInLootTables.SIMPLE_DUNGEON);
                            break;
                        }
                    }
                }
            }

            levelAccessor.setBlock(blockPos, Blocks.SPAWNER.defaultBlockState(), 2);
            BlockEntity blockEntity = levelAccessor.getBlockEntity(blockPos);
            if (blockEntity instanceof SpawnerBlockEntity) {
                ((SpawnerBlockEntity)blockEntity).getSpawner().setEntityId(this.randomEntityId(random));
            } else {
                LOGGER.error("Failed to fetch mob spawner entity at ({}, {}, {})", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }

            return true;
        } else {
            return false;
        }
    }

    private EntityType<?> randomEntityId(Random random) {
        return Util.getRandom(MOBS, random);
    }
}

