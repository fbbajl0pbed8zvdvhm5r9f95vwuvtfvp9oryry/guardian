package net.minecraft.unmapped;

import com.google.common.base.MoreObjects;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_9624354<T extends C_9624354<T>> {
    private static final Logger f_9800023 = LogManager.getLogger();
    private final Properties f_7932004;

    public C_9624354(Properties properties) {
        this.f_7932004 = properties;
    }

    public static Properties m_0416690(Path path) {
        Properties properties = new Properties();

        try (InputStream inputStream = Files.newInputStream(path)) {
            properties.load(inputStream);
        } catch (IOException iOException) {
            f_9800023.error("Failed to load properties from file: " + path);
        }

        return properties;
    }

    public void m_7478906(Path path) {
        try (OutputStream outputStream = Files.newOutputStream(path)) {
            this.f_7932004.store(outputStream, "Minecraft server properties");
        } catch (IOException iOException) {
            f_9800023.error("Failed to store properties to file: " + path);
        }
    }

    private static <V extends Number> Function<String, V> m_7214171(Function<String, V> function) {
        return string -> {
            try {
                return function.apply(string);
            } catch (NumberFormatException numberFormatException) {
                return null;
            }
        };
    }

    protected static <V> Function<String, V> m_5639688(IntFunction<V> intFunction, Function<String, V> function) {
        return string -> {
            try {
                return intFunction.apply(Integer.parseInt(string));
            } catch (NumberFormatException numberFormatException) {
                return function.apply(string);
            }
        };
    }

    @Nullable
    private String m_1927982(String string) {
        return (String)this.f_7932004.get(string);
    }

    @Nullable
    protected <V> V m_4552725(String string, Function<String, V> function) {
        String string2 = this.m_1927982(string);
        if (string2 == null) {
            return null;
        }

        this.f_7932004.remove(string);
        return function.apply(string2);
    }

    protected <V> V m_6428016(String string, Function<String, V> function, Function<V, String> function2, V object) {
        String string2 = this.m_1927982(string);
        V object2 = MoreObjects.firstNonNull(string2 != null ? function.apply(string2) : null, object);
        this.f_7932004.put(string, function2.apply(object2));
        return object2;
    }

    protected <V> C_9624354<T>.C_4021190<V> m_1737442(String string, Function<String, V> function, Function<V, String> function2, V object) {
        String string2 = this.m_1927982(string);
        V object2 = MoreObjects.firstNonNull(string2 != null ? function.apply(string2) : null, object);
        this.f_7932004.put(string, function2.apply(object2));
        return new C_9624354.C_4021190<>(string, object2, function2);
    }

    protected <V> V m_7702346(String string, Function<String, V> function, UnaryOperator<V> unaryOperator, Function<V, String> function2, V object) {
        return this.m_6428016(string, stringx -> {
            V objectx = function.apply(stringx);
            return objectx != null ? unaryOperator.apply(objectx) : null;
        }, function2, object);
    }

    protected <V> V m_3810096(String string, Function<String, V> function, V object) {
        return this.m_6428016(string, function, Objects::toString, object);
    }

    protected <V> C_9624354<T>.C_4021190<V> m_2592952(String string, Function<String, V> function, V object) {
        return this.m_1737442(string, function, Objects::toString, object);
    }

    protected String m_2266172(String string, String string2) {
        return this.m_6428016(string, Function.identity(), Function.identity(), string2);
    }

    @Nullable
    protected String m_8843055(String string) {
        return this.m_4552725(string, Function.identity());
    }

    protected int m_3532266(String string, int i) {
        return this.m_3810096(string, m_7214171(Integer::parseInt), i);
    }

    protected C_9624354<T>.C_4021190<Integer> m_6255839(String string, int i) {
        return this.m_2592952(string, m_7214171(Integer::parseInt), i);
    }

    protected int m_9683444(String string, UnaryOperator<Integer> unaryOperator, int i) {
        return this.m_7702346(string, m_7214171(Integer::parseInt), unaryOperator, Objects::toString, i);
    }

    protected long m_5343429(String string, long l) {
        return this.m_3810096(string, m_7214171(Long::parseLong), l);
    }

    protected boolean m_7192667(String string, boolean bl) {
        return this.m_3810096(string, Boolean::valueOf, bl);
    }

    protected C_9624354<T>.C_4021190<Boolean> m_2788375(String string, boolean bl) {
        return this.m_2592952(string, Boolean::valueOf, bl);
    }

    @Nullable
    protected Boolean m_8956322(String string) {
        return this.m_4552725(string, Boolean::valueOf);
    }

    protected Properties m_1423762() {
        Properties properties = new Properties();
        properties.putAll(this.f_7932004);
        return properties;
    }

    protected abstract T m_7397506(Properties properties);

    public class C_4021190<V> implements Supplier<V> {
        private final String f_4163448;
        private final V f_5052456;
        private final Function<V, String> f_4091580;

        private C_4021190(String string, V object, Function<V, String> function) {
            this.f_4163448 = string;
            this.f_5052456 = object;
            this.f_4091580 = function;
        }

        @Override
        public V get() {
            return this.f_5052456;
        }

        public T m_8169709(V object) {
            Properties properties = C_9624354.this.m_1423762();
            properties.put(this.f_4163448, this.f_4091580.apply(object));
            return C_9624354.this.m_7397506(properties);
        }
    }
}

