package net.minecraft.util;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.MoreExecutors;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import it.unimi.dsi.fastutil.Hash.Strategy;
import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.AccessController;
import java.security.PrivilegedActionException;
import java.time.Instant;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;
import net.minecraft.state.property.Property;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Utils {
    private static final AtomicInteger f_51311762 = new AtomicInteger(1);
    private static final ExecutorService f_36252375 = m_54604955();
    public static LongSupplier time = System::nanoTime;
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

    public static long getTimeMillis() {
        return getTimeNanos() / 1000000L;
    }

    public static long getTimeNanos() {
        return time.getAsLong();
    }

    public static long getEpochMillis() {
        return Instant.now().toEpochMilli();
    }

    private static ExecutorService m_54604955() {
        int i = MathHelper.clamp(Runtime.getRuntime().availableProcessors() - 1, 1, 7);
        ExecutorService executorService;
        if (i <= 0) {
            executorService = MoreExecutors.newDirectExecutorService();
        } else {
            executorService = new ForkJoinPool(i, forkJoinPool -> {
                ForkJoinWorkerThread forkJoinWorkerThread = new ForkJoinWorkerThread(forkJoinPool) {};
                forkJoinWorkerThread.setName("Server-Worker-" + f_51311762.getAndIncrement());
                return forkJoinWorkerThread;
            }, (thread, throwable) -> {
                if (throwable instanceof CompletionException) {
                    throwable = throwable.getCause();
                }

                if (throwable instanceof CrashException) {
                    Bootstrap.sysout(((CrashException)throwable).getReport().build());
                    System.exit(-1);
                }

                LOGGER.error(String.format("Caught exception in thread %s", thread), throwable);
            }, true);
        }

        return executorService;
    }

    public static Executor m_82786589() {
        return f_36252375;
    }

    public static void m_29048105() {
        f_36252375.shutdown();

        boolean bl;
        try {
            bl = f_36252375.awaitTermination(3L, TimeUnit.SECONDS);
        } catch (InterruptedException interruptedException) {
            bl = false;
        }

        if (!bl) {
            f_36252375.shutdownNow();
        }
    }

    @Environment(EnvType.CLIENT)
    public static <T> CompletableFuture<T> m_36221414(Throwable throwable) {
        CompletableFuture<T> completableFuture = new CompletableFuture<>();
        completableFuture.completeExceptionally(throwable);
        return completableFuture;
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

    public static Stream<String> getVmArguments() {
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        return runtimeMXBean.getInputArguments().stream().filter(string -> string.startsWith("-X"));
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

    public static <K> Strategy<K> identityStrategy() {
        return Utils.IdentityStrategy.INSTANCE;
    }

    public static <V> CompletableFuture<List<V>> m_53647348(List<? extends CompletableFuture<? extends V>> list) {
        List<V> list2 = Lists.newArrayListWithCapacity(list.size());
        CompletableFuture<?>[] completableFutures = new CompletableFuture[list.size()];
        CompletableFuture<Void> completableFuture = new CompletableFuture<>();
        list.forEach(completableFuture2 -> {
            int i = list2.size();
            list2.add(null);
            completableFutures[i] = completableFuture2.whenComplete((object, throwable) -> {
                if (throwable != null) {
                    completableFuture.completeExceptionally(throwable);
                } else {
                    list2.set(i, (V)object);
                }
            });
        });
        return CompletableFuture.allOf(completableFutures).applyToEither(completableFuture, void_ -> list2);
    }

    public static <T> Stream<T> m_96782896(Optional<? extends T> optional) {
        return DataFixUtils.orElseGet(optional.map(Stream::of), Stream::empty);
    }

    public static <T> Optional<T> m_03198809(Optional<T> optional, Consumer<T> consumer, Runnable runnable) {
        if (optional.isPresent()) {
            consumer.accept(optional.get());
        } else {
            runnable.run();
        }

        return optional;
    }

    public static Runnable m_33086432(Runnable runnable, Supplier<String> supplier) {
        return runnable;
    }

    public static Optional<UUID> m_21519516(String string, Dynamic<?> dynamic) {
        return dynamic.get(string + "Most")
            .asNumber()
            .flatMap(number -> dynamic.get(string + "Least").asNumber().map(number2 -> new UUID(number.longValue(), number2.longValue())));
    }

    public static <T> Dynamic<T> m_49420303(String string, UUID uUID, Dynamic<T> dynamic) {
        return dynamic.set(string + "Most", dynamic.createLong(uUID.getMostSignificantBits()))
            .set(string + "Least", dynamic.createLong(uUID.getLeastSignificantBits()));
    }

    enum IdentityStrategy implements Strategy<Object> {
        INSTANCE;

        @Override
        public int hashCode(Object object) {
            return System.identityHashCode(object);
        }

        @Override
        public boolean equals(Object object, Object object2) {
            return object == object2;
        }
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
        public void openUrl(URL uRL) {
            try {
                Process process = AccessController.doPrivileged(() -> Runtime.getRuntime().exec(this.getOpenUrlArgs(uRL)));

                for (String string : IOUtils.readLines(process.getErrorStream())) {
                    Utils.LOGGER.error(string);
                }

                process.getInputStream().close();
                process.getErrorStream().close();
                process.getOutputStream().close();
            } catch (PrivilegedActionException | IOException exception) {
                Utils.LOGGER.error("Couldn't open url '{}'", uRL, exception);
            }
        }

        @Environment(EnvType.CLIENT)
        public void openUri(URI uRI) {
            try {
                this.openUrl(uRI.toURL());
            } catch (MalformedURLException malformedURLException) {
                Utils.LOGGER.error("Couldn't open uri '{}'", uRI, malformedURLException);
            }
        }

        @Environment(EnvType.CLIENT)
        public void openFile(File file) {
            try {
                this.openUrl(file.toURI().toURL());
            } catch (MalformedURLException malformedURLException) {
                Utils.LOGGER.error("Couldn't open file '{}'", file, malformedURLException);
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
                Utils.LOGGER.error("Couldn't open uri '{}'", string, exception);
            }
        }
    }
}

