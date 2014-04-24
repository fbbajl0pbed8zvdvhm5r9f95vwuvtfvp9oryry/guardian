package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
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
        "inventory",
        "up",
        "down",
        "east",
        "west",
        "south",
        "north",
        "pressed_up",
        "pressed_down",
        "pressed_east",
        "pressed_west",
        "pressed_south",
        "pressed_north"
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
    public Box getCollisionShape(World var1, BlockPos var2) {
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
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return var1.getBlock(var2.offset(var3.getOpposite())).isSolid();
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
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        int var8 = var1.getBlockMetadata(var2);
        int var9 = var8 & 8;
        if (var1.getBlock(var2.offset(var3.getOpposite())).isSolid()) {
            var8 = getMetadataFromFacing(var3);
        } else {
            var8 = getMetadataFromFacing(Direction.DOWN);
        }

        return var8 | var9;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (this.canSurviveOrBreak(var1, var2)) {
            Direction var4 = getFacingFromMetadata(var1.getBlockMetadata(var2));
            if (!var1.getBlock(var2.offset(var4.getOpposite())).isSolid()) {
                this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
                var1.removeBlock(var2);
            }
        }
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        this.updateShape(var3);
    }

    private void updateShape(int var1) {
        Direction var2 = getFacingFromMetadata(var1);
        boolean var3 = (var1 & 8) > 0;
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
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        int var8 = var1.getBlockMetadata(var2);
        int var9 = var8 & 7;
        int var10 = 8 - (var8 & 8);
        if (var10 == 0) {
            return true;
        }

        var1.setBlockMetadata(var2, var9 + var10, 3);
        var1.notifyRegionChanged(var2, var2);
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        this.updateNeighbors(var1, var2, var9);
        var1.scheduleTick(var2, this, this.getTickRate(var1));
        return true;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        if ((var4 & 8) > 0) {
            int var5 = var4 & 7;
            this.updateNeighbors(var1, var2, var5);
        }

        super.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return (var1.getBlockMetadata(var2) & 8) > 0 ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = var1.getBlockMetadata(var2);
        if ((var4 & 8) == 0) {
            return 0;
        } else {
            return getFacingFromMetadata(var4) == var3 ? 15 : 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            int var4 = var1.getBlockMetadata(var2);
            if ((var4 & 8) != 0) {
                if (this.wooden) {
                    this.updatePressed(var1, var2);
                } else {
                    var1.setBlockMetadata(var2, var4 & 7, 3);
                    int var5 = var4 & 7;
                    this.updateNeighbors(var1, var2, var5);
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
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        if (!var1.isClient) {
            if (this.wooden) {
                if ((var1.getBlockMetadata(var2) & 8) == 0) {
                    this.updatePressed(var1, var2);
                }
            }
        }
    }

    private void updatePressed(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = var3 & 7;
        boolean var5 = (var3 & 8) != 0;
        this.updateShape(var3);
        List var7 = var1.getEntitiesOfType(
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
        boolean var6 = !var7.isEmpty();
        if (var6 && !var5) {
            var1.setBlockMetadata(var2, var4 | 8, 3);
            this.updateNeighbors(var1, var2, var4);
            var1.notifyRegionChanged(var2, var2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!var6 && var5) {
            var1.setBlockMetadata(var2, var4, 3);
            this.updateNeighbors(var1, var2, var4);
            var1.notifyRegionChanged(var2, var2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (var6) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }
    }

    private void updateNeighbors(World var1, BlockPos var2, int var3) {
        var1.updateNeighbors(var2, this);
        var1.updateNeighbors(var2.offset(getFacingFromMetadata(var3).getOpposite()), this);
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

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacingFromMetadata(var3));
        var4.put(POWERED, (var3 & 8) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= getMetadataFromFacing((Direction)var1.get(FACING));
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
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

