package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.BlockPatchFeature;
import net.minecraft.world.gen.feature.CactusFeature;
import net.minecraft.world.gen.feature.ClayPatchFeature;
import net.minecraft.world.gen.feature.DeadBushFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.HugeMushroomFeature;
import net.minecraft.world.gen.feature.LilyPadFeature;
import net.minecraft.world.gen.feature.LiquidFallFeature;
import net.minecraft.world.gen.feature.PlantFeature;
import net.minecraft.world.gen.feature.PumpkinPatchFeature;
import net.minecraft.world.gen.feature.SugarcaneFeature;
import net.minecraft.world.gen.feature.VeinFeature;

public class FeatureDecorator {
    protected World world;
    protected Random random;
    protected int x;
    protected int z;
    protected Biome biome;
    protected Feature clayPatch = new ClayPatchFeature(4);
    protected Feature sandPatch = new BlockPatchFeature(7, Block.SAND.id);
    protected Feature gravelPatch = new BlockPatchFeature(6, Block.GRAVEL.id);
    protected Feature dirtVein = new VeinFeature(Block.DIRT.id, 32);
    protected Feature gravelVein = new VeinFeature(Block.GRAVEL.id, 32);
    protected Feature coalOreVein = new VeinFeature(Block.COAL_ORE.id, 16);
    protected Feature ironOreVein = new VeinFeature(Block.IRON_ORE.id, 8);
    protected Feature goldOreVein = new VeinFeature(Block.GOLD_ORE.id, 8);
    protected Feature redstoneOreVein = new VeinFeature(Block.REDSTONE_ORE.id, 7);
    protected Feature diamondOreVein = new VeinFeature(Block.DIAMOND_ORE.id, 7);
    protected Feature lapisOreVein = new VeinFeature(Block.LAPIS_ORE.id, 6);
    protected Feature yellowFlower = new PlantFeature(Block.YELLOW_FLOWER.id);
    protected Feature redFlower = new PlantFeature(Block.RED_FLOWER.id);
    protected Feature brownMushroom = new PlantFeature(Block.BROWN_MUSHROOM.id);
    protected Feature redMushroom = new PlantFeature(Block.RED_MUSHROOM.id);
    protected Feature hugeRedMushroom = new HugeMushroomFeature();
    protected Feature sugarcane = new SugarcaneFeature();
    protected Feature cactus = new CactusFeature();
    protected Feature lilyPad = new LilyPadFeature();
    protected int lilyPadAttempts = 0;
    protected int treeAttempts = 0;
    protected int flowerAttempts = 2;
    protected int grassAttempts = 1;
    protected int deadBushAttempts = 0;
    protected int mushroomAttempts = 0;
    protected int sugarcaneAttempts = 0;
    protected int cactusAttempts = 0;
    protected int gravelPatchAttempts = 1;
    protected int sandPatchAttempts = 3;
    protected int clayPatchAttempts = 1;
    protected int hugeMushroomAttempts = 0;
    public boolean placeLakes = true;

    public FeatureDecorator(Biome var1) {
        this.biome = var1;
    }

    public void decorate(World var1, Random var2, int var3, int var4) {
        if (this.world != null) {
            throw new RuntimeException("Already decorating!!");
        }

        this.world = var1;
        this.random = var2;
        this.x = var3;
        this.z = var4;
        this.decorate();
        this.world = null;
        this.random = null;
    }

