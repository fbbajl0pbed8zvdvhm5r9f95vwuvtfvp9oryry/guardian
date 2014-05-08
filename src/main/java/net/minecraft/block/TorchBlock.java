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
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TorchBlock extends Block {
    protected static final DirectionProperty FACING = DirectionProperty.of("facing", new TorchBlock__13746752());

    protected TorchBlock() {
        super(Material.DECORATION);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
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
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return Lists.newArrayList("standing", "wall_n", "wall_s", "wall_e", "wall_w");
    }

    private boolean canSitOnTop(World var1, BlockPos var2) {
        if (World.hasSolidTop(var1, var2)) {
            return true;
        }

        Block var3 = var1.getBlock(var2);
        return var3 == Blocks.FENCE
            || var3 == Blocks.NETHER_BRICK_FENCE
            || var3 == Blocks.GLASS
            || var3 == Blocks.COBBLESTONE_WALL
            || var3 == Blocks.STAINED_GLASS;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        for (Direction var4 : FACING.values()) {
            if (var4.getAxis().isHorizontal() && var1.isSolidBlockingCube(var2.offset(var4.getOpposite()), true)) {
                return true;
            }

            if (var4.getAxis().isVertical() && this.canSitOnTop(var1, var2.offset(var4.getOpposite()))) {
                return true;
            }
        }

        return false;
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        if (var3.getAxis().isHorizontal() && var1.isSolidBlockingCube(var2.offset(var3.getOpposite()), true)) {
            return getMetadata(var3);
        } else {
            return var3 == Direction.UP && this.canSitOnTop(var1, var2.offset(var3.getOpposite())) ? getMetadata(var3) : var7;
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        super.tick(var1, var2, var3);
        if (var1.getBlockMetadata(var2) == 0) {
            this.onAdded(var1, var2);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        if (var1.getBlockMetadata(var2) == 0) {
            for (Direction var4 : FACING.values()) {
                Direction var5 = var4.getOpposite();
                if (var1.isSolidBlockingCube(var2.offset(var5), true) || var4.getAxis().isVertical() && this.canSitOnTop(var1, var2.offset(var5))) {
                    var1.setBlockMetadata(var2, getMetadata(var4), 2);
                    break;
                }
            }
        }

        this.canSurviveOrBreak(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        this.tryBreak(var1, var2, var3);
    }

    protected boolean tryBreak(World var1, BlockPos var2, Block var3) {
        if (!this.canSurviveOrBreak(var1, var2)) {
            return true;
        }

        Direction var4 = getFacing(var1.getBlockMetadata(var2));
        boolean var5 = false;
        if (var4.getAxis().isHorizontal() && !var1.isSolidBlockingCube(var2.offset(var4.getOpposite()), true)) {
            var5 = true;
        } else if (var4.getAxis().isVertical() && !this.canSitOnTop(var1, var2.offset(var4.getOpposite()))) {
            var5 = true;
        }

        if (var5) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
            return true;
        } else {
            return false;
        }
    }

    protected boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canBePlaced(var1, var2)) {
            if (var1.getBlock(var2) == this) {
                this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
                var1.removeBlock(var2);
            }

            return false;
        } else {
            return true;
        }
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        Direction var5 = getFacing(var1.getBlockMetadata(var2) & 7);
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
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        Direction var4 = getFacing(var1.getBlockMetadata(var2));
        double var5 = var2.getX() + 0.5F;
        double var7 = var2.getY() + 0.7F;
        double var9 = var2.getZ() + 0.5F;
        double var11 = 0.22F;
        double var13 = 0.27F;
        if (var4.getAxis().isHorizontal()) {
            Direction var15 = var4.getOpposite();
            var1.addParticle(ParticleType.SMOKE_NORMAL, var5 + var13 * var15.getOffsetX(), var7 + var11, var9 + var13 * var15.getOffsetZ(), 0.0, 0.0, 0.0);
            var1.addParticle(ParticleType.FLAME, var5 + var13 * var15.getOffsetX(), var7 + var11, var9 + var13 * var15.getOffsetZ(), 0.0, 0.0, 0.0);
        } else {
            var1.addParticle(ParticleType.SMOKE_NORMAL, var5, var7, var9, 0.0, 0.0, 0.0);
            var1.addParticle(ParticleType.FLAME, var5, var7, var9, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacing(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        byte var2 = 0;
        return var2 | getMetadata((Direction)var1.get(FACING));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    protected static Direction getFacing(int var0) {
        switch (var0) {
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

    protected static int getMetadata(Direction var0) {
        switch (var0) {
            case NORTH:
                return 4;
            case SOUTH:
                return 3;
            case WEST:
                return 2;
            case EAST:
                return 1;
            case DOWN:
            case UP:
            default:
                return 5;
        }
    }
}

