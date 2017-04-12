package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CactusBlock extends Block {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 15);
    protected static final Box COLLISION_SHAPE = new Box(0.0625, 0.0, 0.0625, 0.9375, 0.9375, 0.9375);
    protected static final Box OUTLINE_SHAPE = new Box(0.0625, 0.0, 0.0625, 0.9375, 1.0, 0.9375);

    protected CactusBlock() {
        super(Material.CACTUS);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        BlockPos blockPos2 = blockPos.up();
        if (world.isAir(blockPos2)) {
            int i = 1;

            while (world.getBlockState(blockPos.down(i)).getBlock() == this) {
                i++;
            }

            if (i < 3) {
                int j = blockState.get(AGE);
                if (j == 15) {
                    world.setBlockState(blockPos2, this.defaultState());
                    BlockState blockState2 = blockState.set(AGE, 0);
                    world.setBlockState(blockPos, blockState2, 4);
                    blockState2.neighborChanged(world, blockPos2, this, blockPos);
                } else {
                    world.setBlockState(blockPos, blockState.set(AGE, j + 1), 4);
                }
            }
        }
    }

    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return COLLISION_SHAPE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(BlockState blockState, World world, BlockPos blockPos) {
        return OUTLINE_SHAPE.move(blockPos);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return super.canBePlaced(world, blockPos) ? this.canSurvive(world, blockPos) : false;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!this.canSurvive(world, blockPos)) {
            world.breakBlock(blockPos, true);
        }
    }

    public boolean canSurvive(World world, BlockPos blockPos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Material material = world.getBlockState(blockPos.offset(direction)).getMaterial();
            if (material.isSolid() || material == Material.LAVA) {
                return false;
            }
        }

        Block block = world.getBlockState(blockPos.down()).getBlock();
        return block == Blocks.CACTUS || block == Blocks.SAND && !world.getBlockState(blockPos.up()).getMaterial().isLiquid();
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        entity.takeDamage(DamageSource.CACTUS, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(AGE, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

