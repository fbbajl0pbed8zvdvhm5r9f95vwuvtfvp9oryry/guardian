package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.block.AxisBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class C_17256484 extends C_45793309 {
    public C_17256484(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected BlockState m_63748909(WorldAccess worldAccess) {
        Direction.Axis axis = Direction.Axis.m_52709828(worldAccess.getRandom());
        return Blocks.HAY.defaultState().set(AxisBlock.AXIS, axis);
    }
}

