package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.CactusFeature;
import net.minecraft.world.gen.feature.ClayFeature;
import net.minecraft.world.gen.feature.DeadbushFeature;
import net.minecraft.world.gen.feature.DiskFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerPatchFeature;
import net.minecraft.world.gen.feature.FoliageFeature;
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
    protected Feature clayFeature = new ClayFeature(4);
    protected Feature sandDiskFeature = new DiskFeature(Blocks.field_7431, 7);
    protected Feature gravelDiskFeature = new DiskFeature(Blocks.GRAVEL, 6);
    protected Feature dirtFeature = new OreFeature(Blocks.DIRT, 32);
    protected Feature gravelFeature = new OreFeature(Blocks.GRAVEL, 32);
    protected Feature coalOreFeature = new OreFeature(Blocks.COAL_ORE, 16);
    protected Feature ironOreFeature = new OreFeature(Blocks.IRON_ORE, 8);
    protected Feature goldOreFeature = new OreFeature(Blocks.GOLD_ORE, 8);
    protected Feature field_4700 = new OreFeature(Blocks.REDSTONE_ORE, 7);
    protected Feature field_4701 = new OreFeature(Blocks.DIAMOND_ORE, 7);
    protected Feature lapisOreFeature = new OreFeature(Blocks.LAPIS_LAZULI_ORE, 6);
    protected FlowerPatchFeature dandelionFeature = new FlowerPatchFeature(Blocks.YELLOW_FLOWER);
    protected Feature brownMushroomFeature = new FlowerPatchFeature(Blocks.BROWN_MUSHROOM);
    protected Feature redMushroomFeature = new FlowerPatchFeature(Blocks.RED_MUSHROOM);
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

    public void method_3848(World var1, Random var2, Biome var3, int var4, int var5) {
        if (this.world != null) {
            throw new RuntimeException("Already decorating!!");
        }

        this.world = var1;
        this.random = var2;
        this.field_4689 = var4;
        this.field_4690 = var5;
        this.generate(var3);
        this.world = null;
        this.random = null;
    }

    protected void generate(Biome var1) {
        this.generateOres();

        for (int var2 = 0; var2 < this.sandDisksPerChunk; var2++) {
            int var3 = this.field_4689 + this.random.nextInt(16) + 8;
            int var4 = this.field_4690 + this.random.nextInt(16) + 8;
            this.sandDiskFeature.method_4028(this.world, this.random, var3, this.world.method_3708(var3, var4), var4);
        }

        for (int var9 = 0; var9 < this.clayPerChunk; var9++) {
            int var12 = this.field_4689 + this.random.nextInt(16) + 8;
            int var29 = this.field_4690 + this.random.nextInt(16) + 8;
            this.clayFeature.method_4028(this.world, this.random, var12, this.world.method_3708(var12, var29), var29);
        }

        for (int var10 = 0; var10 < this.gravelDisksPerChunk; var10++) {
            int var13 = this.field_4689 + this.random.nextInt(16) + 8;
            int var30 = this.field_4690 + this.random.nextInt(16) + 8;
            this.gravelDiskFeature.method_4028(this.world, this.random, var13, this.world.method_3708(var13, var30), var30);
        }

        int var11 = this.treesPerChunk;
        if (this.random.nextInt(10) == 0) {
            var11++;
        }

        for (int var14 = 0; var14 < var11; var14++) {
            int var31 = this.field_4689 + this.random.nextInt(16) + 8;
            int var5 = this.field_4690 + this.random.nextInt(16) + 8;
            int var6 = this.world.getHighestBlockY(var31, var5);
            FoliageFeature var7 = var1.method_3822(this.random);
            var7.method_4025(1.0, 1.0, 1.0);
            if (var7.method_4028(this.world, this.random, var31, var6, var5)) {
                var7.method_6549(this.world, this.random, var31, var6, var5);
            }
        }

        for (int var15 = 0; var15 < this.hugeMushroomsPerChunk; var15++) {
            int var32 = this.field_4689 + this.random.nextInt(16) + 8;
            int var47 = this.field_4690 + this.random.nextInt(16) + 8;
            this.hugeMushroomFeature.method_4028(this.world, this.random, var32, this.world.getHighestBlockY(var32, var47), var47);
        }

        for (int var16 = 0; var16 < this.flowersPerChunk; var16++) {
            int var33 = this.field_4689 + this.random.nextInt(16) + 8;
            int var48 = this.field_4690 + this.random.nextInt(16) + 8;
            int var62 = this.random.nextInt(this.world.getHighestBlockY(var33, var48) + 32);
            String var73 = var1.method_6423(this.random, var33, var62, var48);
            FlowerBlock var8 = FlowerBlock.method_6486(var73);
            if (var8.getMaterial() != Material.AIR) {
                this.dandelionFeature.method_6551(var8, FlowerBlock.method_6487(var73));
                this.dandelionFeature.method_4028(this.world, this.random, var33, var62, var48);
            }
        }

        for (int var17 = 0; var17 < this.grassPerChunk; var17++) {
            int var34 = this.field_4689 + this.random.nextInt(16) + 8;
            int var49 = this.field_4690 + this.random.nextInt(16) + 8;
            int var63 = this.random.nextInt(this.world.getHighestBlockY(var34, var49) * 2);
            Feature var74 = var1.method_3828(this.random);
            var74.method_4028(this.world, this.random, var34, var63, var49);
        }

        for (int var18 = 0; var18 < this.deadBushesPerChunk; var18++) {
            int var35 = this.field_4689 + this.random.nextInt(16) + 8;
            int var50 = this.field_4690 + this.random.nextInt(16) + 8;
            int var64 = this.random.nextInt(this.world.getHighestBlockY(var35, var50) * 2);
            new DeadbushFeature(Blocks.DEADBUSH).method_4028(this.world, this.random, var35, var64, var50);
        }

        for (int var19 = 0; var19 < this.lilyPadsPerChunk; var19++) {
            int var36 = this.field_4689 + this.random.nextInt(16) + 8;
            int var51 = this.field_4690 + this.random.nextInt(16) + 8;
            int var65 = this.random.nextInt(this.world.getHighestBlockY(var36, var51) * 2);

            while (var65 > 0 && this.world.isAir(var36, var65 - 1, var51)) {
                var65--;
            }

            this.lilyPadFeature.method_4028(this.world, this.random, var36, var65, var51);
        }

        for (int var20 = 0; var20 < this.mushroomsPerChunk; var20++) {
            if (this.random.nextInt(4) == 0) {
                int var37 = this.field_4689 + this.random.nextInt(16) + 8;
                int var52 = this.field_4690 + this.random.nextInt(16) + 8;
                int var66 = this.world.getHighestBlockY(var37, var52);
                this.brownMushroomFeature.method_4028(this.world, this.random, var37, var66, var52);
            }

            if (this.random.nextInt(8) == 0) {
                int var38 = this.field_4689 + this.random.nextInt(16) + 8;
                int var53 = this.field_4690 + this.random.nextInt(16) + 8;
                int var67 = this.random.nextInt(this.world.getHighestBlockY(var38, var53) * 2);
                this.redMushroomFeature.method_4028(this.world, this.random, var38, var67, var53);
            }
        }

        if (this.random.nextInt(4) == 0) {
            int var21 = this.field_4689 + this.random.nextInt(16) + 8;
            int var39 = this.field_4690 + this.random.nextInt(16) + 8;
            int var54 = this.random.nextInt(this.world.getHighestBlockY(var21, var39) * 2);
            this.brownMushroomFeature.method_4028(this.world, this.random, var21, var54, var39);
        }

        if (this.random.nextInt(8) == 0) {
            int var22 = this.field_4689 + this.random.nextInt(16) + 8;
            int var40 = this.field_4690 + this.random.nextInt(16) + 8;
            int var55 = this.random.nextInt(this.world.getHighestBlockY(var22, var40) * 2);
            this.redMushroomFeature.method_4028(this.world, this.random, var22, var55, var40);
        }

        for (int var23 = 0; var23 < this.sugarcanePerChunk; var23++) {
            int var41 = this.field_4689 + this.random.nextInt(16) + 8;
            int var56 = this.field_4690 + this.random.nextInt(16) + 8;
            int var68 = this.random.nextInt(this.world.getHighestBlockY(var41, var56) * 2);
            this.sugarcaneFeature.method_4028(this.world, this.random, var41, var68, var56);
        }

        for (int var24 = 0; var24 < 10; var24++) {
            int var42 = this.field_4689 + this.random.nextInt(16) + 8;
            int var57 = this.field_4690 + this.random.nextInt(16) + 8;
            int var69 = this.random.nextInt(this.world.getHighestBlockY(var42, var57) * 2);
            this.sugarcaneFeature.method_4028(this.world, this.random, var42, var69, var57);
        }

        if (this.random.nextInt(32) == 0) {
            int var25 = this.field_4689 + this.random.nextInt(16) + 8;
            int var43 = this.field_4690 + this.random.nextInt(16) + 8;
            int var58 = this.random.nextInt(this.world.getHighestBlockY(var25, var43) * 2);
            new PumpkinFeature().method_4028(this.world, this.random, var25, var58, var43);
        }

        for (int var26 = 0; var26 < this.cactusPerChunk; var26++) {
            int var44 = this.field_4689 + this.random.nextInt(16) + 8;
            int var59 = this.field_4690 + this.random.nextInt(16) + 8;
            int var70 = this.random.nextInt(this.world.getHighestBlockY(var44, var59) * 2);
            this.cactusFeature.method_4028(this.world, this.random, var44, var70, var59);
        }

        if (this.generateLakes) {
            for (int var27 = 0; var27 < 50; var27++) {
                int var45 = this.field_4689 + this.random.nextInt(16) + 8;
                int var60 = this.random.nextInt(this.random.nextInt(248) + 8);
                int var71 = this.field_4690 + this.random.nextInt(16) + 8;
                new SpringFeature(Blocks.FLOWING_WATER).method_4028(this.world, this.random, var45, var60, var71);
            }

            for (int var28 = 0; var28 < 20; var28++) {
                int var46 = this.field_4689 + this.random.nextInt(16) + 8;
                int var61 = this.random.nextInt(this.random.nextInt(this.random.nextInt(240) + 8) + 8);
                int var72 = this.field_4690 + this.random.nextInt(16) + 8;
                new SpringFeature(Blocks.FLOWING_LAVA).method_4028(this.world, this.random, var46, var61, var72);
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
        this.generateOre(20, this.dirtFeature, 0, 256);
        this.generateOre(10, this.gravelFeature, 0, 256);
        this.generateOre(20, this.coalOreFeature, 0, 128);
        this.generateOre(20, this.ironOreFeature, 0, 64);
        this.generateOre(2, this.goldOreFeature, 0, 32);
        this.generateOre(8, this.field_4700, 0, 16);
        this.generateOre(1, this.field_4701, 0, 16);
        this.method_3850(1, this.lapisOreFeature, 16, 16);
    }
}

