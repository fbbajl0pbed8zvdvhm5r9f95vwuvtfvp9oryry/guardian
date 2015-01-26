package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.CustomizedWorldProperties;
import net.minecraft.world.gen.feature.CactusFeature;
import net.minecraft.world.gen.feature.ClayFeature;
import net.minecraft.world.gen.feature.DeadbushFeature;
import net.minecraft.world.gen.feature.DiskFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerPatchFeature;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.HugeMushroomFeature;
import net.minecraft.world.gen.feature.LilyPadFeature;
import net.minecraft.world.gen.feature.MushroomFeature;
import net.minecraft.world.gen.feature.OreFeature;
import net.minecraft.world.gen.feature.PumpkinFeature;
import net.minecraft.world.gen.feature.SpringFeature;
import net.minecraft.world.gen.feature.SugarcaneFeature;

public class BiomeDecorator {
    protected World world;
    protected Random random;
    protected BlockPos startPos;
    protected CustomizedWorldProperties worldProperties;
    protected Feature clayFeature = new ClayFeature(4);
    protected Feature sandDiskFeature = new DiskFeature(Blocks.SAND, 7);
    protected Feature gravelDiskFeature = new DiskFeature(Blocks.GRAVEL, 6);
    protected Feature dirtFeature;
    protected Feature gravelFeature;
    protected Feature graniteFeature;
    protected Feature dioriteFeature;
    protected Feature andesiteFeature;
    protected Feature coalOreFeature;
    protected Feature ironOreFeature;
    protected Feature goldOreFeature;
    protected Feature redstoneOreFeature;
    protected Feature diamondOreFeature;
    protected Feature lapisOreFeature;
    protected FlowerPatchFeature dandelionFeature = new FlowerPatchFeature(Blocks.YELLOW_FLOWER, FlowerBlock.FlowerType.DANDELION);
    protected Feature brownMushroomFeature = new MushroomFeature(Blocks.BROWN_MUSHROOM);
    protected Feature redMushroomFeature = new MushroomFeature(Blocks.RED_MUSHROOM);
    protected Feature hugeMushroomFeature = new HugeMushroomFeature();
    protected Feature sugarcaneFeature = new SugarcaneFeature();
    protected Feature cactusFeature = new CactusFeature();
    protected Feature lilyPadFeature = new LilyPadFeature();
    protected int lilyPadsPerChunk;
    protected int treesPerChunk;
    protected int flowersPerChunk = 2;
    protected int grassPerChunk = 1;
    protected int deadBushesPerChunk;
    protected int mushroomsPerChunk;
    protected int sugarcanePerChunk;
    protected int cactusPerChunk;
    protected int gravelDisksPerChunk = 1;
    protected int sandDisksPerChunk = 3;
    protected int clayPerChunk = 1;
    protected int hugeMushroomsPerChunk;
    public boolean generateLakes = true;

    public void decorate(World world, Random random, Biome biome, BlockPos pos) {
        if (this.world != null) {
            throw new RuntimeException("Already decorating");
        }

        this.world = world;
        String string = world.getLevelProperties().getGeneratorOptions();
        if (string != null) {
            this.worldProperties = CustomizedWorldProperties.Builder.fromJson(string).build();
        } else {
            this.worldProperties = CustomizedWorldProperties.Builder.fromJson("").build();
        }

        this.random = random;
        this.startPos = pos;
        this.dirtFeature = new OreFeature(Blocks.DIRT.getDefaultState(), this.worldProperties.dirtSize);
        this.gravelFeature = new OreFeature(Blocks.GRAVEL.getDefaultState(), this.worldProperties.gravelSize);
        this.graniteFeature = new OreFeature(
            Blocks.STONE.getDefaultState().with(StoneBlock.VARIANT, StoneBlock.StoneType.GRANITE), this.worldProperties.graniteSize
        );
        this.dioriteFeature = new OreFeature(
            Blocks.STONE.getDefaultState().with(StoneBlock.VARIANT, StoneBlock.StoneType.DIORITE), this.worldProperties.dioriteSize
        );
        this.andesiteFeature = new OreFeature(
            Blocks.STONE.getDefaultState().with(StoneBlock.VARIANT, StoneBlock.StoneType.ANDESITE), this.worldProperties.andesiteSize
        );
        this.coalOreFeature = new OreFeature(Blocks.COAL_ORE.getDefaultState(), this.worldProperties.coalSize);
        this.ironOreFeature = new OreFeature(Blocks.IRON_ORE.getDefaultState(), this.worldProperties.ironSize);
        this.goldOreFeature = new OreFeature(Blocks.GOLD_ORE.getDefaultState(), this.worldProperties.goldSize);
        this.redstoneOreFeature = new OreFeature(Blocks.REDSTONE_ORE.getDefaultState(), this.worldProperties.redstoneSize);
        this.diamondOreFeature = new OreFeature(Blocks.DIAMOND_ORE.getDefaultState(), this.worldProperties.diamondSize);
        this.lapisOreFeature = new OreFeature(Blocks.LAPIS_LAZULI_ORE.getDefaultState(), this.worldProperties.lapisSize);
        this.generate(biome);
        this.world = null;
        this.random = null;
    }

