package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StainedGlassPaneBlock extends PaneBlock {
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.of("color", DyeColor.class);

    public StainedGlassPaneBlock() {
        super(Material.GLASS, false);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false).set(COLOR, DyeColor.WHITE));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(COLOR).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (int i = 0; i < DyeColor.values().length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return blockState.get(COLOR).getMapColor();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(COLOR, DyeColor.byId(i));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(COLOR).getId();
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
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH, COLOR);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            BeaconBlock.updateBeam(world, blockPos);
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            BeaconBlock.updateBeam(world, blockPos);
        }
    }
}

