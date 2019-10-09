package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.material.Material;

public class LakeFeature extends Feature<BlockStateConfiguration> {
    private static final BlockState AIR;

    public LakeFeature(Function<Dynamic<?>, ? extends BlockStateConfiguration> function) {
        super(function);
    }

    public boolean place(LevelAccessor levelAccessor, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, BlockStateConfiguration blockStateConfiguration) {
        while(blockPos.getY() > 5 && levelAccessor.isEmptyBlock(blockPos)) {
            blockPos = blockPos.below();
        }

        if (blockPos.getY() <= 4) {
            return false;
        } else {
            blockPos = blockPos.below(4);
            ChunkPos chunkPos = new ChunkPos(blockPos);
            if (!levelAccessor.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_REFERENCES).getReferencesForFeature(Feature.VILLAGE.getFeatureName()).isEmpty()) {
                return false;
            } else {
                boolean[] bls = new boolean[2048];
                int i = random.nextInt(4) + 4;

                int bb;
                for(bb = 0; bb < i; ++bb) {
                    double d = random.nextDouble() * 6.0 + 3.0;
                    double e = random.nextDouble() * 4.0 + 2.0;
                    double f = random.nextDouble() * 6.0 + 3.0;
                    double g = random.nextDouble() * (16.0 - d - 2.0) + 1.0 + d / 2.0;
                    double h = random.nextDouble() * (8.0 - e - 4.0) + 2.0 + e / 2.0;
                    double k = random.nextDouble() * (16.0 - f - 2.0) + 1.0 + f / 2.0;

                    for(int l = 1; l < 15; ++l) {
                        for(int m = 1; m < 15; ++m) {
                            for(int n = 1; n < 7; ++n) {
                                double o = ((double)l - g) / (d / 2.0);
                                double p = ((double)n - h) / (e / 2.0);
                                double q = ((double)m - k) / (f / 2.0);
                                double r = o * o + p * p + q * q;
                                if (r < 1.0) {
                                    bls[(l * 16 + m) * 8 + n] = true;
                                }
                            }
                        }
                    }
                }

                int db;
                int cb;
                boolean bl2;
                for(bb = 0; bb < 16; ++bb) {
                    for(cb = 0; cb < 16; ++cb) {
                        for(db = 0; db < 8; ++db) {
                            bl2 = !bls[(bb * 16 + cb) * 8 + db] && (bb < 15 && bls[((bb + 1) * 16 + cb) * 8 + db] || bb > 0 && bls[((bb - 1) * 16 + cb) * 8 + db] || cb < 15 && bls[(bb * 16 + cb + 1) * 8 + db] || cb > 0 && bls[(bb * 16 + (cb - 1)) * 8 + db] || db < 7 && bls[(bb * 16 + cb) * 8 + db + 1] || db > 0 && bls[(bb * 16 + cb) * 8 + (db - 1)]);
                            if (bl2) {
                                Material material = levelAccessor.getBlockState(blockPos.offset(bb, db, cb)).getMaterial();
                                if (db >= 4 && material.isLiquid()) {
                                    return false;
                                }

                                if (db < 4 && !material.isSolid() && levelAccessor.getBlockState(blockPos.offset(bb, db, cb)) != blockStateConfiguration.state) {
                                    return false;
                                }
                            }
                        }
                    }
                }

                for(bb = 0; bb < 16; ++bb) {
                    for(cb = 0; cb < 16; ++cb) {
                        for(db = 0; db < 8; ++db) {
                            if (bls[(bb * 16 + cb) * 8 + db]) {
                                levelAccessor.setBlock(blockPos.offset(bb, db, cb), db >= 4 ? AIR : blockStateConfiguration.state, 2);
                            }
                        }
                    }
                }

                BlockPos blockPos3;
                for(bb = 0; bb < 16; ++bb) {
                    for(cb = 0; cb < 16; ++cb) {
                        for(db = 4; db < 8; ++db) {
                            if (bls[(bb * 16 + cb) * 8 + db]) {
                                blockPos3 = blockPos.offset(bb, db - 1, cb);
                                if (isDirt(levelAccessor.getBlockState(blockPos3).getBlock()) && levelAccessor.getBrightness(LightLayer.SKY, blockPos.offset(bb, db, cb)) > 0) {
                                    Biome biome = levelAccessor.getBiome(blockPos3);
                                    if (biome.getSurfaceBuilderConfig().getTopMaterial().getBlock() == Blocks.MYCELIUM) {
                                        levelAccessor.setBlock(blockPos3, Blocks.MYCELIUM.defaultBlockState(), 2);
                                    } else {
                                        levelAccessor.setBlock(blockPos3, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                                    }
                                }
                            }
                        }
                    }
                }

                if (blockStateConfiguration.state.getMaterial() == Material.LAVA) {
                    for(bb = 0; bb < 16; ++bb) {
                        for(cb = 0; cb < 16; ++cb) {
                            for(db = 0; db < 8; ++db) {
                                bl2 = !bls[(bb * 16 + cb) * 8 + db] && (bb < 15 && bls[((bb + 1) * 16 + cb) * 8 + db] || bb > 0 && bls[((bb - 1) * 16 + cb) * 8 + db] || cb < 15 && bls[(bb * 16 + cb + 1) * 8 + db] || cb > 0 && bls[(bb * 16 + (cb - 1)) * 8 + db] || db < 7 && bls[(bb * 16 + cb) * 8 + db + 1] || db > 0 && bls[(bb * 16 + cb) * 8 + (db - 1)]);
                                if (bl2 && (db < 4 || random.nextInt(2) != 0) && levelAccessor.getBlockState(blockPos.offset(bb, db, cb)).getMaterial().isSolid()) {
                                    levelAccessor.setBlock(blockPos.offset(bb, db, cb), Blocks.STONE.defaultBlockState(), 2);
                                }
                            }
                        }
                    }
                }

                if (blockStateConfiguration.state.getMaterial() == Material.WATER) {
                    for(bb = 0; bb < 16; ++bb) {
                        for(cb = 0; cb < 16; ++cb) {
                            int gb = true;
                            blockPos3 = blockPos.offset(bb, 4, cb);
                            if (levelAccessor.getBiome(blockPos3).shouldFreeze(levelAccessor, blockPos3, false)) {
                                levelAccessor.setBlock(blockPos3, Blocks.ICE.defaultBlockState(), 2);
                            }
                        }
                    }
                }

                return true;
            }
        }
    }

    static {
        AIR = Blocks.CAVE_AIR.defaultBlockState();
    }
}

