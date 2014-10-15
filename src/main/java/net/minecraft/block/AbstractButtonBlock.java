package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractButtonBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing");
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    private final boolean wooden;

    protected AbstractButtonBlock(boolean var1) {
        super(Material.DECORATION);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(POWERED, false));
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.REDSTONE);
        this.wooden = var1;
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public int getTickRate(World var1) {
        return this.wooden ? 30 : 20;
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
        return canHoldButton(var1, var2, var3.getOpposite());
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        for (Direction var6 : Direction.values()) {
            if (canHoldButton(var1, var2, var6)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Check if the button is placed on a side on which it is allowed to be placed.
     */
    protected static boolean canHoldButton(World var0, BlockPos var1, Direction var2) {
        BlockPos var3 = var1.offset(var2);
        return var2 == Direction.DOWN ? World.isOpaque(var0, var3) : var0.getBlockState(var3).getBlock().isFullCube();
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return canHoldButton(var1, var2, var3.getOpposite())
            ? this.getDefaultState().with(FACING, var3).with(POWERED, false)
            : this.getDefaultState().with(FACING, Direction.DOWN).with(POWERED, false);
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (this.isButtonPlacementValid(var1, var2, var3) && !canHoldButton(var1, var2, ((Direction)var3.get(FACING)).getOpposite())) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
        }
    }

    /**
     * Check if the button is at a position were it can be placed on any side.
     * - Return true if it is.
     * - Drop itself and replace block in world with air and return false else.
     */
    private boolean isButtonPlacementValid(World var1, BlockPos var2, BlockState var3) {
        if (this.canBePlacedAtPos(var1, var2)) {
            return true;
        }

        this.dropAsItem(var1, var2, var3, 0);
        var1.setAir(var2);
        return false;
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.setButtonBoundingBox(var1.getBlockState(var2));
    }

    private void setButtonBoundingBox(BlockState var1) {
        Direction var2 = (Direction)var1.get(FACING);
        boolean var3 = (Boolean)var1.get(POWERED);
        float var4 = 0.25F;
        float var5 = 0.375F;
        float var6 = (var3 ? 1 : 2) / 16.0F;
        float var7 = 0.125F;
        float var8 = 0.1875F;
        switch (var2) {
            case EAST:
                this.setBoundingBox(0.0F, 0.375F, 0.3125F, var6, 0.625F, 0.6875F);
                break;
            case WEST:
                this.setBoundingBox(1.0F - var6, 0.375F, 0.3125F, 1.0F, 0.625F, 0.6875F);
                break;
            case SOUTH:
                this.setBoundingBox(0.3125F, 0.375F, 0.0F, 0.6875F, 0.625F, var6);
                break;
            case NORTH:
                this.setBoundingBox(0.3125F, 0.375F, 1.0F - var6, 0.6875F, 0.625F, 1.0F);
                break;
            case UP:
                this.setBoundingBox(0.3125F, 0.0F, 0.375F, 0.6875F, 0.0F + var6, 0.625F);
                break;
            case DOWN:
                this.setBoundingBox(0.3125F, 1.0F - var6, 0.375F, 0.6875F, 1.0F, 0.625F);
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if ((Boolean)var3.get(POWERED)) {
            return true;
        }

        var1.setBlockState(var2, var3.with(POWERED, true), 3);
        var1.onRenderRegionUpdate(var2, var2);
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        this.updateNeighborsAfterActivation(var1, var2, (Direction)var3.get(FACING));
        var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
        return true;
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        if ((Boolean)var3.get(POWERED)) {
            this.updateNeighborsAfterActivation(var1, var2, (Direction)var3.get(FACING));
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
            return var3.get(FACING) == var4 ? 15 : 0;
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void onRandomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if ((Boolean)var3.get(POWERED)) {
                if (this.wooden) {
                    this.onPossibleArrowCollision(var1, var2, var3);
                } else {
                    var1.setBlockState(var2, var3.with(POWERED, false));
                    this.updateNeighborsAfterActivation(var1, var2, (Direction)var3.get(FACING));
                    var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
                    var1.onRenderRegionUpdate(var2, var2);
                }
            }
        }
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.1875F;
        float var2 = 0.125F;
        float var3 = 0.125F;
        this.setBoundingBox(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (!var1.isClient) {
            if (this.wooden) {
                if (!(Boolean)var3.get(POWERED)) {
                    this.onPossibleArrowCollision(var1, var2, var3);
                }
            }
        }
    }

    private void onPossibleArrowCollision(World var1, BlockPos var2, BlockState var3) {
        this.setButtonBoundingBox(var3);
        List var4 = var1.getEntitiesInBox(
            AbstractArrowEntity.class,
            new Box(
                var2.getX() + this.boundingBoxMinX,
                var2.getY() + this.boundingBoxMinY,
                var2.getZ() + this.boundingBoxMinZ,
                var2.getX() + this.boundingBoxMaxX,
                var2.getY() + this.boundingBoxMaxY,
                var2.getZ() + this.boundingBoxMaxZ
            )
        );
        boolean var5 = !var4.isEmpty();
        boolean var6 = (Boolean)var3.get(POWERED);
        if (var5 && !var6) {
            var1.setBlockState(var2, var3.with(POWERED, true));
            this.updateNeighborsAfterActivation(var1, var2, (Direction)var3.get(FACING));
            var1.onRenderRegionUpdate(var2, var2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!var5 && var6) {
            var1.setBlockState(var2, var3.with(POWERED, false));
            this.updateNeighborsAfterActivation(var1, var2, (Direction)var3.get(FACING));
            var1.onRenderRegionUpdate(var2, var2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (var5) {
            var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
        }
    }

    private void updateNeighborsAfterActivation(World var1, BlockPos var2, Direction var3) {
        var1.updateNeighborsAlways(var2, this);
        var1.updateNeighborsAlways(var2.offset(var3.getOpposite()), this);
    }

    @Override
    public BlockState stateFromData(int var1) {
        Direction var2;
        switch (var1 & 7) {
            case 0:
                var2 = Direction.DOWN;
                break;
            case 1:
                var2 = Direction.EAST;
                break;
            case 2:
                var2 = Direction.WEST;
                break;
            case 3:
                var2 = Direction.SOUTH;
                break;
            case 4:
                var2 = Direction.NORTH;
                break;
            case 5:
            default:
                var2 = Direction.UP;
        }

        return this.getDefaultState().with(FACING, var2).with(POWERED, (var1 & 8) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        byte var2;
        switch ((Direction)var1.get(FACING)) {
            case EAST:
                var2 = 1;
                break;
            case WEST:
                var2 = 2;
                break;
            case SOUTH:
                var2 = 3;
                break;
            case NORTH:
                var2 = 4;
                break;
            case UP:
            default:
                var2 = 5;
                break;
            case DOWN:
                var2 = 0;
        }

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

