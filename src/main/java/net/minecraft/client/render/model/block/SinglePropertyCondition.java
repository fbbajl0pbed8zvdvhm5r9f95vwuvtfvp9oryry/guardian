package net.minecraft.client.render.model.block;

import com.google.common.base.MoreObjects;
import com.google.common.base.Splitter;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;

@Environment(EnvType.CLIENT)
public class SinglePropertyCondition implements Condition {
    private static final Splitter SPLITTER = Splitter.on('|').omitEmptyStrings();
    private final String key;
    private final String value;

    public SinglePropertyCondition(String string, String string2) {
        this.key = string;
        this.value = string2;
    }

    @Override
    public Predicate<BlockState> getPredicate(StateDefinition<Block, BlockState> stateDefinition) {
        Property<?> property = stateDefinition.getProperty(this.key);
        if (property == null) {
            throw new RuntimeException(String.format("Unknown property '%s' on '%s'", this.key, stateDefinition.owner().toString()));
        }

        String string = this.value;
        boolean bl = !string.isEmpty() && string.charAt(0) == '!';
        if (bl) {
            string = string.substring(1);
        }

        List<String> list = SPLITTER.splitToList(string);
        if (list.isEmpty()) {
            throw new RuntimeException(String.format("Empty value '%s' for property '%s' on '%s'", this.value, this.key, stateDefinition.owner().toString()));
        }

        Predicate<BlockState> predicate;
        if (list.size() == 1) {
            predicate = this.ofValue(stateDefinition, property, string);
        } else {
            List<Predicate<BlockState>> list2 = list.stream().map(stringx -> this.ofValue(stateDefinition, property, stringx)).collect(Collectors.toList());
            predicate = blockState -> list2.stream().anyMatch(predicatex -> predicatex.test(blockState));
        }

        return bl ? predicate.negate() : predicate;
    }

    private Predicate<BlockState> ofValue(StateDefinition<Block, BlockState> stateDefinition, Property<?> property, String string) {
        Optional<?> optional = property.getValue(string);
        if (!optional.isPresent()) {
            throw new RuntimeException(
                String.format("Unknown value '%s' for property '%s' on '%s' in '%s'", string, this.key, stateDefinition.owner().toString(), this.value)
            );
        } else {
            return blockState -> blockState.get(property).equals(optional.get());
        }
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("key", this.key).add("value", this.value).toString();
    }
}

