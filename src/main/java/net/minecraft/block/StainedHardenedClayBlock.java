package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class StainedHardenedClayBlock extends ColoredBlock {
    private static final MapColor[] COLORS = new MapColor[]{
        MapColor.WHITE_TERRACOTTA,
        MapColor.ORANGE_TERRACOTTA,
        MapColor.MAGENTA_TERRACOTTA,
        MapColor.LIGHT_BLUE_TERRACOTTA,
        MapColor.YELLOW_TERRACOTTA,
        MapColor.LIME_TERRACOTTA,
        MapColor.PINK_TERRACOTTA,
        MapColor.GRAY_TERRACOTTA,
        MapColor.LIGHT_GRAY_TERRACOTTA,
        MapColor.CYAN_TERRACOTTA,
        MapColor.PURPLE_TERRACOTTA,
        MapColor.BLUE_TERRACOTTA,
        MapColor.BROWN_TERRACOTTA,
        MapColor.GREEN_TERRACOTTA,
        MapColor.RED_TERRACOTTA,
        MapColor.BLACK_TERRACOTTA
    };

    public StainedHardenedClayBlock() {
        super(Material.STONE);
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return COLORS[blockState.get(COLOR).getId()];
    }
}

