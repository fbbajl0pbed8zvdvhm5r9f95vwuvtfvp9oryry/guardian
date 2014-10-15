package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WeightedPressurePlateBlock extends AbstractPressurePlateBlock {
    public static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);
    private final int weight;

    protected WeightedPressurePlateBlock(Material var1, int var2) {
        this(var1, var2, var1.getColor());
    }

    protected WeightedPressurePlateBlock(Material var1, int var2, MapColor var3) {
        super(var1, var3);
        this.setDefaultState(this.stateDefinition.any().set(POWER, 0));
        this.weight = var2;
    }

    @Override
    protected int calculateOutputSignal(World var1, BlockPos var2) {
        int var3 = Math.min(var1.getEntitiesOfType(Entity.class, this.getActivationBounds(var2)).size(), this.weight);
        if (var3 > 0) {
            float var4 = (float)Math.min(this.weight, var3) / this.weight;
            return MathHelper.ceil(var4 * 15.0F);
        } else {
            return 0;
        }
    }

    @Override
    protected int getOutputSignal(BlockState var1) {
        return (Integer)var1.get(POWER);
    }

    @Override
    protected BlockState setOutputSignal(BlockState var1, int var2) {
        return var1.set(POWER, var2);
    }

    @Override
    public int getTickRate(World var1) {
        return 10;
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