    protected void generate(Biome biome) {
        this.generateOres();

        for (int i = 0; i < this.sandDisksPerChunk; i++) {
            int j = this.random.nextInt(16) + 8;
            int k = this.random.nextInt(16) + 8;
            this.sandDiskFeature.generate(this.world, this.random, this.world.getTopPosition(this.startPos.add(j, 0, k)));
        }

        for (int l = 0; l < this.clayPerChunk; l++) {
            int m = this.random.nextInt(16) + 8;
            int n = this.random.nextInt(16) + 8;
            this.clayFeature.generate(this.world, this.random, this.world.getTopPosition(this.startPos.add(m, 0, n)));
        }

        for (int o = 0; o < this.gravelDisksPerChunk; o++) {
            int p = this.random.nextInt(16) + 8;
            int q = this.random.nextInt(16) + 8;
            this.gravelDiskFeature.generate(this.world, this.random, this.world.getTopPosition(this.startPos.add(p, 0, q)));
        }

        int r = this.treesPerChunk;
        if (this.random.nextInt(10) == 0) {
            r++;
        }

        for (int s = 0; s < r; s++) {
            int t = this.random.nextInt(16) + 8;
            int u = this.random.nextInt(16) + 8;
            FoliageFeature foliageFeature = biome.method_3822(this.random);
            foliageFeature.setLeafRadius();
            BlockPos blockPos = this.world.getHighestBlock(this.startPos.add(t, 0, u));
            if (foliageFeature.generate(this.world, this.random, blockPos)) {
                foliageFeature.generateSurroundingFeatures(this.world, this.random, blockPos);
            }
        }

        for (int v = 0; v < this.hugeMushroomsPerChunk; v++) {
            int w = this.random.nextInt(16) + 8;
            int x = this.random.nextInt(16) + 8;
            this.hugeMushroomFeature.generate(this.world, this.random, this.world.getHighestBlock(this.startPos.add(w, 0, x)));
        }

        for (int y = 0; y < this.flowersPerChunk; y++) {
            int z = this.random.nextInt(16) + 8;
            int ab = this.random.nextInt(16) + 8;
            int bb = this.world.getHighestBlock(this.startPos.add(z, 0, ab)).getY() + 32;
            if (bb > 0) {
                int cb = this.random.nextInt(bb);
                BlockPos blockPos2 = this.startPos.add(z, cb, ab);
                FlowerBlock.FlowerType flowerType = biome.pickFlower(this.random, blockPos2);
                FlowerBlock flowerBlock = flowerType.getColor().getBlock();
                if (flowerBlock.getMaterial() != Material.AIR) {
                    this.dandelionFeature.setFlowers(flowerBlock, flowerType);
                    this.dandelionFeature.generate(this.world, this.random, blockPos2);
                }
            }
        }

        for (int db = 0; db < this.grassPerChunk; db++) {
            int eb = this.random.nextInt(16) + 8;
            int fb = this.random.nextInt(16) + 8;
            int gb = this.world.getHighestBlock(this.startPos.add(eb, 0, fb)).getY() * 2;
            if (gb > 0) {
                int hb = this.random.nextInt(gb);
                biome.method_3828(this.random).generate(this.world, this.random, this.startPos.add(eb, hb, fb));
            }
        }

        for (int ib = 0; ib < this.deadBushesPerChunk; ib++) {
            int jb = this.random.nextInt(16) + 8;
            int kb = this.random.nextInt(16) + 8;
            int lb = this.world.getHighestBlock(this.startPos.add(jb, 0, kb)).getY() * 2;
            if (lb > 0) {
                int mb = this.random.nextInt(lb);
                new DeadbushFeature().generate(this.world, this.random, this.startPos.add(jb, mb, kb));
            }
        }

        for (int nb = 0; nb < this.lilyPadsPerChunk; nb++) {
            int ob = this.random.nextInt(16) + 8;
            int pb = this.random.nextInt(16) + 8;
            int qb = this.world.getHighestBlock(this.startPos.add(ob, 0, pb)).getY() * 2;
            if (qb > 0) {
                int rb = this.random.nextInt(qb);
                BlockPos blockPos3 = this.startPos.add(ob, rb, pb);

                while (blockPos3.getY() > 0) {
                    BlockPos blockPos4 = blockPos3.down();
                    if (!this.world.isAir(blockPos4)) {
                        break;
                    }

                    blockPos3 = blockPos4;
                }

                this.lilyPadFeature.generate(this.world, this.random, blockPos3);
            }
        }

        for (int sb = 0; sb < this.mushroomsPerChunk; sb++) {
            if (this.random.nextInt(4) == 0) {
                int tb = this.random.nextInt(16) + 8;
                int ub = this.random.nextInt(16) + 8;
                BlockPos blockPos5 = this.world.getHighestBlock(this.startPos.add(tb, 0, ub));
                this.brownMushroomFeature.generate(this.world, this.random, blockPos5);
            }

            if (this.random.nextInt(8) == 0) {
                int vb = this.random.nextInt(16) + 8;
                int wb = this.random.nextInt(16) + 8;
                int xb = this.world.getHighestBlock(this.startPos.add(vb, 0, wb)).getY() * 2;
                if (xb > 0) {
                    int yb = this.random.nextInt(xb);
                    BlockPos blockPos6 = this.startPos.add(vb, yb, wb);
                    this.redMushroomFeature.generate(this.world, this.random, blockPos6);
                }
            }
        }

        if (this.random.nextInt(4) == 0) {
            int zb = this.random.nextInt(16) + 8;
            int ac = this.random.nextInt(16) + 8;
            int bc = this.world.getHighestBlock(this.startPos.add(zb, 0, ac)).getY() * 2;
            if (bc > 0) {
                int cc = this.random.nextInt(bc);
                this.brownMushroomFeature.generate(this.world, this.random, this.startPos.add(zb, cc, ac));
            }
        }

        if (this.random.nextInt(8) == 0) {
            int dc = this.random.nextInt(16) + 8;
            int ec = this.random.nextInt(16) + 8;
            int fc = this.world.getHighestBlock(this.startPos.add(dc, 0, ec)).getY() * 2;
            if (fc > 0) {
                int gc = this.random.nextInt(fc);
                this.redMushroomFeature.generate(this.world, this.random, this.startPos.add(dc, gc, ec));
            }
        }

        for (int hc = 0; hc < this.sugarcanePerChunk; hc++) {
            int ic = this.random.nextInt(16) + 8;
            int jc = this.random.nextInt(16) + 8;
            int kc = this.world.getHighestBlock(this.startPos.add(ic, 0, jc)).getY() * 2;
            if (kc > 0) {
                int lc = this.random.nextInt(kc);
                this.sugarcaneFeature.generate(this.world, this.random, this.startPos.add(ic, lc, jc));
            }
        }

        for (int mc = 0; mc < 10; mc++) {
            int nc = this.random.nextInt(16) + 8;
            int oc = this.random.nextInt(16) + 8;
            int pc = this.world.getHighestBlock(this.startPos.add(nc, 0, oc)).getY() * 2;
            if (pc > 0) {
                int qc = this.random.nextInt(pc);
                this.sugarcaneFeature.generate(this.world, this.random, this.startPos.add(nc, qc, oc));
            }
        }

        if (this.random.nextInt(32) == 0) {
            int rc = this.random.nextInt(16) + 8;
            int sc = this.random.nextInt(16) + 8;
            int tc = this.world.getHighestBlock(this.startPos.add(rc, 0, sc)).getY() * 2;
            if (tc > 0) {
                int uc = this.random.nextInt(tc);
                new PumpkinFeature().generate(this.world, this.random, this.startPos.add(rc, uc, sc));
            }
        }

        for (int vc = 0; vc < this.cactusPerChunk; vc++) {
            int wc = this.random.nextInt(16) + 8;
            int xc = this.random.nextInt(16) + 8;
            int yc = this.world.getHighestBlock(this.startPos.add(wc, 0, xc)).getY() * 2;
            if (yc > 0) {
                int zc = this.random.nextInt(yc);
                this.cactusFeature.generate(this.world, this.random, this.startPos.add(wc, zc, xc));
            }
        }

        if (this.generateLakes) {
            for (int ad = 0; ad < 50; ad++) {
                int bd = this.random.nextInt(16) + 8;
                int cd = this.random.nextInt(16) + 8;
                int dd = this.random.nextInt(248) + 8;
                if (dd > 0) {
                    int ed = this.random.nextInt(dd);
                    BlockPos blockPos7 = this.startPos.add(bd, ed, cd);
                    new SpringFeature(Blocks.FLOWING_WATER).generate(this.world, this.random, blockPos7);
                }
            }

            for (int fd = 0; fd < 20; fd++) {
                int gd = this.random.nextInt(16) + 8;
                int hd = this.random.nextInt(16) + 8;
                int id = this.random.nextInt(this.random.nextInt(this.random.nextInt(240) + 8) + 8);
                BlockPos blockPos8 = this.startPos.add(gd, id, hd);
                new SpringFeature(Blocks.FLOWING_LAVA).generate(this.world, this.random, blockPos8);
            }
        }
    }

