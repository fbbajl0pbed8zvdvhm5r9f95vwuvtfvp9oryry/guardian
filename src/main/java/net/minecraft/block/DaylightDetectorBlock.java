package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DaylightDetectorBlock extends BlockWithBlockEntity {
    public static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);

    public DaylightDetectorBlock() {
        super(Material.WOOD);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(POWER, 0);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return (Integer)var3.get(POWER);
    }

    public void updateOutputState(World var1, BlockPos var2) {
        if (!var1.dimension.hasNoSky()) {
            BlockState var3 = var1.getBlockState(var2);
            int var4 = var1.getLight(LightType.SKY, var2) - var1.getAmbientDarkness();
            float var5 = var1.getSunAngle(1.0F);
            float var6 = var5 < (float) Math.PI ? 0.0F : (float) (Math.PI * 2);
            var5 += (var6 - var5) * 0.2F;
            var4 = Math.round(var4 * MathHelper.cos(var5));
            var4 = MathHelper.clamp(var4, 0, 15);
            if ((Integer)var3.get(POWER) != var4) {
                var1.setBlockState(var2, var3.set(POWER, var4), 3);
            }
        }
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new DaylightDetectorBlockEntity();
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(POWER, var1);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(POWER);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWER);
    }
}

