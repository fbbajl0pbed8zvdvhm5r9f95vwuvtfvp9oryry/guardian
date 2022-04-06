package net.minecraft.structure.rule;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.random.AbstractRandom;

public class AlwaysTrueRuleTest extends RuleTest {
    public static final Codec<AlwaysTrueRuleTest> CODEC = Codec.unit(() -> AlwaysTrueRuleTest.INSTANCE);
    public static final AlwaysTrueRuleTest INSTANCE = new AlwaysTrueRuleTest();

    private AlwaysTrueRuleTest() {
    }

    @Override
    public boolean test(BlockState state, AbstractRandom random) {
        return true;
    }

    @Override
    protected RuleTestType<?> getType() {
        return RuleTestType.ALWAYS_TRUE;
    }
}

