package net.minecraft.client.world.color;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockBiomeView;

@Environment(EnvType.CLIENT)
public interface BlockColor {
    int getColor(BlockState blockState, @Nullable BlockBiomeView blockBiomeView, @Nullable BlockPos blockPos, int i);
}

