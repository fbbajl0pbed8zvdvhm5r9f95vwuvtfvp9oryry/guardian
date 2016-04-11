package net.minecraft.client.render.model.block;

import com.google.common.base.Function;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Iterables;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;

@Environment(EnvType.CLIENT)
public class AndChainedCondition implements Condition {
    private final Iterable<Condition> conditions;

    public AndChainedCondition(Iterable<Condition> iterable) {
        this.conditions = iterable;
    }

    @Override
    public Predicate<BlockState> getPredicate(final StateDefinition stateDefinition) {
        return Predicates.and(Iterables.transform(this.conditions, new Function<Condition, Predicate<BlockState>>() {
            @Nullable
            public Predicate<BlockState> apply(@Nullable Condition condition) {
                return condition == null ? null : condition.getPredicate(stateDefinition);
            }
        }));
    }
}

