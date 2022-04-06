package net.minecraft.world.gen.feature;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Material;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.loot.LootTables;
import net.minecraft.structure.StructurePiece;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.AbstractRandom;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.util.FeatureContext;
import org.slf4j.Logger;

public class DungeonFeature extends Feature<DefaultFeatureConfig> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EntityType<?>[] MOB_SPAWNER_ENTITIES = new EntityType[]{EntityType.SKELETON, EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SPIDER};
    private static final BlockState AIR = Blocks.CAVE_AIR.getDefaultState();

    public DungeonFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        Predicate<BlockState> predicate = Feature.notInBlockTagPredicate(BlockTags.FEATURES_CANNOT_REPLACE);
        BlockPos blockPos = context.getOrigin();
        AbstractRandom abstractRandom = context.getRandom();
        StructureWorldAccess structureWorldAccess = context.getWorld();
        int i = 3;
        int j = abstractRandom.nextInt(2) + 2;
        int k = -j - 1;
        int l = j + 1;
        int m = -1;
        int n = 4;
        int o = abstractRandom.nextInt(2) + 2;
        int p = -o - 1;
        int q = o + 1;
        int r = 0;

        for (int s = k; s <= l; s++) {
            for (int t = -1; t <= 4; t++) {
                for (int u = p; u <= q; u++) {
                    BlockPos blockPos2 = blockPos.add(s, t, u);
                    Material material = structureWorldAccess.getBlockState(blockPos2).getMaterial();
                    boolean bl = material.isSolid();
                    if (t == -1 && !bl) {
                        return false;
                    }

                    if (t == 4 && !bl) {
                        return false;
                    }

                    if ((s == k || s == l || u == p || u == q) && t == 0 && structureWorldAccess.isAir(blockPos2) && structureWorldAccess.isAir(blockPos2.up())
                        )
                     {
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
                        BlockState blockState = structureWorldAccess.getBlockState(blockPos3);
                        if (v == k || w == -1 || x == p || v == l || w == 4 || x == q) {
                            if (blockPos3.getY() >= structureWorldAccess.getBottomY()
                                && !structureWorldAccess.getBlockState(blockPos3.down()).getMaterial().isSolid()) {
                                structureWorldAccess.setBlockState(blockPos3, AIR, Block.NOTIFY_LISTENERS);
                            } else if (blockState.getMaterial().isSolid() && !blockState.isOf(Blocks.CHEST)) {
                                if (w == -1 && abstractRandom.nextInt(4) != 0) {
                                    this.setBlockStateIf(structureWorldAccess, blockPos3, Blocks.MOSSY_COBBLESTONE.getDefaultState(), predicate);
                                } else {
                                    this.setBlockStateIf(structureWorldAccess, blockPos3, Blocks.COBBLESTONE.getDefaultState(), predicate);
                                }
                            }
                        } else if (!blockState.isOf(Blocks.CHEST) && !blockState.isOf(Blocks.SPAWNER)) {
                            this.setBlockStateIf(structureWorldAccess, blockPos3, AIR, predicate);
                        }
                    }
                }
            }

            for (int y = 0; y < 2; y++) {
                for (int z = 0; z < 3; z++) {
                    int ab = blockPos.getX() + abstractRandom.nextInt(j * 2 + 1) - j;
                    int bb = blockPos.getY();
                    int cb = blockPos.getZ() + abstractRandom.nextInt(o * 2 + 1) - o;
                    BlockPos blockPos4 = new BlockPos(ab, bb, cb);
                    if (structureWorldAccess.isAir(blockPos4)) {
                        int db = 0;

                        for (Direction direction : Direction.Type.HORIZONTAL) {
                            if (structureWorldAccess.getBlockState(blockPos4.offset(direction)).getMaterial().isSolid()) {
                                db++;
                            }
                        }

                        if (db == 1) {
                            this.setBlockStateIf(
                                structureWorldAccess,
                                blockPos4,
                                StructurePiece.orientateChest(structureWorldAccess, blockPos4, Blocks.CHEST.getDefaultState()),
                                predicate
                            );
                            LootableContainerBlockEntity.setLootTable(structureWorldAccess, abstractRandom, blockPos4, LootTables.SIMPLE_DUNGEON_CHEST);
                            break;
                        }
                    }
                }
            }

            this.setBlockStateIf(structureWorldAccess, blockPos, Blocks.SPAWNER.getDefaultState(), predicate);
            BlockEntity blockEntity = structureWorldAccess.getBlockEntity(blockPos);
            if (blockEntity instanceof MobSpawnerBlockEntity) {
                ((MobSpawnerBlockEntity)blockEntity).getLogic().setEntityId(this.getMobSpawnerEntity(abstractRandom));
            } else {
                LOGGER.error("Failed to fetch mob spawner entity at ({}, {}, {})", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }

            return true;
        } else {
            return false;
        }
    }

    private EntityType<?> getMobSpawnerEntity(AbstractRandom random) {
        return Util.getRandom(MOB_SPAWNER_ENTITIES, random);
    }
}

