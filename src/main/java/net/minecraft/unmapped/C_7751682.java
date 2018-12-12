package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class C_7751682 extends C_8824243 {
    public C_7751682(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected BlockState m_0578791(WorldAccess worldAccess) {
        return worldAccess.getRandom().nextFloat() < 0.95F ? Blocks.PUMPKIN.defaultState() : Blocks.LIT_PUMPKIN.defaultState();
    }
}

