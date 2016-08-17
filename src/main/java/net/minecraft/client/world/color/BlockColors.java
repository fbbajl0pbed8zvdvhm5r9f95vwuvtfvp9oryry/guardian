package net.minecraft.client.world.color;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class BlockColors {
    private final Id2ObjectBiMap<BlockColor> registry = new Id2ObjectBiMap<>(32);

    public static BlockColors create() {
        final BlockColors blockColors = new BlockColors();
        blockColors.register(
            new BlockColor() {
                @Override
                public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                    DoublePlantBlock.Variant variant = blockState.get(DoublePlantBlock.VARIANT);
                    return worldView != null && blockPos != null && (variant == DoublePlantBlock.Variant.GRASS || variant == DoublePlantBlock.Variant.FERN)
                        ? BiomeColors.getGrassColor(
                            worldView, blockState.get(DoublePlantBlock.HALF) == DoublePlantBlock.Half.UPPER ? blockPos.down() : blockPos
                        )
                        : -1;
                }
            },
            Blocks.DOUBLE_PLANT
        );
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                if (worldView != null && blockPos != null) {
                    BlockEntity blockEntity = worldView.getBlockEntity(blockPos);
                    if (blockEntity instanceof FlowerPotBlockEntity) {
                        Item item = ((FlowerPotBlockEntity)blockEntity).getPlant();
                        if (item instanceof BlockItem) {
                            BlockState blockState2 = Block.byItem(item).defaultState();
                            return blockColors.get(blockState2, worldView, blockPos, i);
                        }
                    }

                    return -1;
                } else {
                    return -1;
                }
            }
        }, Blocks.FLOWER_POT);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                return worldView != null && blockPos != null ? BiomeColors.getGrassColor(worldView, blockPos) : GrassColors.getColor(0.5, 1.0);
            }
        }, Blocks.GRASS);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                PlanksBlock.Variant variant = blockState.get(LeavesBlock.VARIANT);
                if (variant == PlanksBlock.Variant.SPRUCE) {
                    return FoliageColors.getSpruceColor();
                } else if (variant == PlanksBlock.Variant.BIRCH) {
                    return FoliageColors.getBirchColor();
                } else {
                    return worldView != null && blockPos != null ? BiomeColors.getFoliageColor(worldView, blockPos) : FoliageColors.getDefaultColor();
                }
            }
        }, Blocks.LEAVES);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                return worldView != null && blockPos != null ? BiomeColors.getFoliageColor(worldView, blockPos) : FoliageColors.getDefaultColor();
            }
        }, Blocks.LEAVES2);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                return worldView != null && blockPos != null ? BiomeColors.getWaterFogColor(worldView, blockPos) : -1;
            }
        }, Blocks.WATER, Blocks.FLOWING_WATER);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                return RedstoneWireBlock.getColorForPower(blockState.get(RedstoneWireBlock.POWER));
            }
        }, Blocks.REDSTONE_WIRE);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                return worldView != null && blockPos != null ? BiomeColors.getGrassColor(worldView, blockPos) : -1;
            }
        }, Blocks.REEDS);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                int j = blockState.get(StemBlock.AGE);
                int k = j * 32;
                int l = 255 - j * 8;
                int m = j * 4;
                return k << 16 | l << 8 | m;
            }
        }, Blocks.MELON_STEM, Blocks.PUMPKIN_STEM);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                if (worldView != null && blockPos != null) {
                    return BiomeColors.getGrassColor(worldView, blockPos);
                } else {
                    return blockState.get(TallPlantBlock.TYPE) == TallPlantBlock.Type.DEAD_BUSH ? 16777215 : GrassColors.getColor(0.5, 1.0);
                }
            }
        }, Blocks.TALLGRASS);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                return worldView != null && blockPos != null ? BiomeColors.getFoliageColor(worldView, blockPos) : FoliageColors.getDefaultColor();
            }
        }, Blocks.VINE);
        blockColors.register(new BlockColor() {
            @Override
            public int getColor(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
                return worldView != null && blockPos != null ? 2129968 : 7455580;
            }
        }, Blocks.LILY_PAD);
        return blockColors;
    }

    public int get(BlockState blockState) {
        BlockColor blockColor = this.registry.get(Block.getId(blockState.getBlock()));
        if (blockColor != null) {
            return blockColor.getColor(blockState, null, null, 0);
        }

        MapColor mapColor = blockState.getMapColor();
        return mapColor != null ? mapColor.color : -1;
    }

    public int get(BlockState blockState, @Nullable WorldView worldView, @Nullable BlockPos blockPos, int i) {
        BlockColor blockColor = this.registry.get(Block.getId(blockState.getBlock()));
        return blockColor == null ? -1 : blockColor.getColor(blockState, worldView, blockPos, i);
    }

    public void register(BlockColor blockColor, Block... blocks) {
        for (Block block : blocks) {
            this.registry.put(blockColor, Block.getId(block));
        }
    }
}

