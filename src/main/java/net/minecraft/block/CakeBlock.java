package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CakeBlock extends Block {
    public static final IntegerProperty BITES = IntegerProperty.of("bites", 0, 6);

    protected CakeBlock() {
        super(Material.CAKE);
        this.setDefaultState(this.stateDefinition.any().set(BITES, 0));
        this.setTicksRandomly(true);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        float var3 = 0.0625F;
        float var4 = (1 + (Integer)var1.getBlockState(var2).get(BITES) * 2) / 16.0F;
        float var5 = 0.5F;
        this.setShape(var4, 0.0F, var3, 1.0F - var3, var5, 1.0F - var3);
    }

    @Override
    public void resetShape() {
        float var1 = 0.0625F;
        float var2 = 0.5F;
        this.setShape(var1, 0.0F, var1, 1.0F - var1, var2, 1.0F - var1);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        float var4 = 0.0625F;
        float var5 = (1 + (Integer)var3.get(BITES) * 2) / 16.0F;
        float var6 = 0.5F;
        return new Box(var2.getX() + var5, var2.getY(), var2.getZ() + var4, var2.getX() + 1 - var4, var2.getY() + var6, var2.getZ() + 1 - var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        return this.getCollisionShape(var1, var2, var1.getBlockState(var2));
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
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        this.eat(var1, var2, var3, var4);
        return true;
    }

    @Override
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
        this.eat(var1, var2, var1.getBlockState(var2), var3);
    }

    private void eat(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var4.canEat(false)) {
            var4.incrementStat(Stats.CAKE_SLICES_EATEN);
            var4.getHungerManager().add(2, 0.1F);
            int var5 = (Integer)var3.get(BITES);
            if (var5 < 6) {
                var1.setBlockState(var2, var3.set(BITES, var5 + 1), 3);
            } else {
                var1.removeBlock(var2);
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return super.canBePlaced(var1, var2) ? this.canSurvive(var1, var2) : false;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.canSurvive(var1, var2)) {
            var1.removeBlock(var2);
        }
    }

    private boolean canSurvive(World var1, BlockPos var2) {
        return var1.getBlockState(var2.down()).getBlock().getMaterial().isSolid();
    }

    @Override
    public int getBaseDropCount(Random var1) {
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
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(BITES, var1);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(BITES);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, BITES);
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        return (7 - (Integer)var1.getBlockState(var2).get(BITES)) * 2;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }
}

