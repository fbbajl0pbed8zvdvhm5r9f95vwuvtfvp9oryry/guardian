package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.world.level.block.state.BlockState;

public class BlockStateMatchTest extends RuleTest {
    public static final Codec<BlockStateMatchTest> CODEC;
    private final BlockState blockState;

    public BlockStateMatchTest(BlockState blockState) {
        this.blockState = blockState;
    }

    public boolean test(BlockState blockState, Random random) {
        return blockState == this.blockState;
    }

    protected RuleTestType<?> getType() {
        return RuleTestType.BLOCKSTATE_TEST;
    }

    static {
        CODEC = BlockState.CODEC.fieldOf("block_state").xmap(BlockStateMatchTest::new, (blockStateMatchTest) -> {
            return blockStateMatchTest.blockState;
        }).codec();
    }
}

