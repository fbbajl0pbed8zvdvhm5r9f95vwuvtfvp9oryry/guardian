package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class DiodeBlock extends HorizontalFacingBlock {
    protected final boolean powered;

    protected DiodeBlock(boolean var1) {
        super(Material.DECORATION);
        this.powered = var1;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return !World.hasSolidTop(var1, var2.down()) ? false : super.canBePlaced(var1, var2);
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2) {
        return !World.hasSolidTop(var1, var2.down()) ? false : super.canSurvive(var1, var2);
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2);
        if (!this.isLocked(var1, var2, var4)) {
            boolean var5 = this.shouldBePowered(var1, var2, var4);
            if (this.powered && !var5) {
                var1.setBlockWithMetadata(var2, this.getUnpoweredBlock(), var4, 2);
            } else if (!this.powered) {
                var1.setBlockWithMetadata(var2, this.getPoweredBlock(), var4, 2);
                if (!var5) {
                    var1.scheduleTick(var2, this.getPoweredBlock(), this.getTickingDelay(var4), -1);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.DOWN) {
            return this.powered ? Blocks.REDSTONE_TORCH.getSprite(var1) : Blocks.UNLIT_REDSTONE_TORCH.getSprite(var1);
        } else {
            return var1 == Direction.UP ? this.sprite : Blocks.DOUBLE_STONE_SLAB.getSprite(Direction.UP);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var3 != Direction.DOWN && var3 != Direction.UP;
    }

    @Override
    public int getRenderType() {
        return 36;
    }

    protected boolean isPowered(int var1) {
        return this.powered;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        return this.getSignal(var1, var2, var3);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = var1.getBlockMetadata(var2);
        if (!this.isPowered(var4)) {
            return 0;
        } else {
            int var5 = getFacing(var4);
            if (var5 == 0 && var3 == Direction.SOUTH) {
                return this.getOutputSignal(var1, var2, var4);
            } else if (var5 == 1 && var3 == Direction.WEST) {
                return this.getOutputSignal(var1, var2, var4);
            } else if (var5 == 2 && var3 == Direction.NORTH) {
                return this.getOutputSignal(var1, var2, var4);
            } else {
                return var5 == 3 && var3 == Direction.EAST ? this.getOutputSignal(var1, var2, var4) : 0;
            }
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!this.canSurvive(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
            var1.updateNeighbors(var2.east(), this);
            var1.updateNeighbors(var2.west(), this);
            var1.updateNeighbors(var2.south(), this);
            var1.updateNeighbors(var2.north(), this);
            var1.updateNeighbors(var2.down(), this);
            var1.updateNeighbors(var2.up(), this);
        } else {
            this.checkOutputState(var1, var2, var3);
        }
    }

    protected void checkOutputState(World var1, BlockPos var2, Block var3) {
        int var4 = var1.getBlockMetadata(var2);
        if (!this.isLocked(var1, var2, var4)) {
            boolean var5 = this.shouldBePowered(var1, var2, var4);
            if ((this.powered && !var5 || !this.powered && var5) && !var1.willTickThisTick(var2, this)) {
                byte var6 = -1;
                if (this.shouldPrioritize(var1, var2, var4)) {
                    var6 = -3;
                } else if (this.powered) {
                    var6 = -2;
                }

                var1.scheduleTick(var2, this, this.getDelay(var4), var6);
            }
        }
    }

    public boolean isLocked(WorldView var1, BlockPos var2, int var3) {
        return false;
    }

    protected boolean shouldBePowered(World var1, BlockPos var2, int var3) {
        return this.getInputSignal(var1, var2, var3) > 0;
    }

    protected int getInputSignal(World var1, BlockPos var2, int var3) {
        int var4 = getFacing(var3);
        BlockPos var5 = var2.add(Facings.X_OFFSET[var4], 0, Facings.Z_OFFSET[var4]);
        int var6 = var1.getSignal(var5, Direction.byId(Facings.TO_DIR[var4]));
        return var6 >= 15 ? var6 : Math.max(var6, var1.getBlock(var5) == Blocks.REDSTONE_WIRE ? var1.getBlockMetadata(var5) : 0);
    }

    protected int getInputSignalFromSides(WorldView var1, BlockPos var2, int var3) {
        int var4 = getFacing(var3);
        switch (var4) {
            case 0:
            case 2:
                return Math.max(this.getInputSignalFromSide(var1, var2.west(), Direction.WEST), this.getInputSignalFromSide(var1, var2.east(), Direction.EAST));
            case 1:
            case 3:
                return Math.max(
                    this.getInputSignalFromSide(var1, var2.south(), Direction.SOUTH), this.getInputSignalFromSide(var1, var2.north(), Direction.NORTH)
                );
            default:
                return 0;
        }
    }

    protected int getInputSignalFromSide(WorldView var1, BlockPos var2, Direction var3) {
        Block var4 = var1.getBlock(var2);
        if (this.isValidSideInput(var4)) {
            return var4 == Blocks.REDSTONE_WIRE ? var1.getBlockMetadata(var2) : var1.getDirectSignal(var2, var3);
        } else {
            return 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = ((MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.setBlockMetadata(var2, var5, 3);
        boolean var6 = this.shouldBePowered(var1, var2, var5);
        if (var6) {
            var1.scheduleTick(var2, this, 1);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        this.updateNeighbors(var1, var2);
    }

    protected void updateNeighbors(World var1, BlockPos var2) {
        int var3 = getFacing(var1.getBlockMetadata(var2));
        if (var3 == 1) {
            var1.neighborChanged(var2.east(), this);
            var1.updateNeighborsExcept(var2.east(), this, Direction.WEST);
        }

        if (var3 == 3) {
            var1.neighborChanged(var2.west(), this);
            var1.updateNeighborsExcept(var2.west(), this, Direction.EAST);
        }

        if (var3 == 2) {
            var1.neighborChanged(var2.south(), this);
            var1.updateNeighborsExcept(var2.south(), this, Direction.NORTH);
        }

        if (var3 == 0) {
            var1.neighborChanged(var2.north(), this);
            var1.updateNeighborsExcept(var2.north(), this, Direction.SOUTH);
        }
    }

    @Override
    public void onBroken(World var1, BlockPos var2, int var3) {
        if (this.powered) {
            var1.updateNeighbors(var2.east(), this);
            var1.updateNeighbors(var2.west(), this);
            var1.updateNeighbors(var2.south(), this);
            var1.updateNeighbors(var2.north(), this);
            var1.updateNeighbors(var2.down(), this);
            var1.updateNeighbors(var2.up(), this);
        }

        super.onBroken(var1, var2, var3);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    protected boolean isValidSideInput(Block var1) {
        return var1.isSignalSource();
    }

    protected int getOutputSignal(WorldView var1, BlockPos var2, int var3) {
        return 15;
    }

    public static boolean isDiode(Block var0) {
        return Blocks.REPEATER.isSameDiode(var0) || Blocks.COMPARATOR.isSameDiode(var0);
    }

    public boolean isSameDiode(Block var1) {
        return var1 == this.getPoweredBlock() || var1 == this.getUnpoweredBlock();
    }

    public boolean shouldPrioritize(World var1, BlockPos var2, int var3) {
        int var4 = getFacing(var3);
        BlockPos var5 = var2.add(-Facings.X_OFFSET[var4], 0, -Facings.Z_OFFSET[var4]);
        if (isDiode(var1.getBlock(var5))) {
            int var6 = var1.getBlockMetadata(var5);
            int var7 = getFacing(var6);
            return var7 != var4;
        } else {
            return false;
        }
    }

    protected int getTickingDelay(int var1) {
        return this.getDelay(var1);
    }

    protected abstract int getDelay(int i);

    protected abstract DiodeBlock getPoweredBlock();

    protected abstract DiodeBlock getUnpoweredBlock();

    @Override
    public boolean is(Block var1) {
        return this.isSameDiode(var1);
    }
}

