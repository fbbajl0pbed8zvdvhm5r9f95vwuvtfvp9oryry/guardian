package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.Entity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WeightedPressurePlateBlock extends AbstractPressurePlateBlock {
    public static final IntProperty POWER = IntProperty.of("power", 0, 15);
    private final int weight;

    protected WeightedPressurePlateBlock(Material var1, int var2) {
        this(var1, var2, var1.getColor());
    }

    protected WeightedPressurePlateBlock(Material var1, int var2, MaterialColor var3) {
        super(var1, var3);
        this.setDefaultState(this.stateManager.getDefaultState().with(POWER, 0));
        this.weight = var2;
    }

    @Override
    protected int getRedstoneOutput(World var1, BlockPos var2) {
        int var3 = Math.min(var1.getEntitiesInBox(Entity.class, this.getPlateHitBox(var2)).size(), this.weight);
        if (var3 > 0) {
            float var4 = (float)Math.min(this.weight, var3) / this.weight;
            return MathHelper.ceil(var4 * 15.0F);
        } else {
            return 0;
        }
    }

    @Override
    protected int getRedstoneOutput(BlockState var1) {
        return (Integer)var1.get(POWER);
    }

    @Override
    protected BlockState setRedstoneOutput(BlockState var1, int var2) {
        return var1.with(POWER, var2);
    }

    @Override
    public int getTickRate(World var1) {
        return 10;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(POWER, var1);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(POWER);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, POWER);
    }
}

