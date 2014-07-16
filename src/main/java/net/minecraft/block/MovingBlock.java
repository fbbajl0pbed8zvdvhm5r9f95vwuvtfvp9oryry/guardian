package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MovingBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = PistonHeadBlock.FACING;
    public static final EnumProperty TYPE = PistonHeadBlock.TYPE;

    public MovingBlock() {
        super(Material.PISTON);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, PistonHeadBlock__Type.DEFAULT));
        this.setStrength(-1.0F);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return null;
    }

    public static BlockEntity createMovingBlockEntity(BlockState var0, Direction var1, boolean var2, boolean var3) {
        return new MovingBlockEntity(var0, var1, var2, var3);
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
    public void onBroken(World var1, BlockPos var2, BlockState var3) {
        BlockPos var4 = var2.offset(((Direction)var3.get(FACING)).getOpposite());
        BlockState var5 = var1.getBlockState(var4);
        if (var5.getBlock() instanceof PistonBaseBlock && (Boolean)var5.get(PistonBaseBlock.EXTENDED)) {
            var1.removeBlock(var4);
        }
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
                BlockState var7 = var6.getMovedState();
                var7.getBlock().dropItems(var1, var2, var7, 0);
            }
        }
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        return null;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            var1.getBlockEntity(var2);
        }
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

        return this.getCollisionShape(var1, var2, var4.getMovedState(), var5, var4.getFacing());
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        MovingBlockEntity var3 = this.getMovingBlockEntity(var1, var2);
        if (var3 != null) {
            BlockState var4 = var3.getMovedState();
            Block var5 = var4.getBlock();
            if (var5 == this || var5.getMaterial() == Material.AIR) {
                return;
            }

            float var6 = var3.getProgress(0.0F);
            if (var3.isExtending()) {
                var6 = 1.0F - var6;
            }

            var5.updateShape(var1, var2);
            if (var5 == Blocks.PISTON || var5 == Blocks.STICKY_PISTON) {
                var6 = 0.0F;
            }

            Direction var7 = var3.getFacing();
            this.minX = var5.getMinX() - var7.getOffsetX() * var6;
            this.minY = var5.getMinY() - var7.getOffsetY() * var6;
            this.minZ = var5.getMinZ() - var7.getOffsetZ() * var6;
            this.maxX = var5.getMaxX() - var7.getOffsetX() * var6;
            this.maxY = var5.getMaxY() - var7.getOffsetY() * var6;
            this.maxZ = var5.getMaxZ() - var7.getOffsetZ() * var6;
        }
    }

    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3, float var4, Direction var5) {
        if (var3.getBlock() != this && var3.getBlock().getMaterial() != Material.AIR) {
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
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState()
            .set(FACING, PistonHeadBlock.getFacing(var1))
            .set(TYPE, (var1 & 8) > 0 ? PistonHeadBlock__Type.STICKY : PistonHeadBlock__Type.DEFAULT);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if (var1.get(TYPE) == PistonHeadBlock__Type.STICKY) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, TYPE);
    }
}

