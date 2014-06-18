package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class ButtonBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "up", "down", "east", "west", "south", "north", "pressed_up", "pressed_down", "pressed_east", "pressed_west", "pressed_south", "pressed_north"
    );
    public static final DirectionProperty FACING = DirectionProperty.of("facing");
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    private final boolean wooden;

    protected ButtonBlock(boolean var1) {
        super(Material.DECORATION);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.wooden = var1;
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public int getTickRate(World var1) {
        return this.wooden ? 30 : 20;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataForRendering(int var1) {
        return 6;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return var1.getBlock(var2.offset(var3.getOpposite())).isSolid();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        for (Direction var6 : Direction.values()) {
            if (var1.getBlock(var2.offset(var6)).isSolid()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return var1.getBlock(var2.offset(var3.getOpposite())).isSolid()
            ? this.defaultState().set(FACING, var3)
            : this.defaultState().set(FACING, Direction.DOWN);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (this.canSurviveOrBreak(var1, var2, var3)) {
            Direction var5 = (Direction)var3.get(FACING);
            if (!var1.getBlock(var2.offset(var5.getOpposite())).isSolid()) {
                this.dropItems(var1, var2, var3, 0);
                var1.removeBlock(var2);
            }
        }
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2, BlockState var3) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(this.getStateFromMetadata(var1, var2, var1.getBlockMetadata(var2)));
    }

    private void updateShape(BlockState var1) {
        Direction var2 = (Direction)var1.get(FACING);
        boolean var3 = (Boolean)var1.get(POWERED);
        float var4 = 0.25F;
        float var5 = 0.375F;
        float var6 = (var3 ? 1 : 2) / 16.0F;
        float var7 = 0.125F;
        float var8 = 0.1875F;
        switch (var2) {
            case EAST:
                this.setShape(0.0F, 0.375F, 0.3125F, var6, 0.625F, 0.6875F);
                break;
            case WEST:
                this.setShape(1.0F - var6, 0.375F, 0.3125F, 1.0F, 0.625F, 0.6875F);
                break;
            case SOUTH:
                this.setShape(0.3125F, 0.375F, 0.0F, 0.6875F, 0.625F, var6);
                break;
            case NORTH:
                this.setShape(0.3125F, 0.375F, 1.0F - var6, 0.6875F, 0.625F, 1.0F);
                break;
            case UP:
                this.setShape(0.3125F, 0.0F, 0.375F, 0.6875F, 0.0F + var6, 0.625F);
                break;
            case DOWN:
                this.setShape(0.3125F, 1.0F - var6, 0.375F, 0.6875F, 1.0F, 0.625F);
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if ((Boolean)var3.get(POWERED)) {
            return true;
        }

        var1.setBlockState(var2, var3.set(POWERED, true), 3);
        var1.notifyRegionChanged(var2, var2);
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        this.updateNeighbors(var1, var2, (Direction)var3.get(FACING));
        var1.scheduleTick(var2, this, this.getTickRate(var1));
        return true;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        if ((Boolean)var3.get(POWERED)) {
            this.updateNeighbors(var1, var2, (Direction)var3.get(FACING));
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
            return var3.get(FACING) == var4 ? 15 : 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void randomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if ((Boolean)var3.get(POWERED)) {
                if (this.wooden) {
                    this.updatePressed(var1, var2, var3);
                } else {
                    var1.setBlockState(var2, var3.set(POWERED, false));
                    this.updateNeighbors(var1, var2, (Direction)var3.get(FACING));
                    var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
                    var1.notifyRegionChanged(var2, var2);
                }
            }
        }
    }

    @Override
    public void resetShape() {
        float var1 = 0.1875F;
        float var2 = 0.125F;
        float var3 = 0.125F;
        this.setShape(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (!var1.isClient) {
            if (this.wooden) {
                if (!(Boolean)var3.get(POWERED)) {
                    this.updatePressed(var1, var2, var3);
                }
            }
        }
    }

    private void updatePressed(World var1, BlockPos var2, BlockState var3) {
        boolean var4 = (Boolean)var3.get(POWERED);
        this.updateShape(var3);
        List var6 = var1.getEntitiesOfType(
            ArrowEntity.class,
            new Box(
                var2.getX() + this.minX,
                var2.getY() + this.minY,
                var2.getZ() + this.minZ,
                var2.getX() + this.maxX,
                var2.getY() + this.maxY,
                var2.getZ() + this.maxZ
            )
        );
        boolean var5 = !var6.isEmpty();
        if (var5 && !var4) {
            var1.setBlockState(var2, var3.set(POWERED, true));
            this.updateNeighbors(var1, var2, (Direction)var3.get(FACING));
            var1.notifyRegionChanged(var2, var2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!var5 && var4) {
            var1.setBlockState(var2, var3.set(POWERED, false));
            this.updateNeighbors(var1, var2, (Direction)var3.get(FACING));
            var1.notifyRegionChanged(var2, var2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (var5) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }
    }

    private void updateNeighbors(World var1, BlockPos var2, Direction var3) {
        var1.updateNeighbors(var2, this);
        var1.updateNeighbors(var2.offset(var3.getOpposite()), this);
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(FACING, getFacingFromMetadata(var3)).set(POWERED, (var3 & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= getMetadataFromFacing((Direction)var1.get(FACING));
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
    }

    public static Direction getFacingFromMetadata(int var0) {
        var0 &= 7;
        switch (var0) {
            case 0:
                return Direction.DOWN;
            case 1:
                return Direction.EAST;
            case 2:
                return Direction.WEST;
            case 3:
                return Direction.SOUTH;
            case 4:
                return Direction.NORTH;
            case 5:
                return Direction.UP;
            default:
                return Direction.UP;
        }
    }

    public static int getMetadataFromFacing(Direction var0) {
        switch (var0) {
            case EAST:
                return 1;
            case WEST:
                return 2;
            case SOUTH:
                return 3;
            case NORTH:
                return 4;
            case UP:
                return 5;
            case DOWN:
                return 0;
            default:
                return 5;
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED);
    }
}