    protected void decorate() {
        this.placeVeins();

        for (int var1 = 0; var1 < this.sandPatchAttempts; var1++) {
            int var2 = this.x + this.random.nextInt(16) + 8;
            int var3 = this.z + this.random.nextInt(16) + 8;
            this.sandPatch.place(this.world, this.random, var2, this.world.getSurfaceHeight(var2, var3), var3);
        }

        for (int var7 = 0; var7 < this.clayPatchAttempts; var7++) {
            int var10 = this.x + this.random.nextInt(16) + 8;
            int var27 = this.z + this.random.nextInt(16) + 8;
            this.clayPatch.place(this.world, this.random, var10, this.world.getSurfaceHeight(var10, var27), var27);
        }

        for (int var8 = 0; var8 < this.gravelPatchAttempts; var8++) {
            int var11 = this.x + this.random.nextInt(16) + 8;
            int var28 = this.z + this.random.nextInt(16) + 8;
            this.sandPatch.place(this.world, this.random, var11, this.world.getSurfaceHeight(var11, var28), var28);
        }

        int var9 = this.treeAttempts;
        if (this.random.nextInt(10) == 0) {
            var9++;
        }

        for (int var12 = 0; var12 < var9; var12++) {
            int var29 = this.x + this.random.nextInt(16) + 8;
            int var4 = this.z + this.random.nextInt(16) + 8;
            Feature var5 = this.biome.pickTree(this.random);
            var5.prepare(1.0, 1.0, 1.0);
            var5.place(this.world, this.random, var29, this.world.getHeight(var29, var4), var4);
        }

        for (int var13 = 0; var13 < this.hugeMushroomAttempts; var13++) {
            int var30 = this.x + this.random.nextInt(16) + 8;
            int var46 = this.z + this.random.nextInt(16) + 8;
            this.hugeRedMushroom.place(this.world, this.random, var30, this.world.getHeight(var30, var46), var46);
        }

        for (int var14 = 0; var14 < this.flowerAttempts; var14++) {
            int var31 = this.x + this.random.nextInt(16) + 8;
            int var47 = this.random.nextInt(128);
            int var62 = this.z + this.random.nextInt(16) + 8;
            this.yellowFlower.place(this.world, this.random, var31, var47, var62);
            if (this.random.nextInt(4) == 0) {
                var31 = this.x + this.random.nextInt(16) + 8;
                var47 = this.random.nextInt(128);
                var62 = this.z + this.random.nextInt(16) + 8;
                this.redFlower.place(this.world, this.random, var31, var47, var62);
            }
        }

        for (int var15 = 0; var15 < this.grassAttempts; var15++) {
            int var33 = this.x + this.random.nextInt(16) + 8;
            int var49 = this.random.nextInt(128);
            int var64 = this.z + this.random.nextInt(16) + 8;
            Feature var6 = this.biome.pickPlant(this.random);
            var6.place(this.world, this.random, var33, var49, var64);
        }

        for (int var16 = 0; var16 < this.deadBushAttempts; var16++) {
            int var34 = this.x + this.random.nextInt(16) + 8;
            int var50 = this.random.nextInt(128);
            int var65 = this.z + this.random.nextInt(16) + 8;
            new DeadBushFeature(Block.DEADBUSH.id).place(this.world, this.random, var34, var50, var65);
        }

        for (int var17 = 0; var17 < this.lilyPadAttempts; var17++) {
            int var35 = this.x + this.random.nextInt(16) + 8;
            int var51 = this.z + this.random.nextInt(16) + 8;
            int var66 = this.random.nextInt(128);

            while (var66 > 0 && this.world.getBlock(var35, var66 - 1, var51) == 0) {
                var66--;
            }

            this.lilyPad.place(this.world, this.random, var35, var66, var51);
        }

        for (int var18 = 0; var18 < this.mushroomAttempts; var18++) {
            if (this.random.nextInt(4) == 0) {
                int var36 = this.x + this.random.nextInt(16) + 8;
                int var52 = this.z + this.random.nextInt(16) + 8;
                int var67 = this.world.getHeight(var36, var52);
                this.brownMushroom.place(this.world, this.random, var36, var67, var52);
            }

            if (this.random.nextInt(8) == 0) {
                int var37 = this.x + this.random.nextInt(16) + 8;
                int var53 = this.z + this.random.nextInt(16) + 8;
                int var68 = this.random.nextInt(128);
                this.redMushroom.place(this.world, this.random, var37, var68, var53);
            }
        }

        if (this.random.nextInt(4) == 0) {
            int var19 = this.x + this.random.nextInt(16) + 8;
            int var38 = this.random.nextInt(128);
            int var54 = this.z + this.random.nextInt(16) + 8;
            this.brownMushroom.place(this.world, this.random, var19, var38, var54);
        }

        if (this.random.nextInt(8) == 0) {
            int var20 = this.x + this.random.nextInt(16) + 8;
            int var39 = this.random.nextInt(128);
            int var55 = this.z + this.random.nextInt(16) + 8;
            this.redMushroom.place(this.world, this.random, var20, var39, var55);
        }

        for (int var21 = 0; var21 < this.sugarcaneAttempts; var21++) {
            int var40 = this.x + this.random.nextInt(16) + 8;
            int var56 = this.z + this.random.nextInt(16) + 8;
            int var69 = this.random.nextInt(128);
            this.sugarcane.place(this.world, this.random, var40, var69, var56);
        }

        for (int var22 = 0; var22 < 10; var22++) {
            int var41 = this.x + this.random.nextInt(16) + 8;
            int var57 = this.random.nextInt(128);
            int var70 = this.z + this.random.nextInt(16) + 8;
            this.sugarcane.place(this.world, this.random, var41, var57, var70);
        }

        if (this.random.nextInt(32) == 0) {
            int var23 = this.x + this.random.nextInt(16) + 8;
            int var42 = this.random.nextInt(128);
            int var58 = this.z + this.random.nextInt(16) + 8;
            new PumpkinPatchFeature().place(this.world, this.random, var23, var42, var58);
        }

        for (int var24 = 0; var24 < this.cactusAttempts; var24++) {
            int var43 = this.x + this.random.nextInt(16) + 8;
            int var59 = this.random.nextInt(128);
            int var71 = this.z + this.random.nextInt(16) + 8;
            this.cactus.place(this.world, this.random, var43, var59, var71);
        }

        if (this.placeLakes) {
            for (int var25 = 0; var25 < 50; var25++) {
                int var44 = this.x + this.random.nextInt(16) + 8;
                int var60 = this.random.nextInt(this.random.nextInt(120) + 8);
                int var72 = this.z + this.random.nextInt(16) + 8;
                new LiquidFallFeature(Block.FLOWING_WATER.id).place(this.world, this.random, var44, var60, var72);
            }

            for (int var26 = 0; var26 < 20; var26++) {
                int var45 = this.x + this.random.nextInt(16) + 8;
                int var61 = this.random.nextInt(this.random.nextInt(this.random.nextInt(112) + 8) + 8);
                int var73 = this.z + this.random.nextInt(16) + 8;
                new LiquidFallFeature(Block.FLOWING_LAVA.id).place(this.world, this.random, var45, var61, var73);
            }
        }
    }

