package net.minecraft.world.gen.feature;

import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.gen.Configuration;

public class VeinConfiguration implements Configuration {
    public static final Predicate<BlockState> DEFAULT_REPLACE_PREDICATE = new Predicate<BlockState>() {
        public boolean test(BlockState blockState) {
            if (blockState == null) {
                return false;
            }

            Block block = blockState.getBlock();
            return block == Blocks.STONE || block == Blocks.GRANITE || block == Blocks.DIORITE || block == Blocks.ANDESITE;
        }
    };
    public final Predicate<BlockState> replaceable;
    public final int size;
    public final BlockState state;

    public VeinConfiguration(Predicate<BlockState> predicate, BlockState blockState, int i) {
        this.size = i;
        this.state = blockState;
        this.replaceable = predicate;
    }
}

