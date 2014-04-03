package net.minecraft;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import net.minecraft.server.ServerConfigEntry;

final class class_2135 implements ParameterizedType {
    @Override
    public Type[] getActualTypeArguments() {
        return new Type[]{ServerConfigEntry.class};
    }

    @Override
    public Type getRawType() {
        return List.class;
    }

    @Override
    public Type getOwnerType() {
        return null;
    }
}

