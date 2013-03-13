package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.CactusFeature;
import net.minecraft.world.gen.feature.ClayFeature;
import net.minecraft.world.gen.feature.DeadbushFeature;
import net.minecraft.world.gen.feature.DiskFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerPatchFeature;
import net.minecraft.world.gen.feature.HugeMushroomFeature;
import net.minecraft.world.gen.feature.LilyPadFeature;
import net.minecraft.world.gen.feature.OreFeature;
import net.minecraft.world.gen.feature.PumpkinFeature;
import net.minecraft.world.gen.feature.SpringFeature;
import net.minecraft.world.gen.feature.SugarcaneFeature;

public class BiomeDecorator {
    protected World world;
    protected Random random;
    protected int field_4689;
    protected int field_4690;
    protected Biome field_4691;
    protected Feature clayFeature = new ClayFeature(4);
    protected Feature sandDiskFeature = new DiskFeature(7, Block.SAND_BLOCK.id);
    protected Feature gravelDiskFeature = new DiskFeature(6, Block.GRAVEL_BLOCK.id);
    protected Feature dirtFeature = new OreFeature(Block.DIRT.id, 32);
    protected Feature gravelFeature = new OreFeature(Block.GRAVEL_BLOCK.id, 32);
    protected Feature coalOreFeature = new OreFeature(Block.COAL_ORE.id, 16);
    protected Feature ironOreFeature = new OreFeature(Block.IRON_ORE.id, 8);
    protected Feature goldOreFeature = new OreFeature(Block.GOLD_ORE.id, 8);
    protected Feature field_4700 = new OreFeature(Block.REDSTONE_ORE.id, 7);
    protected Feature field_4701 = new OreFeature(Block.DIAMOND_ORE.id, 7);
    protected Feature lapisOreFeature = new OreFeature(Block.LAPIS_ORE.id, 6);
    protected Feature field_4703 = new FlowerPatchFeature(Block.YELLOW_FLOWER.id);
    protected Feature field_4704 = new FlowerPatchFeature(Block.RED_FLOWER.id);
    protected Feature brownMushroomFeature = new FlowerPatchFeature(Block.BROWN_MUSHROOM.id);
    protected Feature redMushroomFeature = new FlowerPatchFeature(Block.RED_MUSHROOM.id);
    protected Feature hugeMushroomFeature = new HugeMushroomFeature();
    protected Feature sugarcaneFeature = new SugarcaneFeature();
    protected Feature cactusFeature = new CactusFeature();
    protected Feature lilyPadFeature = new LilyPadFeature();
    protected int lilyPadsPerChunk = 0;
    protected int treesPerChunk = 0;
    protected int flowersPerChunk = 2;
    protected int grassPerChunk = 1;
    protected int deadBushesPerChunk = 0;
    protected int mushroomsPerChunk = 0;
    protected int sugarcanePerChunk = 0;
    protected int cactusPerChunk = 0;
    protected int gravelDisksPerChunk = 1;
    protected int sandDisksPerChunk = 3;
    protected int clayPerChunk = 1;
    protected int hugeMushroomsPerChunk = 0;
    public boolean generateLakes = true;

    public BiomeDecorator(Biome var1) {
        this.field_4691 = var1;
    }

    public void method_3848(World var1, Random var2, int var3, int var4) {
        if (this.world != null) {
            throw new RuntimeException("Already decorating!!");
        }

        this.world = var1;
        this.random = var2;
        this.field_4689 = var3;
        this.field_4690 = var4;
        this.method_3846();
        this.world = null;
        this.random = null;
    }

