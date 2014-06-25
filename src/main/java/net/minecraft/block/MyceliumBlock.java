package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MyceliumBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("normal", "snowed");
    private static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected MyceliumBlock() {
        super(Material.GRASS);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants(String var1) {
        return MODEL_VARIANTS;
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if (var1.getRawBrightness(var2.up()) < 4 && var1.getBlock(var2.up()).getOpacity() > 2) {
                var1.setBlock(var2, Blocks.DIRT);
            } else if (var1.getRawBrightness(var2.up()) >= 9) {
                for (int var5 = 0; var5 < 4; var5++) {
                    BlockPos var6 = var2.add(var4.nextInt(3) - 1, var4.nextInt(5) - 3, var4.nextInt(3) - 1);
                    Block var7 = var1.getBlock(var6.up());
                    if (var1.getBlock(var6) == Blocks.DIRT
                        && var1.getBlockMetadata(var6) == 0
                        && var1.getRawBrightness(var6.up()) >= 4
                        && var7.getOpacity() <= 2) {
                        var1.setBlock(var6, this);
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock__Variant.DIRT), var2, var3);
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
    public int getMetadataFromState(BlockState var1) {
        return 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SNOWY);
    }
}

