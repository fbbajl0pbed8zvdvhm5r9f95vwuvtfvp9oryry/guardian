package net.minecraft.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.lang.reflect.Field;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper;

public class JsonReaderUtils {
    private static final Field POS = Util.make(() -> {
        try {
            Field field = JsonReader.class.getDeclaredField("pos");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException noSuchFieldException) {
            throw new IllegalStateException("Couldn't get field 'pos' for JsonReader", noSuchFieldException);
        }
    });
    private static final Field LINE_START = Util.make(() -> {
        try {
            Field field = JsonReader.class.getDeclaredField("lineStart");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException noSuchFieldException) {
            throw new IllegalStateException("Couldn't get field 'lineStart' for JsonReader", noSuchFieldException);
        }
    });

    private static int getPos(JsonReader jsonReader) {
        try {
            return POS.getInt(jsonReader) - LINE_START.getInt(jsonReader) + 1;
        } catch (IllegalAccessException illegalAccessException) {
            throw new IllegalStateException("Couldn't read position of JsonReader", illegalAccessException);
        }
    }

    public static <T> T parse(RegistryWrapper.WrapperLookup registryLookup, StringReader stringReader, Codec<T> codec) {
        JsonReader jsonReader = new JsonReader(new java.io.StringReader(stringReader.getRemaining()));
        jsonReader.setLenient(false);

        try {
            JsonElement jsonElement = Streams.parse(jsonReader);
            return Util.getResult(codec.parse(RegistryOps.of(JsonOps.INSTANCE, registryLookup), jsonElement), JsonParseException::new);
        } catch (StackOverflowError stackOverflowError) {
            throw new JsonParseException(stackOverflowError);
        } finally {
            stringReader.setCursor(stringReader.getCursor() + getPos(jsonReader));
        }
    }
}

