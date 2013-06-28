package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractFluidBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture[] textures;

    protected AbstractFluidBlock(int var1, Material var2) {
        super(var1, var2);
        float var3 = 0.0F;
        float var4 = 0.0F;
        this.setBoundingBox(0.0F + var4, 0.0F + var3, 0.0F + var4, 1.0F + var4, 1.0F + var3, 1.0F + var4);
        this.setTickRandomly(true);
    }

    @Override
    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        return this.material != Material.LAVA;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        if (this.material != Material.WATER) {
            return 16777215;
        }

        int var5 = 0;
        int var6 = 0;
        int var7 = 0;

        for (int var8 = -1; var8 <= 1; var8++) {
            for (int var9 = -1; var9 <= 1; var9++) {
                int var10 = var1.getBiome(var2 + var9, var4 + var8).waterColor;
                var5 += (var10 & 0xFF0000) >> 16;
                var6 += (var10 & 0xFF00) >> 8;
                var7 += var10 & 0xFF;
            }
        }

        return (var5 / 9 & 0xFF) << 16 | (var6 / 9 & 0xFF) << 8 | var7 / 9 & 0xFF;
    }

    public static float getHeightPercent(int var0) {
        if (var0 >= 8) {
            var0 = 0;
        }

        return (var0 + 1) / 9.0F;
    }

    protected int method_332(World var1, int var2, int var3, int var4) {
        return var1.getMaterial(var2, var3, var4) == this.material ? var1.getBlockData(var2, var3, var4) : -1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return var1 != 0 && var1 != 1 ? this.textures[1] : this.textures[0];
    }

    protected int method_331(BlockView var1, int var2, int var3, int var4) {
        if (var1.getMaterial(var2, var3, var4) != this.material) {
            return -1;
        }

        int var5 = var1.getBlockData(var2, var3, var4);
        if (var5 >= 8) {
            var5 = 0;
        }

        return var5;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean method_400(int var1, boolean var2) {
        return var2 && var1 == 0;
    }

    @Override
    public boolean method_452(BlockView var1, int var2, int var3, int var4, int var5) {
        Material var6 = var1.getMaterial(var2, var3, var4);
        if (var6 == this.material) {
            return false;
        } else if (var5 == 1) {
            return true;
        } else {
            return var6 == Material.ICE ? false : super.method_452(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        Material var6 = var1.getMaterial(var2, var3, var4);
        if (var6 == this.material) {
            return false;
        } else if (var5 == 1) {
            return true;
        } else {
            return var6 == Material.ICE ? false : super.shouldRenderSide(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public int getBlockType() {
        return 4;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return 0;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    private Vec3d method_333(BlockView var1, int var2, int var3, int var4) {
        Vec3d var5 = var1.getVectorPool().getOrCreate(0.0, 0.0, 0.0);
        int var6 = this.method_331(var1, var2, var3, var4);

        for (int var7 = 0; var7 < 4; var7++) {
            int var8 = var2;
            int var9 = var3;
            int var10 = var4;
            if (var7 == 0) {
                var8--;
            }

            if (var7 == 1) {
                var10--;
            }

            if (var7 == 2) {
                var8++;
            }

            if (var7 == 3) {
                var10++;
            }

            int var11 = this.method_331(var1, var8, var9, var10);
            if (var11 < 0) {
                if (!var1.getMaterial(var8, var9, var10).blocksMovement()) {
                    var11 = this.method_331(var1, var8, var9 - 1, var10);
                    if (var11 >= 0) {
                        int var12 = var11 - (var6 - 8);
                        var5 = var5.offset((var8 - var2) * var12, (var9 - var3) * var12, (var10 - var4) * var12);
                    }
                }
            } else if (var11 >= 0) {
                int var15 = var11 - var6;
                var5 = var5.offset((var8 - var2) * var15, (var9 - var3) * var15, (var10 - var4) * var15);
            }
        }

        if (var1.getBlockData(var2, var3, var4) >= 8) {
            boolean var13 = false;
            if (var13 || this.method_452(var1, var2, var3, var4 - 1, 2)) {
                var13 = true;
            }

            if (var13 || this.method_452(var1, var2, var3, var4 + 1, 3)) {
                var13 = true;
            }

            if (var13 || this.method_452(var1, var2 - 1, var3, var4, 4)) {
                var13 = true;
            }

            if (var13 || this.method_452(var1, var2 + 1, var3, var4, 5)) {
                var13 = true;
            }

            if (var13 || this.method_452(var1, var2, var3 + 1, var4 - 1, 2)) {
                var13 = true;
            }

            if (var13 || this.method_452(var1, var2, var3 + 1, var4 + 1, 3)) {
                var13 = true;
            }

            if (var13 || this.method_452(var1, var2 - 1, var3 + 1, var4, 4)) {
                var13 = true;
            }

            if (var13 || this.method_452(var1, var2 + 1, var3 + 1, var4, 5)) {
                var13 = true;
            }

            if (var13) {
                var5 = var5.normalize().offset(0.0, -6.0, 0.0);
            }
        }

        return var5.normalize();
    }

    @Override
    public void method_418(World var1, int var2, int var3, int var4, Entity var5, Vec3d var6) {
        Vec3d var7 = this.method_333(var1, var2, var3, var4);
        var6.x = var6.x + var7.x;
        var6.y = var6.y + var7.y;
        var6.z = var6.z + var7.z;
    }

    @Override
    public int getTickRate(World var1) {
        if (this.material == Material.WATER) {
            return 5;
        } else if (this.material == Material.LAVA) {
            return var1.dimension.hasNoSkylight ? 10 : 30;
        } else {
            return 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLight(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getLightmapCoordinates(var2, var3, var4, 0);
        int var6 = var1.getLightmapCoordinates(var2, var3 + 1, var4, 0);
        int var7 = var5 & 0xFF;
        int var8 = var6 & 0xFF;
        int var9 = var5 >> 16 & 0xFF;
        int var10 = var6 >> 16 & 0xFF;
        return (var7 > var8 ? var7 : var8) | (var9 > var10 ? var9 : var10) << 16;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_458(BlockView var1, int var2, int var3, int var4) {
        float var5 = var1.getBrightness(var2, var3, var4);
        float var6 = var1.getBrightness(var2, var3 + 1, var4);
        return var5 > var6 ? var5 : var6;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_479() {
        return this.material == Material.WATER ? 1 : 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        if (this.material == Material.WATER) {
            if (var5.nextInt(10) == 0) {
                int var6 = var1.getBlockData(var2, var3, var4);
                if (var6 <= 0 || var6 >= 8) {
                    var1.spawnParticle("suspended", var2 + var5.nextFloat(), var3 + var5.nextFloat(), var4 + var5.nextFloat(), 0.0, 0.0, 0.0);
                }
            }

            for (int var21 = 0; var21 < 0; var21++) {
                int var7 = var5.nextInt(4);
                int var8 = var2;
                int var9 = var4;
                if (var7 == 0) {
                    var8--;
                }

                if (var7 == 1) {
                    var8++;
                }

                if (var7 == 2) {
                    var9--;
                }

                if (var7 == 3) {
                    var9++;
                }

                if (var1.getMaterial(var8, var3, var9) == Material.AIR
                    && (var1.getMaterial(var8, var3 - 1, var9).blocksMovement() || var1.getMaterial(var8, var3 - 1, var9).isFluid())) {
                    float var10 = 0.0625F;
                    double var11 = var2 + var5.nextFloat();
                    double var13 = var3 + var5.nextFloat();
                    double var15 = var4 + var5.nextFloat();
                    if (var7 == 0) {
                        var11 = var2 - var10;
                    }

                    if (var7 == 1) {
                        var11 = var2 + 1 + var10;
                    }

                    if (var7 == 2) {
                        var15 = var4 - var10;
                    }

                    if (var7 == 3) {
                        var15 = var4 + 1 + var10;
                    }

                    double var17 = 0.0;
                    double var19 = 0.0;
                    if (var7 == 0) {
                        var17 = -var10;
                    }

                    if (var7 == 1) {
                        var17 = var10;
                    }

                    if (var7 == 2) {
                        var19 = -var10;
                    }

                    if (var7 == 3) {
                        var19 = var10;
                    }

                    var1.spawnParticle("splash", var11, var13, var15, var17, 0.0, var19);
                }
            }
        }

        if (this.material == Material.WATER && var5.nextInt(64) == 0) {
            int var22 = var1.getBlockData(var2, var3, var4);
            if (var22 > 0 && var22 < 8) {
                var1.playSound(var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, "liquid.water", var5.nextFloat() * 0.25F + 0.75F, var5.nextFloat() * 1.0F + 0.5F, false);
            }
        }

        if (this.material == Material.LAVA && var1.getMaterial(var2, var3 + 1, var4) == Material.AIR && !var1.isTransparent(var2, var3 + 1, var4)) {
            if (var5.nextInt(100) == 0) {
                double var23 = var2 + var5.nextFloat();
                double var25 = var3 + this.boundingBoxMaxY;
                double var27 = var4 + var5.nextFloat();
                var1.spawnParticle("lava", var23, var25, var27, 0.0, 0.0, 0.0);
                var1.playSound(var23, var25, var27, "liquid.lavapop", 0.2F + var5.nextFloat() * 0.2F, 0.9F + var5.nextFloat() * 0.15F, false);
            }

            if (var5.nextInt(200) == 0) {
                var1.playSound(var2, var3, var4, "liquid.lava", 0.2F + var5.nextFloat() * 0.2F, 0.9F + var5.nextFloat() * 0.15F, false);
            }
        }

        if (var5.nextInt(10) == 0 && var1.isTopSolid(var2, var3 - 1, var4) && !var1.getMaterial(var2, var3 - 2, var4).blocksMovement()) {
            double var24 = var2 + var5.nextFloat();
            double var26 = var3 - 1.05;
            double var28 = var4 + var5.nextFloat();
            if (this.material == Material.WATER) {
                var1.spawnParticle("dripWater", var24, var26, var28, 0.0, 0.0, 0.0);
            } else {
                var1.spawnParticle("dripLava", var24, var26, var28, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static double method_329(BlockView var0, int var1, int var2, int var3, Material var4) {
        Vec3d var5 = null;
        if (var4 == Material.WATER) {
            var5 = Block.FLOWING_WATER.method_333(var0, var1, var2, var3);
        }

        if (var4 == Material.LAVA) {
            var5 = Block.FLOWING_LAVA.method_333(var0, var1, var2, var3);
        }

        return var5.x == 0.0 && var5.z == 0.0 ? -1000.0 : Math.atan2(var5.z, var5.x) - (Math.PI / 2);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        this.method_335(var1, var2, var3, var4);
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        this.method_335(var1, var2, var3, var4);
    }

    private void method_335(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3, var4) == this.id) {
            if (this.material == Material.LAVA) {
                boolean var5 = false;
                if (var5 || var1.getMaterial(var2, var3, var4 - 1) == Material.WATER) {
                    var5 = true;
                }

                if (var5 || var1.getMaterial(var2, var3, var4 + 1) == Material.WATER) {
                    var5 = true;
                }

                if (var5 || var1.getMaterial(var2 - 1, var3, var4) == Material.WATER) {
                    var5 = true;
                }

                if (var5 || var1.getMaterial(var2 + 1, var3, var4) == Material.WATER) {
                    var5 = true;
                }

                if (var5 || var1.getMaterial(var2, var3 + 1, var4) == Material.WATER) {
                    var5 = true;
                }

                if (var5) {
                    int var6 = var1.getBlockData(var2, var3, var4);
                    if (var6 == 0) {
                        var1.method_4719(var2, var3, var4, Block.OBSIDIAN.id);
                    } else if (var6 <= 4) {
                        var1.method_4719(var2, var3, var4, Block.STONE_BRICKS.id);
                    }

                    this.method_334(var1, var2, var3, var4);
                }
            }
        }
    }

    protected void method_334(World var1, int var2, int var3, int var4) {
        var1.playSound(var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

        for (int var5 = 0; var5 < 8; var5++) {
            var1.spawnParticle("largesmoke", var2 + Math.random(), var3 + 1.2, var4 + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        if (this.material == Material.LAVA) {
            this.textures = new Texture[]{var1.registerTexture("lava_still"), var1.registerTexture("lava_flow")};
        } else {
            this.textures = new Texture[]{var1.registerTexture("water_still"), var1.registerTexture("water_flow")};
        }
    }

    @Environment(EnvType.CLIENT)
    public static Texture getTexture(String var0) {
        if (var0 == "water_still") {
            return Block.FLOWING_WATER.textures[0];
        } else if (var0 == "water_flow") {
            return Block.FLOWING_WATER.textures[1];
        } else if (var0 == "lava_still") {
            return Block.FLOWING_LAVA.textures[0];
        } else {
            return var0 == "lava_flow" ? Block.FLOWING_LAVA.textures[1] : null;
        }
    }
}

