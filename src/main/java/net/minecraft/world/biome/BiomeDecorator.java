package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.class_2185;
import net.minecraft.class_2217;
import net.minecraft.class_2254;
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
    protected FlowerPatchFeature dandelionFeature = new FlowerPatchFeature(Blocks.YELLOW_FLOWER, class_2185.DANDELION);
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

    public void decorate(World var1, Random var2, Biome var3, BlockPos var4) {
        if (this.world != null) {
            throw new RuntimeException("Already decorating");
        }

        this.world = var1;
        String var5 = var1.getLevelProperties().getGeneratorOptions();
        if (var5 != null) {
            this.worldProperties = class_2254.method_9186(var5).method_9187();
        } else {
            this.worldProperties = class_2254.method_9186("").method_9187();
        }

        this.random = var2;
        this.startPos = var4;
        this.dirtFeature = new OreFeature(Blocks.DIRT.getDefaultState(), this.worldProperties.dirtSize);
        this.gravelFeature = new OreFeature(Blocks.GRAVEL.getDefaultState(), this.worldProperties.gravelSize);
        this.graniteFeature = new OreFeature(Blocks.STONE.getDefaultState().with(StoneBlock.VARIANT, class_2217.GRANITE), this.worldProperties.graniteSize);
        this.dioriteFeature = new OreFeature(Blocks.STONE.getDefaultState().with(StoneBlock.VARIANT, class_2217.DIORITE), this.worldProperties.dioriteSize);
        this.andesiteFeature = new OreFeature(Blocks.STONE.getDefaultState().with(StoneBlock.VARIANT, class_2217.ANDESITE), this.worldProperties.andesiteSize);
        this.coalOreFeature = new OreFeature(Blocks.COAL_ORE.getDefaultState(), this.worldProperties.coalSize);
        this.ironOreFeature = new OreFeature(Blocks.IRON_ORE.getDefaultState(), this.worldProperties.ironSize);
        this.goldOreFeature = new OreFeature(Blocks.GOLD_ORE.getDefaultState(), this.worldProperties.goldSize);
        this.redstoneOreFeature = new OreFeature(Blocks.REDSTONE_ORE.getDefaultState(), this.worldProperties.redstoneSize);
        this.diamondOreFeature = new OreFeature(Blocks.DIAMOND_ORE.getDefaultState(), this.worldProperties.diamondSize);
        this.lapisOreFeature = new OreFeature(Blocks.LAPIS_LAZULI_ORE.getDefaultState(), this.worldProperties.lapisSize);
        this.generate(var3);
        this.world = null;
        this.random = null;
    }

    protected void generate(Biome var1) {
        this.generateOres();

        for (int var2 = 0; var2 < this.sandDisksPerChunk; var2++) {
            int var3 = this.random.nextInt(16) + 8;
            int var4 = this.random.nextInt(16) + 8;
            this.sandDiskFeature.generate(this.world, this.random, this.world.getTopPosition(this.startPos.add(var3, 0, var4)));
        }

        for (int var11 = 0; var11 < this.clayPerChunk; var11++) {
            int var14 = this.random.nextInt(16) + 8;
            int var31 = this.random.nextInt(16) + 8;
            this.clayFeature.generate(this.world, this.random, this.world.getTopPosition(this.startPos.add(var14, 0, var31)));
        }

        for (int var12 = 0; var12 < this.gravelDisksPerChunk; var12++) {
            int var15 = this.random.nextInt(16) + 8;
            int var32 = this.random.nextInt(16) + 8;
            this.gravelDiskFeature.generate(this.world, this.random, this.world.getTopPosition(this.startPos.add(var15, 0, var32)));
        }

        int var13 = this.treesPerChunk;
        if (this.random.nextInt(10) == 0) {
            var13++;
        }

        for (int var16 = 0; var16 < var13; var16++) {
            int var33 = this.random.nextInt(16) + 8;
            int var5 = this.random.nextInt(16) + 8;
            FoliageFeature var6 = var1.method_3822(this.random);
            var6.setLeafRadius();
            BlockPos var7 = this.world.getHighestBlock(this.startPos.add(var33, 0, var5));
            if (var6.generate(this.world, this.random, var7)) {
                var6.generateSurroundingFeatures(this.world, this.random, var7);
            }
        }

        for (int var17 = 0; var17 < this.hugeMushroomsPerChunk; var17++) {
            int var34 = this.random.nextInt(16) + 8;
            int var49 = this.random.nextInt(16) + 8;
            this.hugeMushroomFeature.generate(this.world, this.random, this.world.getHighestBlock(this.startPos.add(var34, 0, var49)));
        }

        for (int var18 = 0; var18 < this.flowersPerChunk; var18++) {
            int var35 = this.random.nextInt(16) + 8;
            int var50 = this.random.nextInt(16) + 8;
            int var64 = this.world.getHighestBlock(this.startPos.add(var35, 0, var50)).getY() + 32;
            if (var64 > 0) {
                int var78 = this.random.nextInt(var64);
                BlockPos var8 = this.startPos.add(var35, var78, var50);
                class_2185 var9 = var1.method_8589(this.random, var8);
                FlowerBlock var10 = var9.method_8783().method_8789();
                if (var10.getMaterial() != Material.AIR) {
                    this.dandelionFeature.method_9210(var10, var9);
                    this.dandelionFeature.generate(this.world, this.random, var8);
                }
            }
        }

        for (int var19 = 0; var19 < this.grassPerChunk; var19++) {
            int var36 = this.random.nextInt(16) + 8;
            int var51 = this.random.nextInt(16) + 8;
            int var65 = this.world.getHighestBlock(this.startPos.add(var36, 0, var51)).getY() * 2;
            if (var65 > 0) {
                int var79 = this.random.nextInt(var65);
                var1.method_3828(this.random).generate(this.world, this.random, this.startPos.add(var36, var79, var51));
            }
        }

        for (int var20 = 0; var20 < this.deadBushesPerChunk; var20++) {
            int var37 = this.random.nextInt(16) + 8;
            int var52 = this.random.nextInt(16) + 8;
            int var66 = this.world.getHighestBlock(this.startPos.add(var37, 0, var52)).getY() * 2;
            if (var66 > 0) {
                int var80 = this.random.nextInt(var66);
                new DeadbushFeature().generate(this.world, this.random, this.startPos.add(var37, var80, var52));
            }
        }

        for (int var21 = 0; var21 < this.lilyPadsPerChunk; var21++) {
            int var38 = this.random.nextInt(16) + 8;
            int var53 = this.random.nextInt(16) + 8;
            int var67 = this.world.getHighestBlock(this.startPos.add(var38, 0, var53)).getY() * 2;
            if (var67 > 0) {
                int var81 = this.random.nextInt(var67);
                BlockPos var88 = this.startPos.add(var38, var81, var53);

                while (var88.getY() > 0) {
                    BlockPos var91 = var88.down();
                    if (!this.world.isAir(var91)) {
                        break;
                    }

                    var88 = var91;
                }

                this.lilyPadFeature.generate(this.world, this.random, var88);
            }
        }

        for (int var22 = 0; var22 < this.mushroomsPerChunk; var22++) {
            if (this.random.nextInt(4) == 0) {
                int var39 = this.random.nextInt(16) + 8;
                int var54 = this.random.nextInt(16) + 8;
                BlockPos var68 = this.world.getHighestBlock(this.startPos.add(var39, 0, var54));
                this.brownMushroomFeature.generate(this.world, this.random, var68);
            }

            if (this.random.nextInt(8) == 0) {
                int var40 = this.random.nextInt(16) + 8;
                int var55 = this.random.nextInt(16) + 8;
                int var69 = this.world.getHighestBlock(this.startPos.add(var40, 0, var55)).getY() * 2;
                if (var69 > 0) {
                    int var82 = this.random.nextInt(var69);
                    BlockPos var89 = this.startPos.add(var40, var82, var55);
                    this.redMushroomFeature.generate(this.world, this.random, var89);
                }
            }
        }

        if (this.random.nextInt(4) == 0) {
            int var23 = this.random.nextInt(16) + 8;
            int var41 = this.random.nextInt(16) + 8;
            int var56 = this.world.getHighestBlock(this.startPos.add(var23, 0, var41)).getY() * 2;
            if (var56 > 0) {
                int var70 = this.random.nextInt(var56);
                this.brownMushroomFeature.generate(this.world, this.random, this.startPos.add(var23, var70, var41));
            }
        }

        if (this.random.nextInt(8) == 0) {
            int var24 = this.random.nextInt(16) + 8;
            int var42 = this.random.nextInt(16) + 8;
            int var57 = this.world.getHighestBlock(this.startPos.add(var24, 0, var42)).getY() * 2;
            if (var57 > 0) {
                int var71 = this.random.nextInt(var57);
                this.redMushroomFeature.generate(this.world, this.random, this.startPos.add(var24, var71, var42));
            }
        }

        for (int var25 = 0; var25 < this.sugarcanePerChunk; var25++) {
            int var43 = this.random.nextInt(16) + 8;
            int var58 = this.random.nextInt(16) + 8;
            int var72 = this.world.getHighestBlock(this.startPos.add(var43, 0, var58)).getY() * 2;
            if (var72 > 0) {
                int var83 = this.random.nextInt(var72);
                this.sugarcaneFeature.generate(this.world, this.random, this.startPos.add(var43, var83, var58));
            }
        }

        for (int var26 = 0; var26 < 10; var26++) {
            int var44 = this.random.nextInt(16) + 8;
            int var59 = this.random.nextInt(16) + 8;
            int var73 = this.world.getHighestBlock(this.startPos.add(var44, 0, var59)).getY() * 2;
            if (var73 > 0) {
                int var84 = this.random.nextInt(var73);
                this.sugarcaneFeature.generate(this.world, this.random, this.startPos.add(var44, var84, var59));
            }
        }

        if (this.random.nextInt(32) == 0) {
            int var27 = this.random.nextInt(16) + 8;
            int var45 = this.random.nextInt(16) + 8;
            int var60 = this.world.getHighestBlock(this.startPos.add(var27, 0, var45)).getY() * 2;
            if (var60 > 0) {
                int var74 = this.random.nextInt(var60);
                new PumpkinFeature().generate(this.world, this.random, this.startPos.add(var27, var74, var45));
            }
        }

        for (int var28 = 0; var28 < this.cactusPerChunk; var28++) {
            int var46 = this.random.nextInt(16) + 8;
            int var61 = this.random.nextInt(16) + 8;
            int var75 = this.world.getHighestBlock(this.startPos.add(var46, 0, var61)).getY() * 2;
            if (var75 > 0) {
                int var85 = this.random.nextInt(var75);
                this.cactusFeature.generate(this.world, this.random, this.startPos.add(var46, var85, var61));
            }
        }

        if (this.generateLakes) {
            for (int var29 = 0; var29 < 50; var29++) {
                int var47 = this.random.nextInt(16) + 8;
                int var62 = this.random.nextInt(16) + 8;
                int var76 = this.random.nextInt(248) + 8;
                if (var76 > 0) {
                    int var86 = this.random.nextInt(var76);
                    BlockPos var90 = this.startPos.add(var47, var86, var62);
                    new SpringFeature(Blocks.FLOWING_WATER).generate(this.world, this.random, var90);
                }
            }

            for (int var30 = 0; var30 < 20; var30++) {
                int var48 = this.random.nextInt(16) + 8;
                int var63 = this.random.nextInt(16) + 8;
                int var77 = this.random.nextInt(this.random.nextInt(this.random.nextInt(240) + 8) + 8);
                BlockPos var87 = this.startPos.add(var48, var77, var63);
                new SpringFeature(Blocks.FLOWING_LAVA).generate(this.world, this.random, var87);
            }
        }
    }

    protected void generateOre(int var1, Feature var2, int var3, int var4) {
        if (var4 < var3) {
            int var5 = var3;
            var3 = var4;
            var4 = var5;
        } else if (var4 == var3) {
            if (var3 < 255) {
                var4++;
            } else {
                var3--;
            }
        }

        for (int var7 = 0; var7 < var1; var7++) {
            BlockPos var6 = this.startPos.add(this.random.nextInt(16), this.random.nextInt(var4 - var3) + var3, this.random.nextInt(16));
            var2.generate(this.world, this.random, var6);
        }
    }

    protected void method_3850(int var1, Feature var2, int var3, int var4) {
        for (int var5 = 0; var5 < var1; var5++) {
            BlockPos var6 = this.startPos
                .add(this.random.nextInt(16), this.random.nextInt(var4) + this.random.nextInt(var4) + var3 - var4, this.random.nextInt(16));
            var2.generate(this.world, this.random, var6);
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

