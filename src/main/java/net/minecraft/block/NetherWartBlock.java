package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class NetherWartBlock extends PlantBlock {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 3);

    protected NetherWartBlock() {
        super(Material.PLANT, MapColor.RED);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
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
        return this.canBePlacedOn(var1.getBlockState(var2.down()).getBlock());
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
                dropItem(var1, var2, new ItemStack(Items.NETHER_WART));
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

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.NETHER_WART;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(AGE, var1);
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

