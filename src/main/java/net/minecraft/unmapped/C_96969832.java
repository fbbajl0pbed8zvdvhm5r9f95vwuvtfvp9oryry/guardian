package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public class C_96969832 extends C_45793309 {
    public C_96969832(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    protected BlockState m_63748909(WorldAccess worldAccess) {
        return worldAccess.getRandom().nextInt(7) == 0 ? Blocks.BLUE_ICE.defaultState() : Blocks.PACKED_ICE.defaultState();
    }
}

