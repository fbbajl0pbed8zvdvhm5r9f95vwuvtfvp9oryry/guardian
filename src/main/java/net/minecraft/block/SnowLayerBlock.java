package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SnowLayerBlock extends Block {
    public static final IntegerProperty LAYERS = IntegerProperty.of("layers", 1, 8);

    protected SnowLayerBlock() {
        super(Material.SNOW_LAYER);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.updateShape(0);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(LAYERS, 1);
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return (Integer)var1.getBlockState(var2).get(LAYERS) >= 5;
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        int var4 = (Integer)var3.get(LAYERS) - 1;
        float var5 = 0.125F;
        return new Box(
            var2.getX() + this.minX,
            var2.getY() + this.minY,
            var2.getZ() + this.minZ,
            var2.getX() + this.maxX,
            var2.getY() + var4 * var5,
            var2.getZ() + this.maxZ
        );
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public void resetShape() {
        this.updateShape(0);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape((Integer)var1.getBlockState(var2).get(LAYERS));
    }

    protected void updateShape(int var1) {
        int var2 = var1 & 7;
        float var3 = 2 * (1 + var2) / 16.0F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2.down());
        Block var4 = var3.getBlock();
        if (var4 != Blocks.ICE && var4 != Blocks.PACKED_ICE) {
            if (var4.getMaterial() == Material.LEAVES) {
                return true;
            } else {
                return var4 == this && var3.get(LAYERS) == 7 ? true : var4.isSolidRender() && var4.material.blocksMovement();
            }
        } else {
            return false;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.canSurviveOrBreak(var1, var2, var3);
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2, BlockState var3) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4) {
        int var5 = (Integer)var4.get(LAYERS);
        this.dropItem(var1, var3, new ItemStack(Items.SNOWBALL, var5 + 1, 0));
        var1.removeBlock(var3);
        var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.SNOWBALL;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.getLight(LightType.BLOCK, var2) > 11) {
            this.dropItems(var1, var2, var1.getBlockState(var2), 0);
            var1.removeBlock(var2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP ? true : super.shouldRenderFace(var1, var2, var3);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(LAYERS, (var1 & 7) + 1);
    }

    @Override
    public boolean canBeReplaced(World var1, BlockPos var2) {
        return (Integer)var1.getBlockState(var2).get(LAYERS) == 1;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(LAYERS) - 1;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LAYERS);
    }
}

