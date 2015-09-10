package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ChorusPlantBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty DOWN = BooleanProperty.of("down");

    protected ChorusPlantBlock() {
        super(Material.PLANT);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false).set(UP, false).set(DOWN, false));
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block block = worldView.getBlockState(blockPos.down()).getBlock();
        Block block2 = worldView.getBlockState(blockPos.up()).getBlock();
        Block block3 = worldView.getBlockState(blockPos.north()).getBlock();
        Block block4 = worldView.getBlockState(blockPos.east()).getBlock();
        Block block5 = worldView.getBlockState(blockPos.south()).getBlock();
        Block block6 = worldView.getBlockState(blockPos.west()).getBlock();
        return blockState.set(DOWN, block == this || block == Blocks.CHORUS_FLOWER || block == Blocks.END_STONE)
            .set(UP, block2 == this || block2 == Blocks.CHORUS_FLOWER)
            .set(NORTH, block3 == this || block3 == Blocks.CHORUS_FLOWER)
            .set(EAST, block4 == this || block4 == Blocks.CHORUS_FLOWER)
            .set(SOUTH, block5 == this || block5 == Blocks.CHORUS_FLOWER)
            .set(WEST, block6 == this || block6 == Blocks.CHORUS_FLOWER);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos).resolveVirtualProperties(worldView, blockPos);
        float f = 0.1875F;
        float g = blockState.get(WEST) ? 0.0F : 0.1875F;
        float h = blockState.get(DOWN) ? 0.0F : 0.1875F;
        float i = blockState.get(NORTH) ? 0.0F : 0.1875F;
        float j = blockState.get(EAST) ? 1.0F : 0.8125F;
        float k = blockState.get(UP) ? 1.0F : 0.8125F;
        float l = blockState.get(SOUTH) ? 1.0F : 0.8125F;
        this.setShape(new Box(g, h, i, j, k, l));
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, Entity entity) {
        blockState = blockState.resolveVirtualProperties(world, blockPos);
        float f = 0.1875F;
        float g = 0.8125F;
        this.setShape(new Box(0.1875, 0.1875, 0.1875, 0.8125, 0.8125, 0.8125));
        super.addCollisions(blockState, world, blockPos, box, list, entity);
        if (blockState.get(WEST)) {
            this.setShape(new Box(0.0, 0.1875, 0.1875, 0.1875, 0.8125, 0.8125));
            super.addCollisions(blockState, world, blockPos, box, list, entity);
        }

        if (blockState.get(EAST)) {
            this.setShape(new Box(0.8125, 0.1875, 0.1875, 1.0, 0.8125, 0.8125));
            super.addCollisions(blockState, world, blockPos, box, list, entity);
        }

        if (blockState.get(UP)) {
            this.setShape(new Box(0.1875, 0.8125, 0.1875, 0.8125, 1.0, 0.8125));
            super.addCollisions(blockState, world, blockPos, box, list, entity);
        }

        if (blockState.get(DOWN)) {
            this.setShape(new Box(0.1875, 0.0, 0.1875, 0.8125, 0.1875, 0.8125));
            super.addCollisions(blockState, world, blockPos, box, list, entity);
        }

        if (blockState.get(NORTH)) {
            this.setShape(new Box(0.1875, 0.1875, 0.0, 0.8125, 0.8125, 0.1875));
            super.addCollisions(blockState, world, blockPos, box, list, entity);
        }

        if (blockState.get(SOUTH)) {
            this.setShape(new Box(0.1875, 0.1875, 0.8125, 0.8125, 0.8125, 1.0));
            super.addCollisions(blockState, world, blockPos, box, list, entity);
        }
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!this.canSurviveAt(world, blockPos)) {
            world.breakBlock(blockPos, true);
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.CHORUS_FRUIT;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return random.nextInt(2);
    }

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        return super.getCollisionShape(blockState, world, blockPos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(BlockState blockState, World world, BlockPos blockPos) {
        return super.getOutlineShape(blockState, world, blockPos);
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
        return super.canBePlaced(world, blockPos) ? this.canSurviveAt(world, blockPos) : false;
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!this.canSurviveAt(world, blockPos)) {
            world.scheduleTick(blockPos, this, 1);
        }
    }

    public boolean canSurviveAt(World world, BlockPos blockPos) {
        boolean bl = world.isAir(blockPos.up());
        boolean bl2 = world.isAir(blockPos.down());

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            Block block = world.getBlockState(blockPos2).getBlock();
            if (block == this) {
                if (!bl && !bl2) {
                    return false;
                }

                Block block2 = world.getBlockState(blockPos2.down()).getBlock();
                if (block2 == this || block2 == Blocks.END_STONE) {
                    return true;
                }
            }
        }

        Block block3 = world.getBlockState(blockPos.down()).getBlock();
        return block3 == this || block3 == Blocks.END_STONE;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        Block block = worldView.getBlockState(blockPos.offset(direction)).getBlock();
        return block != this && block != Blocks.CHORUS_FLOWER && (direction != Direction.DOWN || block != Blocks.END_STONE);
    }
}

