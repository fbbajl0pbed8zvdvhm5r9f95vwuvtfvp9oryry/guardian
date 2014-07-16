package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class TorchBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new TorchBlock__13746752());

    protected TorchBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.UP));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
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

    private boolean canSitOnTop(World var1, BlockPos var2) {
        if (World.hasSolidTop(var1, var2)) {
            return true;
        }

        Block var3 = var1.getBlockState(var2).getBlock();
        return var3 == Blocks.FENCE
            || var3 == Blocks.NETHER_BRICK_FENCE
            || var3 == Blocks.GLASS
            || var3 == Blocks.COBBLESTONE_WALL
            || var3 == Blocks.STAINED_GLASS;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        for (Direction var4 : FACING.values()) {
            Direction var5 = var4.getOpposite();
            if (var4.getAxis().isHorizontal() && var1.isSolidBlockingCube(var2.offset(var5), true)) {
                return true;
            }

            if (var4.getAxis().isVertical() && this.canSitOnTop(var1, var2.offset(var5))) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        if ((!var3.getAxis().isHorizontal() || !var1.isSolidBlockingCube(var2.offset(var3.getOpposite()), true))
            && (var3 != Direction.UP || !this.canSitOnTop(var1, var2.offset(var3.getOpposite())))) {
            if (var3 == Direction.DOWN) {
                for (Direction var10 : Direction__Plane.HORIZONTAL) {
                    if (var1.isSolidBlockingCube(var2.offset(var10.getOpposite()), true)) {
                        return this.defaultState().set(FACING, var10);
                    }
                }
            }

            return this.defaultState();
        } else {
            return this.defaultState().set(FACING, var3);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        this.canSurviveOrBreak(var1, var2, var3);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.tryBreak(var1, var2, var3);
    }

    protected boolean tryBreak(World var1, BlockPos var2, BlockState var3) {
        if (!this.canSurviveOrBreak(var1, var2, var3)) {
            return true;
        }

        Direction var4 = (Direction)var3.get(FACING);
        Direction__Axis var5 = var4.getAxis();
        Direction var6 = var4.getOpposite();
        boolean var7 = false;
        if (var5.isHorizontal() && !var1.isSolidBlockingCube(var2.offset(var6), true)) {
            var7 = true;
        } else if (var5.isVertical() && !this.canSitOnTop(var1, var2.offset(var6))) {
            var7 = true;
        }

        if (var7) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
            return true;
        } else {
            return false;
        }
    }

    protected boolean canSurviveOrBreak(World var1, BlockPos var2, BlockState var3) {
        if (this.canBePlaced(var1, var2)) {
            return true;
        }

        if (var1.getBlockState(var2).getBlock() == this) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }

        return false;
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        Direction var5 = (Direction)var1.getBlockState(var2).get(FACING);
        float var6 = 0.15F;
        if (var5 == Direction.EAST) {
            this.setShape(0.0F, 0.2F, 0.5F - var6, var6 * 2.0F, 0.8F, 0.5F + var6);
        } else if (var5 == Direction.WEST) {
            this.setShape(1.0F - var6 * 2.0F, 0.2F, 0.5F - var6, 1.0F, 0.8F, 0.5F + var6);
        } else if (var5 == Direction.SOUTH) {
            this.setShape(0.5F - var6, 0.2F, 0.0F, 0.5F + var6, 0.8F, var6 * 2.0F);
        } else if (var5 == Direction.NORTH) {
            this.setShape(0.5F - var6, 0.2F, 1.0F - var6 * 2.0F, 0.5F + var6, 0.8F, 1.0F);
        } else {
            var6 = 0.1F;
            this.setShape(0.5F - var6, 0.0F, 0.5F - var6, 0.5F + var6, 0.6F, 0.5F + var6);
        }

        return super.rayTrace(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        Direction var5 = (Direction)var3.get(FACING);
        double var6 = var2.getX() + 0.5F;
        double var8 = var2.getY() + 0.7F;
        double var10 = var2.getZ() + 0.5F;
        double var12 = 0.22F;
        double var14 = 0.27F;
        if (var5.getAxis().isHorizontal()) {
            Direction var16 = var5.getOpposite();
            var1.addParticle(ParticleType.SMOKE_NORMAL, var6 + var14 * var16.getOffsetX(), var8 + var12, var10 + var14 * var16.getOffsetZ(), 0.0, 0.0, 0.0);
            var1.addParticle(ParticleType.FLAME, var6 + var14 * var16.getOffsetX(), var8 + var12, var10 + var14 * var16.getOffsetZ(), 0.0, 0.0, 0.0);
        } else {
            var1.addParticle(ParticleType.SMOKE_NORMAL, var6, var8, var10, 0.0, 0.0, 0.0);
            var1.addParticle(ParticleType.FLAME, var6, var8, var10, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        BlockState var2 = this.defaultState();
        switch (var1) {
            case 1:
                var2 = var2.set(FACING, Direction.EAST);
                break;
            case 2:
                var2 = var2.set(FACING, Direction.WEST);
                break;
            case 3:
                var2 = var2.set(FACING, Direction.SOUTH);
                break;
            case 4:
                var2 = var2.set(FACING, Direction.NORTH);
                break;
            case 5:
            default:
                var2 = var2.set(FACING, Direction.UP);
        }

        return var2;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        switch ((Direction)var1.get(FACING)) {
            case EAST:
                var2 |= 1;
                break;
            case WEST:
                var2 |= 2;
                break;
            case SOUTH:
                var2 |= 3;
                break;
            case NORTH:
                var2 |= 4;
                break;
            case DOWN:
            case UP:
            default:
                var2 |= 5;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

