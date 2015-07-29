package net.minecraft.block.state.property;

import com.google.common.base.Optional;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Property<T extends Comparable<T>> {
    String getName();

    Collection<T> values();

    Class<T> getType();

    @Environment(EnvType.CLIENT)
    Optional<T> getValue(String string);

    String getName(T comparable);
}

