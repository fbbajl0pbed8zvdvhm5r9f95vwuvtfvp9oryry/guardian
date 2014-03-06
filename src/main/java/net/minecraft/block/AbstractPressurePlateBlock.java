package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractPressurePlateBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("up", "down");
    private final String typeSprite;

    protected AbstractPressurePlateBlock(String var1, Material var2) {
        super(var2);
        this.typeSprite = var1;
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
        this.updateShape(this.setOutputSignal(15));
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(var1.getBlockMetadata(var2));
    }

    protected void updateShape(int var1) {
        boolean var2 = this.getOutputSignal(var1) > 0;
        float var3 = 0.0625F;
        if (var2) {
            this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.03125F, 0.9375F);
        } else {
            this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.0625F, 0.9375F);
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 20;
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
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
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return true;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        BlockPos var3 = var2.down();
        return World.hasSolidTop(var1, var3) || FenceBlock.isFence(var1.getBlock(var3));
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        BlockPos var4 = var2.down();
        if (!World.hasSolidTop(var1, var4) && !FenceBlock.isFence(var1.getBlock(var4))) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            int var4 = this.getOutputSignal(var1.getBlockMetadata(var2));
            if (var4 > 0) {
                this.updateOutputState(var1, var2, var4);
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        if (!var1.isClient) {
            int var4 = this.getOutputSignal(var1.getBlockMetadata(var2));
            if (var4 == 0) {
                this.updateOutputState(var1, var2, var4);
            }
        }
    }

    protected void updateOutputState(World var1, BlockPos var2, int var3) {
        int var4 = this.calculateOutputSignal(var1, var2);
        boolean var5 = var3 > 0;
        boolean var6 = var4 > 0;
        if (var3 != var4) {
            var1.setBlockMetadata(var2, this.setOutputSignal(var4), 2);
            this.updateNeighbors(var1, var2);
            var1.notifyRegionChanged(var2, var2);
        }

        if (!var6 && var5) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
        } else if (var6 && !var5) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (var6) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }
    }

    protected Box getActivationBounds(BlockPos var1) {
        float var2 = 0.125F;
        return new Box(var1.getX() + 0.125F, var1.getY(), var1.getZ() + 0.125F, var1.getX() + 1 - 0.125F, var1.getY() + 0.25, var1.getZ() + 1 - 0.125F);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        if (this.getOutputSignal(var4) > 0) {
            this.updateNeighbors(var1, var2);
        }

        super.onRemoved(var1, var2, var3, var4);
    }

    protected void updateNeighbors(World var1, BlockPos var2) {
        var1.updateNeighbors(var2, this);
        var1.updateNeighbors(var2.down(), this);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return this.getOutputSignal(var1.getBlockMetadata(var2));
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP ? this.getOutputSignal(var1.getBlockMetadata(var2)) : 0;
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void resetShape() {
        float var1 = 0.5F;
        float var2 = 0.125F;
        float var3 = 0.5F;
        this.setShape(0.0F, 0.375F, 0.0F, 1.0F, 0.625F, 1.0F);
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
    }

    protected abstract int calculateOutputSignal(World world, BlockPos blockPos);

    protected abstract int getOutputSignal(int i);

    protected abstract int setOutputSignal(int i);

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.typeSprite);
    }
}