    protected void method_3846() {
        this.generateOres();

        for (int var1 = 0; var1 < this.sandDisksPerChunk; var1++) {
            int var2 = this.field_4689 + this.random.nextInt(16) + 8;
            int var3 = this.field_4690 + this.random.nextInt(16) + 8;
            this.sandDiskFeature.method_4028(this.world, this.random, var2, this.world.method_3708(var2, var3), var3);
        }

        for (int var7 = 0; var7 < this.clayPerChunk; var7++) {
            int var10 = this.field_4689 + this.random.nextInt(16) + 8;
            int var27 = this.field_4690 + this.random.nextInt(16) + 8;
            this.clayFeature.method_4028(this.world, this.random, var10, this.world.method_3708(var10, var27), var27);
        }

        for (int var8 = 0; var8 < this.gravelDisksPerChunk; var8++) {
            int var11 = this.field_4689 + this.random.nextInt(16) + 8;
            int var28 = this.field_4690 + this.random.nextInt(16) + 8;
            this.sandDiskFeature.method_4028(this.world, this.random, var11, this.world.method_3708(var11, var28), var28);
        }

        int var9 = this.treesPerChunk;
        if (this.random.nextInt(10) == 0) {
            var9++;
        }

        for (int var12 = 0; var12 < var9; var12++) {
            int var29 = this.field_4689 + this.random.nextInt(16) + 8;
            int var4 = this.field_4690 + this.random.nextInt(16) + 8;
            Feature var5 = this.field_4691.method_3822(this.random);
            var5.method_4025(1.0, 1.0, 1.0);
            var5.method_4028(this.world, this.random, var29, this.world.getHighestBlockY(var29, var4), var4);
        }

        for (int var13 = 0; var13 < this.hugeMushroomsPerChunk; var13++) {
            int var30 = this.field_4689 + this.random.nextInt(16) + 8;
            int var46 = this.field_4690 + this.random.nextInt(16) + 8;
            this.hugeMushroomFeature.method_4028(this.world, this.random, var30, this.world.getHighestBlockY(var30, var46), var46);
        }

        for (int var14 = 0; var14 < this.flowersPerChunk; var14++) {
            int var31 = this.field_4689 + this.random.nextInt(16) + 8;
            int var47 = this.random.nextInt(128);
            int var62 = this.field_4690 + this.random.nextInt(16) + 8;
            this.field_4703.method_4028(this.world, this.random, var31, var47, var62);
            if (this.random.nextInt(4) == 0) {
                var31 = this.field_4689 + this.random.nextInt(16) + 8;
                var47 = this.random.nextInt(128);
                var62 = this.field_4690 + this.random.nextInt(16) + 8;
                this.field_4704.method_4028(this.world, this.random, var31, var47, var62);
            }
        }

        for (int var15 = 0; var15 < this.grassPerChunk; var15++) {
            int var33 = this.field_4689 + this.random.nextInt(16) + 8;
            int var49 = this.random.nextInt(128);
            int var64 = this.field_4690 + this.random.nextInt(16) + 8;
            Feature var6 = this.field_4691.method_3828(this.random);
            var6.method_4028(this.world, this.random, var33, var49, var64);
        }

        for (int var16 = 0; var16 < this.deadBushesPerChunk; var16++) {
            int var34 = this.field_4689 + this.random.nextInt(16) + 8;
            int var50 = this.random.nextInt(128);
            int var65 = this.field_4690 + this.random.nextInt(16) + 8;
            new DeadbushFeature(Block.DEADBUSH.id).method_4028(this.world, this.random, var34, var50, var65);
        }

        for (int var17 = 0; var17 < this.lilyPadsPerChunk; var17++) {
            int var35 = this.field_4689 + this.random.nextInt(16) + 8;
            int var51 = this.field_4690 + this.random.nextInt(16) + 8;
            int var66 = this.random.nextInt(128);

            while (var66 > 0 && this.world.getBlock(var35, var66 - 1, var51) == 0) {
                var66--;
            }

            this.lilyPadFeature.method_4028(this.world, this.random, var35, var66, var51);
        }

        for (int var18 = 0; var18 < this.mushroomsPerChunk; var18++) {
            if (this.random.nextInt(4) == 0) {
                int var36 = this.field_4689 + this.random.nextInt(16) + 8;
                int var52 = this.field_4690 + this.random.nextInt(16) + 8;
                int var67 = this.world.getHighestBlockY(var36, var52);
                this.brownMushroomFeature.method_4028(this.world, this.random, var36, var67, var52);
            }

            if (this.random.nextInt(8) == 0) {
                int var37 = this.field_4689 + this.random.nextInt(16) + 8;
                int var53 = this.field_4690 + this.random.nextInt(16) + 8;
                int var68 = this.random.nextInt(128);
                this.redMushroomFeature.method_4028(this.world, this.random, var37, var68, var53);
            }
        }

        if (this.random.nextInt(4) == 0) {
            int var19 = this.field_4689 + this.random.nextInt(16) + 8;
            int var38 = this.random.nextInt(128);
            int var54 = this.field_4690 + this.random.nextInt(16) + 8;
            this.brownMushroomFeature.method_4028(this.world, this.random, var19, var38, var54);
        }

        if (this.random.nextInt(8) == 0) {
            int var20 = this.field_4689 + this.random.nextInt(16) + 8;
            int var39 = this.random.nextInt(128);
            int var55 = this.field_4690 + this.random.nextInt(16) + 8;
            this.redMushroomFeature.method_4028(this.world, this.random, var20, var39, var55);
        }

        for (int var21 = 0; var21 < this.sugarcanePerChunk; var21++) {
            int var40 = this.field_4689 + this.random.nextInt(16) + 8;
            int var56 = this.field_4690 + this.random.nextInt(16) + 8;
            int var69 = this.random.nextInt(128);
            this.sugarcaneFeature.method_4028(this.world, this.random, var40, var69, var56);
        }

        for (int var22 = 0; var22 < 10; var22++) {
            int var41 = this.field_4689 + this.random.nextInt(16) + 8;
            int var57 = this.random.nextInt(128);
            int var70 = this.field_4690 + this.random.nextInt(16) + 8;
            this.sugarcaneFeature.method_4028(this.world, this.random, var41, var57, var70);
        }

        if (this.random.nextInt(32) == 0) {
            int var23 = this.field_4689 + this.random.nextInt(16) + 8;
            int var42 = this.random.nextInt(128);
            int var58 = this.field_4690 + this.random.nextInt(16) + 8;
            new PumpkinFeature().method_4028(this.world, this.random, var23, var42, var58);
        }

        for (int var24 = 0; var24 < this.cactusPerChunk; var24++) {
            int var43 = this.field_4689 + this.random.nextInt(16) + 8;
            int var59 = this.random.nextInt(128);
            int var71 = this.field_4690 + this.random.nextInt(16) + 8;
            this.cactusFeature.method_4028(this.world, this.random, var43, var59, var71);
        }

        if (this.generateLakes) {
            for (int var25 = 0; var25 < 50; var25++) {
                int var44 = this.field_4689 + this.random.nextInt(16) + 8;
                int var60 = this.random.nextInt(this.random.nextInt(120) + 8);
                int var72 = this.field_4690 + this.random.nextInt(16) + 8;
                new SpringFeature(Block.FLOWING_WATER.id).method_4028(this.world, this.random, var44, var60, var72);
            }

            for (int var26 = 0; var26 < 20; var26++) {
                int var45 = this.field_4689 + this.random.nextInt(16) + 8;
                int var61 = this.random.nextInt(this.random.nextInt(this.random.nextInt(112) + 8) + 8);
                int var73 = this.field_4690 + this.random.nextInt(16) + 8;
                new SpringFeature(Block.FLOWING_LAVA.id).method_4028(this.world, this.random, var45, var61, var73);
            }
        }
    }

