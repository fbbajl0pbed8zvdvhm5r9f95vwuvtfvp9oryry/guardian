package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class SnowLayerBlock extends Block {
    public static final IntProperty LAYERS = IntProperty.of("layers", 1, 8);

    protected SnowLayerBlock() {
        super(Material.SNOW_LAYER);
        this.setDefaultState(this.stateManager.getDefaultState().with(LAYERS, 1));
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.setBlockItemBounds();
    }

    @Override
    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return (Integer)var1.getBlockState(var2).get(LAYERS) < 5;
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        int var4 = (Integer)var3.get(LAYERS) - 1;
        float var5 = 0.125F;
        return new Box(
            var2.getX() + this.boundingBoxMinX,
            var2.getY() + this.boundingBoxMinY,
            var2.getZ() + this.boundingBoxMinZ,
            var2.getX() + this.boundingBoxMaxX,
            var2.getY() + var4 * var5,
            var2.getZ() + this.boundingBoxMaxZ
        );
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public void setBlockItemBounds() {
        this.updateBoundingBox(0);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        this.updateBoundingBox((Integer)var3.get(LAYERS));
    }

    protected void updateBoundingBox(int var1) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, var1 / 8.0F, 1.0F);
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2.down());
        Block var4 = var3.getBlock();
        if (var4 != Blocks.ICE && var4 != Blocks.PACKED_ICE) {
            if (var4.getMaterial() == Material.FOLIAGE) {
                return true;
            } else {
                return var4 == this && var3.get(LAYERS) >= 7 ? true : var4.hasTransparency() && var4.material.blocksMovement();
            }
        } else {
            return false;
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.isPlacementValid(var1, var2, var3);
    }

    private boolean isPlacementValid(World var1, BlockPos var2, BlockState var3) {
        if (!this.canBePlacedAtPos(var1, var2)) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void harvest(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        onBlockBreak(var1, var3, new ItemStack(Items.SNOWBALL, (Integer)var4.get(LAYERS) + 1, 0));
        var1.setAir(var3);
        var2.incrementStat(Stats.BLOCK_STATS[Block.getIdByBlock(this)]);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.SNOWBALL;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.getLightAtPos(LightType.BLOCK, var2) > 11) {
            this.dropAsItem(var1, var2, var1.getBlockState(var2), 0);
            var1.setAir(var2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP ? true : super.isSideInvisible(var1, var2, var3);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(LAYERS, (var1 & 7) + 1);
    }

    @Override
    public boolean isReplaceable(World var1, BlockPos var2) {
        return (Integer)var1.getBlockState(var2).get(LAYERS) == 1;
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(LAYERS) - 1;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, LAYERS);
    }
}