    protected void placeVeinLinear(int var1, Feature var2, int var3, int var4) {
        for (int var5 = 0; var5 < var1; var5++) {
            int var6 = this.x + this.random.nextInt(16);
            int var7 = this.random.nextInt(var4 - var3) + var3;
            int var8 = this.z + this.random.nextInt(16);
            var2.place(this.world, this.random, var6, var7, var8);
        }
    }

    protected void placeVeinTriangular(int var1, Feature var2, int var3, int var4) {
        for (int var5 = 0; var5 < var1; var5++) {
            int var6 = this.x + this.random.nextInt(16);
            int var7 = this.random.nextInt(var4) + this.random.nextInt(var4) + (var3 - var4);
            int var8 = this.z + this.random.nextInt(16);
            var2.place(this.world, this.random, var6, var7, var8);
        }
    }

    protected void placeVeins() {
        this.placeVeinLinear(20, this.dirtVein, 0, 128);
        this.placeVeinLinear(10, this.gravelVein, 0, 128);
        this.placeVeinLinear(20, this.coalOreVein, 0, 128);
        this.placeVeinLinear(20, this.ironOreVein, 0, 64);
        this.placeVeinLinear(2, this.goldOreVein, 0, 32);
        this.placeVeinLinear(8, this.redstoneOreVein, 0, 16);
        this.placeVeinLinear(1, this.diamondOreVein, 0, 16);
        this.placeVeinTriangular(1, this.lapisOreVein, 16, 16);
    }
}

