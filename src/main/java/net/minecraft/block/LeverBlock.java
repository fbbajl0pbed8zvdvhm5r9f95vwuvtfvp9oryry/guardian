package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LeverBlock extends Block {
    public static final EnumProperty FACING = EnumProperty.of("facing", LeverBlock__Facing.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    protected LeverBlock() {
        super(Material.DECORATION);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(FACING, LeverBlock__Facing.NORTH).set(POWERED, false);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return null;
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
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP && World.hasSolidTop(var1, var2.down()) ? true : var1.getBlockState(var2.offset(var3.getOpposite())).getBlock().isSolid();
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        if (var1.getBlockState(var2.west()).getBlock().isSolid()) {
            return true;
        } else if (var1.getBlockState(var2.east()).getBlock().isSolid()) {
            return true;
        } else if (var1.getBlockState(var2.north()).getBlock().isSolid()) {
            return true;
        } else if (var1.getBlockState(var2.south()).getBlock().isSolid()) {
            return true;
        } else {
            return World.hasSolidTop(var1, var2.down()) ? true : var1.getBlockState(var2.up()).getBlock().isSolid();
        }
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        if (var1.getBlockState(var2.offset(var3.getOpposite())).getBlock().isSolid()) {
            return this.defaultState().set(FACING, LeverBlock__Facing.byAttachmentAndFacing(var3, var8.getHorizontalFacing())).set(POWERED, false);
        }

        for (Direction var10 : Direction__Plane.HORIZONTAL) {
            if (var1.getBlockState(var2.offset(var10.getOpposite())).getBlock().isSolid()) {
                return this.defaultState().set(FACING, LeverBlock__Facing.byAttachmentAndFacing(var10, var8.getHorizontalFacing())).set(POWERED, false);
            }
        }

        return World.hasSolidTop(var1, var2.down())
            ? this.defaultState().set(FACING, LeverBlock__Facing.byAttachmentAndFacing(Direction.UP, var8.getHorizontalFacing())).set(POWERED, false)
            : this.defaultState().set(POWERED, false);
    }

    public static int getMetadataUnpowered(Direction var0) {
        switch (var0) {
            case DOWN:
                return 0;
            case UP:
                return 5;
            case NORTH:
                return 4;
            case SOUTH:
                return 3;
            case WEST:
                return 2;
            case EAST:
                return 1;
            default:
                return -1;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (this.canSurviveOrBreak(var1, var2)
            && !var1.getBlockState(var2.offset(((LeverBlock__Facing)var3.get(FACING)).getAttachmentDirection().getOpposite())).getBlock().isSolid()) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockState(var2), 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = ((LeverBlock__Facing)var1.getBlockState(var2).get(FACING)).getId();
        float var4 = 0.1875F;
        if (var3 == 1) {
            this.setShape(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
        } else if (var3 == 2) {
            this.setShape(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
        } else if (var3 == 3) {
            this.setShape(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
        } else if (var3 == 4) {
            this.setShape(0.5F - var4, 0.2F, 1.0F - var4 * 2.0F, 0.5F + var4, 0.8F, 1.0F);
        } else if (var3 == 5 || var3 == 6) {
            var4 = 0.25F;
            this.setShape(0.5F - var4, 0.0F, 0.5F - var4, 0.5F + var4, 0.6F, 0.5F + var4);
        } else if (var3 == 0 || var3 == 7) {
            var4 = 0.25F;
            this.setShape(0.5F - var4, 0.4F, 0.5F - var4, 0.5F + var4, 1.0F, 0.5F + var4);
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        var3 = var3.next(POWERED);
        var1.setBlockState(var2, var3, 3);
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, var3.get(POWERED) ? 0.6F : 0.5F);
        var1.updateNeighbors(var2, this);
        Direction var9 = ((LeverBlock__Facing)var3.get(FACING)).getAttachmentDirection();
        var1.updateNeighbors(var2.offset(var9.getOpposite()), this);
        return true;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        if ((Boolean)var3.get(POWERED)) {
            var1.updateNeighbors(var2, this);
            Direction var4 = ((LeverBlock__Facing)var3.get(FACING)).getAttachmentDirection();
            var1.updateNeighbors(var2.offset(var4.getOpposite()), this);
        }

        super.onRemoved(var1, var2, var3);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return var3.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!(Boolean)var3.get(POWERED)) {
            return 0;
        } else {
            return ((LeverBlock__Facing)var3.get(FACING)).getAttachmentDirection() == var4 ? 15 : 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(FACING, LeverBlock__Facing.byId(var1 & 7)).set(POWERED, (var1 & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((LeverBlock__Facing)var1.get(FACING)).getId();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED);
    }
}

