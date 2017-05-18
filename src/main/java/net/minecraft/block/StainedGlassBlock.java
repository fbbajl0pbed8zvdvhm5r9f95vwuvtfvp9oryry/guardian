package net.minecraft.block;

import java.util.Random;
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
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StainedGlassBlock extends TransparentBlock {
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.of("color", DyeColor.class);

    public StainedGlassBlock(Material material) {
        super(material, false);
        this.setDefaultState(this.stateDefinition.any().set(COLOR, DyeColor.WHITE));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(COLOR).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (DyeColor dyeColor : DyeColor.values()) {
            defaultedList.add(new ItemStack(this, 1, dyeColor.getId()));
        }
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return MapColor.of(blockState.get(COLOR));
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(COLOR, DyeColor.byId(i));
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

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(COLOR).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, COLOR);
    }
}

