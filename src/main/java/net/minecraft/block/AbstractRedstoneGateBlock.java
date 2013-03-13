package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractRedstoneGateBlock extends FacingBlock {
    protected final boolean powered;

    protected AbstractRedstoneGateBlock(int var1, boolean var2) {
        super(var1, Material.DECORATION);
        this.powered = var2;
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
        if (!this.isLocked(var1, var2, var3, var4, var6)) {
            boolean var7 = this.isPoweredAtFace(var1, var2, var3, var4, var6);
            if (this.powered && !var7) {
                var1.method_4721(var2, var3, var4, this.UNPOWERED_COMPARATOR().id, var6, 2);
            } else if (!this.powered) {
                var1.method_4721(var2, var3, var4, this.POWERED_COMPARATOR().id, var6, 2);
                if (!var7) {
                    var1.method_4682(var2, var3, var4, this.POWERED_COMPARATOR().id, this.setTickDelay(var6), -1);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 0) {
            return this.powered ? Block.LIT_REDSTONE_TORCH.getSideTexture(var1) : Block.REDSTONE_TORCH.getSideTexture(var1);
        } else {
            return var1 == 1 ? this.side : Block.DOUBLE_STONE_SLAB.getSideTexture(1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.powered ? "repeater_lit" : "repeater");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 != 0 && var5 != 1;
    }

    @Override
    public int getBlockType() {
        return 36;
    }

    protected boolean isLocked(int var1) {
        return this.powered;
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return this.getWeakRedstonePower(var1, var2, var3, var4, var5);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if (!this.isLocked(var6)) {
            return 0;
        } else {
            int var7 = getRotation(var6);
            if (var7 == 0 && var5 == 3) {
                return this.getInputLevel(var1, var2, var3, var4, var6);
            } else if (var7 == 1 && var5 == 4) {
                return this.getInputLevel(var1, var2, var3, var4, var6);
            } else if (var7 == 2 && var5 == 2) {
                return this.getInputLevel(var1, var2, var3, var4, var6);
            } else {
                return var7 == 3 && var5 == 5 ? this.getInputLevel(var1, var2, var3, var4, var6) : 0;
            }
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        } else {
            this.method_4760(var1, var2, var3, var4, var5);
        }
    }

    protected void method_4760(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if (!this.isLocked(var1, var2, var3, var4, var6)) {
            boolean var7 = this.isPoweredAtFace(var1, var2, var3, var4, var6);
            if ((this.powered && !var7 || !this.powered && var7) && !var1.method_4713(var2, var3, var4, this.id)) {
                byte var8 = -1;
                if (this.isUnableToPowerBlockAtOutputFace(var1, var2, var3, var4, var6)) {
                    var8 = -3;
                } else if (this.powered) {
                    var8 = -2;
                }

                var1.method_4682(var2, var3, var4, this.id, this.setInternalTickDelay(var6), var8);
            }
        }
    }

    public boolean isLocked(BlockView var1, int var2, int var3, int var4, int var5) {
        return false;
    }

    protected boolean isPoweredAtFace(World var1, int var2, int var3, int var4, int var5) {
        return this.getInputPower(var1, var2, var3, var4, var5) > 0;
    }

    protected int getInputPower(World var1, int var2, int var3, int var4, int var5) {
        int var6 = getRotation(var5);
        int var7 = var2 + Axis.OFFSET_X[var6];
        int var8 = var4 + Axis.OFFSET_Z[var6];
        int var9 = var1.getPowerAtFace(var7, var3, var8, Axis.AXIS_TO_DIRECTION[var6]);
        return var9 >= 15 ? var9 : Math.max(var9, var1.getBlock(var7, var3, var8) == Block.REDSTONE_WIRE.id ? var1.getBlockData(var7, var3, var8) : 0);
    }

    protected int method_4761(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = getRotation(var5);
        switch (var6) {
            case 0:
            case 2:
                return Math.max(this.method_4763(var1, var2 - 1, var3, var4, 4), this.method_4763(var1, var2 + 1, var3, var4, 5));
            case 1:
            case 3:
                return Math.max(this.method_4763(var1, var2, var3, var4 + 1, 3), this.method_4763(var1, var2, var3, var4 - 1, 2));
            default:
                return 0;
        }
    }

    protected int method_4763(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlock(var2, var3, var4);
        if (this.method_4756(var6)) {
            return var6 == Block.REDSTONE_WIRE.id ? var1.getBlockData(var2, var3, var4) : var1.getStrongRedstonePower(var2, var3, var4, var5);
        } else {
            return 0;
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5, ItemStack var6) {
        int var7 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.method_4718(var2, var3, var4, var7, 3);
        boolean var8 = this.isPoweredAtFace(var1, var2, var3, var4, var7);
        if (var8) {
            var1.method_3599(var2, var3, var4, this.id, 1);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        this.method_4766(var1, var2, var3, var4);
    }

    protected void method_4766(World var1, int var2, int var3, int var4) {
        int var5 = getRotation(var1.getBlockData(var2, var3, var4));
        if (var5 == 1) {
            var1.onNeighborUpdate(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id, 4);
        }

        if (var5 == 3) {
            var1.onNeighborUpdate(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id, 5);
        }

        if (var5 == 2) {
            var1.onNeighborUpdate(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id, 2);
        }

        if (var5 == 0) {
            var1.onNeighborUpdate(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id, 3);
        }
    }

    @Override
    public void onDestroyed(World var1, int var2, int var3, int var4, int var5) {
        if (this.powered) {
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

    protected boolean method_4756(int var1) {
        Block var2 = Block.BLOCKS[var1];
        return var2 != null && var2.emitsRedstonePower();
    }

    protected int getInputLevel(BlockView var1, int var2, int var3, int var4, int var5) {
        return 15;
    }

    public static boolean method_4759(int var0) {
        return Block.UNPOWERED_REPEATER.method_4762(var0) || Block.UNPOWERED_COMPARATOR.method_4762(var0);
    }

    public boolean method_4762(int var1) {
        return var1 == this.POWERED_COMPARATOR().id || var1 == this.UNPOWERED_COMPARATOR().id;
    }

    public boolean isUnableToPowerBlockAtOutputFace(World var1, int var2, int var3, int var4, int var5) {
        int var6 = getRotation(var5);
        if (method_4759(var1.getBlock(var2 - Axis.OFFSET_X[var6], var3, var4 - Axis.OFFSET_Z[var6]))) {
            int var7 = var1.getBlockData(var2 - Axis.OFFSET_X[var6], var3, var4 - Axis.OFFSET_Z[var6]);
            int var8 = getRotation(var7);
            return var8 != var6;
        } else {
            return false;
        }
    }

    protected int setTickDelay(int var1) {
        return this.setInternalTickDelay(var1);
    }

    protected abstract int setInternalTickDelay(int delay);

    protected abstract AbstractRedstoneGateBlock POWERED_COMPARATOR();

    protected abstract AbstractRedstoneGateBlock UNPOWERED_COMPARATOR();

    @Override
    public boolean is(int var1) {
        return this.method_4762(var1);
    }
}

