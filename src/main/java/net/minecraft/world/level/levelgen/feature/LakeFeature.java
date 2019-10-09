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
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

    public LakeFeature(Function<Dynamic<?>, ? extends BlockStateConfiguration> function) {
        super(function);
    }

    public boolean place(
        LevelAccessor levelAccessor,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        BlockStateConfiguration blockStateConfiguration
    ) {
        while (blockPos.getY() > 5 && levelAccessor.isEmptyBlock(blockPos)) {
            blockPos = blockPos.below();
        }

        if (blockPos.getY() <= 4) {
            return false;
        }

        blockPos = blockPos.below(4);
        ChunkPos chunkPos = new ChunkPos(blockPos);
        if (!levelAccessor.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_REFERENCES)
            .getReferencesForFeature(Feature.VILLAGE.getFeatureName())
            .isEmpty()) {
            return false;
        }

        boolean[] bls = new boolean[2048];
        int i = random.nextInt(4) + 4;

        for (int j = 0; j < i; j++) {
            double d = random.nextDouble() * 6.0 + 3.0;
            double e = random.nextDouble() * 4.0 + 2.0;
            double f = random.nextDouble() * 6.0 + 3.0;
            double g = random.nextDouble() * (16.0 - d - 2.0) + 1.0 + d / 2.0;
            double h = random.nextDouble() * (8.0 - e - 4.0) + 2.0 + e / 2.0;
            double k = random.nextDouble() * (16.0 - f - 2.0) + 1.0 + f / 2.0;

            for (int l = 1; l < 15; l++) {
                for (int m = 1; m < 15; m++) {
                    for (int n = 1; n < 7; n++) {
                        double o = (l - g) / (d / 2.0);
                        double p = (n - h) / (e / 2.0);
                        double q = (m - k) / (f / 2.0);
                        double r = o * o + p * p + q * q;
                        if (r < 1.0) {
                            bls[(l * 16 + m) * 8 + n] = true;
                        }
                    }
                }
            }
        }

        for (int s = 0; s < 16; s++) {
            for (int t = 0; t < 16; t++) {
                for (int u = 0; u < 8; u++) {
                    boolean bl = !bls[(s * 16 + t) * 8 + u]
                        && (
                            s < 15 && bls[((s + 1) * 16 + t) * 8 + u]
                                || s > 0 && bls[((s - 1) * 16 + t) * 8 + u]
                                || t < 15 && bls[(s * 16 + t + 1) * 8 + u]
                                || t > 0 && bls[(s * 16 + (t - 1)) * 8 + u]
                                || u < 7 && bls[(s * 16 + t) * 8 + u + 1]
                                || u > 0 && bls[(s * 16 + t) * 8 + (u - 1)]
                        );
                    if (bl) {
                        Material material = levelAccessor.getBlockState(blockPos.offset(s, u, t)).getMaterial();
                        if (u >= 4 && material.isLiquid()) {
                            return false;
                        }

                        if (u < 4 && !material.isSolid() && levelAccessor.getBlockState(blockPos.offset(s, u, t)) != blockStateConfiguration.state) {
                            return false;
                        }
                    }
                }
            }
        }

        for (int v = 0; v < 16; v++) {
            for (int w = 0; w < 16; w++) {
                for (int x = 0; x < 8; x++) {
                    if (bls[(v * 16 + w) * 8 + x]) {
                        levelAccessor.setBlock(blockPos.offset(v, x, w), x >= 4 ? AIR : blockStateConfiguration.state, 2);
                    }
                }
            }
        }

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int ab = 4; ab < 8; ab++) {
                    if (bls[(y * 16 + z) * 8 + ab]) {
                        BlockPos blockPos2 = blockPos.offset(y, ab - 1, z);
                        if (isDirt(levelAccessor.getBlockState(blockPos2).getBlock())
                            && levelAccessor.getBrightness(LightLayer.SKY, blockPos.offset(y, ab, z)) > 0) {
                            Biome biome = levelAccessor.getBiome(blockPos2);
                            if (biome.getSurfaceBuilderConfig().getTopMaterial().getBlock() == Blocks.MYCELIUM) {
                                levelAccessor.setBlock(blockPos2, Blocks.MYCELIUM.defaultBlockState(), 2);
                            } else {
                                levelAccessor.setBlock(blockPos2, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                            }
                        }
                    }
                }
            }
        }

        if (blockStateConfiguration.state.getMaterial() == Material.LAVA) {
            for (int bb = 0; bb < 16; bb++) {
                for (int cb = 0; cb < 16; cb++) {
                    for (int db = 0; db < 8; db++) {
                        boolean bl2 = !bls[(bb * 16 + cb) * 8 + db]
                            && (
                                bb < 15 && bls[((bb + 1) * 16 + cb) * 8 + db]
                                    || bb > 0 && bls[((bb - 1) * 16 + cb) * 8 + db]
                                    || cb < 15 && bls[(bb * 16 + cb + 1) * 8 + db]
                                    || cb > 0 && bls[(bb * 16 + (cb - 1)) * 8 + db]
                                    || db < 7 && bls[(bb * 16 + cb) * 8 + db + 1]
                                    || db > 0 && bls[(bb * 16 + cb) * 8 + (db - 1)]
                            );
                        if (bl2 && (db < 4 || random.nextInt(2) != 0) && levelAccessor.getBlockState(blockPos.offset(bb, db, cb)).getMaterial().isSolid()) {
                            levelAccessor.setBlock(blockPos.offset(bb, db, cb), Blocks.STONE.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }

        if (blockStateConfiguration.state.getMaterial() == Material.WATER) {
            for (int eb = 0; eb < 16; eb++) {
                for (int fb = 0; fb < 16; fb++) {
                    int gb = 4;
                    BlockPos blockPos3 = blockPos.offset(eb, 4, fb);
                    if (levelAccessor.getBiome(blockPos3).shouldFreeze(levelAccessor, blockPos3, false)) {
                        levelAccessor.setBlock(blockPos3, Blocks.ICE.defaultBlockState(), 2);
                    }
                }
            }
        }

        return true;
    }
}

