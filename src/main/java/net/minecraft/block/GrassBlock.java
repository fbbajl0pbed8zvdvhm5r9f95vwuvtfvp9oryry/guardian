package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2180;
import net.minecraft.class_2185;
import net.minecraft.class_2220;
import net.minecraft.block.material.Material;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.color.world.GrassColors;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.Item;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class GrassBlock extends Block implements Growable {
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected GrassBlock() {
        super(Material.GRASS);
        this.setDefaultState(this.stateManager.getDefaultState().with(SNOWY, false));
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        Block var4 = var2.getBlockState(var3.up()).getBlock();
        return var1.with(SNOWY, var4 == Blocks.SNOW || var4 == Blocks.SNOW_LAYER);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return GrassColors.getColor(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState var1) {
        return this.getColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        return BiomeColors.getGrassColor(var1, var2);
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if (var1.getLightLevelWithNeighbours(var2.up()) < 4 && var1.getBlockState(var2.up()).getBlock().getOpacity() > 2) {
                var1.setBlockState(var2, Blocks.DIRT.getDefaultState());
            } else {
                if (var1.getLightLevelWithNeighbours(var2.up()) >= 9) {
                    for (int var5 = 0; var5 < 4; var5++) {
                        BlockPos var6 = var2.add(var4.nextInt(3) - 1, var4.nextInt(5) - 3, var4.nextInt(3) - 1);
                        Block var7 = var1.getBlockState(var6.up()).getBlock();
                        BlockState var8 = var1.getBlockState(var6);
                        if (var8.getBlock() == Blocks.DIRT
                            && var8.get(DirtBlock.VARIANT) == class_2180.DIRT
                            && var1.getLightLevelWithNeighbours(var6.up()) >= 4
                            && var7.getOpacity() <= 2) {
                            var1.setBlockState(var6, Blocks.GRASS.getDefaultState());
                        }
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.getDefaultState().with(DirtBlock.VARIANT, class_2180.DIRT), var2, var3);
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        BlockPos var5 = var3.up();

        label38:
        for (int var6 = 0; var6 < 128; var6++) {
            BlockPos var7 = var5;

            for (int var8 = 0; var8 < var6 / 16; var8++) {
                var7 = var7.add(var2.nextInt(3) - 1, (var2.nextInt(3) - 1) * var2.nextInt(3) / 2, var2.nextInt(3) - 1);
                if (var1.getBlockState(var7.down()).getBlock() != Blocks.GRASS || var1.getBlockState(var7).getBlock().isFullCube()) {
                    continue label38;
                }
            }

            if (var1.getBlockState(var7).getBlock().material == Material.AIR) {
                if (var2.nextInt(8) == 0) {
                    class_2185 var11 = var1.getBiome(var7).method_8589(var2, var7);
                    FlowerBlock var9 = var11.method_8783().method_8789();
                    BlockState var10 = var9.getDefaultState().with(var9.getFlowerProperties(), var11);
                    if (var9.canPlantAt(var1, var7, var10)) {
                        var1.setBlockState(var7, var10, 3);
                    }
                } else {
                    BlockState var12 = Blocks.TALLGRASS.getDefaultState().with(TallPlantBlock.TYPE, class_2220.GRASS);
                    if (Blocks.TALLGRASS.canPlantAt(var1, var7, var12)) {
                        var1.setBlockState(var7, var12, 3);
                    }
                }
            }
        }
    }

    @Override
    public int getData(BlockState var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT_MIPPED;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, SNOWY);
    }
}

