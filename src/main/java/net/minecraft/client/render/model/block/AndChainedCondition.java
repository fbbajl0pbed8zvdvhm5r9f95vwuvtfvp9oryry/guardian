package net.minecraft.client.render.model.block;

import com.google.common.collect.Streams;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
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
        List<Predicate<BlockState>> list = Streams.stream(this.conditions)
            .map(condition -> condition.getPredicate(stateDefinition))
            .collect(Collectors.toList());
        return blockState -> list.stream().allMatch(predicate -> predicate.test(blockState));
    }
}

