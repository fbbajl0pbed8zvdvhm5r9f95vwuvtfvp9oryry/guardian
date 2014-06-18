package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class NetherWartBlock extends PlantBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("growth_stage0", "growth_stage1", "growth_stage2", "grown");
    protected static final IntegerProperty AGE = IntegerProperty.of("age", 0, 3);

    protected NetherWartBlock() {
        this.setTicksRandomly(true);
        float var1 = 0.5F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.setCreativeModeTab(null);
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.SOUL_SAND;
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2, BlockState var3) {
        return this.canBePlacedOn(var1.getBlock(var2.down()));
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        int var5 = (Integer)var3.get(AGE);
        if (var5 < 3 && var4.nextInt(10) == 0) {
            var3 = var3.set(AGE, var5 + 1);
            var1.setBlockState(var2, var3, 2);
        }

        super.tick(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient) {
            int var6 = 1;
            if ((Integer)var3.get(AGE) >= 3) {
                var6 = 2 + var1.random.nextInt(3);
                if (var5 > 0) {
                    var6 += var1.random.nextInt(var5 + 1);
                }
            }

            for (int var7 = 0; var7 < var6; var7++) {
                this.dropItem(var1, var2, new ItemStack(Items.NETHER_WART));
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(AGE, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.NETHER_WART;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }
}

