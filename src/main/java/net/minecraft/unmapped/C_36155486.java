package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class C_36155486 extends C_45793309 {
    public C_36155486(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected BlockState m_63748909(WorldAccess worldAccess) {
        return worldAccess.getRandom().nextFloat() < 0.95F ? Blocks.PUMPKIN.defaultState() : Blocks.LIT_PUMPKIN.defaultState();
    }
}

