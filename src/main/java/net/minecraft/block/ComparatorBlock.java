package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.entity.ComparatorBlockEntity;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ComparatorBlock extends DiodeBlock implements BlockEntityProvider {
    public ComparatorBlock(int var1, boolean var2) {
        super(var1, var2);
        this.hasBlockEntity = true;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.COMPARATOR.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Item.COMPARATOR.id;
    }

    @Override
    protected int getDelay(int var1) {
        return 2;
    }

    @Override
    protected DiodeBlock getPoweredBlock() {
        return Block.POWERED_COMPARATOR;
    }

    @Override
    protected DiodeBlock getUnpoweredBlock() {
        return Block.COMPARATOR;
    }

    @Override
    public int getRenderType() {
        return 37;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        boolean var3 = this.powered || (var2 & 8) != 0;
        if (var1 == 0) {
            return var3 ? Block.REDSTONE_TORCH.getSprite(var1) : Block.UNLIT_REDSTONE_TORCH.getSprite(var1);
        } else if (var1 == 1) {
            return var3 ? Block.POWERED_COMPARATOR.sprite : this.sprite;
        } else {
            return Block.DOUBLE_STONE_SLAB.getSprite(1);
        }
    }

    @Override
    protected boolean isPowered(int var1) {
        return this.powered || (var1 & 8) != 0;
    }

    @Override
    protected int getOutputSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return this.getComparatorBlockEntity(var1, var2, var3, var4).getOutputSignal();
    }

    private int calculateOutputSignal(World var1, int var2, int var3, int var4, int var5) {
        return !this.isInCompareMode(var5)
            ? this.getInputSignal(var1, var2, var3, var4, var5)
            : Math.max(this.getInputSignal(var1, var2, var3, var4, var5) - this.getInputSignalFromSides(var1, var2, var3, var4, var5), 0);
    }

    public boolean isInCompareMode(int var1) {
        return (var1 & 4) == 4;
    }

    @Override
    protected boolean shouldBePowered(World var1, int var2, int var3, int var4, int var5) {
        int var6 = this.getInputSignal(var1, var2, var3, var4, var5);
        if (var6 >= 15) {
            return true;
        }

        if (var6 == 0) {
            return false;
        }

        int var7 = this.getInputSignalFromSides(var1, var2, var3, var4, var5);
        return var7 == 0 ? true : var6 >= var7;
    }

    @Override
    protected int getInputSignal(World var1, int var2, int var3, int var4, int var5) {
        int var6 = super.getInputSignal(var1, var2, var3, var4, var5);
        int var7 = getFacing(var5);
        int var8 = var2 + Facings.X_OFFSET[var7];
        int var9 = var4 + Facings.Z_OFFSET[var7];
        int var10 = var1.getBlock(var8, var3, var9);
        if (var10 > 0) {
            if (Block.BY_ID[var10].isAnalogSignalSource()) {
                var6 = Block.BY_ID[var10].getAnalogSignal(var1, var8, var3, var9, Facings.OPPOSITE[var7]);
            } else if (var6 < 15 && Block.isSolid(var10)) {
                var8 += Facings.X_OFFSET[var7];
                var9 += Facings.Z_OFFSET[var7];
                var10 = var1.getBlock(var8, var3, var9);
                if (var10 > 0 && Block.BY_ID[var10].isAnalogSignalSource()) {
                    var6 = Block.BY_ID[var10].getAnalogSignal(var1, var8, var3, var9, Facings.OPPOSITE[var7]);
                }
            }
        }

        return var6;
    }

    public ComparatorBlockEntity getComparatorBlockEntity(WorldView var1, int var2, int var3, int var4) {
        return (ComparatorBlockEntity)var1.getBlockEntity(var2, var3, var4);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockMetadata(var2, var3, var4);
        boolean var11 = this.powered | (var10 & 8) != 0;
        boolean var12 = !this.isInCompareMode(var10);
        int var13 = var12 ? 4 : 0;
        var13 |= var11 ? 8 : 0;
        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, var12 ? 0.55F : 0.5F);
        var1.setBlockMetadata(var2, var3, var4, var13 | var10 & 3, 2);
        this.updateOutputState(var1, var2, var3, var4, var1.random);
        return true;
    }

    @Override
    protected void checkOutputState(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.willTickThisTick(var2, var3, var4, this.id)) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            int var7 = this.calculateOutputSignal(var1, var2, var3, var4, var6);
            int var8 = this.getComparatorBlockEntity(var1, var2, var3, var4).getOutputSignal();
            if (var7 != var8 || this.isPowered(var6) != this.shouldBePowered(var1, var2, var3, var4, var6)) {
                if (this.shouldPrioritize(var1, var2, var3, var4, var6)) {
                    var1.scheduleTick(var2, var3, var4, this.id, this.getDelay(0), -1);
                } else {
                    var1.scheduleTick(var2, var3, var4, this.id, this.getDelay(0), 0);
                }
            }
        }
    }

    private void updateOutputState(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        int var7 = this.calculateOutputSignal(var1, var2, var3, var4, var6);
        int var8 = this.getComparatorBlockEntity(var1, var2, var3, var4).getOutputSignal();
        this.getComparatorBlockEntity(var1, var2, var3, var4).setOutputSignal(var7);
        if (var8 != var7 || !this.isInCompareMode(var6)) {
            boolean var9 = this.shouldBePowered(var1, var2, var3, var4, var6);
            boolean var10 = this.powered || (var6 & 8) != 0;
            if (var10 && !var9) {
                var1.setBlockMetadata(var2, var3, var4, var6 & -9, 2);
            } else if (!var10 && var9) {
                var1.setBlockMetadata(var2, var3, var4, var6 | 8, 2);
            }

            this.updateNeighbors(var1, var2, var3, var4);
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.powered) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            var1.setBlockWithMetadata(var2, var3, var4, this.getUnpoweredBlock().id, var6 | 8, 4);
        }

        this.updateOutputState(var1, var2, var3, var4, var5);
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        var1.setBlockEntity(var2, var3, var4, this.createBlockEntity(var1));
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.onRemoved(var1, var2, var3, var4, var5, var6);
        var1.removeBlockEntity(var2, var3, var4);
        this.updateNeighbors(var1, var2, var3, var4);
    }

    @Override
    public boolean doEvent(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.doEvent(var1, var2, var3, var4, var5, var6);
        BlockEntity var7 = var1.getBlockEntity(var2, var3, var4);
        return var7 != null ? var7.doEvent(var5, var6) : false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.powered ? "comparator_lit" : "comparator");
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new ComparatorBlockEntity();
    }
}

