package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheEndDimension;

public class FireBlock extends Block {
    private int[] field_278 = new int[256];
    private int[] field_279 = new int[256];
    @Environment(EnvType.CLIENT)
    private Texture[] field_5552;

    protected FireBlock() {
        super(Material.FIRE);
        this.setTickRandomly(true);
    }

    public static void registerDefaultFlammables() {
        Blocks.FIRE.method_315(getIdByBlock(Blocks.PLANKS), 5, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.DOUBLE_WOODEN_SLAB), 5, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.WOODEN_SLAB), 5, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.FENCE), 5, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.WOODEN_STAIRS), 5, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.BIRCH_STAIRS), 5, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.SPRUCE_STAIRS), 5, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.JUNGLE_STAIRS), 5, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.LOG), 5, 5);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.LOG2), 5, 5);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.LEAVES), 30, 60);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.LEAVES2), 30, 60);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.BOOKSHELF), 30, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.TNT), 15, 100);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.TALLGRASS), 60, 100);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.DOUBLE_PLANT), 60, 100);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.YELLOW_FLOWER), 60, 100);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.RED_FLOWER), 60, 100);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.WOOL), 30, 60);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.VINE), 15, 100);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.COAL_BLOCK), 5, 5);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.HAY_BALE), 60, 20);
        Blocks.FIRE.method_315(getIdByBlock(Blocks.CARPET), 60, 20);
    }

    public void method_315(int var1, int var2, int var3) {
        this.field_278[var1] = var2;
        this.field_279[var1] = var3;
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public int getTickRate(World var1) {
        return 30;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.getGameRules().getBoolean("doFireTick")) {
            boolean var6 = var1.getBlock(var2, var3 - 1, var4) == Blocks.NETHERRACK;
            if (var1.dimension instanceof TheEndDimension && var1.getBlock(var2, var3 - 1, var4) == Blocks.BEDROCK) {
                var6 = true;
            }

            if (!this.canPlaceBlockAt(var1, var2, var3, var4)) {
                var1.method_4722(var2, var3, var4);
            }

            if (var6
                || !var1.isRaining()
                || !var1.isBeingRainedOn(var2, var3, var4)
                    && !var1.isBeingRainedOn(var2 - 1, var3, var4)
                    && !var1.isBeingRainedOn(var2 + 1, var3, var4)
                    && !var1.isBeingRainedOn(var2, var3, var4 - 1)
                    && !var1.isBeingRainedOn(var2, var3, var4 + 1)) {
                int var7 = var1.getBlockData(var2, var3, var4);
                if (var7 < 15) {
                    var1.method_4718(var2, var3, var4, var7 + var5.nextInt(3) / 2, 4);
                }

                var1.method_3599(var2, var3, var4, this, this.getTickRate(var1) + var5.nextInt(10));
                if (!var6 && !this.method_319(var1, var2, var3, var4)) {
                    if (!World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) || var7 > 3) {
                        var1.method_4722(var2, var3, var4);
                    }
                } else if (!var6 && !this.method_317(var1, var2, var3 - 1, var4) && var7 == 15 && var5.nextInt(4) == 0) {
                    var1.method_4722(var2, var3, var4);
                } else {
                    boolean var8 = var1.isHighHumidity(var2, var3, var4);
                    byte var9 = 0;
                    if (var8) {
                        var9 = -50;
                    }

                    this.method_316(var1, var2 + 1, var3, var4, 300 + var9, var5, var7);
                    this.method_316(var1, var2 - 1, var3, var4, 300 + var9, var5, var7);
                    this.method_316(var1, var2, var3 - 1, var4, 250 + var9, var5, var7);
                    this.method_316(var1, var2, var3 + 1, var4, 250 + var9, var5, var7);
                    this.method_316(var1, var2, var3, var4 - 1, 300 + var9, var5, var7);
                    this.method_316(var1, var2, var3, var4 + 1, 300 + var9, var5, var7);

                    for (int var10 = var2 - 1; var10 <= var2 + 1; var10++) {
                        for (int var11 = var4 - 1; var11 <= var4 + 1; var11++) {
                            for (int var12 = var3 - 1; var12 <= var3 + 4; var12++) {
                                if (var10 != var2 || var12 != var3 || var11 != var4) {
                                    int var13 = 100;
                                    if (var12 > var3 + 1) {
                                        var13 += (var12 - (var3 + 1)) * 100;
                                    }

                                    int var14 = this.method_320(var1, var10, var12, var11);
                                    if (var14 > 0) {
                                        int var15 = (var14 + 40 + var1.difficulty.getId() * 7) / (var7 + 30);
                                        if (var8) {
                                            var15 /= 2;
                                        }

                                        if (var15 > 0
                                            && var5.nextInt(var13) <= var15
                                            && (!var1.isRaining() || !var1.isBeingRainedOn(var10, var12, var11))
                                            && !var1.isBeingRainedOn(var10 - 1, var12, var4)
                                            && !var1.isBeingRainedOn(var10 + 1, var12, var11)
                                            && !var1.isBeingRainedOn(var10, var12, var11 - 1)
                                            && !var1.isBeingRainedOn(var10, var12, var11 + 1)) {
                                            int var16 = var7 + var5.nextInt(5) / 4;
                                            if (var16 > 15) {
                                                var16 = 15;
                                            }

                                            var1.setBlock(var10, var12, var11, this, var16, 3);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                var1.method_4722(var2, var3, var4);
            }
        }
    }

    @Override
    public boolean doImmediateUpdates() {
        return false;
    }

    private void method_316(World var1, int var2, int var3, int var4, int var5, Random var6, int var7) {
        int var8 = this.field_279[Block.getIdByBlock(var1.getBlock(var2, var3, var4))];
        if (var6.nextInt(var5) < var8) {
            boolean var9 = var1.getBlock(var2, var3, var4) == Blocks.TNT;
            if (var6.nextInt(var7 + 10) < 5 && !var1.isBeingRainedOn(var2, var3, var4)) {
                int var10 = var7 + var6.nextInt(5) / 4;
                if (var10 > 15) {
                    var10 = 15;
                }

                var1.setBlock(var2, var3, var4, this, var10, 3);
            } else {
                var1.method_4722(var2, var3, var4);
            }

            if (var9) {
                Blocks.TNT.onDestroyed(var1, var2, var3, var4, 1);
            }
        }
    }

    private boolean method_319(World var1, int var2, int var3, int var4) {
        if (this.method_317(var1, var2 + 1, var3, var4)) {
            return true;
        } else if (this.method_317(var1, var2 - 1, var3, var4)) {
            return true;
        } else if (this.method_317(var1, var2, var3 - 1, var4)) {
            return true;
        } else if (this.method_317(var1, var2, var3 + 1, var4)) {
            return true;
        } else {
            return this.method_317(var1, var2, var3, var4 - 1) ? true : this.method_317(var1, var2, var3, var4 + 1);
        }
    }

    private int method_320(World var1, int var2, int var3, int var4) {
        int var5 = 0;
        if (!var1.isAir(var2, var3, var4)) {
            return 0;
        }

        var5 = this.method_318(var1, var2 + 1, var3, var4, var5);
        var5 = this.method_318(var1, var2 - 1, var3, var4, var5);
        var5 = this.method_318(var1, var2, var3 - 1, var4, var5);
        var5 = this.method_318(var1, var2, var3 + 1, var4, var5);
        var5 = this.method_318(var1, var2, var3, var4 - 1, var5);
        return this.method_318(var1, var2, var3, var4 + 1, var5);
    }

    @Override
    public boolean hasCollision() {
        return false;
    }

    public boolean method_317(BlockView var1, int var2, int var3, int var4) {
        return this.field_278[Block.getIdByBlock(var1.getBlock(var2, var3, var4))] > 0;
    }

    public int method_318(World var1, int var2, int var3, int var4, int var5) {
        int var6 = this.field_278[Block.getIdByBlock(var1.getBlock(var2, var3, var4))];
        return var6 > var5 ? var6 : var5;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) || this.method_319(var1, var2, var3, var4);
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) && !this.method_319(var1, var2, var3, var4)) {
            var1.method_4722(var2, var3, var4);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        if (var1.dimension.dimensionType > 0 || !Blocks.NETHER_PORTAL.method_6499(var1, var2, var3, var4)) {
            if (!World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) && !this.method_319(var1, var2, var3, var4)) {
                var1.method_4722(var2, var3, var4);
            } else {
                var1.method_3599(var2, var3, var4, this, this.getTickRate(var1) + var1.random.nextInt(10));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        if (var5.nextInt(24) == 0) {
            var1.playSound(var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, "fire.fire", 1.0F + var5.nextFloat(), var5.nextFloat() * 0.7F + 0.3F, false);
        }

        if (!World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) && !Blocks.FIRE.method_317(var1, var2, var3 - 1, var4)) {
            if (Blocks.FIRE.method_317(var1, var2 - 1, var3, var4)) {
                for (int var10 = 0; var10 < 2; var10++) {
                    float var15 = var2 + var5.nextFloat() * 0.1F;
                    float var20 = var3 + var5.nextFloat();
                    float var25 = var4 + var5.nextFloat();
                    var1.spawnParticle("largesmoke", var15, var20, var25, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.method_317(var1, var2 + 1, var3, var4)) {
                for (int var11 = 0; var11 < 2; var11++) {
                    float var16 = var2 + 1 - var5.nextFloat() * 0.1F;
                    float var21 = var3 + var5.nextFloat();
                    float var26 = var4 + var5.nextFloat();
                    var1.spawnParticle("largesmoke", var16, var21, var26, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.method_317(var1, var2, var3, var4 - 1)) {
                for (int var12 = 0; var12 < 2; var12++) {
                    float var17 = var2 + var5.nextFloat();
                    float var22 = var3 + var5.nextFloat();
                    float var27 = var4 + var5.nextFloat() * 0.1F;
                    var1.spawnParticle("largesmoke", var17, var22, var27, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.method_317(var1, var2, var3, var4 + 1)) {
                for (int var13 = 0; var13 < 2; var13++) {
                    float var18 = var2 + var5.nextFloat();
                    float var23 = var3 + var5.nextFloat();
                    float var28 = var4 + 1 - var5.nextFloat() * 0.1F;
                    var1.spawnParticle("largesmoke", var18, var23, var28, 0.0, 0.0, 0.0);
                }
            }

            if (Blocks.FIRE.method_317(var1, var2, var3 + 1, var4)) {
                for (int var14 = 0; var14 < 2; var14++) {
                    float var19 = var2 + var5.nextFloat();
                    float var24 = var3 + 1 - var5.nextFloat() * 0.1F;
                    float var29 = var4 + var5.nextFloat();
                    var1.spawnParticle("largesmoke", var19, var24, var29, 0.0, 0.0, 0.0);
                }
            }
        } else {
            for (int var6 = 0; var6 < 3; var6++) {
                float var7 = var2 + var5.nextFloat();
                float var8 = var3 + var5.nextFloat() * 0.5F + 0.5F;
                float var9 = var4 + var5.nextFloat();
                var1.spawnParticle("largesmoke", var7, var8, var9, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5552 = new Texture[]{var1.registerTexture(this.getTextureName() + "_layer_0"), var1.registerTexture(this.getTextureName() + "_layer_1")};
    }

    @Environment(EnvType.CLIENT)
    public Texture method_4772(int var1) {
        return this.field_5552[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return this.field_5552[0];
    }

    @Override
    public MaterialColor getMapColor(int var1) {
        return MaterialColor.LAVA;
    }
}

