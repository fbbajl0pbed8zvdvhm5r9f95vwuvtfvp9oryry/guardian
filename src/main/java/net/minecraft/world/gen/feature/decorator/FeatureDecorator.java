package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.BlockPatchFeature;
import net.minecraft.world.gen.feature.CactusFeature;
import net.minecraft.world.gen.feature.ClayPatchFeature;
import net.minecraft.world.gen.feature.DeadBushFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerFeature;
import net.minecraft.world.gen.feature.HugeMushroomFeature;
import net.minecraft.world.gen.feature.LilyPadFeature;
import net.minecraft.world.gen.feature.LiquidFallFeature;
import net.minecraft.world.gen.feature.PlantFeature;
import net.minecraft.world.gen.feature.PumpkinPatchFeature;
import net.minecraft.world.gen.feature.SugarcaneFeature;
import net.minecraft.world.gen.feature.VeinFeature;

public class FeatureDecorator {
    protected boolean decorating;
    protected BlockPos pos;
    protected OverworldGeneratorOptions options;
    protected Feature clayPatch = new ClayPatchFeature(4);
    protected Feature sandPatch = new BlockPatchFeature(Blocks.SAND, 7);
    protected Feature gravelPatch = new BlockPatchFeature(Blocks.GRAVEL, 6);
    protected Feature dirtVein;
    protected Feature gravelVein;
    protected Feature graniteVein;
    protected Feature dioriteVein;
    protected Feature andesiteVein;
    protected Feature coalOreVein;
    protected Feature ironOreVein;
    protected Feature goldOreVein;
    protected Feature redstoneOreVein;
    protected Feature diamondOreVein;
    protected Feature lapisOreVein;
    protected FlowerFeature flower = new FlowerFeature(Blocks.YELLOW_FLOWER, FlowerBlock.Type.DANDELION);
    protected Feature brownMushroom = new PlantFeature(Blocks.BROWN_MUSHROOM);
    protected Feature redMushroom = new PlantFeature(Blocks.RED_MUSHROOM);
    protected Feature hugeRedMushroom = new HugeMushroomFeature();
    protected Feature sugarcane = new SugarcaneFeature();
    protected Feature cactus = new CactusFeature();
    protected Feature lilyPad = new LilyPadFeature();
    protected int lilyPadAttempts;
    protected int treeAttempts;
    protected float extraTreeChance = 0.1F;
    protected int flowerAttempts = 2;
    protected int grassAttempts = 1;
    protected int deadBushAttempts;
    protected int mushroomAttempts;
    protected int sugarcaneAttempts;
    protected int cactusAttempts;
    protected int gravelPatchAttempts = 1;
    protected int sandPatchAttempts = 3;
    protected int clayPatchAttempts = 1;
    protected int hugeMushroomAttempts;
    public boolean placeLakes = true;

