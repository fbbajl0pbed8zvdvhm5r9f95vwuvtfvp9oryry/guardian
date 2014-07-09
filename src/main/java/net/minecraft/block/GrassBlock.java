package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class GrassBlock extends Block implements Fertilizable {
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected GrassBlock() {
        super(Material.GRASS);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(SNOWY, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        Block var4 = var2.getBlockState(var3.up()).getBlock();
        return var1.set(SNOWY, var4 == Blocks.SNOW || var4 == Blocks.SNOW_LAYER);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        double var1 = 0.5;
        double var3 = 1.0;
        return GrassColors.getColor(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        return this.getColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;

        for (int var7 = -1; var7 <= 1; var7++) {
            for (int var8 = -1; var8 <= 1; var8++) {
                int var9 = var1.getBiome(var2.add(var8, 0, var7)).getGrassColor(var2.add(var8, 0, var7));
                var4 += (var9 & 0xFF0000) >> 16;
                var5 += (var9 & 0xFF00) >> 8;
                var6 += var9 & 0xFF;
            }
        }

        return (var4 / 9 & 0xFF) << 16 | (var5 / 9 & 0xFF) << 8 | var6 / 9 & 0xFF;
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if (var1.getRawBrightness(var2.up()) < 4 && var1.getBlockState(var2.up()).getBlock().getOpacity() > 2) {
                var1.setBlock(var2, Blocks.DIRT);
            } else if (var1.getRawBrightness(var2.up()) >= 9) {
                for (int var5 = 0; var5 < 4; var5++) {
                    BlockPos var6 = var2.add(var4.nextInt(3) - 1, var4.nextInt(5) - 3, var4.nextInt(3) - 1);
                    Block var7 = var1.getBlockState(var6.up()).getBlock();
                    BlockState var8 = var1.getBlockState(var6);
                    if (var8.getBlock() == Blocks.DIRT
                        && var8.get(DirtBlock.VARIANT) == DirtBlock__Variant.DIRT
                        && var1.getRawBrightness(var6.up()) >= 4
                        && var7.getOpacity() <= 2) {
                        var1.setBlock(var6, Blocks.GRASS);
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock__Variant.DIRT), var2, var3);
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
        label37:
        for (int var5 = 0; var5 < 128; var5++) {
            BlockPos var6 = var3.up();

            for (int var7 = 0; var7 < var5 / 16; var7++) {
                var6 = var6.add(var2.nextInt(3) - 1, (var2.nextInt(3) - 1) * var2.nextInt(3) / 2, var2.nextInt(3) - 1);
                if (var1.getBlockState(var6.down()).getBlock() != Blocks.GRASS || var1.getBlockState(var6).getBlock().isSolid()) {
                    continue label37;
                }
            }

            if (var1.getBlockState(var6).getBlock().material == Material.AIR) {
                if (var2.nextInt(8) != 0) {
                    BlockState var10 = Blocks.TALLGRASS.defaultState().set(TallPlantBlock.TYPE, TallPlantBlock__Type.GRASS);
                    if (Blocks.TALLGRASS.canSurvive(var1, var6, var10)) {
                        var1.setBlockState(var6, var10, 3);
                    }
                } else {
                    FlowerBlock__Type var11 = var1.getBiome(var6).getRandomFlower(var2, var6);
                    FlowerBlock var8 = var11.getGroup().getBlock();
                    BlockState var9 = var8.defaultState().set(var8.getTypeProperty(), var11);
                    if (var8.canSurvive(var1, var6, var9)) {
                        var1.setBlockState(var6, var9, 3);
                    }
                }
            }
        }
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SNOWY);
    }
}

