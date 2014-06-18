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
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CakeBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("uneaten", "slice1", "slice2", "slice3", "slice4", "slice5", "slice6");
    private static final IntegerProperty BITES = IntegerProperty.of("bites", 0, 5);

    protected CakeBlock() {
        super(Material.CAKE);
        this.setTicksRandomly(true);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        float var4 = 0.0625F;
        float var5 = (1 + var3 * 2) / 16.0F;
        float var6 = 0.5F;
        this.setShape(var5, 0.0F, var4, 1.0F - var4, var6, 1.0F - var4);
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
        int var3 = var1.getBlockMetadata(var2);
        float var4 = 0.0625F;
        float var5 = (1 + var3 * 2) / 16.0F;
        float var6 = 0.5F;
        return new Box(var2.getX() + var5, var2.getY(), var2.getZ() + var4, var2.getX() + 1 - var4, var2.getY() + var6, var2.getZ() + 1 - var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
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
            var4.getHungerManager().add(2, 0.1F);
            int var5 = (Integer)var3.get(BITES);
            if (var5 < 5) {
                var1.setBlockState(var2, var3.set(BITES, var5 + 1), 2);
            } else {
                var1.removeBlock(var2);
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return !super.canBePlaced(var1, var2) ? false : this.canSurvive(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.canSurvive(var1, var2)) {
            var1.removeBlock(var2);
        }
    }

    private boolean canSurvive(World var1, BlockPos var2) {
        return var1.getBlock(var2.down()).getMaterial().isSolid();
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
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(BITES, var3);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(BITES);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, BITES);
    }
}

