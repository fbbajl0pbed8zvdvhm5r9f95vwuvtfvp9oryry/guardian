package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RepeaterBlock extends DiodeBlock {
    public static final double[] RANDOM_DISPLAY = new double[]{-0.0625, 0.0625, 0.1875, 0.3125};
    private static final int[] DELAY_SETTINGS = new int[]{1, 2, 3, 4};

    protected RepeaterBlock(boolean var1) {
        super(var1);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockMetadata(var2, var3, var4);
        int var11 = (var10 & 12) >> 2;
        var11 = var11 + 1 << 2 & 12;
        var1.setBlockMetadata(var2, var3, var4, var11 | var10 & 3, 3);
        return true;
    }

    @Override
    protected int getDelay(int var1) {
        return DELAY_SETTINGS[(var1 & 12) >> 2] * 2;
    }

    @Override
    protected DiodeBlock getPoweredBlock() {
        return Blocks.POWERED_REPEATER;
    }

    @Override
    protected DiodeBlock getUnpoweredBlock() {
        return Blocks.REPEATER;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.REPEATER;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Items.REPEATER;
    }

    @Override
    public int getRenderType() {
        return 15;
    }

    @Override
    public boolean isLocked(WorldView var1, int var2, int var3, int var4, int var5) {
        return this.getInputSignalFromSides(var1, var2, var3, var4, var5) > 0;
    }

    @Override
    protected boolean isValidSideInput(Block var1) {
        return isDiode(var1);
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        super.onRemoved(var1, var2, var3, var4, var5, var6);
        this.updateNeighbors(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.powered) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            int var7 = getFacing(var6);
            double var8 = var2 + 0.5F + (var5.nextFloat() - 0.5F) * 0.2;
            double var10 = var3 + 0.4F + (var5.nextFloat() - 0.5F) * 0.2;
            double var12 = var4 + 0.5F + (var5.nextFloat() - 0.5F) * 0.2;
            double var14 = 0.0;
            double var16 = 0.0;
            if (var5.nextInt(2) == 0) {
                switch (var7) {
                    case 0:
                        var16 = -0.3125;
                        break;
                    case 1:
                        var14 = 0.3125;
                        break;
                    case 2:
                        var16 = 0.3125;
                        break;
                    case 3:
                        var14 = -0.3125;
                }
            } else {
                int var18 = (var6 & 12) >> 2;
                switch (var7) {
                    case 0:
                        var16 = RANDOM_DISPLAY[var18];
                        break;
                    case 1:
                        var14 = -RANDOM_DISPLAY[var18];
                        break;
                    case 2:
                        var16 = -RANDOM_DISPLAY[var18];
                        break;
                    case 3:
                        var14 = RANDOM_DISPLAY[var18];
                }
            }

            var1.addParticle("reddust", var8 + var14, var10, var12 + var16, 0.0, 0.0, 0.0);
        }
    }
}

