package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class StairsBlock extends Block {
    /**
     * Represents an array of corners that are ignored when performing a ray trace of a
     * straight stairs block.
     * <p>
     * The numbers stored in the inner arrays refer to the following corners that will
     * be ignored:
     * <ul>
     * <li>0 - Lower-North-West</li>
     * <li>1 - Lower-North-East</li>
     * <li>2 - Lower-South-West</li>
     * <li>3 - Lower-South-East</li>
     * <li>4 - Upper-North-West</li>
     * <li>5 - Upper-North-East</li>
     * <li>6 - Upper-South-West</li>
     * <li>7 - Upper-South-East</li>
     * </ul>
     */
    private static final int[][] ignoredCornersByDirection = new int[][]{{2, 6}, {3, 7}, {2, 3}, {6, 7}, {0, 4}, {1, 5}, {0, 1}, {4, 5}};
    private final Block block;
    private final int field_325;
    private boolean isRayTraced = false;
    private int rayTracePass = 0;

    protected StairsBlock(int var1, Block var2, int var3) {
        super(var1, var2.material);
        this.block = var2;
        this.field_325 = var3;
        this.setStrength(var2.hardness);
        this.setResistance(var2.blastResistance / 3.0F);
        this.setBlockSoundGroup(var2.soundGroup);
        this.method_462(255);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        if (this.isRayTraced) {
            this.setBoundingBox(
                0.5F * (this.rayTracePass % 2),
                0.5F * (this.rayTracePass / 2 % 2),
                0.5F * (this.rayTracePass / 4 % 2),
                0.5F + 0.5F * (this.rayTracePass % 2),
                0.5F + 0.5F * (this.rayTracePass / 2 % 2),
                0.5F + 0.5F * (this.rayTracePass / 4 % 2)
            );
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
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
        return 10;
    }

    public void method_4178(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if ((var5 & 4) != 0) {
            this.setBoundingBox(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    public static boolean method_4179(int var0) {
        return var0 > 0 && Block.BLOCKS[var0] instanceof StairsBlock;
    }

    private boolean method_4180(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlock(var2, var3, var4);
        return method_4179(var6) && var1.getBlockData(var2, var3, var4) == var5;
    }

    public boolean method_4181(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        int var6 = var5 & 3;
        float var7 = 0.5F;
        float var8 = 1.0F;
        if ((var5 & 4) != 0) {
            var7 = 0.0F;
            var8 = 0.5F;
        }

        float var9 = 0.0F;
        float var10 = 1.0F;
        float var11 = 0.0F;
        float var12 = 0.5F;
        boolean var13 = true;
        if (var6 == 0) {
            var9 = 0.5F;
            var12 = 1.0F;
            int var14 = var1.getBlock(var2 + 1, var3, var4);
            int var15 = var1.getBlockData(var2 + 1, var3, var4);
            if (method_4179(var14) && (var5 & 4) == (var15 & 4)) {
                int var16 = var15 & 3;
                if (var16 == 3 && !this.method_4180(var1, var2, var3, var4 + 1, var5)) {
                    var12 = 0.5F;
                    var13 = false;
                } else if (var16 == 2 && !this.method_4180(var1, var2, var3, var4 - 1, var5)) {
                    var11 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var6 == 1) {
            var10 = 0.5F;
            var12 = 1.0F;
            int var17 = var1.getBlock(var2 - 1, var3, var4);
            int var20 = var1.getBlockData(var2 - 1, var3, var4);
            if (method_4179(var17) && (var5 & 4) == (var20 & 4)) {
                int var23 = var20 & 3;
                if (var23 == 3 && !this.method_4180(var1, var2, var3, var4 + 1, var5)) {
                    var12 = 0.5F;
                    var13 = false;
                } else if (var23 == 2 && !this.method_4180(var1, var2, var3, var4 - 1, var5)) {
                    var11 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var6 == 2) {
            var11 = 0.5F;
            var12 = 1.0F;
            int var18 = var1.getBlock(var2, var3, var4 + 1);
            int var21 = var1.getBlockData(var2, var3, var4 + 1);
            if (method_4179(var18) && (var5 & 4) == (var21 & 4)) {
                int var24 = var21 & 3;
                if (var24 == 1 && !this.method_4180(var1, var2 + 1, var3, var4, var5)) {
                    var10 = 0.5F;
                    var13 = false;
                } else if (var24 == 0 && !this.method_4180(var1, var2 - 1, var3, var4, var5)) {
                    var9 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var6 == 3) {
            int var19 = var1.getBlock(var2, var3, var4 - 1);
            int var22 = var1.getBlockData(var2, var3, var4 - 1);
            if (method_4179(var19) && (var5 & 4) == (var22 & 4)) {
                int var25 = var22 & 3;
                if (var25 == 1 && !this.method_4180(var1, var2 + 1, var3, var4, var5)) {
                    var10 = 0.5F;
                    var13 = false;
                } else if (var25 == 0 && !this.method_4180(var1, var2 - 1, var3, var4, var5)) {
                    var9 = 0.5F;
                    var13 = false;
                }
            }
        }

        this.setBoundingBox(var9, var7, var11, var10, var8, var12);
        return var13;
    }

    public boolean method_4182(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        int var6 = var5 & 3;
        float var7 = 0.5F;
        float var8 = 1.0F;
        if ((var5 & 4) != 0) {
            var7 = 0.0F;
            var8 = 0.5F;
        }

        float var9 = 0.0F;
        float var10 = 0.5F;
        float var11 = 0.5F;
        float var12 = 1.0F;
        boolean var13 = false;
        if (var6 == 0) {
            int var14 = var1.getBlock(var2 - 1, var3, var4);
            int var15 = var1.getBlockData(var2 - 1, var3, var4);
            if (method_4179(var14) && (var5 & 4) == (var15 & 4)) {
                int var16 = var15 & 3;
                if (var16 == 3 && !this.method_4180(var1, var2, var3, var4 - 1, var5)) {
                    var11 = 0.0F;
                    var12 = 0.5F;
                    var13 = true;
                } else if (var16 == 2 && !this.method_4180(var1, var2, var3, var4 + 1, var5)) {
                    var11 = 0.5F;
                    var12 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var6 == 1) {
            int var17 = var1.getBlock(var2 + 1, var3, var4);
            int var20 = var1.getBlockData(var2 + 1, var3, var4);
            if (method_4179(var17) && (var5 & 4) == (var20 & 4)) {
                var9 = 0.5F;
                var10 = 1.0F;
                int var23 = var20 & 3;
                if (var23 == 3 && !this.method_4180(var1, var2, var3, var4 - 1, var5)) {
                    var11 = 0.0F;
                    var12 = 0.5F;
                    var13 = true;
                } else if (var23 == 2 && !this.method_4180(var1, var2, var3, var4 + 1, var5)) {
                    var11 = 0.5F;
                    var12 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var6 == 2) {
            int var18 = var1.getBlock(var2, var3, var4 - 1);
            int var21 = var1.getBlockData(var2, var3, var4 - 1);
            if (method_4179(var18) && (var5 & 4) == (var21 & 4)) {
                var11 = 0.0F;
                var12 = 0.5F;
                int var24 = var21 & 3;
                if (var24 == 1 && !this.method_4180(var1, var2 - 1, var3, var4, var5)) {
                    var13 = true;
                } else if (var24 == 0 && !this.method_4180(var1, var2 + 1, var3, var4, var5)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var6 == 3) {
            int var19 = var1.getBlock(var2, var3, var4 + 1);
            int var22 = var1.getBlockData(var2, var3, var4 + 1);
            if (method_4179(var19) && (var5 & 4) == (var22 & 4)) {
                int var25 = var22 & 3;
                if (var25 == 1 && !this.method_4180(var1, var2 - 1, var3, var4, var5)) {
                    var13 = true;
                } else if (var25 == 0 && !this.method_4180(var1, var2 + 1, var3, var4, var5)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var13 = true;
                }
            }
        }

        if (var13) {
            this.setBoundingBox(var9, var7, var11, var10, var8, var12);
        }

        return var13;
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.method_4178(var1, var2, var3, var4);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        boolean var8 = this.method_4181(var1, var2, var3, var4);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        if (var8 && this.method_4182(var1, var2, var3, var4)) {
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }

        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        this.block.spawnParticles(var1, var2, var3, var4, var5);
    }

    @Override
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.block.onBlockBreakStart(var1, var2, var3, var4, var5);
    }

    @Override
    public void onDestroyed(World var1, int var2, int var3, int var4, int var5) {
        this.block.onDestroyed(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLight(BlockView var1, int var2, int var3, int var4) {
        return this.block.getLight(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_458(BlockView var1, int var2, int var3, int var4) {
        return this.block.method_458(var1, var2, var3, var4);
    }

    @Override
    public float getBlastResistance(Entity var1) {
        return this.block.getBlastResistance(var1);
    }

    @Override
    public int getTickRate(World var1) {
        return this.block.getTickRate(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_479() {
        return this.block.method_479();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return this.block.getTexture(var1, this.field_325);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        return this.block.getRenderBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public void method_418(World var1, int var2, int var3, int var4, Entity var5, Vec3d var6) {
        this.block.method_418(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean hasCollision() {
        return this.block.hasCollision();
    }

    @Override
    public boolean method_400(int var1, boolean var2) {
        return this.block.method_400(var1, var2);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return this.block.canPlaceBlockAt(var1, var2, var3, var4);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        this.onNeighborUpdate(var1, var2, var3, var4, 0);
        this.block.breakNaturally(var1, var2, var3, var4);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        this.block.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void method_437(World var1, int var2, int var3, int var4, Entity var5) {
        this.block.method_437(var1, var2, var3, var4, var5);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        this.block.onTick(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        return this.block.onActivated(var1, var2, var3, var4, var5, 0, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void method_468(World var1, int var2, int var3, int var4, Explosion var5) {
        this.block.method_468(var1, var2, var3, var4, var5);
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5, ItemStack var6) {
        int var7 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        int var8 = var1.getBlockData(var2, var3, var4) & 4;
        if (var7 == 0) {
            var1.method_4718(var2, var3, var4, 2 | var8, 2);
        }

        if (var7 == 1) {
            var1.method_4718(var2, var3, var4, 1 | var8, 2);
        }

        if (var7 == 2) {
            var1.method_4718(var2, var3, var4, 3 | var8, 2);
        }

        if (var7 == 3) {
            var1.method_4718(var2, var3, var4, 0 | var8, 2);
        }
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        return var5 != 0 && (var5 == 1 || !(var7 > 0.5)) ? var9 : var9 | 4;
    }

    @Override
    public BlockHitResult method_414(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        BlockHitResult[] var7 = new BlockHitResult[8];
        int var8 = var1.getBlockData(var2, var3, var4);
        int var9 = var8 & 3;
        boolean var10 = (var8 & 4) == 4;
        int[] var11 = ignoredCornersByDirection[var9 + (var10 ? 4 : 0)];
        this.isRayTraced = true;

        for (int var12 = 0; var12 < 8; var12++) {
            this.rayTracePass = var12;

            for (int var16 : var11) {
                if (var16 == var12) {
                }
            }

            var7[var12] = super.method_414(var1, var2, var3, var4, var5, var6);
        }

        for (int var26 : var11) {
            var7[var26] = null;
        }

        BlockHitResult var22 = null;
        double var24 = 0.0;

        for (BlockHitResult var18 : var7) {
            if (var18 != null) {
                double var19 = var18.pos.squaredDistanceTo(var6);
                if (var19 > var24) {
                    var22 = var18;
                    var24 = var19;
                }
            }
        }

        return var22;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }
}

