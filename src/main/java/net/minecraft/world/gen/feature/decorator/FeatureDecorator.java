package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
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
    protected Feature clayPatch = new ClayPatchFeature(4);
    protected Feature sandPatch = new BlockPatchFeature(Blocks.SAND, 7);
    protected Feature gravelPatch = new BlockPatchFeature(Blocks.GRAVEL, 6);
    protected Feature dirtVein = new VeinFeature(Blocks.DIRT, 32);
    protected Feature gravelVein = new VeinFeature(Blocks.GRAVEL, 32);
    protected Feature coalOreVein = new VeinFeature(Blocks.COAL_ORE, 16);
    protected Feature ironOreVein = new VeinFeature(Blocks.IRON_ORE, 8);
    protected Feature goldOreVein = new VeinFeature(Blocks.GOLD_ORE, 8);
    protected Feature redstoneOreVein = new VeinFeature(Blocks.REDSTONE_ORE, 7);
    protected Feature diamondOreVein = new VeinFeature(Blocks.DIAMOND_ORE, 7);
    protected Feature lapisOreVein = new VeinFeature(Blocks.LAPIS_ORE, 6);
    protected PlantFeature flower = new PlantFeature(Blocks.YELLOW_FLOWER);
    protected Feature brownMushroom = new PlantFeature(Blocks.BROWN_MUSHROOM);
    protected Feature redMushroom = new PlantFeature(Blocks.RED_MUSHROOM);
    protected Feature hugeRedMushroom = new HugeMushroomFeature();
    protected Feature sugarcane = new SugarcaneFeature();
    protected Feature cactus = new CactusFeature();
    protected Feature lilyPad = new LilyPadFeature();
    protected int lilyPadAttempts;
    protected int treeAttempts;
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

    public void decorate(World var1, Random var2, Biome var3, int var4, int var5) {
        if (this.world != null) {
            throw new RuntimeException("Already decorating!!");
        }

        this.world = var1;
        this.random = var2;
        this.x = var4;
        this.z = var5;
        this.decorate(var3);
        this.world = null;
        this.random = null;
    }

    protected void decorate(Biome var1) {
        this.placeVeins();

        for (int var2 = 0; var2 < this.sandPatchAttempts; var2++) {
            int var3 = this.x + this.random.nextInt(16) + 8;
            int var4 = this.z + this.random.nextInt(16) + 8;
            this.sandPatch.place(this.world, this.random, var3, this.world.getSurfaceHeight(var3, var4), var4);
        }

        for (int var9 = 0; var9 < this.clayPatchAttempts; var9++) {
            int var12 = this.x + this.random.nextInt(16) + 8;
            int var29 = this.z + this.random.nextInt(16) + 8;
            this.clayPatch.place(this.world, this.random, var12, this.world.getSurfaceHeight(var12, var29), var29);
        }

        for (int var10 = 0; var10 < this.gravelPatchAttempts; var10++) {
            int var13 = this.x + this.random.nextInt(16) + 8;
            int var30 = this.z + this.random.nextInt(16) + 8;
            this.gravelPatch.place(this.world, this.random, var13, this.world.getSurfaceHeight(var13, var30), var30);
        }

        int var11 = this.treeAttempts;
        if (this.random.nextInt(10) == 0) {
            var11++;
        }

        for (int var14 = 0; var14 < var11; var14++) {
            int var31 = this.x + this.random.nextInt(16) + 8;
            int var5 = this.z + this.random.nextInt(16) + 8;
            int var6 = this.world.getHeight(var31, var5);
            AbstractTreeFeature var7 = var1.pickTree(this.random);
            var7.prepare(1.0, 1.0, 1.0);
            if (var7.place(this.world, this.random, var31, var6, var5)) {
                var7.placeSoil(this.world, this.random, var31, var6, var5);
            }
        }

        for (int var15 = 0; var15 < this.hugeMushroomAttempts; var15++) {
            int var32 = this.x + this.random.nextInt(16) + 8;
            int var47 = this.z + this.random.nextInt(16) + 8;
            this.hugeRedMushroom.place(this.world, this.random, var32, this.world.getHeight(var32, var47), var47);
        }

        for (int var16 = 0; var16 < this.flowerAttempts; var16++) {
            int var33 = this.x + this.random.nextInt(16) + 8;
            int var48 = this.z + this.random.nextInt(16) + 8;
            int var62 = this.random.nextInt(this.world.getHeight(var33, var48) + 32);
            String var73 = var1.getRandomFlower(this.random, var33, var62, var48);
            FlowerBlock var8 = FlowerBlock.getFlower(var73);
            if (var8.getMaterial() != Material.AIR) {
                this.flower.set(var8, FlowerBlock.getFlowerVariant(var73));
                this.flower.place(this.world, this.random, var33, var62, var48);
            }
        }

        for (int var17 = 0; var17 < this.grassAttempts; var17++) {
            int var34 = this.x + this.random.nextInt(16) + 8;
            int var49 = this.z + this.random.nextInt(16) + 8;
            int var63 = this.random.nextInt(this.world.getHeight(var34, var49) * 2);
            Feature var74 = var1.pickPlant(this.random);
            var74.place(this.world, this.random, var34, var63, var49);
        }

        for (int var18 = 0; var18 < this.deadBushAttempts; var18++) {
            int var35 = this.x + this.random.nextInt(16) + 8;
            int var50 = this.z + this.random.nextInt(16) + 8;
            int var64 = this.random.nextInt(this.world.getHeight(var35, var50) * 2);
            new DeadBushFeature(Blocks.DEADBUSH).place(this.world, this.random, var35, var64, var50);
        }

        for (int var19 = 0; var19 < this.lilyPadAttempts; var19++) {
            int var36 = this.x + this.random.nextInt(16) + 8;
            int var51 = this.z + this.random.nextInt(16) + 8;
            int var65 = this.random.nextInt(this.world.getHeight(var36, var51) * 2);

            while (var65 > 0 && this.world.isAir(var36, var65 - 1, var51)) {
                var65--;
            }

            this.lilyPad.place(this.world, this.random, var36, var65, var51);
        }

        for (int var20 = 0; var20 < this.mushroomAttempts; var20++) {
            if (this.random.nextInt(4) == 0) {
                int var37 = this.x + this.random.nextInt(16) + 8;
                int var52 = this.z + this.random.nextInt(16) + 8;
                int var66 = this.world.getHeight(var37, var52);
                this.brownMushroom.place(this.world, this.random, var37, var66, var52);
            }

            if (this.random.nextInt(8) == 0) {
                int var38 = this.x + this.random.nextInt(16) + 8;
                int var53 = this.z + this.random.nextInt(16) + 8;
                int var67 = this.random.nextInt(this.world.getHeight(var38, var53) * 2);
                this.redMushroom.place(this.world, this.random, var38, var67, var53);
            }
        }

        if (this.random.nextInt(4) == 0) {
            int var21 = this.x + this.random.nextInt(16) + 8;
            int var39 = this.z + this.random.nextInt(16) + 8;
            int var54 = this.random.nextInt(this.world.getHeight(var21, var39) * 2);
            this.brownMushroom.place(this.world, this.random, var21, var54, var39);
        }

        if (this.random.nextInt(8) == 0) {
            int var22 = this.x + this.random.nextInt(16) + 8;
            int var40 = this.z + this.random.nextInt(16) + 8;
            int var55 = this.random.nextInt(this.world.getHeight(var22, var40) * 2);
            this.redMushroom.place(this.world, this.random, var22, var55, var40);
        }

        for (int var23 = 0; var23 < this.sugarcaneAttempts; var23++) {
            int var41 = this.x + this.random.nextInt(16) + 8;
            int var56 = this.z + this.random.nextInt(16) + 8;
            int var68 = this.random.nextInt(this.world.getHeight(var41, var56) * 2);
            this.sugarcane.place(this.world, this.random, var41, var68, var56);
        }

        for (int var24 = 0; var24 < 10; var24++) {
            int var42 = this.x + this.random.nextInt(16) + 8;
            int var57 = this.z + this.random.nextInt(16) + 8;
            int var69 = this.random.nextInt(this.world.getHeight(var42, var57) * 2);
            this.sugarcane.place(this.world, this.random, var42, var69, var57);
        }

        if (this.random.nextInt(32) == 0) {
            int var25 = this.x + this.random.nextInt(16) + 8;
            int var43 = this.z + this.random.nextInt(16) + 8;
            int var58 = this.random.nextInt(this.world.getHeight(var25, var43) * 2);
            new PumpkinPatchFeature().place(this.world, this.random, var25, var58, var43);
        }

        for (int var26 = 0; var26 < this.cactusAttempts; var26++) {
            int var44 = this.x + this.random.nextInt(16) + 8;
            int var59 = this.z + this.random.nextInt(16) + 8;
            int var70 = this.random.nextInt(this.world.getHeight(var44, var59) * 2);
            this.cactus.place(this.world, this.random, var44, var70, var59);
        }

        if (this.placeLakes) {
            for (int var27 = 0; var27 < 50; var27++) {
                int var45 = this.x + this.random.nextInt(16) + 8;
                int var60 = this.random.nextInt(this.random.nextInt(248) + 8);
                int var71 = this.z + this.random.nextInt(16) + 8;
                new LiquidFallFeature(Blocks.FLOWING_WATER).place(this.world, this.random, var45, var60, var71);
            }

            for (int var28 = 0; var28 < 20; var28++) {
                int var46 = this.x + this.random.nextInt(16) + 8;
                int var61 = this.random.nextInt(this.random.nextInt(this.random.nextInt(240) + 8) + 8);
                int var72 = this.z + this.random.nextInt(16) + 8;
                new LiquidFallFeature(Blocks.FLOWING_LAVA).place(this.world, this.random, var46, var61, var72);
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
        this.placeVeinLinear(20, this.dirtVein, 0, 256);
        this.placeVeinLinear(10, this.gravelVein, 0, 256);
        this.placeVeinLinear(20, this.coalOreVein, 0, 128);
        this.placeVeinLinear(20, this.ironOreVein, 0, 64);
        this.placeVeinLinear(2, this.goldOreVein, 0, 32);
        this.placeVeinLinear(8, this.redstoneOreVein, 0, 16);
        this.placeVeinLinear(1, this.diamondOreVein, 0, 16);
        this.placeVeinTriangular(1, this.lapisOreVein, 16, 16);
    }
}

