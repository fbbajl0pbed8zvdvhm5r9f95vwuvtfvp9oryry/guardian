package net.minecraft.world.level.levelgen.feature;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.slf4j.Logger;

public class MonsterRoomFeature extends Feature<NoneFeatureConfiguration> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EntityType<?>[] MOBS;
    private static final BlockState AIR;

    public MonsterRoomFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> featurePlaceContext) {
        Predicate<BlockState> predicate = Feature.isReplaceable(BlockTags.FEATURES_CANNOT_REPLACE);
        BlockPos blockPos = featurePlaceContext.origin();
        RandomSource randomSource = featurePlaceContext.random();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        int i = true;
        int j = randomSource.nextInt(2) + 2;
        int k = -j - 1;
        int l = j + 1;
        int m = true;
        int n = true;
        int o = randomSource.nextInt(2) + 2;
        int p = -o - 1;
        int q = o + 1;
        int r = 0;

        int v;
        int w;
        int x;
        BlockPos blockPos3;
        for(v = k; v <= l; ++v) {
            for(w = -1; w <= 4; ++w) {
                for(x = p; x <= q; ++x) {
                    blockPos3 = blockPos.offset(v, w, x);
                    Material material = worldGenLevel.getBlockState(blockPos3).getMaterial();
                    boolean bl = material.isSolid();
                    if (w == -1 && !bl) {
                        return false;
                    }

                    if (w == 4 && !bl) {
                        return false;
                    }

                    if ((v == k || v == l || x == p || x == q) && w == 0 && worldGenLevel.isEmptyBlock(blockPos3) && worldGenLevel.isEmptyBlock(blockPos3.above())) {
                        ++r;
                    }
                }
            }
        }

        if (r >= 1 && r <= 5) {
            for(v = k; v <= l; ++v) {
                for(w = 3; w >= -1; --w) {
                    for(x = p; x <= q; ++x) {
                        blockPos3 = blockPos.offset(v, w, x);
                        BlockState blockState = worldGenLevel.getBlockState(blockPos3);
                        if (v != k && w != -1 && x != p && v != l && w != 4 && x != q) {
                            if (!blockState.is(Blocks.CHEST) && !blockState.is(Blocks.SPAWNER)) {
                                this.safeSetBlock(worldGenLevel, blockPos3, AIR, predicate);
                            }
                        } else if (blockPos3.getY() >= worldGenLevel.getMinBuildHeight() && !worldGenLevel.getBlockState(blockPos3.below()).getMaterial().isSolid()) {
                            worldGenLevel.setBlock(blockPos3, AIR, 2);
                        } else if (blockState.getMaterial().isSolid() && !blockState.is(Blocks.CHEST)) {
                            if (w == -1 && randomSource.nextInt(4) != 0) {
                                this.safeSetBlock(worldGenLevel, blockPos3, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), predicate);
                            } else {
                                this.safeSetBlock(worldGenLevel, blockPos3, Blocks.COBBLESTONE.defaultBlockState(), predicate);
                            }
                        }
                    }
                }
            }

            for(v = 0; v < 2; ++v) {
                for(w = 0; w < 3; ++w) {
                    x = blockPos.getX() + randomSource.nextInt(j * 2 + 1) - j;
                    int bb = blockPos.getY();
                    int cb = blockPos.getZ() + randomSource.nextInt(o * 2 + 1) - o;
                    BlockPos blockPos4 = new BlockPos(x, bb, cb);
                    if (worldGenLevel.isEmptyBlock(blockPos4)) {
                        int db = 0;
                        Iterator var23 = Direction.Plane.HORIZONTAL.iterator();

                        while(var23.hasNext()) {
                            Direction direction = (Direction)var23.next();
                            if (worldGenLevel.getBlockState(blockPos4.relative(direction)).getMaterial().isSolid()) {
                                ++db;
                            }
                        }

                        if (db == 1) {
                            this.safeSetBlock(worldGenLevel, blockPos4, StructurePiece.reorient(worldGenLevel, blockPos4, Blocks.CHEST.defaultBlockState()), predicate);
                            RandomizableContainerBlockEntity.setLootTable(worldGenLevel, randomSource, blockPos4, BuiltInLootTables.SIMPLE_DUNGEON);
                            break;
                        }
                    }
                }
            }

            this.safeSetBlock(worldGenLevel, blockPos, Blocks.SPAWNER.defaultBlockState(), predicate);
            BlockEntity blockEntity = worldGenLevel.getBlockEntity(blockPos);
            if (blockEntity instanceof SpawnerBlockEntity) {
                SpawnerBlockEntity spawnerBlockEntity = (SpawnerBlockEntity)blockEntity;
                spawnerBlockEntity.setEntityId(this.randomEntityId(randomSource), randomSource);
            } else {
                LOGGER.error("Failed to fetch mob spawner entity at ({}, {}, {})", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }

            return true;
        } else {
            return false;
        }
    }

    private EntityType<?> randomEntityId(RandomSource randomSource) {
        return (EntityType)Util.getRandom((Object[])MOBS, randomSource);
    }

    static {
        MOBS = new EntityType[]{EntityType.SKELETON, EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SPIDER};
        AIR = Blocks.CAVE_AIR.defaultBlockState();
    }
}

