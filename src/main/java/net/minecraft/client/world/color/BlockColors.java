package net.minecraft.client.world.color;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Half;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class BlockColors {
    private final Id2ObjectBiMap<BlockColor> registry = new Id2ObjectBiMap<>(32);

    public static BlockColors create() {
        BlockColors blockColors = new BlockColors();
        blockColors.register(
            (blockState, worldView, blockPos, i) -> worldView != null && blockPos != null
                ? BiomeColors.getGrassColor(worldView, blockState.get(DoublePlantBlock.HALF) == Half.UPPER ? blockPos.down() : blockPos)
                : -1,
            Blocks.LARGE_FERN,
            Blocks.TALL_GRASS
        );
        blockColors.register(
            (blockState, worldView, blockPos, i) -> worldView != null && blockPos != null
                ? BiomeColors.getGrassColor(worldView, blockPos)
                : GrassColors.getColor(0.5, 1.0),
            Blocks.GRASS_BLOCK,
            Blocks.FERN,
            Blocks.GRASS,
            Blocks.POTTED_FERN
        );
        blockColors.register((blockState, worldView, blockPos, i) -> FoliageColors.getSpruceColor(), Blocks.SPRUCE_LEAVES);
        blockColors.register((blockState, worldView, blockPos, i) -> FoliageColors.getBirchColor(), Blocks.BIRCH_LEAVES);
        blockColors.register(
            (blockState, worldView, blockPos, i) -> worldView != null && blockPos != null
                ? BiomeColors.getFoliageColor(worldView, blockPos)
                : FoliageColors.getDefaultColor(),
            Blocks.OAK_LEAVES,
            Blocks.JUNGLE_LEAVES,
            Blocks.ACACIA_LEAVES,
            Blocks.DARK_OAK_LEAVES,
            Blocks.VINE
        );
        blockColors.register(
            (blockState, worldView, blockPos, i) -> worldView != null && blockPos != null ? BiomeColors.getWaterColor(worldView, blockPos) : -1,
            Blocks.WATER,
            Blocks.BUBBLE_COLUMN,
            Blocks.CAULDRON
        );
        blockColors.register(
            (blockState, worldView, blockPos, i) -> RedstoneWireBlock.getColorForPower(blockState.get(RedstoneWireBlock.POWER)), Blocks.REDSTONE_WIRE
        );
        blockColors.register(
            (blockState, worldView, blockPos, i) -> worldView != null && blockPos != null ? BiomeColors.getGrassColor(worldView, blockPos) : -1, Blocks.REEDS
        );
        blockColors.register((blockState, worldView, blockPos, i) -> 14731036, Blocks.ATTACHED_MELON_STEM, Blocks.ATTACHED_PUMPKIN_STEM);
        blockColors.register((blockState, worldView, blockPos, i) -> {
            int j = blockState.get(StemBlock.AGE);
            int k = j * 32;
            int l = 255 - j * 8;
            int m = j * 4;
            return k << 16 | l << 8 | m;
        }, Blocks.MELON_STEM, Blocks.PUMPKIN_STEM);
        blockColors.register((blockState, worldView, blockPos, i) -> worldView != null && blockPos != null ? 2129968 : 7455580, Blocks.LILY_PAD);
        return blockColors;
    }

    public int get(BlockState blockState, World world, BlockPos blockPos) {
        BlockColor blockColor = this.registry.get(Registry.BLOCK.getId(blockState.getBlock()));
        if (blockColor != null) {
            return blockColor.getColor(blockState, null, null, 0);
        }

        MapColor mapColor = blockState.getMapColor(world, blockPos);
        return mapColor != null ? mapColor.color : -1;
    }

    public int get(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
        BlockColor blockColor = this.registry.get(Registry.BLOCK.getId(blockState.getBlock()));
        return blockColor == null ? -1 : blockColor.getColor(blockState, worldView, blockPos, i);
    }

    public void register(BlockColor blockColor, Block... blocks) {
        for (Block block : blocks) {
            this.registry.put(blockColor, Registry.BLOCK.getId(block));
        }
    }
}

