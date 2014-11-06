package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.FlowerBlock__Type;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.StoneBlock__Variant;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions__Builder;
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
    protected World world;
    protected Random random;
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
    protected FlowerFeature flower = new FlowerFeature(Blocks.YELLOW_FLOWER, FlowerBlock__Type.DANDELION);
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

    public void decorate(World var1, Random var2, Biome var3, BlockPos var4) {
        if (this.world != null) {
            throw new RuntimeException("Already decorating");
        }

        this.world = var1;
        String var5 = var1.getData().getGeneratorOptions();
        if (var5 != null) {
            this.options = OverworldGeneratorOptions__Builder.fromJson(var5).build();
        } else {
            this.options = OverworldGeneratorOptions__Builder.fromJson("").build();
        }

        this.random = var2;
        this.pos = var4;
        this.dirtVein = new VeinFeature(Blocks.DIRT.defaultState(), this.options.dirtSize);
        this.gravelVein = new VeinFeature(Blocks.GRAVEL.defaultState(), this.options.gravelSize);
        this.graniteVein = new VeinFeature(Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock__Variant.GRANITE), this.options.graniteSize);
        this.dioriteVein = new VeinFeature(Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock__Variant.DIORITE), this.options.dioriteSize);
        this.andesiteVein = new VeinFeature(Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock__Variant.ANDESITE), this.options.andesiteSize);
        this.coalOreVein = new VeinFeature(Blocks.COAL_ORE.defaultState(), this.options.coalSize);
        this.ironOreVein = new VeinFeature(Blocks.IRON_ORE.defaultState(), this.options.ironSize);
        this.goldOreVein = new VeinFeature(Blocks.GOLD_ORE.defaultState(), this.options.goldSize);
        this.redstoneOreVein = new VeinFeature(Blocks.REDSTONE_ORE.defaultState(), this.options.redstoneSize);
        this.diamondOreVein = new VeinFeature(Blocks.DIAMOND_ORE.defaultState(), this.options.diamondSize);
        this.lapisOreVein = new VeinFeature(Blocks.LAPIS_ORE.defaultState(), this.options.lapisSize);
        this.decorate(var3);
        this.world = null;
        this.random = null;
    }

    protected void decorate(Biome var1) {
        this.placeVeins();

        for (int var2 = 0; var2 < this.sandPatchAttempts; var2++) {
            int var3 = this.random.nextInt(16) + 8;
            int var4 = this.random.nextInt(16) + 8;
            this.sandPatch.place(this.world, this.random, this.world.getSurfaceHeight(this.pos.add(var3, 0, var4)));
        }

        for (int var11 = 0; var11 < this.clayPatchAttempts; var11++) {
            int var14 = this.random.nextInt(16) + 8;
            int var31 = this.random.nextInt(16) + 8;
            this.clayPatch.place(this.world, this.random, this.world.getSurfaceHeight(this.pos.add(var14, 0, var31)));
        }

        for (int var12 = 0; var12 < this.gravelPatchAttempts; var12++) {
            int var15 = this.random.nextInt(16) + 8;
            int var32 = this.random.nextInt(16) + 8;
            this.gravelPatch.place(this.world, this.random, this.world.getSurfaceHeight(this.pos.add(var15, 0, var32)));
        }

        int var13 = this.treeAttempts;
        if (this.random.nextInt(10) == 0) {
            var13++;
        }

        for (int var16 = 0; var16 < var13; var16++) {
            int var33 = this.random.nextInt(16) + 8;
            int var5 = this.random.nextInt(16) + 8;
            AbstractTreeFeature var6 = var1.pickTree(this.random);
            var6.prepare();
            BlockPos var7 = this.world.getHeight(this.pos.add(var33, 0, var5));
            if (var6.place(this.world, this.random, var7)) {
                var6.placeSoil(this.world, this.random, var7);
            }
        }

        for (int var17 = 0; var17 < this.hugeMushroomAttempts; var17++) {
            int var34 = this.random.nextInt(16) + 8;
            int var49 = this.random.nextInt(16) + 8;
            this.hugeRedMushroom.place(this.world, this.random, this.world.getHeight(this.pos.add(var34, 0, var49)));
        }

        for (int var18 = 0; var18 < this.flowerAttempts; var18++) {
            int var35 = this.random.nextInt(16) + 8;
            int var50 = this.random.nextInt(16) + 8;
            int var64 = this.world.getHeight(this.pos.add(var35, 0, var50)).getY() + 32;
            if (var64 > 0) {
                int var78 = this.random.nextInt(var64);
                BlockPos var8 = this.pos.add(var35, var78, var50);
                FlowerBlock__Type var9 = var1.getRandomFlower(this.random, var8);
                FlowerBlock var10 = var9.getGroup().getBlock();
                if (var10.getMaterial() != Material.AIR) {
                    this.flower.set(var10, var9);
                    this.flower.place(this.world, this.random, var8);
                }
            }
        }

        for (int var19 = 0; var19 < this.grassAttempts; var19++) {
            int var36 = this.random.nextInt(16) + 8;
            int var51 = this.random.nextInt(16) + 8;
            int var65 = this.world.getHeight(this.pos.add(var36, 0, var51)).getY() * 2;
            if (var65 > 0) {
                int var79 = this.random.nextInt(var65);
                var1.pickPlant(this.random).place(this.world, this.random, this.pos.add(var36, var79, var51));
            }
        }

        for (int var20 = 0; var20 < this.deadBushAttempts; var20++) {
            int var37 = this.random.nextInt(16) + 8;
            int var52 = this.random.nextInt(16) + 8;
            int var66 = this.world.getHeight(this.pos.add(var37, 0, var52)).getY() * 2;
            if (var66 > 0) {
                int var80 = this.random.nextInt(var66);
                new DeadBushFeature().place(this.world, this.random, this.pos.add(var37, var80, var52));
            }
        }

        for (int var21 = 0; var21 < this.lilyPadAttempts; var21++) {
            int var38 = this.random.nextInt(16) + 8;
            int var53 = this.random.nextInt(16) + 8;
            int var67 = this.world.getHeight(this.pos.add(var38, 0, var53)).getY() * 2;
            if (var67 > 0) {
                int var81 = this.random.nextInt(var67);
                BlockPos var88 = this.pos.add(var38, var81, var53);

                while (var88.getY() > 0) {
                    BlockPos var91 = var88.down();
                    if (!this.world.isAir(var91)) {
                        break;
                    }

                    var88 = var91;
                }

                this.lilyPad.place(this.world, this.random, var88);
            }
        }

        for (int var22 = 0; var22 < this.mushroomAttempts; var22++) {
            if (this.random.nextInt(4) == 0) {
                int var39 = this.random.nextInt(16) + 8;
                int var54 = this.random.nextInt(16) + 8;
                BlockPos var68 = this.world.getHeight(this.pos.add(var39, 0, var54));
                this.brownMushroom.place(this.world, this.random, var68);
            }

            if (this.random.nextInt(8) == 0) {
                int var40 = this.random.nextInt(16) + 8;
                int var55 = this.random.nextInt(16) + 8;
                int var69 = this.world.getHeight(this.pos.add(var40, 0, var55)).getY() * 2;
                if (var69 > 0) {
                    int var82 = this.random.nextInt(var69);
                    BlockPos var89 = this.pos.add(var40, var82, var55);
                    this.redMushroom.place(this.world, this.random, var89);
                }
            }
        }

        if (this.random.nextInt(4) == 0) {
            int var23 = this.random.nextInt(16) + 8;
            int var41 = this.random.nextInt(16) + 8;
            int var56 = this.world.getHeight(this.pos.add(var23, 0, var41)).getY() * 2;
            if (var56 > 0) {
                int var70 = this.random.nextInt(var56);
                this.brownMushroom.place(this.world, this.random, this.pos.add(var23, var70, var41));
            }
        }

        if (this.random.nextInt(8) == 0) {
            int var24 = this.random.nextInt(16) + 8;
            int var42 = this.random.nextInt(16) + 8;
            int var57 = this.world.getHeight(this.pos.add(var24, 0, var42)).getY() * 2;
            if (var57 > 0) {
                int var71 = this.random.nextInt(var57);
                this.redMushroom.place(this.world, this.random, this.pos.add(var24, var71, var42));
            }
        }

        for (int var25 = 0; var25 < this.sugarcaneAttempts; var25++) {
            int var43 = this.random.nextInt(16) + 8;
            int var58 = this.random.nextInt(16) + 8;
            int var72 = this.world.getHeight(this.pos.add(var43, 0, var58)).getY() * 2;
            if (var72 > 0) {
                int var83 = this.random.nextInt(var72);
                this.sugarcane.place(this.world, this.random, this.pos.add(var43, var83, var58));
            }
        }

        for (int var26 = 0; var26 < 10; var26++) {
            int var44 = this.random.nextInt(16) + 8;
            int var59 = this.random.nextInt(16) + 8;
            int var73 = this.world.getHeight(this.pos.add(var44, 0, var59)).getY() * 2;
            if (var73 > 0) {
                int var84 = this.random.nextInt(var73);
                this.sugarcane.place(this.world, this.random, this.pos.add(var44, var84, var59));
            }
        }

        if (this.random.nextInt(32) == 0) {
            int var27 = this.random.nextInt(16) + 8;
            int var45 = this.random.nextInt(16) + 8;
            int var60 = this.world.getHeight(this.pos.add(var27, 0, var45)).getY() * 2;
            if (var60 > 0) {
                int var74 = this.random.nextInt(var60);
                new PumpkinPatchFeature().place(this.world, this.random, this.pos.add(var27, var74, var45));
            }
        }

        for (int var28 = 0; var28 < this.cactusAttempts; var28++) {
            int var46 = this.random.nextInt(16) + 8;
            int var61 = this.random.nextInt(16) + 8;
            int var75 = this.world.getHeight(this.pos.add(var46, 0, var61)).getY() * 2;
            if (var75 > 0) {
                int var85 = this.random.nextInt(var75);
                this.cactus.place(this.world, this.random, this.pos.add(var46, var85, var61));
            }
        }

        if (this.placeLakes) {
            for (int var29 = 0; var29 < 50; var29++) {
                int var47 = this.random.nextInt(16) + 8;
                int var62 = this.random.nextInt(16) + 8;
                int var76 = this.random.nextInt(248) + 8;
                if (var76 > 0) {
                    int var86 = this.random.nextInt(var76);
                    BlockPos var90 = this.pos.add(var47, var86, var62);
                    new LiquidFallFeature(Blocks.FLOWING_WATER).place(this.world, this.random, var90);
                }
            }

            for (int var30 = 0; var30 < 20; var30++) {
                int var48 = this.random.nextInt(16) + 8;
                int var63 = this.random.nextInt(16) + 8;
                int var77 = this.random.nextInt(this.random.nextInt(this.random.nextInt(240) + 8) + 8);
                BlockPos var87 = this.pos.add(var48, var77, var63);
                new LiquidFallFeature(Blocks.FLOWING_LAVA).place(this.world, this.random, var87);
            }
        }
    }

    protected void placeVeinLinear(int var1, Feature var2, int var3, int var4) {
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
            BlockPos var6 = this.pos.add(this.random.nextInt(16), this.random.nextInt(var4 - var3) + var3, this.random.nextInt(16));
            var2.place(this.world, this.random, var6);
        }
    }

    protected void placeVeinTriangular(int var1, Feature var2, int var3, int var4) {
        for (int var5 = 0; var5 < var1; var5++) {
            BlockPos var6 = this.pos.add(this.random.nextInt(16), this.random.nextInt(var4) + this.random.nextInt(var4) + var3 - var4, this.random.nextInt(16));
            var2.place(this.world, this.random, var6);
        }
    }

    protected void placeVeins() {
        this.placeVeinLinear(this.options.dirtCount, this.dirtVein, this.options.dirtMinHeight, this.options.dirtMaxHeight);
        this.placeVeinLinear(this.options.gravelCount, this.gravelVein, this.options.gravelMinHeight, this.options.gravelMaxHeight);
        this.placeVeinLinear(this.options.dioriteCount, this.dioriteVein, this.options.dioriteMinHeight, this.options.dioriteMaxHeight);
        this.placeVeinLinear(this.options.graniteCount, this.graniteVein, this.options.graniteMinHeight, this.options.graniteMaxHeight);
        this.placeVeinLinear(this.options.andesiteCount, this.andesiteVein, this.options.andesiteMinHeight, this.options.andesiteMaxHeight);
        this.placeVeinLinear(this.options.coalCount, this.coalOreVein, this.options.coalMinHeight, this.options.coalMaxHeight);
        this.placeVeinLinear(this.options.ironCount, this.ironOreVein, this.options.ironMinHeight, this.options.ironMaxHeight);
        this.placeVeinLinear(this.options.goldCount, this.goldOreVein, this.options.goldMinHeight, this.options.goldMaxHeight);
        this.placeVeinLinear(this.options.redstoneCount, this.redstoneOreVein, this.options.redstoneMinHeight, this.options.redstoneMaxHeight);
        this.placeVeinLinear(this.options.diamondCount, this.diamondOreVein, this.options.diamondMinHeight, this.options.diamondMaxHeight);
        this.placeVeinTriangular(this.options.lapisCount, this.lapisOreVein, this.options.lapisMinHeight, this.options.lapisMaxHeight);
    }
}

