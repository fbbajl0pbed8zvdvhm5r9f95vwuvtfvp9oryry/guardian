package net.minecraft.block;

import net.minecraft.class_2196;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class LeverBlock extends Block {
    public static final EnumProperty FACING = EnumProperty.of("facing", class_2196.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    protected LeverBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, class_2196.NORTH).with(POWERED, false));
        this.setItemGroup(ItemGroup.REDSTONE);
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
    public boolean canBePlacedAdjacent(World var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP && World.isOpaque(var1, var2.down()) ? true : this.method_8808(var1, var2.offset(var3.getOpposite()));
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        if (this.method_8808(var1, var2.west())) {
            return true;
        } else if (this.method_8808(var1, var2.east())) {
            return true;
        } else if (this.method_8808(var1, var2.north())) {
            return true;
        } else if (this.method_8808(var1, var2.south())) {
            return true;
        } else {
            return World.isOpaque(var1, var2.down()) ? true : this.method_8808(var1, var2.up());
        }
    }

    protected boolean method_8808(World var1, BlockPos var2) {
        return var1.getBlockState(var2).getBlock().isFullCube();
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        BlockState var9 = this.getDefaultState().with(POWERED, false);
        if (this.method_8808(var1, var2.offset(var3.getOpposite()))) {
            return var9.with(FACING, class_2196.method_8813(var3, var8.getHorizontalDirection()));
        }

        for (Direction var11 : class_2560.HORIZONTAL) {
            if (var11 != var3 && this.method_8808(var1, var2.offset(var11.getOpposite()))) {
                return var9.with(FACING, class_2196.method_8813(var11, var8.getHorizontalDirection()));
            }
        }

        return World.isOpaque(var1, var2.down()) ? var9.with(FACING, class_2196.method_8813(Direction.UP, var8.getHorizontalDirection())) : var9;
    }

    public static int getDataFromDirection(Direction var0) {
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
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (this.method_8810(var1, var2) && !this.method_8808(var1, var2.offset(((class_2196)var3.get(FACING)).method_8814().getOpposite()))) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
        }
    }

    private boolean method_8810(World var1, BlockPos var2) {
        if (this.canBePlacedAtPos(var1, var2)) {
            return true;
        }

        this.dropAsItem(var1, var2, var1.getBlockState(var2), 0);
        var1.setAir(var2);
        return false;
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        float var3 = 0.1875F;
        switch ((class_2196)var1.getBlockState(var2).get(FACING)) {
            case EAST:
                this.setBoundingBox(0.0F, 0.2F, 0.5F - var3, var3 * 2.0F, 0.8F, 0.5F + var3);
                break;
            case WEST:
                this.setBoundingBox(1.0F - var3 * 2.0F, 0.2F, 0.5F - var3, 1.0F, 0.8F, 0.5F + var3);
                break;
            case SOUTH:
                this.setBoundingBox(0.5F - var3, 0.2F, 0.0F, 0.5F + var3, 0.8F, var3 * 2.0F);
                break;
            case NORTH:
                this.setBoundingBox(0.5F - var3, 0.2F, 1.0F - var3 * 2.0F, 0.5F + var3, 0.8F, 1.0F);
                break;
            case UP_Z:
            case UP_X:
                var3 = 0.25F;
                this.setBoundingBox(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, 0.6F, 0.5F + var3);
                break;
            case DOWN_X:
            case DOWN_Z:
                var3 = 0.25F;
                this.setBoundingBox(0.5F - var3, 0.4F, 0.5F - var3, 0.5F + var3, 1.0F, 0.5F + var3);
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        var3 = var3.withDefaultValue(POWERED);
        var1.setBlockState(var2, var3, 3);
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, var3.get(POWERED) ? 0.6F : 0.5F);
        var1.updateNeighborsAlways(var2, this);
        Direction var9 = ((class_2196)var3.get(FACING)).method_8814();
        var1.updateNeighborsAlways(var2.offset(var9.getOpposite()), this);
        return true;
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        if ((Boolean)var3.get(POWERED)) {
            var1.updateNeighborsAlways(var2, this);
            Direction var4 = ((class_2196)var3.get(FACING)).method_8814();
            var1.updateNeighborsAlways(var2.offset(var4.getOpposite()), this);
        }

        super.onBreaking(var1, var2, var3);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return var3.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!(Boolean)var3.get(POWERED)) {
            return 0;
        } else {
            return ((class_2196)var3.get(FACING)).method_8814() == var4 ? 15 : 0;
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, class_2196.method_8812(var1 & 7)).with(POWERED, (var1 & 8) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((class_2196)var1.get(FACING)).method_8811();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, POWERED);
    }
}

