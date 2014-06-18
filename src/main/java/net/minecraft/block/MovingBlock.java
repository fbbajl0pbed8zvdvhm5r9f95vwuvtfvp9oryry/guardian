package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MovingBlock extends BlockWithBlockEntity {
    public MovingBlock() {
        super(Material.PISTON);
        this.setStrength(-1.0F);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return null;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof MovingBlockEntity) {
            ((MovingBlockEntity)var4).finish();
        } else {
            super.onRemoved(var1, var2, var3);
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (!var1.isClient && var1.getBlockEntity(var2) == null) {
            var1.removeBlock(var2);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient) {
            MovingBlockEntity var6 = this.getMovingBlockEntity(var1, var2);
            if (var6 != null) {
                var6.getMovedBlock().dropItems(var1, var2, var6.getMovedBlock().getStateFromMetadata(var1, var2, var6.getBlockMetadata()), 0);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            var1.getBlockEntity(var2);
        }
    }

    public static BlockEntity createMovingBlockEntity(Block var0, int var1, Direction var2, boolean var3, boolean var4) {
        return new MovingBlockEntity(var0, var1, var2, var3, var4);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        MovingBlockEntity var4 = this.getMovingBlockEntity(var1, var2);
        if (var4 == null) {
            return null;
        }

        float var5 = var4.getProgress(0.0F);
        if (var4.isExtending()) {
            var5 = 1.0F - var5;
        }

        return this.getCollisionShape(var1, var2, var4.getMovedBlock().getStateFromMetadata(var1, var2, var4.getBlockMetadata()), var5, var4.getFacing());
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        MovingBlockEntity var3 = this.getMovingBlockEntity(var1, var2);
        if (var3 != null) {
            Block var4 = var3.getMovedBlock();
            if (var4 == this || var4.getMaterial() == Material.AIR) {
                return;
            }

            var4.updateShape(var1, var2);
            float var5 = var3.getProgress(0.0F);
            if (var3.isExtending()) {
                var5 = 1.0F - var5;
            }

            Direction var6 = var3.getFacing();
            this.minX = var4.getMinX() - var6.getOffsetX() * var5;
            this.minY = var4.getMinY() - var6.getOffsetY() * var5;
            this.minZ = var4.getMinZ() - var6.getOffsetZ() * var5;
            this.maxX = var4.getMaxX() - var6.getOffsetX() * var5;
            this.maxY = var4.getMaxY() - var6.getOffsetY() * var5;
            this.maxZ = var4.getMaxZ() - var6.getOffsetZ() * var5;
        }
    }

    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3, float var4, Direction var5) {
        if (var3 != this && var3.getBlock().getMaterial() != Material.AIR) {
            Box var6 = var3.getBlock().getCollisionShape(var1, var2, var3);
            if (var6 == null) {
                return null;
            }

            double var7 = var6.minX;
            double var9 = var6.minY;
            double var11 = var6.minZ;
            double var13 = var6.maxX;
            double var15 = var6.maxY;
            double var17 = var6.maxZ;
            if (var5.getOffsetX() < 0) {
                var7 -= var5.getOffsetX() * var4;
            } else {
                var13 -= var5.getOffsetX() * var4;
            }

            if (var5.getOffsetY() < 0) {
                var9 -= var5.getOffsetY() * var4;
            } else {
                var15 -= var5.getOffsetY() * var4;
            }

            if (var5.getOffsetZ() < 0) {
                var11 -= var5.getOffsetZ() * var4;
            } else {
                var17 -= var5.getOffsetZ() * var4;
            }

            return new Box(var7, var9, var11, var13, var15, var17);
        } else {
            return null;
        }
    }

    private MovingBlockEntity getMovingBlockEntity(WorldView var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        return var3 instanceof MovingBlockEntity ? (MovingBlockEntity)var3 : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byId(0);
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState()
            .set(PistonHeadBlock.FACING, PistonHeadBlock.getFacing(var3))
            .set(PistonHeadBlock.TYPE, (var3 & 8) > 0 ? PistonHeadBlock__Type.STICKY : PistonHeadBlock__Type.DEFAULT);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(PistonHeadBlock.FACING)).getId();
        if (var1.get(PistonHeadBlock.TYPE) == PistonHeadBlock__Type.STICKY) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, PistonHeadBlock.FACING, PistonHeadBlock.TYPE);
    }
}

