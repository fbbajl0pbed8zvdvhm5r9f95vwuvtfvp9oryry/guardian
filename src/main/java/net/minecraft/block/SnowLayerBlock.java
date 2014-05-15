package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.texture.SpriteRegistry;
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
    private static final List MODEL_VARIANTS = Lists.newArrayList("height2", "height4", "height6", "height8", "height10", "height12", "height14", "height16");
    public static final IntegerProperty LAYERS = IntegerProperty.of("layers", 1, 8);

    protected SnowLayerBlock() {
        super(Material.SNOW_LAYER);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.updateShape(0);
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return var1.getBlockMetadata(var2) >= 5;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("snow");
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2) & 7;
        float var4 = 0.125F;
        return new Box(
            var2.getX() + this.minX,
            var2.getY() + this.minY,
            var2.getZ() + this.minZ,
            var2.getX() + this.maxX,
            var2.getY() + var3 * var4,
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
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void resetShape() {
        this.updateShape(0);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(var1.getBlockMetadata(var2));
    }

    protected void updateShape(int var1) {
        int var2 = var1 & 7;
        float var3 = 2 * (1 + var2) / 16.0F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2.down());
        if (var3 != Blocks.ICE && var3 != Blocks.PACKED_ICE) {
            if (var3.getMaterial() == Material.LEAVES) {
                return true;
            } else {
                return var3 == this && (var1.getBlockMetadata(var2.down()) & 7) == 7 ? true : var3.isSolidRender() && var3.material.blocksMovement();
            }
        } else {
            return false;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        this.canSurviveOrBreak(var1, var2);
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, int var4) {
        int var5 = var4 & 7;
        this.dropItem(var1, var3, new ItemStack(Items.SNOWBALL, var5 + 1, 0));
        var1.removeBlock(var3);
        var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.SNOWBALL;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (var1.getLight(LightType.BLOCK, var2) > 11) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LAYERS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP ? true : super.shouldRenderFace(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(LAYERS, (var3 & 7) + 1);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(LAYERS) - 1;
    }
}

