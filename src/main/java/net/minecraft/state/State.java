package net.minecraft.state;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.state.property.Property;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public interface State<C> {
    Logger f_3247095 = LogManager.getLogger();

    <T extends Comparable<T>> T get(Property<T> property);

    <T extends Comparable<T>, V extends T> C set(Property<T> property, V comparable);

    ImmutableMap<Property<?>, Comparable<?>> values();

    static <T extends Comparable<T>> String m_5455144(Property<T> property, Comparable<?> comparable) {
        return property.getName((T)comparable);
    }

    static <S extends State<S>, T extends Comparable<T>> S m_8419292(S state, Property<T> property, String string, String string2, String string3) {
        Optional<T> optional = property.getValue(string3);
        if (optional.isPresent()) {
            return state.set(property, optional.get());
        }

        f_3247095.warn("Unable to read property: {} with value: {} for input: {}", string, string3, string2);
        return state;
    }
}

