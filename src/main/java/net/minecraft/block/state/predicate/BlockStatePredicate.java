package net.minecraft.block.state.predicate;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;

public class BlockStatePredicate implements Predicate<BlockState> {
    public static final Predicate<BlockState> ALWAYS = blockState -> true;
    private final StateDefinition<Block, BlockState> stateDefinition;
    private final Map<Property<?>, Predicate<Object>> properties = Maps.newHashMap();

    private BlockStatePredicate(StateDefinition<Block, BlockState> stateDefinition) {
        this.stateDefinition = stateDefinition;
    }

    public static BlockStatePredicate of(Block block) {
        return new BlockStatePredicate(block.stateDefinition());
    }

    public boolean test(@Nullable BlockState blockState) {
        if (blockState != null && blockState.getBlock().equals(this.stateDefinition.owner())) {
            if (this.properties.isEmpty()) {
                return true;
            }

            for (Entry<Property<?>, Predicate<Object>> entry : this.properties.entrySet()) {
                if (!this.apply(blockState, entry.getKey(), entry.getValue())) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected <T extends Comparable<T>> boolean apply(BlockState blockState, Property<T> property, Predicate<Object> predicate) {
        T comparable = blockState.get(property);
        return predicate.test(comparable);
    }

    public <V extends Comparable<V>> BlockStatePredicate with(Property<V> property, Predicate<Object> predicate) {
        if (!this.stateDefinition.properties().contains(property)) {
            throw new IllegalArgumentException(this.stateDefinition + " cannot support property " + property);
        }

        this.properties.put(property, predicate);
        return this;
    }
}

