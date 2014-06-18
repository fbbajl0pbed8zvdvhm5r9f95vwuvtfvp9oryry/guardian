package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RepeaterBlock extends DiodeBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "1tick_north",
        "1tick_east",
        "1tick_south",
        "1tick_west",
        "2tick_north",
        "2tick_east",
        "2tick_south",
        "2tick_west",
        "3tick_north",
        "3tick_east",
        "3tick_south",
        "3tick_west",
        "4tick_north",
        "4tick_east",
        "4tick_south",
        "4tick_west",
        "1tick_locked_north",
        "1tick_locked_east",
        "1tick_locked_south",
        "1tick_locked_west",
        "2tick_locked_north",
        "2tick_locked_east",
        "2tick_locked_south",
        "2tick_locked_west",
        "3tick_locked_north",
        "3tick_locked_east",
        "3tick_locked_south",
        "3tick_locked_west",
        "4tick_locked_north",
        "4tick_locked_east",
        "4tick_locked_south",
        "4tick_locked_west"
    );
    private static final int[] DELAY_SETTINGS = new int[]{1, 2, 3, 4};
    private static final BooleanProperty LOCKED = BooleanProperty.of("locked");
    private static final IntegerProperty DELAY = IntegerProperty.of("delay", 1, 4);

    protected RepeaterBlock(boolean var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (!var4.abilities.canModifyWorld) {
            return false;
        }

        var1.setBlockState(var2, var3.next(DELAY), 3);
        return true;
    }

    @Override
    protected int getDelay(BlockState var1) {
        return (Integer)var1.get(DELAY) * 2;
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
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.REPEATER;
    }

    @Override
    public boolean isLocked(WorldView var1, BlockPos var2, BlockState var3) {
        return this.getInputSignalFromSides(var1, var2, var3) > 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.REPEATER;
    }

    @Override
    protected boolean isValidSideInput(Block var1) {
        return isDiode(var1);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        super.onRemoved(var1, var2, var3);
        this.updateNeighbors(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.powered) {
            Direction var5 = (Direction)var3.get(FACING);
            double var6 = var2.getX() + 0.5F + (var4.nextFloat() - 0.5F) * 0.2;
            double var8 = var2.getY() + 0.4F + (var4.nextFloat() - 0.5F) * 0.2;
            double var10 = var2.getZ() + 0.5F + (var4.nextFloat() - 0.5F) * 0.2;
            double var12 = 0.0;
            double var14 = 0.0;
            if (var4.nextInt(2) == 0) {
                float var16 = -0.3125F;
                var14 = var16 * var5.getOffsetZ();
                var12 = var16 * var5.getOffsetX();
            } else {
                int var20 = (Integer)var3.get(DELAY);
                float var17 = (var20 * 2 - 1) / 16.0F;
                var14 = var17 * var5.getOffsetZ();
                var12 = var17 * var5.getOffsetX();
            }

            var1.addParticle(ParticleType.REDSTONE, var6 + var12, var8, var10 + var14, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        Direction var4 = getFacing(var3);
        Direction var5 = var4.clockwiseY();
        Direction var6 = var4.counterClockwiseY();
        return this.defaultState().set(FACING, var4).set(LOCKED, false).set(DELAY, DELAY_SETTINGS[(var3 & 12) >> 2]);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        return var2 | (Integer)var1.get(DELAY) - 1 << 2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, DELAY, LOCKED);
    }
}

