package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2202;
import net.minecraft.class_2558;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FenceGateBlock extends FacingBlock {
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty IN_WALL = BooleanProperty.of("in_wall");

    public FenceGateBlock(class_2202 var1) {
        super(Material.WOOD, var1.method_8844());
        this.setDefaultState(this.stateManager.getDefaultState().with(OPEN, false).with(POWERED, false).with(IN_WALL, false));
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        class_2558 var4 = ((Direction)var1.get(FACING)).method_10538();
        if (var4 == class_2558.Z
                && (
                    var2.getBlockState(var3.west()).getBlock() == Blocks.COBBLESTONE_WALL
                        || var2.getBlockState(var3.east()).getBlock() == Blocks.COBBLESTONE_WALL
                )
            || var4 == class_2558.X
                && (
                    var2.getBlockState(var3.north()).getBlock() == Blocks.COBBLESTONE_WALL
                        || var2.getBlockState(var3.south()).getBlock() == Blocks.COBBLESTONE_WALL
                )) {
            var1 = var1.with(IN_WALL, true);
        }

        return var1;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return var1.getBlockState(var2.down()).getBlock().getMaterial().isSolid() ? super.canBePlacedAtPos(var1, var2) : false;
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        if ((Boolean)var3.get(OPEN)) {
            return null;
        }

        class_2558 var4 = ((Direction)var3.get(FACING)).method_10538();
        return var4 == class_2558.Z
            ? new Box(var2.getX(), var2.getY(), var2.getZ() + 0.375F, var2.getX() + 1, var2.getY() + 1.5F, var2.getZ() + 0.625F)
            : new Box(var2.getX() + 0.375F, var2.getY(), var2.getZ(), var2.getX() + 0.625F, var2.getY() + 1.5F, var2.getZ() + 1);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        class_2558 var3 = ((Direction)var1.getBlockState(var2).get(FACING)).method_10538();
        if (var3 == class_2558.Z) {
            this.setBoundingBox(0.0F, 0.0F, 0.375F, 1.0F, 1.0F, 0.625F);
        } else {
            this.setBoundingBox(0.375F, 0.0F, 0.0F, 0.625F, 1.0F, 1.0F);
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
    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return (Boolean)var1.getBlockState(var2).get(OPEN);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, var8.getHorizontalDirection()).with(OPEN, false).with(POWERED, false).with(IN_WALL, false);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if ((Boolean)var3.get(OPEN)) {
            var3 = var3.with(OPEN, false);
            var1.setBlockState(var2, var3, 2);
        } else {
            Direction var9 = Direction.fromRotation(var4.yaw);
            if (var3.get(FACING) == var9.getOpposite()) {
                var3 = var3.with(FACING, var9);
            }

            var3 = var3.with(OPEN, true);
            var1.setBlockState(var2, var3, 2);
        }

        var1.syncWorldEvent(var4, var3.get(OPEN) ? 1003 : 1006, var2, 0);
        return true;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            boolean var5 = var1.isReceivingRedstonePower(var2);
            if (var5 || var4.emitsRedstonePower()) {
                if (var5 && !(Boolean)var3.get(OPEN) && !(Boolean)var3.get(POWERED)) {
                    var1.setBlockState(var2, var3.with(OPEN, true).with(POWERED, true), 2);
                    var1.syncWorldEvent(null, 1003, var2, 0);
                } else if (!var5 && (Boolean)var3.get(OPEN) && (Boolean)var3.get(POWERED)) {
                    var1.setBlockState(var2, var3.with(OPEN, false).with(POWERED, false), 2);
                    var1.syncWorldEvent(null, 1006, var2, 0);
                } else if (var5 != (Boolean)var3.get(POWERED)) {
                    var1.setBlockState(var2, var3.with(POWERED, var5), 2);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, Direction.fromHorizontal(var1)).with(OPEN, (var1 & 4) != 0).with(POWERED, (var1 & 8) != 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getHorizontal();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        if ((Boolean)var1.get(OPEN)) {
            var2 |= 4;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, OPEN, POWERED, IN_WALL);
    }
}