    public void decorate(World world, Random random, Biome biome, BlockPos blockPos) {
        if (this.decorating) {
            throw new RuntimeException("Already decorating");
        }

        this.options = OverworldGeneratorOptions.Builder.fromJson(world.getData().getGeneratorOptions()).build();
        this.pos = blockPos;
        this.dirtVein = new VeinFeature(Blocks.DIRT.defaultState(), this.options.dirtSize);
        this.gravelVein = new VeinFeature(Blocks.GRAVEL.defaultState(), this.options.gravelSize);
        this.graniteVein = new VeinFeature(Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock.Variant.GRANITE), this.options.graniteSize);
        this.dioriteVein = new VeinFeature(Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock.Variant.DIORITE), this.options.dioriteSize);
        this.andesiteVein = new VeinFeature(Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock.Variant.ANDESITE), this.options.andesiteSize);
        this.coalOreVein = new VeinFeature(Blocks.COAL_ORE.defaultState(), this.options.coalSize);
        this.ironOreVein = new VeinFeature(Blocks.IRON_ORE.defaultState(), this.options.ironSize);
        this.goldOreVein = new VeinFeature(Blocks.GOLD_ORE.defaultState(), this.options.goldSize);
        this.redstoneOreVein = new VeinFeature(Blocks.REDSTONE_ORE.defaultState(), this.options.redstoneSize);
        this.diamondOreVein = new VeinFeature(Blocks.DIAMOND_ORE.defaultState(), this.options.diamondSize);
        this.lapisOreVein = new VeinFeature(Blocks.LAPIS_ORE.defaultState(), this.options.lapisSize);
        this.decorate(biome, world, random);
        this.decorating = false;
    }

    protected void decorate(Biome biome, World world, Random random) {
        this.placeVeins(world, random);

        for (int i = 0; i < this.sandPatchAttempts; i++) {
            int j = random.nextInt(16) + 8;
            int k = random.nextInt(16) + 8;
            this.sandPatch.place(world, random, world.getSurfaceHeight(this.pos.add(j, 0, k)));
        }

        for (int l = 0; l < this.clayPatchAttempts; l++) {
            int m = random.nextInt(16) + 8;
            int n = random.nextInt(16) + 8;
            this.clayPatch.place(world, random, world.getSurfaceHeight(this.pos.add(m, 0, n)));
        }

        for (int o = 0; o < this.gravelPatchAttempts; o++) {
            int p = random.nextInt(16) + 8;
            int q = random.nextInt(16) + 8;
            this.gravelPatch.place(world, random, world.getSurfaceHeight(this.pos.add(p, 0, q)));
        }

        int r = this.treeAttempts;
        if (random.nextFloat() < this.extraTreeChance) {
            r++;
        }

        for (int s = 0; s < r; s++) {
            int t = random.nextInt(16) + 8;
            int u = random.nextInt(16) + 8;
            AbstractTreeFeature abstractTreeFeature = biome.pickTree(random);
            abstractTreeFeature.prepare();
            BlockPos blockPos = world.getHeight(this.pos.add(t, 0, u));
            if (abstractTreeFeature.place(world, random, blockPos)) {
                abstractTreeFeature.placeSoil(world, random, blockPos);
            }
        }

        for (int v = 0; v < this.hugeMushroomAttempts; v++) {
            int w = random.nextInt(16) + 8;
            int x = random.nextInt(16) + 8;
            this.hugeRedMushroom.place(world, random, world.getHeight(this.pos.add(w, 0, x)));
        }

        for (int y = 0; y < this.flowerAttempts; y++) {
            int z = random.nextInt(16) + 8;
            int ab = random.nextInt(16) + 8;
            int bb = world.getHeight(this.pos.add(z, 0, ab)).getY() + 32;
            if (bb > 0) {
                int cb = random.nextInt(bb);
                BlockPos blockPos2 = this.pos.add(z, cb, ab);
                FlowerBlock.Type type = biome.getRandomFlower(random, blockPos2);
                FlowerBlock flowerBlock = type.getGroup().getBlock();
                if (flowerBlock.defaultState().getMaterial() != Material.AIR) {
                    this.flower.set(flowerBlock, type);
                    this.flower.place(world, random, blockPos2);
                }
            }
        }

        for (int db = 0; db < this.grassAttempts; db++) {
            int eb = random.nextInt(16) + 8;
            int fb = random.nextInt(16) + 8;
            int gb = world.getHeight(this.pos.add(eb, 0, fb)).getY() * 2;
            if (gb > 0) {
                int hb = random.nextInt(gb);
                biome.pickPlant(random).place(world, random, this.pos.add(eb, hb, fb));
            }
        }

        for (int ib = 0; ib < this.deadBushAttempts; ib++) {
            int jb = random.nextInt(16) + 8;
            int kb = random.nextInt(16) + 8;
            int lb = world.getHeight(this.pos.add(jb, 0, kb)).getY() * 2;
            if (lb > 0) {
                int mb = random.nextInt(lb);
                new DeadBushFeature().place(world, random, this.pos.add(jb, mb, kb));
            }
        }

        for (int nb = 0; nb < this.lilyPadAttempts; nb++) {
            int ob = random.nextInt(16) + 8;
            int pb = random.nextInt(16) + 8;
            int qb = world.getHeight(this.pos.add(ob, 0, pb)).getY() * 2;
            if (qb > 0) {
                int rb = random.nextInt(qb);
                BlockPos blockPos3 = this.pos.add(ob, rb, pb);

                while (blockPos3.getY() > 0) {
                    BlockPos blockPos4 = blockPos3.down();
                    if (!world.isAir(blockPos4)) {
                        break;
                    }

                    blockPos3 = blockPos4;
                }

                this.lilyPad.place(world, random, blockPos3);
            }
        }

        for (int sb = 0; sb < this.mushroomAttempts; sb++) {
            if (random.nextInt(4) == 0) {
                int tb = random.nextInt(16) + 8;
                int ub = random.nextInt(16) + 8;
                BlockPos blockPos5 = world.getHeight(this.pos.add(tb, 0, ub));
                this.brownMushroom.place(world, random, blockPos5);
            }

            if (random.nextInt(8) == 0) {
                int vb = random.nextInt(16) + 8;
                int wb = random.nextInt(16) + 8;
                int xb = world.getHeight(this.pos.add(vb, 0, wb)).getY() * 2;
                if (xb > 0) {
                    int yb = random.nextInt(xb);
                    BlockPos blockPos6 = this.pos.add(vb, yb, wb);
                    this.redMushroom.place(world, random, blockPos6);
                }
            }
        }

        if (random.nextInt(4) == 0) {
            int zb = random.nextInt(16) + 8;
            int ac = random.nextInt(16) + 8;
            int bc = world.getHeight(this.pos.add(zb, 0, ac)).getY() * 2;
            if (bc > 0) {
                int cc = random.nextInt(bc);
                this.brownMushroom.place(world, random, this.pos.add(zb, cc, ac));
            }
        }

        if (random.nextInt(8) == 0) {
            int dc = random.nextInt(16) + 8;
            int ec = random.nextInt(16) + 8;
            int fc = world.getHeight(this.pos.add(dc, 0, ec)).getY() * 2;
            if (fc > 0) {
                int gc = random.nextInt(fc);
                this.redMushroom.place(world, random, this.pos.add(dc, gc, ec));
            }
        }

        for (int hc = 0; hc < this.sugarcaneAttempts; hc++) {
            int ic = random.nextInt(16) + 8;
            int jc = random.nextInt(16) + 8;
            int kc = world.getHeight(this.pos.add(ic, 0, jc)).getY() * 2;
            if (kc > 0) {
                int lc = random.nextInt(kc);
                this.sugarcane.place(world, random, this.pos.add(ic, lc, jc));
            }
        }

        for (int mc = 0; mc < 10; mc++) {
            int nc = random.nextInt(16) + 8;
            int oc = random.nextInt(16) + 8;
            int pc = world.getHeight(this.pos.add(nc, 0, oc)).getY() * 2;
            if (pc > 0) {
                int qc = random.nextInt(pc);
                this.sugarcane.place(world, random, this.pos.add(nc, qc, oc));
            }
        }

        if (random.nextInt(32) == 0) {
            int rc = random.nextInt(16) + 8;
            int sc = random.nextInt(16) + 8;
            int tc = world.getHeight(this.pos.add(rc, 0, sc)).getY() * 2;
            if (tc > 0) {
                int uc = random.nextInt(tc);
                new PumpkinPatchFeature().place(world, random, this.pos.add(rc, uc, sc));
            }
        }

        for (int vc = 0; vc < this.cactusAttempts; vc++) {
            int wc = random.nextInt(16) + 8;
            int xc = random.nextInt(16) + 8;
            int yc = world.getHeight(this.pos.add(wc, 0, xc)).getY() * 2;
            if (yc > 0) {
                int zc = random.nextInt(yc);
                this.cactus.place(world, random, this.pos.add(wc, zc, xc));
            }
        }

        if (this.placeLakes) {
            for (int ad = 0; ad < 50; ad++) {
                int bd = random.nextInt(16) + 8;
                int cd = random.nextInt(16) + 8;
                int dd = random.nextInt(248) + 8;
                if (dd > 0) {
                    int ed = random.nextInt(dd);
                    BlockPos blockPos7 = this.pos.add(bd, ed, cd);
                    new LiquidFallFeature(Blocks.FLOWING_WATER).place(world, random, blockPos7);
                }
            }

            for (int fd = 0; fd < 20; fd++) {
                int gd = random.nextInt(16) + 8;
                int hd = random.nextInt(16) + 8;
                int id = random.nextInt(random.nextInt(random.nextInt(240) + 8) + 8);
                BlockPos blockPos8 = this.pos.add(gd, id, hd);
                new LiquidFallFeature(Blocks.FLOWING_LAVA).place(world, random, blockPos8);
            }
        }
    }

    protected void placeVeins(World world, Random random) {
        this.placeVeinLinear(world, random, this.options.dirtCount, this.dirtVein, this.options.dirtMinHeight, this.options.dirtMaxHeight);
        this.placeVeinLinear(world, random, this.options.gravelCount, this.gravelVein, this.options.gravelMinHeight, this.options.gravelMaxHeight);
        this.placeVeinLinear(world, random, this.options.dioriteCount, this.dioriteVein, this.options.dioriteMinHeight, this.options.dioriteMaxHeight);
        this.placeVeinLinear(world, random, this.options.graniteCount, this.graniteVein, this.options.graniteMinHeight, this.options.graniteMaxHeight);
        this.placeVeinLinear(world, random, this.options.andesiteCount, this.andesiteVein, this.options.andesiteMinHeight, this.options.andesiteMaxHeight);
        this.placeVeinLinear(world, random, this.options.coalCount, this.coalOreVein, this.options.coalMinHeight, this.options.coalMaxHeight);
        this.placeVeinLinear(world, random, this.options.ironCount, this.ironOreVein, this.options.ironMinHeight, this.options.ironMaxHeight);
        this.placeVeinLinear(world, random, this.options.goldCount, this.goldOreVein, this.options.goldMinHeight, this.options.goldMaxHeight);
        this.placeVeinLinear(world, random, this.options.redstoneCount, this.redstoneOreVein, this.options.redstoneMinHeight, this.options.redstoneMaxHeight);
        this.placeVeinLinear(world, random, this.options.diamondCount, this.diamondOreVein, this.options.diamondMinHeight, this.options.diamondMaxHeight);
        this.placeVeinTriangular(world, random, this.options.lapisCount, this.lapisOreVein, this.options.lapisMinHeight, this.options.lapisMaxHeight);
    }

    protected void placeVeinLinear(World world, Random random, int i, Feature feature, int j, int k) {
        if (k < j) {
            int l = j;
            j = k;
            k = l;
        } else if (k == j) {
            if (j < 255) {
                k++;
            } else {
                j--;
            }
        }

        for (int m = 0; m < i; m++) {
            BlockPos blockPos = this.pos.add(random.nextInt(16), random.nextInt(k - j) + j, random.nextInt(16));
            feature.place(world, random, blockPos);
        }
    }

    protected void placeVeinTriangular(World world, Random random, int i, Feature feature, int j, int k) {
        for (int l = 0; l < i; l++) {
            BlockPos blockPos = this.pos.add(random.nextInt(16), random.nextInt(k) + random.nextInt(k) + j - k, random.nextInt(16));
            feature.place(world, random, blockPos);
        }
    }
}

