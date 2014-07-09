package net.minecraft.block;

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
    public static final BooleanProperty LOCKED = BooleanProperty.of("locked");
    public static final IntegerProperty DELAY = IntegerProperty.of("delay", 1, 4);
    private static final int[] DELAY_SETTINGS = new int[]{1, 2, 3, 4};

    protected RepeaterBlock(boolean var1) {
        super(var1);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(FACING, Direction.NORTH).set(DELAY, 1).set(LOCKED, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        return var1.set(LOCKED, this.isLocked(var2, var3, var1));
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
    protected BlockState setUnpowered(BlockState var1) {
        Integer var2 = (Integer)var1.get(DELAY);
        Boolean var3 = (Boolean)var1.get(LOCKED);
        Direction var4 = (Direction)var1.get(FACING);
        return Blocks.POWERED_REPEATER.defaultState().set(FACING, var4).set(DELAY, var2).set(LOCKED, var3);
    }

    @Override
    protected BlockState setPowered(BlockState var1) {
        Integer var2 = (Integer)var1.get(DELAY);
        Boolean var3 = (Boolean)var1.get(LOCKED);
        Direction var4 = (Direction)var1.get(FACING);
        return Blocks.REPEATER.defaultState().set(FACING, var4).set(DELAY, var2).set(LOCKED, var3);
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
    public BlockState getStateFromMetadata(int var1) {
        Direction var2 = Direction.byIdHorizontal(var1);
        return this.defaultState().set(FACING, var2).set(LOCKED, false).set(DELAY, DELAY_SETTINGS[(var1 & 15) >> 2]);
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

