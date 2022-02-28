package net.minecraft.server.dedicated;

import com.google.common.base.MoreObjects;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.core.RegistryAccess;
import org.slf4j.Logger;

public abstract class Settings<T extends Settings<T>> {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected final Properties properties;

    public Settings(Properties properties) {
        this.properties = properties;
    }

    public static Properties loadFromFile(Path path) {
        Properties properties = new Properties();

        try (InputStream inputStream = Files.newInputStream(path)) {
            properties.load(inputStream);
        } catch (IOException iOException) {
            LOGGER.error("Failed to load properties from file: {}", path);
        }

        return properties;
    }

    public void store(Path path) {
        try (OutputStream outputStream = Files.newOutputStream(path)) {
            this.properties.store(outputStream, "Minecraft server properties");
        } catch (IOException iOException) {
            LOGGER.error("Failed to store properties to file: {}", path);
        }
    }

    private static <V extends Number> Function<String, V> wrapNumberDeserializer(Function<String, V> parseFunc) {
        return string -> {
            try {
                return parseFunc.apply(string);
            } catch (NumberFormatException numberFormatException) {
                return null;
            }
        };
    }

    protected static <V> Function<String, V> dispatchNumberOrString(IntFunction<V> byId, Function<String, V> byName) {
        return string -> {
            try {
                return byId.apply(Integer.parseInt(string));
            } catch (NumberFormatException numberFormatException) {
                return byName.apply(string);
            }
        };
    }

    @Nullable
    private String getStringRaw(String key) {
        return (String)this.properties.get(key);
    }

    @Nullable
    protected <V> V getLegacy(String key, Function<String, V> serializer) {
        String string = this.getStringRaw(key);
        if (string == null) {
            return null;
        }

        this.properties.remove(key);
        return serializer.apply(string);
    }

    protected <V> V get(String key, Function<String, V> deserializer, Function<V, String> serializer, V defaultValue) {
        String string = this.getStringRaw(key);
        V object = MoreObjects.firstNonNull(string != null ? deserializer.apply(string) : null, defaultValue);
        this.properties.put(key, serializer.apply(object));
        return object;
    }

    protected <V> Settings<T>.MutableValue<V> getMutable(String key, Function<String, V> deserializer, Function<V, String> serializer, V defaultValue) {
        String string = this.getStringRaw(key);
        V object = MoreObjects.firstNonNull(string != null ? deserializer.apply(string) : null, defaultValue);
        this.properties.put(key, serializer.apply(object));
        return new Settings.MutableValue<>(key, object, serializer);
    }

    protected <V> V get(String key, Function<String, V> deserializer, UnaryOperator<V> unaryOperator, Function<V, String> serializer, V defaultValue) {
        return this.get(key, string -> {
            V object = deserializer.apply(string);
            return object != null ? unaryOperator.apply(object) : null;
        }, serializer, defaultValue);
    }

    protected <V> V get(String key, Function<String, V> deserializer, V defaultValue) {
        return this.get(key, deserializer, Objects::toString, defaultValue);
    }

    protected <V> Settings<T>.MutableValue<V> getMutable(String key, Function<String, V> deserializer, V defaultValue) {
        return this.getMutable(key, deserializer, Objects::toString, defaultValue);
    }

    protected String get(String key, String defaultValue) {
        return this.get(key, Function.identity(), Function.identity(), defaultValue);
    }

    @Nullable
    protected String getLegacyString(String key) {
        return this.getLegacy(key, Function.identity());
    }

    protected int get(String key, int defaultValue) {
        return this.get(key, wrapNumberDeserializer(Integer::parseInt), Integer.valueOf(defaultValue));
    }

    protected Settings<T>.MutableValue<Integer> getMutable(String key, int defaultValue) {
        return this.getMutable(key, wrapNumberDeserializer(Integer::parseInt), defaultValue);
    }

    protected int get(String key, UnaryOperator<Integer> unaryOperator, int defaultValue) {
        return this.get(key, wrapNumberDeserializer(Integer::parseInt), unaryOperator, Objects::toString, defaultValue);
    }

    protected long get(String key, long value) {
        return this.get(key, wrapNumberDeserializer(Long::parseLong), value);
    }

    protected boolean get(String key, boolean defaultValue) {
        return this.get(key, Boolean::valueOf, defaultValue);
    }

    protected Settings<T>.MutableValue<Boolean> getMutable(String key, boolean defaultValue) {
        return this.getMutable(key, Boolean::valueOf, defaultValue);
    }

    @Nullable
    protected Boolean getLegacyBoolean(String key) {
        return this.getLegacy(key, Boolean::valueOf);
    }

    protected Properties cloneProperties() {
        Properties properties = new Properties();
        properties.putAll(this.properties);
        return properties;
    }

    protected abstract T reload(RegistryAccess registryAccess, Properties properties);

    public class MutableValue<V> implements Supplier<V> {
        private final String key;
        private final V value;
        private final Function<V, String> serializer;

        MutableValue(String key, V value, Function<V, String> serializer) {
            this.key = key;
            this.value = value;
            this.serializer = serializer;
        }

        @Override
        public V get() {
            return this.value;
        }

        public T update(RegistryAccess registryAccess, V value) {
            Properties properties = Settings.this.cloneProperties();
            properties.put(this.key, this.serializer.apply(value));
            return Settings.this.reload(registryAccess, properties);
        }
    }
}

