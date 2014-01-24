package net.minecraft.client.sound.system;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundList;

@Environment(EnvType.CLIENT)
final class SoundManager__51719857 implements ParameterizedType {
    @Override
    public Type[] getActualTypeArguments() {
        return new Type[]{String.class, SoundList.class};
    }

    @Override
    public Type getRawType() {
        return Map.class;
    }

    @Override
    public Type getOwnerType() {
        return null;
    }
}

