package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.Entity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractPressurePlateBlock extends Block {
    protected AbstractPressurePlateBlock(Material var1) {
        this(var1, var1.getColor());
    }

    protected AbstractPressurePlateBlock(Material var1, MaterialColor var2) {
        super(var1, var2);
        this.setItemGroup(ItemGroup.REDSTONE);
        this.setTickRandomly(true);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.setBoundingBox(var1.getBlockState(var2));
    }

    protected void setBoundingBox(BlockState var1) {
        boolean var2 = this.getRedstoneOutput(var1) > 0;
        float var3 = 0.0625F;
        if (var2) {
            this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.03125F, 0.9375F);
        } else {
            this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.0625F, 0.9375F);
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 20;
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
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
    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return true;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return this.canBePlacedOnBlockBelow(var1, var2.down());
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.canBePlacedOnBlockBelow(var1, var2.down())) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
        }
    }

    private boolean canBePlacedOnBlockBelow(World var1, BlockPos var2) {
        return World.isOpaque(var1, var2) || var1.getBlockState(var2).getBlock() instanceof FenceBlock;
    }

    @Override
    public void onRandomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            int var5 = this.getRedstoneOutput(var3);
            if (var5 > 0) {
                this.checkRedstoneOutput(var1, var2, var3, var5);
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (!var1.isClient) {
            int var5 = this.getRedstoneOutput(var3);
            if (var5 == 0) {
                this.checkRedstoneOutput(var1, var2, var3, var5);
            }
        }
    }

    protected void checkRedstoneOutput(World var1, BlockPos var2, BlockState var3, int var4) {
        int var5 = this.getRedstoneOutput(var1, var2);
        boolean var6 = var4 > 0;
        boolean var7 = var5 > 0;
        if (var4 != var5) {
            var3 = this.setRedstoneOutput(var3, var5);
            var1.setBlockState(var2, var3, 2);
            this.updateNeighbours(var1, var2);
            var1.onRenderRegionUpdate(var2, var2);
        }

        if (!var7 && var6) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
        } else if (var7 && !var6) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (var7) {
            var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
        }
    }

    protected Box getPlateHitBox(BlockPos var1) {
        float var2 = 0.125F;
        return new Box(var1.getX() + 0.125F, var1.getY(), var1.getZ() + 0.125F, var1.getX() + 1 - 0.125F, var1.getY() + 0.25, var1.getZ() + 1 - 0.125F);
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        if (this.getRedstoneOutput(var3) > 0) {
            this.updateNeighbours(var1, var2);
        }

        super.onBreaking(var1, var2, var3);
    }

    protected void updateNeighbours(World var1, BlockPos var2) {
        var1.updateNeighborsAlways(var2, this);
        var1.updateNeighborsAlways(var2.down(), this);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return this.getRedstoneOutput(var3);
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return var4 == Direction.UP ? this.getRedstoneOutput(var3) : 0;
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.5F;
        float var2 = 0.125F;
        float var3 = 0.5F;
        this.setBoundingBox(0.0F, 0.375F, 0.0F, 1.0F, 0.625F, 1.0F);
    }

    @Override
    public int getPistonInteractionType() {
        return 1;
    }

    protected abstract int getRedstoneOutput(World world, BlockPos pos);

    protected abstract int getRedstoneOutput(BlockState state);

    protected abstract BlockState setRedstoneOutput(BlockState state, int value);
}

