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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PaneBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    private final boolean hasDrops;

    protected PaneBlock(Material material, boolean bl) {
        super(material);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
        this.hasDrops = bl;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.set(NORTH, this.shouldConnectTo(worldView.getBlockState(blockPos.north()).getBlock()))
            .set(SOUTH, this.shouldConnectTo(worldView.getBlockState(blockPos.south()).getBlock()))
            .set(WEST, this.shouldConnectTo(worldView.getBlockState(blockPos.west()).getBlock()))
            .set(EAST, this.shouldConnectTo(worldView.getBlockState(blockPos.east()).getBlock()));
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return !this.hasDrops ? null : super.getDropItem(blockState, random, i);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView worldView, BlockPos blockPos, Direction direction) {
        return worldView.getBlockState(blockPos).getBlock() == this ? false : super.shouldRenderFace(worldView, blockPos, direction);
    }

    @Override
    public void addCollisions(World world, BlockPos blockPos, BlockState blockState, Box box, List<Box> list, Entity entity) {
        boolean bl = this.shouldConnectTo(world.getBlockState(blockPos.north()).getBlock());
        boolean bl2 = this.shouldConnectTo(world.getBlockState(blockPos.south()).getBlock());
        boolean bl3 = this.shouldConnectTo(world.getBlockState(blockPos.west()).getBlock());
        boolean bl4 = this.shouldConnectTo(world.getBlockState(blockPos.east()).getBlock());
        if (bl3 && bl4) {
            this.setShape(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        } else if (!bl3 && !bl4 && !bl && !bl2) {
            this.setShape(0.4375F, 0.4375F, 0.4375F, 0.5625F, 0.5625F, 0.5625F);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        } else if (bl3) {
            this.setShape(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        } else if (bl4) {
            this.setShape(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        }

        if (bl && bl2) {
            this.setShape(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        } else if (!bl3 && !bl4 && !bl && !bl2) {
            this.setShape(0.4375F, 0.0F, 0.4375F, 0.5625F, 1.0F, 0.5625F);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        } else if (bl) {
            this.setShape(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        } else if (bl2) {
            this.setShape(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        }
    }

    @Override
    public void resetShape() {
        this.setShape(0.4375F, 0.4375F, 0.0F, 0.5625F, 1.0F, 0.5625F);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        float f = 0.4375F;
        float g = 0.5625F;
        float h = 0.4375F;
        float i = 0.5625F;
        boolean bl = this.shouldConnectTo(worldView.getBlockState(blockPos.north()).getBlock());
        boolean bl2 = this.shouldConnectTo(worldView.getBlockState(blockPos.south()).getBlock());
        boolean bl3 = this.shouldConnectTo(worldView.getBlockState(blockPos.west()).getBlock());
        boolean bl4 = this.shouldConnectTo(worldView.getBlockState(blockPos.east()).getBlock());
        if (bl3 && bl4) {
            f = 0.0F;
            g = 1.0F;
        } else if (bl3) {
            f = 0.0F;
        } else if (bl4) {
            g = 1.0F;
        }

        if (bl && bl2) {
            h = 0.0F;
            i = 1.0F;
        } else if (bl) {
            h = 0.0F;
        } else if (bl2) {
            i = 1.0F;
        }

        this.setShape(f, 0.0F, h, g, 1.0F, i);
    }

    public final boolean shouldConnectTo(Block block) {
        return block.isOpaque()
            || block == this
            || block == Blocks.GLASS
            || block == Blocks.STAINED_GLASS
            || block == Blocks.STAINED_GLASS_PANE
            || block instanceof PaneBlock;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (rotation) {
            case CLOCKWISE_180:
                return blockState.set(NORTH, blockState.get(SOUTH))
                    .set(EAST, blockState.get(WEST))
                    .set(SOUTH, blockState.get(NORTH))
                    .set(WEST, blockState.get(EAST));
            case COUNTERCLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(EAST))
                    .set(EAST, blockState.get(SOUTH))
                    .set(SOUTH, blockState.get(WEST))
                    .set(WEST, blockState.get(NORTH));
            case CLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(WEST))
                    .set(EAST, blockState.get(NORTH))
                    .set(SOUTH, blockState.get(EAST))
                    .set(WEST, blockState.get(SOUTH));
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (mirror) {
            case LEFT_RIGHT:
                return blockState.set(NORTH, blockState.get(SOUTH)).set(SOUTH, blockState.get(NORTH));
            case FRONT_BACK:
                return blockState.set(EAST, blockState.get(WEST)).set(WEST, blockState.get(EAST));
            default:
                return super.mirror(blockState, mirror);
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH);
    }
}

