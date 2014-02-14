package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RepeaterBlock extends DiodeBlock {
    public static final double[] RANDOM_DISPLAY = new double[]{-0.0625, 0.0625, 0.1875, 0.3125};
    private static final int[] DELAY_SETTINGS = new int[]{1, 2, 3, 4};

    protected RepeaterBlock(boolean var1) {
        super(var1);
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (!var3.abilities.canModifyWorld) {
            return false;
        }

        int var8 = var1.getBlockMetadata(var2);
        int var9 = (var8 & 12) >> 2;
        var9 = var9 + 1 << 2 & 12;
        var1.setBlockMetadata(var2, var9 | var8 & 3, 3);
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
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.REPEATER;
    }

    @Override
    public int getRenderType() {
        return 15;
    }

    @Override
    public boolean isLocked(WorldView var1, BlockPos var2, int var3) {
        return this.getInputSignalFromSides(var1, var2, var3) > 0;
    }

    @Override
    protected boolean isValidSideInput(Block var1) {
        return isDiode(var1);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        super.onRemoved(var1, var2, var3, var4);
        this.updateNeighbors(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        if (this.powered) {
            int var4 = var1.getBlockMetadata(var2);
            Direction var5 = getFacing(var4);
            double var6 = var2.getX() + 0.5F + (var3.nextFloat() - 0.5F) * 0.2;
            double var8 = var2.getY() + 0.4F + (var3.nextFloat() - 0.5F) * 0.2;
            double var10 = var2.getZ() + 0.5F + (var3.nextFloat() - 0.5F) * 0.2;
            double var12 = 0.0;
            double var14 = 0.0;
            if (var3.nextInt(2) == 0) {
                switch (var5) {
                    case SOUTH:
                        var14 = -0.3125;
                        break;
                    case NORTH:
                        var14 = 0.3125;
                        break;
                    case EAST:
                        var12 = -0.3125;
                        break;
                    case WEST:
                        var12 = 0.3125;
                }
            } else {
                int var16 = (var4 & 12) >> 2;
                switch (var5) {
                    case SOUTH:
                        var14 = RANDOM_DISPLAY[var16];
                        break;
                    case NORTH:
                        var14 = -RANDOM_DISPLAY[var16];
                        break;
                    case EAST:
                        var12 = RANDOM_DISPLAY[var16];
                        break;
                    case WEST:
                        var12 = -RANDOM_DISPLAY[var16];
                }
            }

            var1.addParticle("reddust", var6 + var12, var8, var10 + var14, 0.0, 0.0, 0.0);
        }
    }
}

