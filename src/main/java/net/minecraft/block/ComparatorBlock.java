package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ComparatorBlock extends DiodeBlock {
    public ComparatorBlock(int var1, boolean var2) {
        super(var1, var2);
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
        return 1;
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

    @Override
    public int getSprite(int var1, int var2) {
        if (var1 == 0) {
            return super.getSprite(var1, var2);
        } else if (var1 == 1) {
            return this.powered ? 188 : 187;
        } else {
            return 5;
        }
    }

    @Override
    protected int getOutputSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        if (var1 instanceof World) {
            World var6 = (World)var1;
            return !this.isInCompareMode(var5)
                ? this.getInputSignal(var6, var2, var3, var4, var5)
                : this.getInputSignal(var6, var2, var3, var4, var5) - this.getInputSignalFromSides(var6, var2, var3, var4, var5);
        } else {
            return 15;
        }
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
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockMetadata(var2, var3, var4);
        boolean var11 = !this.isInCompareMode(var10);
        int var12 = var11 ? 4 : 0;
        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, var11 ? 0.55F : 0.5F);
        var1.setBlockMetadata(var2, var3, var4, var12 | var10 & 3, 3);
        return true;
    }

    @Override
    protected void checkOutputState(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.willTickThisTick(var2, var3, var4, this.id)) {
            var1.scheduleTick(var2, var3, var4, this.id, this.getDelay(0), 0);
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        boolean var7 = this.shouldBePowered(var1, var2, var3, var4, var6);
        if (this.powered && !var7) {
            var1.setBlockWithMetadata(var2, var3, var4, this.getUnpoweredBlock().id, var6, 2);
        } else if (!this.powered && var7) {
            var1.setBlockWithMetadata(var2, var3, var4, this.getPoweredBlock().id, var6, 2);
        }

        this.updateNeighbors(var1, var2, var3, var4);
    }
}

