package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class CakeBlock extends Block {
    public static final IntProperty BITES = IntProperty.of("bites", 0, 6);

    protected CakeBlock() {
        super(Material.CAKE);
        this.setDefaultState(this.stateManager.getDefaultState().with(BITES, 0));
        this.setTickRandomly(true);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        float var3 = 0.0625F;
        float var4 = (1 + (Integer)var1.getBlockState(var2).get(BITES) * 2) / 16.0F;
        float var5 = 0.5F;
        this.setBoundingBox(var4, 0.0F, var3, 1.0F - var3, var5, 1.0F - var3);
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.0625F;
        float var2 = 0.5F;
        this.setBoundingBox(var1, 0.0F, var1, 1.0F - var1, var2, 1.0F - var1);
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        float var4 = 0.0625F;
        float var5 = (1 + (Integer)var3.get(BITES) * 2) / 16.0F;
        float var6 = 0.5F;
        return new Box(var2.getX() + var5, var2.getY(), var2.getZ() + var4, var2.getX() + 1 - var4, var2.getY() + var6, var2.getZ() + 1 - var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getSelectionBox(World var1, BlockPos var2) {
        return this.getCollisionBox(var1, var2, var1.getBlockState(var2));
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
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        this.onCakeConsuming(var1, var2, var3, var4);
        return true;
    }

    @Override
    public void onBlockBreakStart(World var1, BlockPos var2, PlayerEntity var3) {
        this.onCakeConsuming(var1, var2, var1.getBlockState(var2), var3);
    }

    private void onCakeConsuming(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var4.canConsume(false)) {
            var4.incrementStat(Stats.CAKE_SLICES_EATEN);
            var4.getHungerManager().add(2, 0.1F);
            int var5 = (Integer)var3.get(BITES);
            if (var5 < 6) {
                var1.setBlockState(var2, var3.with(BITES, var5 + 1), 3);
            } else {
                var1.setAir(var2);
            }
        }
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return super.canBePlacedAtPos(var1, var2) ? this.isOnSolidBlock(var1, var2) : false;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.isOnSolidBlock(var1, var2)) {
            var1.setAir(var2);
        }
    }

    private boolean isOnSolidBlock(World var1, BlockPos var2) {
        return var1.getBlockState(var2.down()).getBlock().getMaterial().isSolid();
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.CAKE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(BITES, var1);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(BITES);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, BITES);
    }

    @Override
    public int getComparatorOutput(World var1, BlockPos var2) {
        return (7 - (Integer)var1.getBlockState(var2).get(BITES)) * 2;
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }
}