    protected void generateOre(int count, Feature feature, int minHeight, int maxHeight) {
        if (maxHeight < minHeight) {
            int i = minHeight;
            minHeight = maxHeight;
            maxHeight = i;
        } else if (maxHeight == minHeight) {
            if (minHeight < 255) {
                maxHeight++;
            } else {
                minHeight--;
            }
        }

        for (int j = 0; j < count; j++) {
            BlockPos blockPos = this.startPos.add(this.random.nextInt(16), this.random.nextInt(maxHeight - minHeight) + minHeight, this.random.nextInt(16));
            feature.generate(this.world, this.random, blockPos);
        }
    }

    protected void method_3850(int count, Feature feature, int minHeight, int maxHeight) {
        for (int i = 0; i < count; i++) {
            BlockPos blockPos = this.startPos
                .add(this.random.nextInt(16), this.random.nextInt(maxHeight) + this.random.nextInt(maxHeight) + minHeight - maxHeight, this.random.nextInt(16));
            feature.generate(this.world, this.random, blockPos);
        }
    }

    protected void generateOres() {
        this.generateOre(this.worldProperties.dirtCount, this.dirtFeature, this.worldProperties.dirtMinHeight, this.worldProperties.dirtMaxHeight);
        this.generateOre(this.worldProperties.gravelCount, this.gravelFeature, this.worldProperties.gravelMinHeight, this.worldProperties.gravelMaxHeight);
        this.generateOre(this.worldProperties.dioriteCount, this.dioriteFeature, this.worldProperties.dioriteMinHeight, this.worldProperties.dioriteMaxHeight);
        this.generateOre(this.worldProperties.graniteCount, this.graniteFeature, this.worldProperties.graniteMinHeight, this.worldProperties.graniteMaxHeight);
        this.generateOre(
            this.worldProperties.andesiteCount, this.andesiteFeature, this.worldProperties.andesiteMinHeight, this.worldProperties.andesiteMaxHeight
        );
        this.generateOre(this.worldProperties.coalCount, this.coalOreFeature, this.worldProperties.coalMinHeight, this.worldProperties.coalMaxHeight);
        this.generateOre(this.worldProperties.ironCount, this.ironOreFeature, this.worldProperties.ironMinHeight, this.worldProperties.ironMaxHeight);
        this.generateOre(this.worldProperties.goldCount, this.goldOreFeature, this.worldProperties.goldMinHeight, this.worldProperties.goldMaxHeight);
        this.generateOre(
            this.worldProperties.redstoneCount, this.redstoneOreFeature, this.worldProperties.redstoneMinHeight, this.worldProperties.redstoneMaxHeight
        );
        this.generateOre(
            this.worldProperties.diamondCount, this.diamondOreFeature, this.worldProperties.diamondMinHeight, this.worldProperties.diamondMaxHeight
        );
        this.method_3850(this.worldProperties.lapisCount, this.lapisOreFeature, this.worldProperties.lapisCenterHeight, this.worldProperties.lapisSpread);
    }
}

