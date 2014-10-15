package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MyceliumBlock extends Block {
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected MyceliumBlock() {
        super(Material.GRASS, MapColor.PURPLE);
        this.setDefaultState(this.stateDefinition.any().set(SNOWY, false));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        Block var4 = var2.getBlockState(var3.up()).getBlock();
        return var1.set(SNOWY, var4 == Blocks.SNOW || var4 == Blocks.SNOW_LAYER);
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if (var1.getRawBrightness(var2.up()) < 4 && var1.getBlockState(var2.up()).getBlock().getOpacity() > 2) {
                var1.setBlockState(var2, Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock__Variant.DIRT));
            } else {
                if (var1.getRawBrightness(var2.up()) >= 9) {
                    for (int var5 = 0; var5 < 4; var5++) {
                        BlockPos var6 = var2.add(var4.nextInt(3) - 1, var4.nextInt(5) - 3, var4.nextInt(3) - 1);
                        BlockState var7 = var1.getBlockState(var6);
                        Block var8 = var1.getBlockState(var6.up()).getBlock();
                        if (var7.getBlock() == Blocks.DIRT
                            && var7.get(DirtBlock.VARIANT) == DirtBlock__Variant.DIRT
                            && var1.getRawBrightness(var6.up()) >= 4
                            && var8.getOpacity() <= 2) {
                            var1.setBlockState(var6, this.defaultState());
                        }
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        super.randomDisplayTick(var1, var2, var3, var4);
        if (var4.nextInt(10) == 0) {
            var1.addParticle(ParticleType.TOWN_AURA, var2.getX() + var4.nextFloat(), var2.getY() + 1.1F, var2.getZ() + var4.nextFloat(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock__Variant.DIRT), var2, var3);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SNOWY);
    }
}

