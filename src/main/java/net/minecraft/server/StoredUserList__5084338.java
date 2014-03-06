package net.minecraft.server;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

final class StoredUserList__5084338 implements ParameterizedType {
    @Override
    public Type[] getActualTypeArguments() {
        return new Type[]{StoredUserEntry.class};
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

