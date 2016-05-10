package net.minecraft.state.property;

import com.google.common.base.Optional;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Property<T extends Comparable<T>> {
    String getName();

    Collection<T> getValues();

    Class<T> getType();

    @Environment(EnvType.CLIENT)
    Optional<T> method_11749(String string);

    String name(T value);
}

