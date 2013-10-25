package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class RepeaterBlock extends AbstractRedstoneGateBlock {
    public static final double[] field_274 = new double[]{-0.0625, 0.0625, 0.1875, 0.3125};
    private static final int[] field_275 = new int[]{1, 2, 3, 4};

    protected RepeaterBlock(boolean var1) {
        super(var1);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockData(var2, var3, var4);
        int var11 = (var10 & 12) >> 2;
        var11 = var11 + 1 << 2 & 12;
        var1.method_4718(var2, var3, var4, var11 | var10 & 3, 3);
        return true;
    }

    @Override
    protected int setInternalTickDelay(int var1) {
        return field_275[(var1 & 12) >> 2] * 2;
    }

    @Override
    protected AbstractRedstoneGateBlock POWERED_COMPARATOR() {
        return Blocks.POWERED_REPEATER;
    }

    @Override
    protected AbstractRedstoneGateBlock UNPOWERED_COMPARATOR() {
        return Blocks.UNPOWERED_REPEATER;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.REPEATER;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.REPEATER;
    }

    @Override
    public int getBlockType() {
        return 15;
    }

    @Override
    public boolean isLocked(BlockView var1, int var2, int var3, int var4, int var5) {
        return this.method_4761(var1, var2, var3, var4, var5) > 0;
    }

    @Override
    protected boolean emitsRedstonePower(Block var1) {
        return isRedstoneGate(var1);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        super.method_411(var1, var2, var3, var4, var5, var6);
        this.method_4766(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        if (this.powered) {
            int var6 = var1.getBlockData(var2, var3, var4);
            int var7 = getRotation(var6);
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
                        var16 = field_274[var18];
                        break;
                    case 1:
                        var14 = -field_274[var18];
                        break;
                    case 2:
                        var16 = -field_274[var18];
                        break;
                    case 3:
                        var14 = field_274[var18];
                }
            }

            var1.spawnParticle("reddust", var8 + var14, var10, var12 + var16, 0.0, 0.0, 0.0);
        }
    }
}

