package net.minecraft.util;

import com.google.common.collect.Iterators;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.AccessController;
import java.security.PrivilegedActionException;
import java.security.PrivilegedExceptionAction;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.state.property.Property;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Utils {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern ILLEGAL_PATHS = Pattern.compile(
        ".*\\.|(?:CON|PRN|AUX|NUL|COM1|COM2|COM3|COM4|COM5|COM6|COM7|COM8|COM9|LPT1|LPT2|LPT3|LPT4|LPT5|LPT6|LPT7|LPT8|LPT9)(?:\\..*)?", 2
    );

    public static <K, V> Collector<Entry<? extends K, ? extends V>, ?, Map<K, V>> mapCollector() {
        return Collectors.toMap(Entry::getKey, Entry::getValue);
    }

    public static <T extends Comparable<T>> String getValueName(Property<T> property, Object object) {
        return property.getName((T)object);
    }

    public static String makeTranslationKey(String string, @Nullable Identifier identifier) {
        return identifier == null ? string + ".unregistered_sadface" : string + '.' + identifier.getNamespace() + '.' + identifier.getPath().replace('/', '.');
    }

    public static Utils.OperatingSystem getOS() {
        String string = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (string.contains("win")) {
            return Utils.OperatingSystem.WINDOWS;
        } else if (string.contains("mac")) {
            return Utils.OperatingSystem.MAC_OS_X;
        } else if (string.contains("solaris")) {
            return Utils.OperatingSystem.SOLARIS;
        } else if (string.contains("sunos")) {
            return Utils.OperatingSystem.SOLARIS;
        } else if (string.contains("linux")) {
            return Utils.OperatingSystem.LINUX;
        } else {
            return string.contains("unix") ? Utils.OperatingSystem.LINUX : Utils.OperatingSystem.UNKNOWN;
        }
    }

    public static boolean isNormalized(Path path) {
        Path path2 = path.normalize();
        return path2.equals(path);
    }

    public static boolean isLegalPath(Path path) {
        for (Path path2 : path) {
            if (ILLEGAL_PATHS.matcher(path2.toString()).matches()) {
                return false;
            }
        }

        return true;
    }

    public static Path m_60216741(Path path, String string, String string2) {
        String string3 = string + string2;
        Path path2 = Paths.get(string3);
        if (path2.endsWith(string2)) {
            throw new InvalidPathException(string3, "empty resource name");
        } else {
            return path.resolve(path2);
        }
    }

    @Nullable
    public static <V> V run(FutureTask<V> futureTask, Logger logger) {
        try {
            futureTask.run();
            return futureTask.get();
        } catch (ExecutionException executionException) {
            logger.fatal("Error executing task", executionException);
        } catch (InterruptedException interruptedException) {
            logger.fatal("Error executing task", interruptedException);
        }

        return null;
    }

    public static <T> T getLast(List<T> list) {
        return list.get(list.size() - 1);
    }

    public static <T> T findNext(Iterable<T> iterable, @Nullable T object) {
        Iterator<T> iterator = iterable.iterator();
        T object2 = iterator.next();
        if (object != null) {
            T object3 = object2;

            while (object3 != object) {
                if (iterator.hasNext()) {
                    object3 = iterator.next();
                }
            }

            if (iterator.hasNext()) {
                return iterator.next();
            }
        }

        return object2;
    }

    public static <T> T findPrevious(Iterable<T> iterable, @Nullable T object) {
        Iterator<T> iterator = iterable.iterator();
        T object2 = null;

        while (iterator.hasNext()) {
            T object3 = iterator.next();
            if (object3 == object) {
                if (object2 == null) {
                    object2 = iterator.hasNext() ? Iterators.getLast(iterator) : object;
                }
                break;
            }

            object2 = object3;
        }

        return object2;
    }

    public static <T> T make(Supplier<T> supplier) {
        return supplier.get();
    }

    public static <T> T make(T object, Consumer<T> consumer) {
        consumer.accept(object);
        return object;
    }

    public static <U> U m_35906685(Optional<? extends U> optional, U object) {
        return (U)(optional.isPresent() ? optional.get() : object);
    }

    public static <U> U m_74214186(Optional<? extends U> optional, Supplier<? extends U> supplier) {
        return (U)(optional.isPresent() ? optional.get() : supplier.get());
    }

    public static <U> Optional<U> m_86228526(Optional<? extends U> optional, Supplier<? extends Optional<? extends U>> supplier) {
        return optional.isPresent() ? optional.map(object -> (U)object) : supplier.get().map(object -> (U)object);
    }

    public static byte[] m_46264011(ByteBuffer byteBuffer) {
        byte[] bs;
        if (byteBuffer.hasArray()) {
            bs = byteBuffer.array();
        } else {
            bs = new byte[byteBuffer.capacity()];
            byteBuffer.get(bs, 0, bs.length);
        }

        return bs;
    }

    public enum OperatingSystem {
        LINUX,
        SOLARIS,
        WINDOWS {
            @Environment(EnvType.CLIENT)
            @Override
            protected String[] getOpenUrlArgs(URL uRL) {
                return new String[]{"rundll32", "url.dll,FileProtocolHandler", uRL.toString()};
            }
        },
        MAC_OS_X {
            @Environment(EnvType.CLIENT)
            @Override
            protected String[] getOpenUrlArgs(URL uRL) {
                return new String[]{"open", uRL.toString()};
            }
        },
        UNKNOWN;

        OperatingSystem() {
        }

        @Environment(EnvType.CLIENT)
        public void openUrl(final URL uRL) {
            try {
                Process process = AccessController.doPrivileged(new PrivilegedExceptionAction<Process>() {
                    public Process run() throws Exception {
                        return Runtime.getRuntime().exec(OperatingSystem.this.getOpenUrlArgs(uRL));
                    }
                });

                for (String string : IOUtils.readLines(process.getErrorStream())) {
                    Utils.LOGGER.error(string);
                }

                process.getInputStream().close();
                process.getErrorStream().close();
                process.getOutputStream().close();
            } catch (PrivilegedActionException | IOException exception) {
                Utils.LOGGER.error("Couldn't open url '" + uRL + "'", exception);
            }
        }

        @Environment(EnvType.CLIENT)
        public void openUri(URI uRI) {
            try {
                this.openUrl(uRI.toURL());
            } catch (MalformedURLException malformedURLException) {
                Utils.LOGGER.error("Couldn't open uri '" + uRI + "'", malformedURLException);
            }
        }

        @Environment(EnvType.CLIENT)
        public void openFile(File file) {
            try {
                this.openUrl(file.toURI().toURL());
            } catch (MalformedURLException malformedURLException) {
                Utils.LOGGER.error("Couldn't open file '" + file + "'", malformedURLException);
            }
        }

        @Environment(EnvType.CLIENT)
        protected String[] getOpenUrlArgs(URL uRL) {
            String string = uRL.toString();
            if ("file".equals(uRL.getProtocol())) {
                string = string.replace("file:", "file://");
            }

            return new String[]{"xdg-open", string};
        }

        @Environment(EnvType.CLIENT)
        public void openUri(String string) {
            try {
                this.openUrl(new URI(string).toURL());
            } catch (URISyntaxException | MalformedURLException | IllegalArgumentException exception) {
                Utils.LOGGER.error("Couldn't open uri '" + string + "'", exception);
            }
        }
    }
}

