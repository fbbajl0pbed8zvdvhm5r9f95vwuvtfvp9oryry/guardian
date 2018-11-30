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

public abstract class C_64770101<T extends C_64770101<T>> {
    private static final Logger f_23366701 = LogManager.getLogger();
    private final Properties f_36358950;

    public C_64770101(Properties properties) {
        this.f_36358950 = properties;
    }

    public static Properties m_26665718(Path path) {
        Properties properties = new Properties();

        try (InputStream inputStream = Files.newInputStream(path)) {
            properties.load(inputStream);
        } catch (IOException iOException) {
            f_23366701.error("Failed to load properties from file: " + path);
        }

        return properties;
    }

    public void m_24153047(Path path) {
        try (OutputStream outputStream = Files.newOutputStream(path)) {
            this.f_36358950.store(outputStream, "Minecraft server properties");
        } catch (IOException iOException) {
            f_23366701.error("Failed to store properties to file: " + path);
        }
    }

    private static <V extends Number> Function<String, V> m_70581881(Function<String, V> function) {
        return string -> {
            try {
                return function.apply(string);
            } catch (NumberFormatException numberFormatException) {
                return null;
            }
        };
    }

    protected static <V> Function<String, V> m_30175281(IntFunction<V> intFunction, Function<String, V> function) {
        return string -> {
            try {
                return intFunction.apply(Integer.parseInt(string));
            } catch (NumberFormatException numberFormatException) {
                return function.apply(string);
            }
        };
    }

    @Nullable
    private String m_76178116(String string) {
        return (String)this.f_36358950.get(string);
    }

    @Nullable
    protected <V> V m_09005098(String string, Function<String, V> function) {
        String string2 = this.m_76178116(string);
        if (string2 == null) {
            return null;
        }

        this.f_36358950.remove(string);
        return function.apply(string2);
    }

    protected <V> V m_05285247(String string, Function<String, V> function, Function<V, String> function2, V object) {
        String string2 = this.m_76178116(string);
        V object2 = MoreObjects.firstNonNull(string2 != null ? function.apply(string2) : null, object);
        this.f_36358950.put(string, function2.apply(object2));
        return object2;
    }

    protected <V> C_64770101<T>.C_17436636<V> m_42512135(String string, Function<String, V> function, Function<V, String> function2, V object) {
        String string2 = this.m_76178116(string);
        V object2 = MoreObjects.firstNonNull(string2 != null ? function.apply(string2) : null, object);
        this.f_36358950.put(string, function2.apply(object2));
        return new C_64770101.C_17436636<>(string, object2, function2);
    }

    protected <V> V m_40013623(String string, Function<String, V> function, UnaryOperator<V> unaryOperator, Function<V, String> function2, V object) {
        return this.m_05285247(string, stringx -> {
            V objectx = function.apply(stringx);
            return objectx != null ? unaryOperator.apply(objectx) : null;
        }, function2, object);
    }

    protected <V> V m_07504739(String string, Function<String, V> function, V object) {
        return this.m_05285247(string, function, Objects::toString, object);
    }

    protected <V> C_64770101<T>.C_17436636<V> m_95776428(String string, Function<String, V> function, V object) {
        return this.m_42512135(string, function, Objects::toString, object);
    }

    protected String m_66899950(String string, String string2) {
        return this.m_05285247(string, Function.identity(), Function.identity(), string2);
    }

    @Nullable
    protected String m_59456746(String string) {
        return this.m_09005098(string, Function.identity());
    }

    protected int m_09044456(String string, int i) {
        return this.m_07504739(string, m_70581881(Integer::parseInt), i);
    }

    protected C_64770101<T>.C_17436636<Integer> m_26358595(String string, int i) {
        return this.m_95776428(string, m_70581881(Integer::parseInt), i);
    }

    protected int m_99428872(String string, UnaryOperator<Integer> unaryOperator, int i) {
        return this.m_40013623(string, m_70581881(Integer::parseInt), unaryOperator, Objects::toString, i);
    }

    protected long m_14756857(String string, long l) {
        return this.m_07504739(string, m_70581881(Long::parseLong), l);
    }

    protected boolean m_82553917(String string, boolean bl) {
        return this.m_07504739(string, Boolean::valueOf, bl);
    }

    protected C_64770101<T>.C_17436636<Boolean> m_22595602(String string, boolean bl) {
        return this.m_95776428(string, Boolean::valueOf, bl);
    }

    @Nullable
    protected Boolean m_50760675(String string) {
        return this.m_09005098(string, Boolean::valueOf);
    }

    protected Properties m_12122954() {
        Properties properties = new Properties();
        properties.putAll(this.f_36358950);
        return properties;
    }

    protected abstract T m_25951590(Properties properties);

    public class C_17436636<V> implements Supplier<V> {
        private final String f_68188594;
        private final V f_68337657;
        private final Function<V, String> f_57161053;

        private C_17436636(String string, V object, Function<V, String> function) {
            this.f_68188594 = string;
            this.f_68337657 = object;
            this.f_57161053 = function;
        }

        @Override
        public V get() {
            return this.f_68337657;
        }

        public T m_14750434(V object) {
            Properties properties = C_64770101.this.m_12122954();
            properties.put(this.f_68188594, this.f_57161053.apply(object));
            return C_64770101.this.m_25951590(properties);
        }
    }
}

