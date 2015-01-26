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

    protected WeightedPressurePlateBlock(Material material, int i) {
        this(material, i, material.getColor());
    }

    protected WeightedPressurePlateBlock(Material material, int i, MapColor mapColor) {
        super(material, mapColor);
        this.setDefaultState(this.stateDefinition.any().set(POWER, 0));
        this.weight = i;
    }

    @Override
    protected int calculateOutputSignal(World world, BlockPos blockPos) {
        int i = Math.min(world.getEntitiesOfType(Entity.class, this.getActivationBounds(blockPos)).size(), this.weight);
        if (i > 0) {
            float f = (float)Math.min(this.weight, i) / this.weight;
            return MathHelper.ceil(f * 15.0F);
        } else {
            return 0;
        }
    }

    @Override
    protected int getOutputSignal(BlockState blockState) {
        return blockState.get(POWER);
    }

    @Override
    protected BlockState setOutputSignal(BlockState blockState, int i) {
        return blockState.set(POWER, i);
    }

    @Override
    public int getTickRate(World world) {
        return 10;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(POWER, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(POWER);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWER);
    }
}

