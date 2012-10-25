package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class RepeaterBlock extends FacingBlock {
    public static final double[] field_274 = new double[]{-0.0625, 0.0625, 0.1875, 0.3125};
    private static final int[] field_275 = new int[]{1, 2, 3, 4};
    private final boolean field_276;

    protected RepeaterBlock(int var1, boolean var2) {
        super(var1, 6, Material.DECORATION);
        this.field_276 = var2;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return !var1.isTopSolid(var2, var3 - 1, var4) ? false : super.canPlaceBlockAt(var1, var2, var3, var4);
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return !var1.isTopSolid(var2, var3 - 1, var4) ? false : super.canStayPlaced(var1, var2, var3, var4);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        boolean var7 = this.method_4168(var1, var2, var3, var4, var6);
        if (!var7) {
            boolean var8 = this.method_296(var1, var2, var3, var4, var6);
            if (this.field_276 && !var8) {
                var1.method_3683(var2, var3, var4, Block.field_447.id, var6);
            } else if (!this.field_276) {
                var1.method_3683(var2, var3, var4, Block.field_448.id, var6);
                if (!var8) {
                    int var9 = (var6 & 12) >> 2;
                    var1.method_3599(var2, var3, var4, Block.field_448.id, field_275[var9] * 2);
                }
            }
        }
    }

    @Override
    public int method_396(int var1, int var2) {
        if (var1 == 0) {
            return this.field_276 ? 99 : 115;
        } else if (var1 == 1) {
            return this.field_276 ? 147 : 131;
        } else {
            return 5;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 != 0 && var5 != 1;
    }

    @Override
    public int getBlockType() {
        return 15;
    }

    @Override
    public int method_395(int var1) {
        return this.method_396(var1, 0);
    }

    @Override
    public boolean method_444(BlockView var1, int var2, int var3, int var4, int var5) {
        return this.method_426(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean method_426(BlockView var1, int var2, int var3, int var4, int var5) {
        if (!this.field_276) {
            return false;
        } else {
            int var6 = getRotation(var1.getBlockData(var2, var3, var4));
            if (var6 == 0 && var5 == 3) {
                return true;
            } else if (var6 == 1 && var5 == 4) {
                return true;
            } else {
                return var6 == 2 && var5 == 2 ? true : var6 == 3 && var5 == 5;
            }
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        } else {
            int var6 = var1.getBlockData(var2, var3, var4);
            boolean var7 = this.method_4168(var1, var2, var3, var4, var6);
            if (!var7) {
                boolean var8 = this.method_296(var1, var2, var3, var4, var6);
                int var9 = (var6 & 12) >> 2;
                if (this.field_276 && !var8 || !this.field_276 && var8) {
                    byte var10 = 0;
                    if (this.method_4167(var1, var2, var3, var4, var6)) {
                        var10 = -1;
                    }

                    var1.method_4682(var2, var3, var4, this.id, field_275[var9] * 2, var10);
                }
            }
        }
    }

    private boolean method_296(World var1, int var2, int var3, int var4, int var5) {
        int var6 = getRotation(var5);
        switch (var6) {
            case 0:
                return var1.method_3721(var2, var3, var4 + 1, 3)
                    || var1.getBlock(var2, var3, var4 + 1) == Block.field_408.id && var1.getBlockData(var2, var3, var4 + 1) > 0;
            case 1:
                return var1.method_3721(var2 - 1, var3, var4, 4)
                    || var1.getBlock(var2 - 1, var3, var4) == Block.field_408.id && var1.getBlockData(var2 - 1, var3, var4) > 0;
            case 2:
                return var1.method_3721(var2, var3, var4 - 1, 2)
                    || var1.getBlock(var2, var3, var4 - 1) == Block.field_408.id && var1.getBlockData(var2, var3, var4 - 1) > 0;
            case 3:
                return var1.method_3721(var2 + 1, var3, var4, 5)
                    || var1.getBlock(var2 + 1, var3, var4) == Block.field_408.id && var1.getBlockData(var2 + 1, var3, var4) > 0;
            default:
                return false;
        }
    }

    public boolean method_4168(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = getRotation(var5);
        switch (var6) {
            case 0:
            case 2:
                return var1.method_3719(var2 - 1, var3, var4, 4) && method_4166(var1.getBlock(var2 - 1, var3, var4))
                    || var1.method_3719(var2 + 1, var3, var4, 5) && method_4166(var1.getBlock(var2 + 1, var3, var4));
            case 1:
            case 3:
                return var1.method_3719(var2, var3, var4 + 1, 3) && method_4166(var1.getBlock(var2, var3, var4 + 1))
                    || var1.method_3719(var2, var3, var4 - 1, 2) && method_4166(var1.getBlock(var2, var3, var4 - 1));
            default:
                return false;
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockData(var2, var3, var4);
        int var11 = (var10 & 12) >> 2;
        var11 = var11 + 1 << 2 & 12;
        var1.method_3672(var2, var3, var4, var11 | var10 & 3);
        return true;
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.method_3672(var2, var3, var4, var6);
        boolean var7 = this.method_296(var1, var2, var3, var4, var6);
        if (var7) {
            var1.method_3599(var2, var3, var4, this.id, 1);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        var1.updateNeighbors(var2 + 1, var3, var4, this.id);
        var1.updateNeighbors(var2 - 1, var3, var4, this.id);
        var1.updateNeighbors(var2, var3, var4 + 1, this.id);
        var1.updateNeighbors(var2, var3, var4 - 1, this.id);
        var1.updateNeighbors(var2, var3 - 1, var4, this.id);
        var1.updateNeighbors(var2, var3 + 1, var4, this.id);
    }

    @Override
    public void onDestroyed(World var1, int var2, int var3, int var4, int var5) {
        if (this.field_276) {
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        }

        super.onDestroyed(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.REDSTONE_LAMP.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        if (this.field_276) {
            int var6 = var1.getBlockData(var2, var3, var4);
            int var7 = getRotation(var6);
            double var8 = var2 + 0.5F + (var5.nextFloat() - 0.5F) * 0.2;
            double var10 = var3 + 0.4F + (var5.nextFloat() - 0.5F) * 0.2;
            double var12 = var4 + 0.5F + (var5.nextFloat() - 0.5F) * 0.2;
            double var14 = 0.0;
            double var16 = 0.0;
            if (var5.nextInt(2) == 0) {
                switch (var7) {
                    case 0:
                        var16 = -0.3125;
                        break;
                    case 1:
                        var14 = 0.3125;
                        break;
                    case 2:
                        var16 = 0.3125;
                        break;
                    case 3:
                        var14 = -0.3125;
                }
            } else {
                int var18 = (var6 & 12) >> 2;
                switch (var7) {
                    case 0:
                        var16 = field_274[var18];
                        break;
                    case 1:
                        var14 = -field_274[var18];
                        break;
                    case 2:
                        var16 = -field_274[var18];
                        break;
                    case 3:
                        var14 = field_274[var18];
                }
            }

            var1.spawnParticle("reddust", var8 + var14, var10, var12 + var16, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return Item.REDSTONE_LAMP.id;
    }

    public static boolean method_4166(int var0) {
        return var0 == Block.field_448.id || var0 == Block.field_447.id;
    }

    public boolean method_4167(World var1, int var2, int var3, int var4, int var5) {
        int var6 = getRotation(var5);
        if (method_4166(var1.getBlock(var2 - Axis.OFFSET_X[var6], var3, var4 - Axis.OFFSET_Z[var6]))) {
            int var7 = var1.getBlockData(var2 - Axis.OFFSET_X[var6], var3, var4 - Axis.OFFSET_Z[var6]);
            int var8 = getRotation(var7);
            return var8 != var6;
        } else {
            return false;
        }
    }
}

