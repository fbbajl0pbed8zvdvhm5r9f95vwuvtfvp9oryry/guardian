package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2202;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class CocoaBlock extends FacingBlock implements Growable {
    public static final IntProperty AGE = IntProperty.of("age", 0, 2);

    public CocoaBlock() {
        super(Material.PLANT);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(AGE, 0));
        this.setTickRandomly(true);
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!this.isOnJungleWood(var1, var2, var3)) {
            this.replaceAndDrop(var1, var2, var3);
        } else if (var1.random.nextInt(5) == 0) {
            int var5 = (Integer)var3.get(AGE);
            if (var5 < 2) {
                var1.setBlockState(var2, var3.with(AGE, var5 + 1), 2);
            }
        }
    }

    public boolean isOnJungleWood(World var1, BlockPos var2, BlockState var3) {
        var2 = var2.offset((Direction)var3.get(FACING));
        BlockState var4 = var1.getBlockState(var2);
        return var4.getBlock() == Blocks.LOG && var4.get(PlanksBlock.VARIANT) == class_2202.JUNGLE;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        this.setBoundingBox(var1, var2);
        return super.getCollisionBox(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getSelectionBox(World var1, BlockPos var2) {
        this.setBoundingBox(var1, var2);
        return super.getSelectionBox(var1, var2);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction var4 = (Direction)var3.get(FACING);
        int var5 = (Integer)var3.get(AGE);
        int var6 = 4 + var5 * 2;
        int var7 = 5 + var5 * 2;
        float var8 = var6 / 2.0F;
        switch (var4) {
            case SOUTH:
                this.setBoundingBox((8.0F - var8) / 16.0F, (12.0F - var7) / 16.0F, (15.0F - var6) / 16.0F, (8.0F + var8) / 16.0F, 0.75F, 0.9375F);
                break;
            case NORTH:
                this.setBoundingBox((8.0F - var8) / 16.0F, (12.0F - var7) / 16.0F, 0.0625F, (8.0F + var8) / 16.0F, 0.75F, (1.0F + var6) / 16.0F);
                break;
            case WEST:
                this.setBoundingBox(0.0625F, (12.0F - var7) / 16.0F, (8.0F - var8) / 16.0F, (1.0F + var6) / 16.0F, 0.75F, (8.0F + var8) / 16.0F);
                break;
            case EAST:
                this.setBoundingBox((15.0F - var6) / 16.0F, (12.0F - var7) / 16.0F, (8.0F - var8) / 16.0F, 0.9375F, 0.75F, (8.0F + var8) / 16.0F);
        }
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        Direction var6 = Direction.fromRotation(var4.yaw);
        var1.setBlockState(var2, var3.with(FACING, var6), 2);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        if (!var3.method_10538().method_10546()) {
            var3 = Direction.NORTH;
        }

        return this.getDefaultState().with(FACING, var3.getOpposite()).with(AGE, 0);
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.isOnJungleWood(var1, var2, var3)) {
            this.replaceAndDrop(var1, var2, var3);
        }
    }

    private void replaceAndDrop(World var1, BlockPos var2, BlockState var3) {
        var1.setBlockState(var2, Blocks.AIR.getDefaultState(), 3);
        this.dropAsItem(var1, var2, var3, 0);
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        int var6 = (Integer)var3.get(AGE);
        byte var7 = 1;
        if (var6 >= 2) {
            var7 = 3;
        }

        for (int var8 = 0; var8 < var7; var8++) {
            onBlockBreak(var1, var2, new ItemStack(Items.DYE, 1, DyeColor.BROWN.getSwappedId()));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.DYE;
    }

    @Override
    public int getMeta(World var1, BlockPos var2) {
        return DyeColor.BROWN.getSwappedId();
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
        var1.setBlockState(var3, var4.with(AGE, (Integer)var4.get(AGE) + 1), 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, Direction.fromHorizontal(var1)).with(AGE, (var1 & 15) >> 2);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getHorizontal();
        return var2 | (Integer)var1.get(AGE) << 2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, AGE);
    }
}

