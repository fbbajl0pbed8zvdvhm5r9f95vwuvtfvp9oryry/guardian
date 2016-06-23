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
    protected boolean field_12461;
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
    protected float field_14821 = 0.1F;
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
        if (this.field_12461) {
            throw new RuntimeException("Already decorating");
        }

        this.worldProperties = CustomizedWorldProperties.Builder.fromJson(world.getLevelProperties().getGeneratorOptions()).build();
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
        this.method_11530(biome, world, random);
        this.field_12461 = false;
    }

    protected void method_11530(Biome biome, World world, Random random) {
        this.method_11528(world, random);

        for (int i = 0; i < this.sandDisksPerChunk; i++) {
            int j = random.nextInt(16) + 8;
            int k = random.nextInt(16) + 8;
            this.sandDiskFeature.generate(world, random, world.getTopPosition(this.startPos.add(j, 0, k)));
        }

        for (int l = 0; l < this.clayPerChunk; l++) {
            int m = random.nextInt(16) + 8;
            int n = random.nextInt(16) + 8;
            this.clayFeature.generate(world, random, world.getTopPosition(this.startPos.add(m, 0, n)));
        }

        for (int o = 0; o < this.gravelDisksPerChunk; o++) {
            int p = random.nextInt(16) + 8;
            int q = random.nextInt(16) + 8;
            this.gravelDiskFeature.generate(world, random, world.getTopPosition(this.startPos.add(p, 0, q)));
        }

        int r = this.treesPerChunk;
        if (random.nextFloat() < this.field_14821) {
            r++;
        }

        for (int s = 0; s < r; s++) {
            int t = random.nextInt(16) + 8;
            int u = random.nextInt(16) + 8;
            FoliageFeature foliageFeature = biome.method_3822(random);
            foliageFeature.setLeafRadius();
            BlockPos blockPos = world.getHighestBlock(this.startPos.add(t, 0, u));
            if (foliageFeature.generate(world, random, blockPos)) {
                foliageFeature.generateSurroundingFeatures(world, random, blockPos);
            }
        }

        for (int v = 0; v < this.hugeMushroomsPerChunk; v++) {
            int w = random.nextInt(16) + 8;
            int x = random.nextInt(16) + 8;
            this.hugeMushroomFeature.generate(world, random, world.getHighestBlock(this.startPos.add(w, 0, x)));
        }

        for (int y = 0; y < this.flowersPerChunk; y++) {
            int z = random.nextInt(16) + 8;
            int ab = random.nextInt(16) + 8;
            int bb = world.getHighestBlock(this.startPos.add(z, 0, ab)).getY() + 32;
            if (bb > 0) {
                int cb = random.nextInt(bb);
                BlockPos blockPos2 = this.startPos.add(z, cb, ab);
                FlowerBlock.FlowerType flowerType = biome.pickFlower(random, blockPos2);
                FlowerBlock flowerBlock = flowerType.getColor().getBlock();
                if (flowerBlock.getDefaultState().getMaterial() != Material.AIR) {
                    this.dandelionFeature.setFlowers(flowerBlock, flowerType);
                    this.dandelionFeature.generate(world, random, blockPos2);
                }
            }
        }

        for (int db = 0; db < this.grassPerChunk; db++) {
            int eb = random.nextInt(16) + 8;
            int fb = random.nextInt(16) + 8;
            int gb = world.getHighestBlock(this.startPos.add(eb, 0, fb)).getY() * 2;
            if (gb > 0) {
                int hb = random.nextInt(gb);
                biome.method_3828(random).generate(world, random, this.startPos.add(eb, hb, fb));
            }
        }

        for (int ib = 0; ib < this.deadBushesPerChunk; ib++) {
            int jb = random.nextInt(16) + 8;
            int kb = random.nextInt(16) + 8;
            int lb = world.getHighestBlock(this.startPos.add(jb, 0, kb)).getY() * 2;
            if (lb > 0) {
                int mb = random.nextInt(lb);
                new DeadbushFeature().generate(world, random, this.startPos.add(jb, mb, kb));
            }
        }

        for (int nb = 0; nb < this.lilyPadsPerChunk; nb++) {
            int ob = random.nextInt(16) + 8;
            int pb = random.nextInt(16) + 8;
            int qb = world.getHighestBlock(this.startPos.add(ob, 0, pb)).getY() * 2;
            if (qb > 0) {
                int rb = random.nextInt(qb);
                BlockPos blockPos3 = this.startPos.add(ob, rb, pb);

                while (blockPos3.getY() > 0) {
                    BlockPos blockPos4 = blockPos3.down();
                    if (!world.isAir(blockPos4)) {
                        break;
                    }

                    blockPos3 = blockPos4;
                }

                this.lilyPadFeature.generate(world, random, blockPos3);
            }
        }

        for (int sb = 0; sb < this.mushroomsPerChunk; sb++) {
            if (random.nextInt(4) == 0) {
                int tb = random.nextInt(16) + 8;
                int ub = random.nextInt(16) + 8;
                BlockPos blockPos5 = world.getHighestBlock(this.startPos.add(tb, 0, ub));
                this.brownMushroomFeature.generate(world, random, blockPos5);
            }

            if (random.nextInt(8) == 0) {
                int vb = random.nextInt(16) + 8;
                int wb = random.nextInt(16) + 8;
                int xb = world.getHighestBlock(this.startPos.add(vb, 0, wb)).getY() * 2;
                if (xb > 0) {
                    int yb = random.nextInt(xb);
                    BlockPos blockPos6 = this.startPos.add(vb, yb, wb);
                    this.redMushroomFeature.generate(world, random, blockPos6);
                }
            }
        }

        if (random.nextInt(4) == 0) {
            int zb = random.nextInt(16) + 8;
            int ac = random.nextInt(16) + 8;
            int bc = world.getHighestBlock(this.startPos.add(zb, 0, ac)).getY() * 2;
            if (bc > 0) {
                int cc = random.nextInt(bc);
                this.brownMushroomFeature.generate(world, random, this.startPos.add(zb, cc, ac));
            }
        }

        if (random.nextInt(8) == 0) {
            int dc = random.nextInt(16) + 8;
            int ec = random.nextInt(16) + 8;
            int fc = world.getHighestBlock(this.startPos.add(dc, 0, ec)).getY() * 2;
            if (fc > 0) {
                int gc = random.nextInt(fc);
                this.redMushroomFeature.generate(world, random, this.startPos.add(dc, gc, ec));
            }
        }

        for (int hc = 0; hc < this.sugarcanePerChunk; hc++) {
            int ic = random.nextInt(16) + 8;
            int jc = random.nextInt(16) + 8;
            int kc = world.getHighestBlock(this.startPos.add(ic, 0, jc)).getY() * 2;
            if (kc > 0) {
                int lc = random.nextInt(kc);
                this.sugarcaneFeature.generate(world, random, this.startPos.add(ic, lc, jc));
            }
        }

        for (int mc = 0; mc < 10; mc++) {
            int nc = random.nextInt(16) + 8;
            int oc = random.nextInt(16) + 8;
            int pc = world.getHighestBlock(this.startPos.add(nc, 0, oc)).getY() * 2;
            if (pc > 0) {
                int qc = random.nextInt(pc);
                this.sugarcaneFeature.generate(world, random, this.startPos.add(nc, qc, oc));
            }
        }

        if (random.nextInt(32) == 0) {
            int rc = random.nextInt(16) + 8;
            int sc = random.nextInt(16) + 8;
            int tc = world.getHighestBlock(this.startPos.add(rc, 0, sc)).getY() * 2;
            if (tc > 0) {
                int uc = random.nextInt(tc);
                new PumpkinFeature().generate(world, random, this.startPos.add(rc, uc, sc));
            }
        }

        for (int vc = 0; vc < this.cactusPerChunk; vc++) {
            int wc = random.nextInt(16) + 8;
            int xc = random.nextInt(16) + 8;
            int yc = world.getHighestBlock(this.startPos.add(wc, 0, xc)).getY() * 2;
            if (yc > 0) {
                int zc = random.nextInt(yc);
                this.cactusFeature.generate(world, random, this.startPos.add(wc, zc, xc));
            }
        }

        if (this.generateLakes) {
            for (int ad = 0; ad < 50; ad++) {
                int bd = random.nextInt(16) + 8;
                int cd = random.nextInt(16) + 8;
                int dd = random.nextInt(248) + 8;
                if (dd > 0) {
                    int ed = random.nextInt(dd);
                    BlockPos blockPos7 = this.startPos.add(bd, ed, cd);
                    new SpringFeature(Blocks.FLOWING_WATER).generate(world, random, blockPos7);
                }
            }

            for (int fd = 0; fd < 20; fd++) {
                int gd = random.nextInt(16) + 8;
                int hd = random.nextInt(16) + 8;
                int id = random.nextInt(random.nextInt(random.nextInt(240) + 8) + 8);
                BlockPos blockPos8 = this.startPos.add(gd, id, hd);
                new SpringFeature(Blocks.FLOWING_LAVA).generate(world, random, blockPos8);
            }
        }
    }

    protected void method_11528(World world, Random random) {
        this.method_11529(
            world, random, this.worldProperties.dirtCount, this.dirtFeature, this.worldProperties.dirtMinHeight, this.worldProperties.dirtMaxHeight
        );
        this.method_11529(
            world, random, this.worldProperties.gravelCount, this.gravelFeature, this.worldProperties.gravelMinHeight, this.worldProperties.gravelMaxHeight
        );
        this.method_11529(
            world, random, this.worldProperties.dioriteCount, this.dioriteFeature, this.worldProperties.dioriteMinHeight, this.worldProperties.dioriteMaxHeight
        );
        this.method_11529(
            world, random, this.worldProperties.graniteCount, this.graniteFeature, this.worldProperties.graniteMinHeight, this.worldProperties.graniteMaxHeight
        );
        this.method_11529(
            world,
            random,
            this.worldProperties.andesiteCount,
            this.andesiteFeature,
            this.worldProperties.andesiteMinHeight,
            this.worldProperties.andesiteMaxHeight
        );
        this.method_11529(
            world, random, this.worldProperties.coalCount, this.coalOreFeature, this.worldProperties.coalMinHeight, this.worldProperties.coalMaxHeight
        );
        this.method_11529(
            world, random, this.worldProperties.ironCount, this.ironOreFeature, this.worldProperties.ironMinHeight, this.worldProperties.ironMaxHeight
        );
        this.method_11529(
            world, random, this.worldProperties.goldCount, this.goldOreFeature, this.worldProperties.goldMinHeight, this.worldProperties.goldMaxHeight
        );
        this.method_11529(
            world,
            random,
            this.worldProperties.redstoneCount,
            this.redstoneOreFeature,
            this.worldProperties.redstoneMinHeight,
            this.worldProperties.redstoneMaxHeight
        );
        this.method_11529(
            world,
            random,
            this.worldProperties.diamondCount,
            this.diamondOreFeature,
            this.worldProperties.diamondMinHeight,
            this.worldProperties.diamondMaxHeight
        );
        this.method_11531(
            world, random, this.worldProperties.lapisCount, this.lapisOreFeature, this.worldProperties.lapisCenterHeight, this.worldProperties.lapisSpread
        );
    }

    protected void method_11529(World world, Random random, int count, Feature feature, int minHeight, int maxHeight) {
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
            BlockPos blockPos = this.startPos.add(random.nextInt(16), random.nextInt(maxHeight - minHeight) + minHeight, random.nextInt(16));
            feature.generate(world, random, blockPos);
        }
    }

    protected void method_11531(World world, Random random, int i, Feature feature, int j, int k) {
        for (int l = 0; l < i; l++) {
            BlockPos blockPos = this.startPos.add(random.nextInt(16), random.nextInt(k) + random.nextInt(k) + j - k, random.nextInt(16));
            feature.generate(world, random, blockPos);
        }
    }
}

