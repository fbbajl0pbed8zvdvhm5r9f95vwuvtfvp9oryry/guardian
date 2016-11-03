package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.chunk.OverworldChunkGenerator;

public class MansionStructure extends StructureFeature {
    private final int f_06025703 = 80;
    private final int f_32293287 = 20;
    public static final List<Biome> VALID_BIOMES = Arrays.asList(Biomes.ROOFED_FOREST, Biomes.MUTATED_ROOFED_FOREST);
    private final OverworldChunkGenerator generator;

    public MansionStructure(OverworldChunkGenerator overworldChunkGenerator) {
        this.generator = overworldChunkGenerator;
    }

    @Override
    public String getName() {
        return "Mansion";
    }

    @Override
    protected boolean isFeatureChunk(int i, int j) {
        int k = i;
        int l = j;
        if (k < 0) {
            k -= 79;
        }

        if (l < 0) {
            l -= 79;
        }

        int m = k / 80;
        int n = l / 80;
        Random random = this.world.setRandomSeed(m, n, 10387319);
        m *= 80;
        n *= 80;
        m += (random.nextInt(60) + random.nextInt(60)) / 2;
        n += (random.nextInt(60) + random.nextInt(60)) / 2;
        if (i == m && j == n) {
            boolean bl = this.world.getBiomeSource().isBiomeWithin(i * 16 + 8, j * 16 + 8, 32, VALID_BIOMES);
            if (bl) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockPos findNearestPosition(World world, BlockPos blockPos, boolean bl) {
        this.world = world;
        BiomeSource biomeSource = world.getBiomeSource();
        return biomeSource.isFixed() && biomeSource.getFixedBiome() != Biomes.ROOFED_FOREST
            ? null
            : findNearestPosition(world, this, blockPos, 80, 20, 10387319, true, 100, bl);
    }

    @Override
    protected StructureStart createStructure(int i, int j) {
        return new MansionStructure.Start(this.world, this.generator, this.random, i, j);
    }

    public static class Start extends StructureStart {
        private boolean valid;

        public Start() {
        }

        public Start(World world, OverworldChunkGenerator overworldChunkGenerator, Random random, int i, int j) {
            super(i, j);
            this.generatePieces(world, overworldChunkGenerator, random, i, j);
        }

        private void generatePieces(World world, OverworldChunkGenerator overworldChunkGenerator, Random random, int i, int j) {
            BlockRotation blockRotation = BlockRotation.values()[random.nextInt(BlockRotation.values().length)];
            BlockStateStorage blockStateStorage = new BlockStateStorage();
            overworldChunkGenerator.buildTerrain(i, j, blockStateStorage);
            int k = 5;
            int l = 5;
            if (blockRotation == BlockRotation.CLOCKWISE_90) {
                k = -5;
            } else if (blockRotation == BlockRotation.CLOCKWISE_180) {
                k = -5;
                l = -5;
            } else if (blockRotation == BlockRotation.COUNTERCLOCKWISE_90) {
                l = -5;
            }

            int m = blockStateStorage.getTop(7, 7);
            int n = blockStateStorage.getTop(7, 7 + l);
            int o = blockStateStorage.getTop(7 + k, 7);
            int p = blockStateStorage.getTop(7 + k, 7 + l);
            int q = Math.min(Math.min(m, n), Math.min(o, p));
            if (q < 60) {
                this.valid = false;
            } else {
                BlockPos blockPos = new BlockPos(i * 16 + 8, q + 1, j * 16 + 8);
                List<MansionPieces.MansionPiece> list = Lists.newLinkedList();
                MansionPieces.generateMansion(world.getStorage().getStructureManager(), blockPos, blockRotation, list, random);
                this.pieces.addAll(list);
                this.findBounds();
                this.valid = true;
            }
        }

        @Override
        public void postProcess(World world, Random random, StructureBox structureBox) {
            super.postProcess(world, random, structureBox);
            int i = this.bounds.minY;

            for (int j = structureBox.minX; j <= structureBox.maxX; j++) {
                for (int k = structureBox.minZ; k <= structureBox.maxZ; k++) {
                    BlockPos blockPos = new BlockPos(j, i, k);
                    if (!world.isAir(blockPos) && this.bounds.contains(blockPos)) {
                        boolean bl = false;

                        for (StructurePiece structurePiece : this.pieces) {
                            if (structurePiece.bounds.contains(blockPos)) {
                                bl = true;
                                break;
                            }
                        }

                        if (bl) {
                            for (int l = i - 1; l > 1; l--) {
                                BlockPos blockPos2 = new BlockPos(j, l, k);
                                if (!world.isAir(blockPos2) && !world.getBlockState(blockPos2).getMaterial().isLiquid()) {
                                    break;
                                }

                                world.setBlockState(blockPos2, Blocks.COBBLESTONE.defaultState(), 2);
                            }
                        }
                    }
                }
            }
        }

        @Override
        public boolean isValid() {
            return this.valid;
        }
    }
}

