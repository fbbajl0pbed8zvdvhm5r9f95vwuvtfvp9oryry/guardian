package net.minecraft.client.render.model.block;

import com.google.common.collect.Streams;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.StateDefinition;

@Environment(EnvType.CLIENT)
public class AndChainedCondition implements Condition {
    private final Iterable<? extends Condition> conditions;

    public AndChainedCondition(Iterable<? extends Condition> iterable) {
        this.conditions = iterable;
    }

    @Override
    public Predicate<BlockState> getPredicate(StateDefinition<Block, BlockState> stateDefinition) {
        return blockState -> Streams.stream(this.conditions).allMatch(condition -> condition.getPredicate(stateDefinition).test(blockState));
    }
}

