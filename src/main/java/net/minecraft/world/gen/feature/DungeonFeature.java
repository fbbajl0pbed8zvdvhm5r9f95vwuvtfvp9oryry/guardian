package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Material;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.loot.LootTables;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DungeonFeature extends Feature<DefaultFeatureConfig> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final EntityType<?>[] MOB_SPAWNER_ENTITIES = new EntityType[]{EntityType.SKELETON, EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SPIDER};
    private static final BlockState AIR = Blocks.CAVE_AIR.getDefaultState();

    public DungeonFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> function) {
        super(function);
    }

    public boolean generate(
        ServerWorldAccess serverWorldAccess,
        StructureAccessor structureAccessor,
        ChunkGenerator chunkGenerator,
        Random random,
        BlockPos blockPos,
        DefaultFeatureConfig defaultFeatureConfig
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
                    Material material = serverWorldAccess.getBlockState(blockPos2).getMaterial();
                    boolean bl = material.isSolid();
                    if (t == -1 && !bl) {
                        return false;
                    }

                    if (t == 4 && !bl) {
                        return false;
                    }

                    if ((s == k || s == l || u == p || u == q) && t == 0 && serverWorldAccess.isAir(blockPos2) && serverWorldAccess.isAir(blockPos2.up())) {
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
                            if (!serverWorldAccess.getBlockState(blockPos3).isOf(Blocks.CHEST)) {
                                serverWorldAccess.setBlockState(blockPos3, AIR, 2);
                            }
                        } else if (blockPos3.getY() >= 0 && !serverWorldAccess.getBlockState(blockPos3.down()).getMaterial().isSolid()) {
                            serverWorldAccess.setBlockState(blockPos3, AIR, 2);
                        } else if (serverWorldAccess.getBlockState(blockPos3).getMaterial().isSolid()
                            && !serverWorldAccess.getBlockState(blockPos3).isOf(Blocks.CHEST)) {
                            if (w == -1 && random.nextInt(4) != 0) {
                                serverWorldAccess.setBlockState(blockPos3, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2);
                            } else {
                                serverWorldAccess.setBlockState(blockPos3, Blocks.COBBLESTONE.getDefaultState(), 2);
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
                    if (serverWorldAccess.isAir(blockPos4)) {
                        int db = 0;

                        for (Direction direction : Direction.Type.HORIZONTAL) {
                            if (serverWorldAccess.getBlockState(blockPos4.offset(direction)).getMaterial().isSolid()) {
                                db++;
                            }
                        }

                        if (db == 1) {
                            serverWorldAccess.setBlockState(
                                blockPos4, StructurePiece.method_14916(serverWorldAccess, blockPos4, Blocks.CHEST.getDefaultState()), 2
                            );
                            LootableContainerBlockEntity.setLootTable(serverWorldAccess, random, blockPos4, LootTables.SIMPLE_DUNGEON_CHEST);
                            break;
                        }
                    }
                }
            }

            serverWorldAccess.setBlockState(blockPos, Blocks.SPAWNER.getDefaultState(), 2);
            BlockEntity blockEntity = serverWorldAccess.getBlockEntity(blockPos);
            if (blockEntity instanceof MobSpawnerBlockEntity) {
                ((MobSpawnerBlockEntity)blockEntity).getLogic().setEntityId(this.getMobSpawnerEntity(random));
            } else {
                LOGGER.error("Failed to fetch mob spawner entity at ({}, {}, {})", blockPos.getX(), blockPos.getY(), blockPos.getZ());
            }

            return true;
        } else {
            return false;
        }
    }

    private EntityType<?> getMobSpawnerEntity(Random random) {
        return Util.getRandom(MOB_SPAWNER_ENTITIES, random);
    }
}

