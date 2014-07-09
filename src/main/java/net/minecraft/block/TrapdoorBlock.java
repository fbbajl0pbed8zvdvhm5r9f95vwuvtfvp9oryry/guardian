package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TrapdoorBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty HALF = EnumProperty.of("half", TrapdoorBlock__Half.class);

    protected TrapdoorBlock(Material var1) {
        super(var1);
        float var2 = 0.5F;
        float var3 = 1.0F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var3, 0.5F + var2);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(FACING, Direction.NORTH).set(OPEN, false).set(HALF, TrapdoorBlock__Half.BOTTOM);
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
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return !(Boolean)var1.getBlockState(var2).get(OPEN);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2, var3);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(var1.getBlockState(var2));
    }

    @Override
    public void resetShape() {
        float var1 = 0.1875F;
        this.setShape(0.0F, 0.40625F, 0.0F, 1.0F, 0.59375F, 1.0F);
    }

    public void updateShape(BlockState var1) {
        if (var1.getBlock() == this) {
            boolean var2 = var1.get(HALF) == TrapdoorBlock__Half.TOP;
            Boolean var3 = (Boolean)var1.get(OPEN);
            Direction var4 = (Direction)var1.get(FACING);
            float var5 = 0.1875F;
            if (var2) {
                this.setShape(0.0F, 0.8125F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
                this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.1875F, 1.0F);
            }

            if (var3) {
                if (var4 == Direction.NORTH) {
                    this.setShape(0.0F, 0.0F, 0.8125F, 1.0F, 1.0F, 1.0F);
                }

                if (var4 == Direction.SOUTH) {
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.1875F);
                }

                if (var4 == Direction.WEST) {
                    this.setShape(0.8125F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }

                if (var4 == Direction.EAST) {
                    this.setShape(0.0F, 0.0F, 0.0F, 0.1875F, 1.0F, 1.0F);
                }
            }
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (this.material == Material.IRON) {
            return true;
        }

        var1.setBlockState(var2, var3.next(OPEN), 2);
        var1.doEvent(var4, 1003, var2, 0);
        return true;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            BlockPos var5 = var2.offset(((Direction)var3.get(FACING)).getOpposite());
            if (!canBePlacedOn(var1.getBlockState(var5).getBlock())) {
                var1.removeBlock(var2);
                this.dropItems(var1, var2, var3, 0);
            } else {
                boolean var6 = var1.hasNeighborSignal(var2);
                if (var6 || var4.isSignalSource()) {
                    boolean var7 = (Boolean)var3.get(OPEN);
                    if (var7 != var6) {
                        var1.setBlockState(var2, var3.set(OPEN, var6), 2);
                        var1.doEvent(null, 1003, var2, 0);
                    }
                }
            }
        }
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.updateShape(var1, var2);
        return super.rayTrace(var1, var2, var3, var4);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        BlockState var9 = this.defaultState();
        if (var3.getAxis().isHorizontal()) {
            var9 = var9.set(FACING, var3).set(OPEN, false);
            var9 = var9.set(HALF, var5 > 0.5F ? TrapdoorBlock__Half.TOP : TrapdoorBlock__Half.BOTTOM);
        }

        return var9;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return !var3.getAxis().isVertical() && canBePlacedOn(var1.getBlockState(var2.offset(var3.getOpposite())).getBlock());
    }

    public static boolean isOpen(int var0) {
        return (var0 & 4) != 0;
    }

    protected static Direction getFacing(int var0) {
        switch (var0 & 3) {
            case 0:
                return Direction.NORTH;
            case 1:
                return Direction.SOUTH;
            case 2:
                return Direction.WEST;
            case 3:
            default:
                return Direction.EAST;
        }
    }

    protected static int getMetadataClosed(Direction var0) {
        switch (var0) {
            case NORTH:
                return 0;
            case SOUTH:
                return 1;
            case WEST:
                return 2;
            case EAST:
            default:
                return 3;
        }
    }

    private static boolean canBePlacedOn(Block var0) {
        return var0.material.isSolidBlocking() && var0.isCube() || var0 == Blocks.GLOWSTONE || var0 instanceof SlabBlock || var0 instanceof StairsBlock;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState()
            .set(FACING, getFacing(var1))
            .set(OPEN, isOpen(var1))
            .set(HALF, (var1 & 8) == 0 ? TrapdoorBlock__Half.BOTTOM : TrapdoorBlock__Half.TOP);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= getMetadataClosed((Direction)var1.get(FACING));
        if ((Boolean)var1.get(OPEN)) {
            var2 |= 4;
        }

        if (var1.get(HALF) == TrapdoorBlock__Half.TOP) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, HALF);
    }
}

