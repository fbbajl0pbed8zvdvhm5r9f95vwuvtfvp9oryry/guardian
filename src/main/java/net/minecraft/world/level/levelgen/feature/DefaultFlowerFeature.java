package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;

public class DefaultFlowerFeature extends AbstractFlowerFeature<RandomPatchConfiguration> {
    public DefaultFlowerFeature(Codec<RandomPatchConfiguration> codec) {
        super(codec);
    }

    public boolean isValid(LevelAccessor level, BlockPos pos, RandomPatchConfiguration config) {
        return !config.blacklist.contains(level.getBlockState(pos));
    }

    public int getCount(RandomPatchConfiguration config) {
        return config.tries;
    }

    public BlockPos getPos(Random random, BlockPos pos, RandomPatchConfiguration config) {
        return pos.offset(
            random.nextInt(config.xspread) - random.nextInt(config.xspread),
            random.nextInt(config.yspread) - random.nextInt(config.yspread),
            random.nextInt(config.zspread) - random.nextInt(config.zspread)
        );
    }

    public BlockState getRandomFlower(Random random, BlockPos pos, RandomPatchConfiguration confgi) {
        return confgi.stateProvider.getState(random, pos);
    }
}

