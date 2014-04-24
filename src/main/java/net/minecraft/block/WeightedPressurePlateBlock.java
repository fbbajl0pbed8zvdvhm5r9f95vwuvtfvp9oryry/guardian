package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WeightedPressurePlateBlock extends AbstractPressurePlateBlock {
    public static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);
    private final int weight;

    protected WeightedPressurePlateBlock(String var1, Material var2, int var3) {
        super(var1, var2);
        this.weight = var3;
    }

    @Override
    protected int calculateOutputSignal(World var1, BlockPos var2) {
        int var3 = Math.min(var1.getEntitiesOfType(Entity.class, this.getActivationBounds(var2)).size(), this.weight);
        if (var3 <= 0) {
            return 0;
        }

        float var4 = (float)Math.min(this.weight, var3) / this.weight;
        return MathHelper.ceil(var4 * 15.0F);
    }

    @Override
    protected int getOutputSignal(int var1) {
        return var1;
    }

    @Override
    protected int setOutputSignal(int var1) {
        return var1;
    }

    @Override
    public int getTickRate(World var1) {
        return 10;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(POWER, var3);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(POWER);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWER);
    }
}

