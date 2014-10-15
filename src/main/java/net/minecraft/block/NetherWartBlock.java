package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class NetherWartBlock extends PlantBlock {
    public static final IntProperty AGE = IntProperty.of("age", 0, 3);

    protected NetherWartBlock() {
        super(Material.PLANT, MaterialColor.RED);
        this.setDefaultState(this.stateManager.getDefaultState().with(AGE, 0));
        this.setTickRandomly(true);
        float var1 = 0.5F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.setItemGroup(null);
    }

    @Override
    protected boolean canPlantOnTop(Block var1) {
        return var1 == Blocks.SOULSAND;
    }

    @Override
    public boolean canPlantAt(World var1, BlockPos var2, BlockState var3) {
        return this.canPlantOnTop(var1.getBlockState(var2.down()).getBlock());
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        int var5 = (Integer)var3.get(AGE);
        if (var5 < 3 && var4.nextInt(10) == 0) {
            var3 = var3.with(AGE, var5 + 1);
            var1.setBlockState(var2, var3, 2);
        }

        super.onScheduledTick(var1, var2, var3, var4);
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient) {
            int var6 = 1;
            if ((Integer)var3.get(AGE) >= 3) {
                var6 = 2 + var1.random.nextInt(3);
                if (var5 > 0) {
                    var6 += var1.random.nextInt(var5 + 1);
                }
            }

            for (int var7 = 0; var7 < var6; var7++) {
                onBlockBreak(var1, var2, new ItemStack(Items.NETHER_WART));
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.NETHER_WART;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(AGE, var1);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, AGE);
    }
}

