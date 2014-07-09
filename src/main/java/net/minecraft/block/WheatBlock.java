package net.minecraft.block;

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
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WheatBlock extends PlantBlock implements Fertilizable {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 7);

    protected WheatBlock() {
        this.setTicksRandomly(true);
        float var1 = 0.5F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
        this.setCreativeModeTab(null);
        this.setStrength(0.0F);
        this.setSounds(GRASS_SOUNDS);
        this.disableStats();
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(AGE, 0);
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.FARMLAND;
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        super.tick(var1, var2, var3, var4);
        if (var1.getRawBrightness(var2.up()) >= 9) {
            int var5 = (Integer)var3.get(AGE);
            if (var5 < 7) {
                float var6 = this.getGrowthSpeed(var1, var2);
                if (var4.nextInt((int)(25.0F / var6) + 1) == 0) {
                    var1.setBlockState(var2, var3.set(AGE, var5 + 1), 2);
                }
            }
        }
    }

    public void growFully(World var1, BlockPos var2, BlockState var3) {
        int var4 = (Integer)var3.get(AGE) + MathHelper.nextInt(var1.random, 2, 5);
        if (var4 > 7) {
            var4 = 7;
        }

        var1.setBlockState(var2, var3.set(AGE, var4), 2);
    }

    private float getGrowthSpeed(World var1, BlockPos var2) {
        float var3 = 1.0F;
        BlockPos var4 = var2.down();

        for (int var5 = -1; var5 <= 1; var5++) {
            for (int var6 = -1; var6 <= 1; var6++) {
                float var7 = 0.0F;
                BlockPos var8 = var4.add(var5, 0, var6);
                BlockState var9 = var1.getBlockState(var8);
                if (var9.getBlock() == Blocks.FARMLAND) {
                    var7 = 1.0F;
                    if ((Integer)var9.get(FarmlandBlock.MOISTURE) > 0) {
                        var7 = 3.0F;
                    }
                }

                if (var5 != 0 || var6 != 0) {
                    var7 /= 4.0F;
                }

                var3 += var7;
            }
        }

        BlockPos var12 = var2.north();
        BlockPos var13 = var2.south();
        BlockPos var14 = var2.west();
        BlockPos var15 = var2.east();
        boolean var16 = this == var1.getBlockState(var14).getBlock() || this == var1.getBlockState(var15).getBlock();
        boolean var10 = this == var1.getBlockState(var12).getBlock() || this == var1.getBlockState(var13).getBlock();
        if (var16 && var10) {
            var3 /= 2.0F;
        } else {
            boolean var11 = this == var1.getBlockState(var14.north()).getBlock()
                || this == var1.getBlockState(var15.north()).getBlock()
                || this == var1.getBlockState(var15.south()).getBlock()
                || this == var1.getBlockState(var14.south()).getBlock();
            if (var11) {
                var3 /= 2.0F;
            }
        }

        return var3;
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2, BlockState var3) {
        return (var1.getActualLight(var2) >= 8 || var1.hasSkyAccess(var2)) && this.canBePlacedOn(var1.getBlockState(var2.down()).getBlock());
    }

    protected Item getSeedItem() {
        return Items.WHEAT_SEEDS;
    }

    protected Item getPlantItem() {
        return Items.WHEAT;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        super.dropItems(var1, var2, var3, var4, 0);
        if (!var1.isClient) {
            int var6 = (Integer)var3.get(AGE);
            if (var6 >= 7) {
                int var7 = 3 + var5;

                for (int var8 = 0; var8 < var7; var8++) {
                    if (var1.random.nextInt(15) <= var6) {
                        this.dropItem(var1, var2, new ItemStack(this.getSeedItem(), 1, 0));
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return var1.get(AGE) == 7 ? this.getPlantItem() : this.getSeedItem();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return this.getSeedItem();
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return (Integer)var3.get(AGE) <= 7;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        this.growFully(var1, var3, var4);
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

