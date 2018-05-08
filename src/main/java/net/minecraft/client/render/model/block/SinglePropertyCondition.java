package net.minecraft.client.render.model.block;

import com.google.common.base.MoreObjects;
import com.google.common.base.Splitter;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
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
            throw new RuntimeException(this.toString() + ": Definition: " + stateDefinition + " has no property: " + this.key);
        }

        String string = this.value;
        boolean bl = !string.isEmpty() && string.charAt(0) == '!';
        if (bl) {
            string = string.substring(1);
        }

        List<String> list = SPLITTER.splitToList(string);
        if (list.isEmpty()) {
            throw new RuntimeException(this.toString() + ": has an empty value: " + this.value);
        }

        Predicate<BlockState> predicate;
        if (list.size() == 1) {
            predicate = this.ofValue(property, string);
        } else {
            predicate = blockState -> list.stream().anyMatch(stringx -> this.ofValue(property, stringx).test(blockState));
        }

        return bl ? predicate.negate() : predicate;
    }

    private Predicate<BlockState> ofValue(Property<?> property, String string) {
        Optional<?> optional = property.getValue(string);
        if (!optional.isPresent()) {
            throw new RuntimeException(this.toString() + ": has an unknown value: " + this.value);
        } else {
            return blockState -> blockState.get(property).equals(optional.get());
        }
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("key", this.key).add("value", this.value).toString();
    }
}

