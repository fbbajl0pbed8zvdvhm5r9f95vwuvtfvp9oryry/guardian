package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CocoaBlock extends HorizontalFacingBlock implements Fertilizable {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "age0_s", "age0_w", "age0_n", "age0_e", "age1_s", "age1_w", "age1_n", "age1_e", "age2_s", "age2_w", "age2_n", "age2_e"
    );
    private static final IntegerProperty AGE = IntegerProperty.of("age", 0, 2);

    public CocoaBlock() {
        super(Material.PLANT);
        this.setTicksRandomly(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!this.isSupported(var1, var2, var3)) {
            this.breakCocao(var1, var2, var3);
        } else if (var1.random.nextInt(5) == 0) {
            int var5 = (Integer)var3.get(AGE);
            if (var5 < 2) {
                var1.setBlockState(var2, var3.set(AGE, var5 + 1), 2);
            }
        }
    }

    public boolean isSupported(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = (Direction)var3.get(FACING);
        var2 = var2.offset(var4);
        Block var5 = var1.getBlock(var2);
        return var5 == Blocks.LOG && AbstractLogBlock.getLogAxis(var1.getBlockMetadata(var2)) == PlanksBlock__Variant.JUNGLE.getId();
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2, var3);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        Direction var4 = getFacing(var3);
        int var5 = getNextGrowthStage(var3);
        int var6 = 4 + var5 * 2;
        int var7 = 5 + var5 * 2;
        float var8 = var6 / 2.0F;
        switch (var4) {
            case SOUTH:
                this.setShape((8.0F - var8) / 16.0F, (12.0F - var7) / 16.0F, (15.0F - var6) / 16.0F, (8.0F + var8) / 16.0F, 0.75F, 0.9375F);
                break;
            case NORTH:
                this.setShape((8.0F - var8) / 16.0F, (12.0F - var7) / 16.0F, 0.0625F, (8.0F + var8) / 16.0F, 0.75F, (1.0F + var6) / 16.0F);
                break;
            case WEST:
                this.setShape(0.0625F, (12.0F - var7) / 16.0F, (8.0F - var8) / 16.0F, (1.0F + var6) / 16.0F, 0.75F, (8.0F + var8) / 16.0F);
                break;
            case EAST:
                this.setShape((15.0F - var6) / 16.0F, (12.0F - var7) / 16.0F, (8.0F - var8) / 16.0F, 0.9375F, 0.75F, (8.0F + var8) / 16.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        int var6 = (MathHelper.floor(var4.yaw * 4.0F / 360.0F + 0.5) & 3) % 4;
        var1.setBlockState(var2, var3.set(FACING, Direction.byIdHorizontal(var6)), 2);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        if (!var3.getAxis().isHorizontal()) {
            var3 = Direction.NORTH;
        }

        return this.defaultState().set(FACING, var3);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.isSupported(var1, var2, var3)) {
            this.breakCocao(var1, var2, var3);
        }
    }

    private void breakCocao(World var1, BlockPos var2, BlockState var3) {
        var1.setBlockState(var2, Blocks.AIR.defaultState(), 3);
        this.dropItems(var1, var2, var3, 0);
    }

    public static int getNextGrowthStage(int var0) {
        return (var0 & 12) >> 2;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        int var6 = (Integer)var3.get(AGE);
        byte var7 = 1;
        if (var6 >= 2) {
            var7 = 3;
        }

        for (int var8 = 0; var8 < var7; var8++) {
            this.dropItem(var1, var2, new ItemStack(Items.DYE, 1, DyeColor.BROWN.getMetadata()));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.DYE;
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        return DyeColor.BROWN.getMetadata();
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return (Integer)var3.get(AGE) < 2;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        var1.setBlockState(var3, var4.set(AGE, (Integer)var4.get(AGE) + 1), 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(FACING, getFacing(var3)).set(AGE, getNextGrowthStage(var3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        return var2 | (Integer)var1.get(AGE) << 2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, AGE);
    }
}

