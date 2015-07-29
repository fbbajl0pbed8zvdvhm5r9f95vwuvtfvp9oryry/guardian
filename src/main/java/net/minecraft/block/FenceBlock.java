package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.item.LeadItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");

    public FenceBlock(Material material) {
        this(material, material.getColor());
    }

    public FenceBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void addCollisions(World world, BlockPos blockPos, BlockState blockState, Box box, List<Box> list, Entity entity) {
        boolean bl = this.shouldConnectTo(world, blockPos.north());
        boolean bl2 = this.shouldConnectTo(world, blockPos.south());
        boolean bl3 = this.shouldConnectTo(world, blockPos.west());
        boolean bl4 = this.shouldConnectTo(world, blockPos.east());
        float f = 0.375F;
        float g = 0.625F;
        float h = 0.375F;
        float i = 0.625F;
        if (bl) {
            h = 0.0F;
        }

        if (bl2) {
            i = 1.0F;
        }

        if (bl || bl2) {
            this.setShape(f, 0.0F, h, g, 1.5F, i);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        }

        h = 0.375F;
        i = 0.625F;
        if (bl3) {
            f = 0.0F;
        }

        if (bl4) {
            g = 1.0F;
        }

        if (bl3 || bl4 || !bl && !bl2) {
            this.setShape(f, 0.0F, h, g, 1.5F, i);
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        }

        if (bl) {
            h = 0.0F;
        }

        if (bl2) {
            i = 1.0F;
        }

        this.setShape(f, 0.0F, h, g, 1.0F, i);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        boolean bl = this.shouldConnectTo(worldView, blockPos.north());
        boolean bl2 = this.shouldConnectTo(worldView, blockPos.south());
        boolean bl3 = this.shouldConnectTo(worldView, blockPos.west());
        boolean bl4 = this.shouldConnectTo(worldView, blockPos.east());
        float f = 0.375F;
        float g = 0.625F;
        float h = 0.375F;
        float i = 0.625F;
        if (bl) {
            h = 0.0F;
        }

        if (bl2) {
            i = 1.0F;
        }

        if (bl3) {
            f = 0.0F;
        }

        if (bl4) {
            g = 1.0F;
        }

        this.setShape(f, 0.0F, h, g, 1.0F, i);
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
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return false;
    }

    public boolean shouldConnectTo(WorldView worldView, BlockPos blockPos) {
        Block block = worldView.getBlockState(blockPos).getBlock();
        if (block == Blocks.BARRIER) {
            return false;
        } else if ((!(block instanceof FenceBlock) || block.material != this.material) && !(block instanceof FenceGateBlock)) {
            return block.material.isSolidBlocking() && block.isCube() ? block.material != Material.PUMPKIN : false;
        } else {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView worldView, BlockPos blockPos, Direction direction) {
        return true;
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        return world.isClient ? true : LeadItem.attachLead(playerEntity, world, blockPos);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.set(NORTH, this.shouldConnectTo(worldView, blockPos.north()))
            .set(EAST, this.shouldConnectTo(worldView, blockPos.east()))
            .set(SOUTH, this.shouldConnectTo(worldView, blockPos.south()))
            .set(WEST, this.shouldConnectTo(worldView, blockPos.west()));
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

