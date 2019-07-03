package net.minecraft.client.world.color;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Set;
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
import net.minecraft.state.property.Property;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockBiomeView;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockColors {
    private final Id2ObjectBiMap<BlockColor> registry = new Id2ObjectBiMap<>(32);
    private final Map<Block, Set<Property<?>>> f_85804834 = Maps.newHashMap();

    public static BlockColors create() {
        BlockColors blockColors = new BlockColors();
        blockColors.register(
            (blockState, blockBiomeView, blockPos, i) -> blockBiomeView != null && blockPos != null
                ? BiomeColors.getGrassColor(blockBiomeView, blockState.get(DoublePlantBlock.HALF) == Half.UPPER ? blockPos.down() : blockPos)
                : -1,
            Blocks.LARGE_FERN,
            Blocks.TALL_GRASS
        );
        blockColors.m_29703367(DoublePlantBlock.HALF, Blocks.LARGE_FERN, Blocks.TALL_GRASS);
        blockColors.register(
            (blockState, blockBiomeView, blockPos, i) -> blockBiomeView != null && blockPos != null
                ? BiomeColors.getGrassColor(blockBiomeView, blockPos)
                : GrassColors.getColor(0.5, 1.0),
            Blocks.GRASS_BLOCK,
            Blocks.FERN,
            Blocks.GRASS,
            Blocks.POTTED_FERN
        );
        blockColors.register((blockState, blockBiomeView, blockPos, i) -> FoliageColors.getSpruceColor(), Blocks.SPRUCE_LEAVES);
        blockColors.register((blockState, blockBiomeView, blockPos, i) -> FoliageColors.getBirchColor(), Blocks.BIRCH_LEAVES);
        blockColors.register(
            (blockState, blockBiomeView, blockPos, i) -> blockBiomeView != null && blockPos != null
                ? BiomeColors.getFoliageColor(blockBiomeView, blockPos)
                : FoliageColors.getDefaultColor(),
            Blocks.OAK_LEAVES,
            Blocks.JUNGLE_LEAVES,
            Blocks.ACACIA_LEAVES,
            Blocks.DARK_OAK_LEAVES,
            Blocks.VINE
        );
        blockColors.register(
            (blockState, blockBiomeView, blockPos, i) -> blockBiomeView != null && blockPos != null ? BiomeColors.getWaterColor(blockBiomeView, blockPos) : -1,
            Blocks.WATER,
            Blocks.BUBBLE_COLUMN,
            Blocks.CAULDRON
        );
        blockColors.register(
            (blockState, blockBiomeView, blockPos, i) -> RedstoneWireBlock.getColorForPower(blockState.get(RedstoneWireBlock.POWER)), Blocks.REDSTONE_WIRE
        );
        blockColors.m_29703367(RedstoneWireBlock.POWER, Blocks.REDSTONE_WIRE);
        blockColors.register(
            (blockState, blockBiomeView, blockPos, i) -> blockBiomeView != null && blockPos != null ? BiomeColors.getGrassColor(blockBiomeView, blockPos) : -1,
            Blocks.REEDS
        );
        blockColors.register((blockState, blockBiomeView, blockPos, i) -> 14731036, Blocks.ATTACHED_MELON_STEM, Blocks.ATTACHED_PUMPKIN_STEM);
        blockColors.register((blockState, blockBiomeView, blockPos, i) -> {
            int j = blockState.get(StemBlock.AGE);
            int k = j * 32;
            int l = 255 - j * 8;
            int m = j * 4;
            return k << 16 | l << 8 | m;
        }, Blocks.MELON_STEM, Blocks.PUMPKIN_STEM);
        blockColors.m_29703367(StemBlock.AGE, Blocks.MELON_STEM, Blocks.PUMPKIN_STEM);
        blockColors.register((blockState, blockBiomeView, blockPos, i) -> blockBiomeView != null && blockPos != null ? 2129968 : 7455580, Blocks.LILY_PAD);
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

    public int get(BlockState blockState, @Nullable BlockBiomeView blockBiomeView, @Nullable BlockPos blockPos, int i) {
        BlockColor blockColor = this.registry.get(Registry.BLOCK.getId(blockState.getBlock()));
        return blockColor == null ? -1 : blockColor.getColor(blockState, blockBiomeView, blockPos, i);
    }

    public void register(BlockColor blockColor, Block... blocks) {
        for (Block block : blocks) {
            this.registry.put(blockColor, Registry.BLOCK.getId(block));
        }
    }

    private void m_87952272(Set<Property<?>> set, Block... blocks) {
        for (Block block : blocks) {
            this.f_85804834.put(block, set);
        }
    }

    private void m_29703367(Property<?> property, Block... blocks) {
        this.m_87952272(ImmutableSet.of(property), blocks);
    }

    public Set<Property<?>> m_98481845(Block block) {
        return this.f_85804834.getOrDefault(block, ImmutableSet.of());
    }
}

