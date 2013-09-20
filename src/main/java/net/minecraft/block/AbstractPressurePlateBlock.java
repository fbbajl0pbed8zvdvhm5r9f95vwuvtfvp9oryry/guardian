package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractPressurePlateBlock extends Block {
    private String typeSprite;

    protected AbstractPressurePlateBlock(String var1, Material var2) {
        super(var2);
        this.typeSprite = var1;
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
        this.updateShape(this.setOutputSignal(15));
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.updateShape(var1.getBlockMetadata(var2, var3, var4));
    }

    protected void updateShape(int var1) {
        boolean var2 = this.getOutputSignal(var1) > 0;
        float var3 = 0.0625F;
        if (var2) {
            this.setShape(var3, 0.0F, var3, 1.0F - var3, 0.03125F, 1.0F - var3);
        } else {
            this.setShape(var3, 0.0F, var3, 1.0F - var3, 0.0625F, 1.0F - var3);
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 20;
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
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
    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return World.hasSolidTop(var1, var2, var3 - 1, var4) || FenceBlock.isFence(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        boolean var6 = false;
        if (!World.hasSolidTop(var1, var2, var3 - 1, var4) && !FenceBlock.isFence(var1.getBlock(var2, var3 - 1, var4))) {
            var6 = true;
        }

        if (var6) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            int var6 = this.getOutputSignal(var1.getBlockMetadata(var2, var3, var4));
            if (var6 > 0) {
                this.updateOutputState(var1, var2, var3, var4, var6);
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isMultiplayer) {
            int var6 = this.getOutputSignal(var1.getBlockMetadata(var2, var3, var4));
            if (var6 == 0) {
                this.updateOutputState(var1, var2, var3, var4, var6);
            }
        }
    }

    protected void updateOutputState(World var1, int var2, int var3, int var4, int var5) {
        int var6 = this.calculateOutputSignal(var1, var2, var3, var4);
        boolean var7 = var5 > 0;
        boolean var8 = var6 > 0;
        if (var5 != var6) {
            var1.setBlockMetadata(var2, var3, var4, this.setOutputSignal(var6), 2);
            this.updateNeighbors(var1, var2, var3, var4);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
        }

        if (!var8 && var7) {
            var1.playSound(var2 + 0.5, var3 + 0.1, var4 + 0.5, "random.click", 0.3F, 0.5F, SoundCategory.BLOCKS);
        } else if (var8 && !var7) {
            var1.playSound(var2 + 0.5, var3 + 0.1, var4 + 0.5, "random.click", 0.3F, 0.6F, SoundCategory.BLOCKS);
        }

        if (var8) {
            var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1));
        }
    }

    protected Box getActivationBounds(int var1, int var2, int var3) {
        float var4 = 0.125F;
        return Box.getPool().create(var1 + var4, var2, var3 + var4, var1 + 1 - var4, var2 + 0.25, var3 + 1 - var4);
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if (this.getOutputSignal(var6) > 0) {
            this.updateNeighbors(var1, var2, var3, var4);
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    protected void updateNeighbors(World var1, int var2, int var3, int var4) {
        var1.updateNeighbors(var2, var3, var4, this);
        var1.updateNeighbors(var2, var3 - 1, var4, this);
    }

    @Override
    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return this.getOutputSignal(var1.getBlockMetadata(var2, var3, var4));
    }

    @Override
    public int getDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? this.getOutputSignal(var1.getBlockMetadata(var2, var3, var4)) : 0;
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
        this.setShape(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
    }

    protected abstract int calculateOutputSignal(World world, int i, int j, int k);

    protected abstract int getOutputSignal(int i);

    protected abstract int setOutputSignal(int i);

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.typeSprite);
    }
}

