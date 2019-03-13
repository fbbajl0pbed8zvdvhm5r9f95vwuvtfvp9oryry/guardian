package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.LightType;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class LakeFeature extends Feature<LakeConfiguration> {
    private static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultState();

    public LakeFeature(Function<Dynamic<?>, ? extends LakeConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        LakeConfiguration lakeConfiguration
    ) {
        while (blockPos.getY() > 5 && worldAccess.isAir(blockPos)) {
            blockPos = blockPos.down();
        }

        if (blockPos.getY() <= 4) {
            return false;
        }

        blockPos = blockPos.down(4);
        ChunkPos chunkPos = new ChunkPos(blockPos);
        if (!worldAccess.m_55663379(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_REFERENCES).getStructureReferences(Feature.VILLAGE.getName()).isEmpty()) {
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
                        Material material = worldAccess.getBlockState(blockPos.add(s, u, t)).getMaterial();
                        if (u >= 4 && material.isLiquid()) {
                            return false;
                        }

                        if (u < 4 && !material.isSolid() && worldAccess.getBlockState(blockPos.add(s, u, t)) != lakeConfiguration.liquid) {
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
                        worldAccess.setBlockState(blockPos.add(v, x, w), x >= 4 ? CAVE_AIR : lakeConfiguration.liquid, 2);
                    }
                }
            }
        }

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int ab = 4; ab < 8; ab++) {
                    if (bls[(y * 16 + z) * 8 + ab]) {
                        BlockPos blockPos2 = blockPos.add(y, ab - 1, z);
                        if (Block.isDirt(worldAccess.getBlockState(blockPos2).getBlock()) && worldAccess.getLight(LightType.SKY, blockPos.add(y, ab, z)) > 0) {
                            Biome biome = worldAccess.getBiome(blockPos2);
                            if (biome.getSurfaceBuilderConfig().getTopMaterial().getBlock() == Blocks.MYCELIUM) {
                                worldAccess.setBlockState(blockPos2, Blocks.MYCELIUM.defaultState(), 2);
                            } else {
                                worldAccess.setBlockState(blockPos2, Blocks.GRASS_BLOCK.defaultState(), 2);
                            }
                        }
                    }
                }
            }
        }

        if (lakeConfiguration.liquid.getMaterial() == Material.LAVA) {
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
                        if (bl2 && (db < 4 || random.nextInt(2) != 0) && worldAccess.getBlockState(blockPos.add(bb, db, cb)).getMaterial().isSolid()) {
                            worldAccess.setBlockState(blockPos.add(bb, db, cb), Blocks.STONE.defaultState(), 2);
                        }
                    }
                }
            }
        }

        if (lakeConfiguration.liquid.getMaterial() == Material.WATER) {
            for (int eb = 0; eb < 16; eb++) {
                for (int fb = 0; fb < 16; fb++) {
                    int gb = 4;
                    BlockPos blockPos3 = blockPos.add(eb, 4, fb);
                    if (worldAccess.getBiome(blockPos3).isFreezing(worldAccess, blockPos3, false)) {
                        worldAccess.setBlockState(blockPos3, Blocks.ICE.defaultState(), 2);
                    }
                }
            }
        }

        return true;
    }
}