    protected void generateOre(int var1, Feature var2, int var3, int var4) {
        for (int var5 = 0; var5 < var1; var5++) {
            int var6 = this.field_4689 + this.random.nextInt(16);
            int var7 = this.random.nextInt(var4 - var3) + var3;
            int var8 = this.field_4690 + this.random.nextInt(16);
            var2.method_4028(this.world, this.random, var6, var7, var8);
        }
    }

    protected void method_3850(int var1, Feature var2, int var3, int var4) {
        for (int var5 = 0; var5 < var1; var5++) {
            int var6 = this.field_4689 + this.random.nextInt(16);
            int var7 = this.random.nextInt(var4) + this.random.nextInt(var4) + (var3 - var4);
            int var8 = this.field_4690 + this.random.nextInt(16);
            var2.method_4028(this.world, this.random, var6, var7, var8);
        }
    }

    protected void generateOres() {
        this.generateOre(20, this.dirtFeature, 0, 128);
        this.generateOre(10, this.gravelFeature, 0, 128);
        this.generateOre(20, this.coalOreFeature, 0, 128);
        this.generateOre(20, this.ironOreFeature, 0, 64);
        this.generateOre(2, this.goldOreFeature, 0, 32);
        this.generateOre(8, this.field_4700, 0, 16);
        this.generateOre(1, this.field_4701, 0, 16);
        this.method_3850(1, this.lapisOreFeature, 16, 16);
    }
}

