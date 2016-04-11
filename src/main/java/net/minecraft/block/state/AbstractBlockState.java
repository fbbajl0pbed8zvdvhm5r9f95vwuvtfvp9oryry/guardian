package net.minecraft.block.state;

import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.collect.Iterables;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

public abstract class AbstractBlockState implements BlockState {
    private static final Joiner ENTRY_JOINER = Joiner.on(',');
    private static final Function<Entry<Property<?>, Comparable<?>>, String> ENTRY_TO_STRING = new Function<Entry<Property<?>, Comparable<?>>, String>() {
        @Nullable
        public String apply(@Nullable Entry<Property<?>, Comparable<?>> entry) {
            if (entry == null) {
                return "<NULL>";
            }

            Property<?> property = entry.getKey();
            return property.getName() + "=" + this.nameValue(property, entry.getValue());
        }

        private <T extends Comparable<T>> String nameValue(Property<T> property, Comparable<?> comparable) {
            return property.getName((T)comparable);
        }
    };

    @Override
    public <T extends Comparable<T>> BlockState next(Property<T> property) {
        return this.set(property, findNext(property.values(), this.get(property)));
    }

    protected static <T> T findNext(Collection<T> collection, T object) {
        Iterator<T> iterator = collection.iterator();

        while (iterator.hasNext()) {
            if (iterator.next().equals(object)) {
                if (iterator.hasNext()) {
                    return iterator.next();
                }

                return collection.iterator().next();
            }
        }

        return iterator.next();
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(Block.REGISTRY.getKey(this.getBlock()));
        if (!this.values().isEmpty()) {
            stringBuilder.append("[");
            ENTRY_JOINER.appendTo(stringBuilder, Iterables.transform(this.values().entrySet(), ENTRY_TO_STRING));
            stringBuilder.append("]");
        }

        return stringBuilder.toString();
    }
}

