package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockFilterDecorator extends FeatureDecorator<BlockFilterConfiguration> {
    public BlockFilterDecorator(Codec<BlockFilterConfiguration> codec) {
        super(codec);
    }

    public Stream<BlockPos> getPositions(DecorationContext decorationContext, Random random, BlockFilterConfiguration blockFilterConfiguration, BlockPos blockPos) {
        BlockState blockState = decorationContext.getLevel().getBlockState(blockPos.offset(blockFilterConfiguration.offset()));
        Iterator var6 = blockFilterConfiguration.disallowed().iterator();

        Block block2;
        do {
            if (!var6.hasNext()) {
                var6 = blockFilterConfiguration.allowed().iterator();

                do {
                    if (!var6.hasNext()) {
                        if (blockFilterConfiguration.allowed().isEmpty()) {
                            return Stream.of(blockPos);
                        }

                        return Stream.of();
                    }

                    block2 = (Block)var6.next();
                } while(!blockState.is(block2));

                return Stream.of(blockPos);
            }

            block2 = (Block)var6.next();
        } while(!blockState.is(block2));

        return Stream.of();
    }
}

