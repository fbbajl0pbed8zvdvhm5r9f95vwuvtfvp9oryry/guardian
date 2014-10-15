package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class RepeaterBlock extends AbstractRedstoneGateBlock {
    public static final BooleanProperty LOCKED = BooleanProperty.of("locked");
    public static final IntProperty DELAY = IntProperty.of("delay", 1, 4);

    protected RepeaterBlock(boolean var1) {
        super(var1);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(DELAY, 1).with(LOCKED, false));
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate("item.diode.name");
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        return var1.with(LOCKED, this.isLocked(var2, var3, var1));
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (!var4.abilities.allowModifyWorld) {
            return false;
        }

        var1.setBlockState(var2, var3.withDefaultValue(DELAY), 3);
        return true;
    }

    @Override
    protected int getUpdateDelayInternal(BlockState var1) {
        return (Integer)var1.get(DELAY) * 2;
    }

    @Override
    protected BlockState getPoweredState(BlockState var1) {
        Integer var2 = (Integer)var1.get(DELAY);
        Boolean var3 = (Boolean)var1.get(LOCKED);
        Direction var4 = (Direction)var1.get(FACING);
        return Blocks.POWERED_REPEATER.getDefaultState().with(FACING, var4).with(DELAY, var2).with(LOCKED, var3);
    }

    @Override
    protected BlockState getUnpoweredState(BlockState var1) {
        Integer var2 = (Integer)var1.get(DELAY);
        Boolean var3 = (Boolean)var1.get(LOCKED);
        Direction var4 = (Direction)var1.get(FACING);
        return Blocks.UNPOWERED_REPEATER.getDefaultState().with(FACING, var4).with(DELAY, var2).with(LOCKED, var3);
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.REPEATER;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.REPEATER;
    }

    @Override
    public boolean isLocked(BlockView var1, BlockPos var2, BlockState var3) {
        return this.getMaxInputLevelSides(var1, var2, var3) > 0;
    }

    @Override
    protected boolean emitsRedstonePower(Block var1) {
        return isRedstoneGate(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.powered) {
            Direction var5 = (Direction)var3.get(FACING);
            double var6 = var2.getX() + 0.5F + (var4.nextFloat() - 0.5F) * 0.2;
            double var8 = var2.getY() + 0.4F + (var4.nextFloat() - 0.5F) * 0.2;
            double var10 = var2.getZ() + 0.5F + (var4.nextFloat() - 0.5F) * 0.2;
            float var12 = -5.0F;
            if (var4.nextBoolean()) {
                var12 = (Integer)var3.get(DELAY) * 2 - 1;
            }

            var12 /= 16.0F;
            double var13 = var12 * var5.getOffsetX();
            double var15 = var12 * var5.getOffsetZ();
            var1.addParticle(ParticleType.REDSTONE, var6 + var13, var8, var10 + var15, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        super.onBreaking(var1, var2, var3);
        this.updateTarget(var1, var2, var3);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, Direction.fromHorizontal(var1)).with(LOCKED, false).with(DELAY, 1 + (var1 >> 2));
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getHorizontal();
        return var2 | (Integer)var1.get(DELAY) - 1 << 2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, DELAY, LOCKED);
    }
}

