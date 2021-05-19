package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.BlockSource;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class LakeFeature extends Feature<SingleStateFeatureConfig> {
    private static final BlockState CAVE_AIR = Blocks.CAVE_AIR.getDefaultState();

    public LakeFeature(Codec<SingleStateFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<SingleStateFeatureConfig> context) {
        BlockPos blockPos = context.getOrigin();
        StructureWorldAccess structureWorldAccess = context.getWorld();
        Random random = context.getRandom();
        SingleStateFeatureConfig singleStateFeatureConfig = context.getConfig();

        while (blockPos.getY() > structureWorldAccess.getBottomY() + 5 && structureWorldAccess.isAir(blockPos)) {
            blockPos = blockPos.down();
        }

        if (blockPos.getY() <= structureWorldAccess.getBottomY() + 4) {
            return false;
        }

        blockPos = blockPos.down(4);
        if (structureWorldAccess.getStructures(ChunkSectionPos.from(blockPos), StructureFeature.VILLAGE).findAny().isPresent()) {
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
                        Material material = structureWorldAccess.getBlockState(blockPos.add(s, u, t)).getMaterial();
                        if (u >= 4 && material.isLiquid()) {
                            return false;
                        }

                        if (u < 4 && !material.isSolid() && structureWorldAccess.getBlockState(blockPos.add(s, u, t)) != singleStateFeatureConfig.state) {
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
                        BlockPos blockPos2 = blockPos.add(v, x, w);
                        boolean bl2 = x >= 4;
                        structureWorldAccess.setBlockState(blockPos2, bl2 ? CAVE_AIR : singleStateFeatureConfig.state, Block.NOTIFY_LISTENERS);
                        if (bl2) {
                            structureWorldAccess.getBlockTickScheduler().schedule(blockPos2, CAVE_AIR.getBlock(), 0);
                            BlockPos blockPos3 = blockPos2.up();
                            this.method_37001(structureWorldAccess, blockPos3, structureWorldAccess.getBlockState(blockPos3));
                        }
                    }
                }
            }
        }

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int ab = 4; ab < 8; ab++) {
                    if (bls[(y * 16 + z) * 8 + ab]) {
                        BlockPos blockPos4 = blockPos.add(y, ab - 1, z);
                        if (isSoil(structureWorldAccess.getBlockState(blockPos4))
                            && structureWorldAccess.getLightLevel(LightType.SKY, blockPos.add(y, ab, z)) > 0) {
                            Biome biome = structureWorldAccess.getBiome(blockPos4);
                            if (biome.getGenerationSettings().getSurfaceConfig().getTopMaterial().isOf(Blocks.MYCELIUM)) {
                                structureWorldAccess.setBlockState(blockPos4, Blocks.MYCELIUM.getDefaultState(), Block.NOTIFY_LISTENERS);
                            } else {
                                structureWorldAccess.setBlockState(blockPos4, Blocks.GRASS_BLOCK.getDefaultState(), Block.NOTIFY_LISTENERS);
                            }
                        }
                    }
                }
            }
        }

        if (singleStateFeatureConfig.state.getMaterial() == Material.LAVA) {
            BlockSource blockSource = context.getGenerator().getBlockSource();

            for (int bb = 0; bb < 16; bb++) {
                for (int cb = 0; cb < 16; cb++) {
                    for (int db = 0; db < 8; db++) {
                        boolean bl3 = !bls[(bb * 16 + cb) * 8 + db]
                            && (
                                bb < 15 && bls[((bb + 1) * 16 + cb) * 8 + db]
                                    || bb > 0 && bls[((bb - 1) * 16 + cb) * 8 + db]
                                    || cb < 15 && bls[(bb * 16 + cb + 1) * 8 + db]
                                    || cb > 0 && bls[(bb * 16 + (cb - 1)) * 8 + db]
                                    || db < 7 && bls[(bb * 16 + cb) * 8 + db + 1]
                                    || db > 0 && bls[(bb * 16 + cb) * 8 + (db - 1)]
                            );
                        if (bl3 && (db < 4 || random.nextInt(2) != 0) && structureWorldAccess.getBlockState(blockPos.add(bb, db, cb)).getMaterial().isSolid()) {
                            BlockPos blockPos5 = blockPos.add(bb, db, cb);
                            structureWorldAccess.setBlockState(blockPos5, blockSource.get(blockPos5), Block.NOTIFY_LISTENERS);
                            BlockPos blockPos6 = blockPos5.up();
                            this.method_37001(structureWorldAccess, blockPos6, structureWorldAccess.getBlockState(blockPos6));
                        }
                    }
                }
            }
        }

        if (singleStateFeatureConfig.state.getMaterial() == Material.WATER) {
            for (int eb = 0; eb < 16; eb++) {
                for (int fb = 0; fb < 16; fb++) {
                    int gb = 4;
                    BlockPos blockPos7 = blockPos.add(eb, 4, fb);
                    if (structureWorldAccess.getBiome(blockPos7).canSetIce(structureWorldAccess, blockPos7, false)) {
                        structureWorldAccess.setBlockState(blockPos7, Blocks.ICE.getDefaultState(), Block.NOTIFY_LISTENERS);
                    }
                }
            }
        }

        return true;
    }

    private void method_37001(StructureWorldAccess structureWorldAccess, BlockPos blockPos, BlockState blockState) {
        if (!blockState.isAir()) {
            structureWorldAccess.getBlockTickScheduler().schedule(blockPos, blockState.getBlock(), 0);
        }
    }
}

