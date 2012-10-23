package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RepeaterBlock extends HorizontalFacingBlock {
    public static final double[] RANDOM_DISPLAY = new double[]{-0.0625, 0.0625, 0.1875, 0.3125};
    private static final int[] DELAY_SETTINGS = new int[]{1, 2, 3, 4};
    private final boolean powered;

    protected RepeaterBlock(int var1, boolean var2) {
        super(var1, 6, Material.DECORATION);
        this.powered = var2;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return !var1.hasSolidTop(var2, var3 - 1, var4) ? false : super.canBePlaced(var1, var2, var3, var4);
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return !var1.hasSolidTop(var2, var3 - 1, var4) ? false : super.canSurvive(var1, var2, var3, var4);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        boolean var7 = this.isLocked(var1, var2, var3, var4, var6);
        if (!var7) {
            boolean var8 = this.shouldBePowered(var1, var2, var3, var4, var6);
            if (this.powered && !var8) {
                var1.setBlockWithMetadata(var2, var3, var4, Block.REPEATER.id, var6);
            } else if (!this.powered) {
                var1.setBlockWithMetadata(var2, var3, var4, Block.POWERED_REPEATER.id, var6);
                if (!var8) {
                    int var9 = (var6 & 12) >> 2;
                    var1.scheduleTick(var2, var3, var4, Block.POWERED_REPEATER.id, DELAY_SETTINGS[var9] * 2);
                }
            }
        }
    }

    @Override
    public int getSprite(int var1, int var2) {
        if (var1 == 0) {
            return this.powered ? 99 : 115;
        } else if (var1 == 1) {
            return this.powered ? 147 : 131;
        } else {
            return 5;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 != 0 && var5 != 1;
    }

    @Override
    public int getRenderType() {
        return 15;
    }

    @Override
    public int getSprite(int var1) {
        return this.getSprite(var1, 0);
    }

    @Override
    public boolean hasDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return this.hasSignal(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean hasSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        if (!this.powered) {
            return false;
        } else {
            int var6 = getFacing(var1.getBlockMetadata(var2, var3, var4));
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
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, 0);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        } else {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            boolean var7 = this.isLocked(var1, var2, var3, var4, var6);
            if (!var7) {
                boolean var8 = this.shouldBePowered(var1, var2, var3, var4, var6);
                int var9 = (var6 & 12) >> 2;
                if (this.powered && !var8 || !this.powered && var8) {
                    byte var10 = 0;
                    if (this.shouldPrioritize(var1, var2, var3, var4, var6)) {
                        var10 = -1;
                    }

                    var1.scheduleTick(var2, var3, var4, this.id, DELAY_SETTINGS[var9] * 2, var10);
                }
            }
        }
    }

    private boolean shouldBePowered(World var1, int var2, int var3, int var4, int var5) {
        int var6 = getFacing(var5);
        switch (var6) {
            case 0:
                return var1.hasSignal(var2, var3, var4 + 1, 3)
                    || var1.getBlock(var2, var3, var4 + 1) == Block.REDSTONE_WIRE.id && var1.getBlockMetadata(var2, var3, var4 + 1) > 0;
            case 1:
                return var1.hasSignal(var2 - 1, var3, var4, 4)
                    || var1.getBlock(var2 - 1, var3, var4) == Block.REDSTONE_WIRE.id && var1.getBlockMetadata(var2 - 1, var3, var4) > 0;
            case 2:
                return var1.hasSignal(var2, var3, var4 - 1, 2)
                    || var1.getBlock(var2, var3, var4 - 1) == Block.REDSTONE_WIRE.id && var1.getBlockMetadata(var2, var3, var4 - 1) > 0;
            case 3:
                return var1.hasSignal(var2 + 1, var3, var4, 5)
                    || var1.getBlock(var2 + 1, var3, var4) == Block.REDSTONE_WIRE.id && var1.getBlockMetadata(var2 + 1, var3, var4) > 0;
            default:
                return false;
        }
    }

    public boolean isLocked(WorldView var1, int var2, int var3, int var4, int var5) {
        int var6 = getFacing(var5);
        switch (var6) {
            case 0:
            case 2:
                return var1.hasDirectSignal(var2 - 1, var3, var4, 4) && isRepeater(var1.getBlock(var2 - 1, var3, var4))
                    || var1.hasDirectSignal(var2 + 1, var3, var4, 5) && isRepeater(var1.getBlock(var2 + 1, var3, var4));
            case 1:
            case 3:
                return var1.hasDirectSignal(var2, var3, var4 + 1, 3) && isRepeater(var1.getBlock(var2, var3, var4 + 1))
                    || var1.hasDirectSignal(var2, var3, var4 - 1, 2) && isRepeater(var1.getBlock(var2, var3, var4 - 1));
            default:
                return false;
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockMetadata(var2, var3, var4);
        int var11 = (var10 & 12) >> 2;
        var11 = var11 + 1 << 2 & 12;
        var1.setBlockMetadata(var2, var3, var4, var11 | var10 & 3);
        return true;
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.setBlockMetadata(var2, var3, var4, var6);
        boolean var7 = this.shouldBePowered(var1, var2, var3, var4, var6);
        if (var7) {
            var1.scheduleTick(var2, var3, var4, this.id, 1);
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        var1.updateNeighbors(var2 + 1, var3, var4, this.id);
        var1.updateNeighbors(var2 - 1, var3, var4, this.id);
        var1.updateNeighbors(var2, var3, var4 + 1, this.id);
        var1.updateNeighbors(var2, var3, var4 - 1, this.id);
        var1.updateNeighbors(var2, var3 - 1, var4, this.id);
        var1.updateNeighbors(var2, var3 + 1, var4, this.id);
    }

    @Override
    public void onBroken(World var1, int var2, int var3, int var4, int var5) {
        if (this.powered) {
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        }

        super.onBroken(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.REPEATER.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.powered) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            int var7 = getFacing(var6);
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
                        var16 = RANDOM_DISPLAY[var18];
                        break;
                    case 1:
                        var14 = -RANDOM_DISPLAY[var18];
                        break;
                    case 2:
                        var16 = -RANDOM_DISPLAY[var18];
                        break;
                    case 3:
                        var14 = RANDOM_DISPLAY[var18];
                }
            }

            var1.addParticle("reddust", var8 + var14, var10, var12 + var16, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Item.REPEATER.id;
    }

    public static boolean isRepeater(int var0) {
        return var0 == Block.POWERED_REPEATER.id || var0 == Block.REPEATER.id;
    }

    public boolean shouldPrioritize(World var1, int var2, int var3, int var4, int var5) {
        int var6 = getFacing(var5);
        if (isRepeater(var1.getBlock(var2 - Facings.X_OFFSET[var6], var3, var4 - Facings.Z_OFFSET[var6]))) {
            int var7 = var1.getBlockMetadata(var2 - Facings.X_OFFSET[var6], var3, var4 - Facings.Z_OFFSET[var6]);
            int var8 = getFacing(var7);
            return var8 != var6;
        } else {
            return false;
        }
    }
}

