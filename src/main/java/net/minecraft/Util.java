package net.minecraft;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.util.concurrent.MoreExecutors;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.Hash.Strategy;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.security.AccessController;
import java.security.PrivilegedActionException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.lookup.StrSubstitutor;

public class Util {
    static final Logger LOGGER = LogManager.getLogger();
    private static final int DEFAULT_MAX_THREADS = 255;
    private static final String MAX_THREADS_SYSTEM_PROPERTY = "max.bg.threads";
    private static final AtomicInteger WORKER_COUNT = new AtomicInteger(1);
    private static final ExecutorService BOOTSTRAP_EXECUTOR = makeExecutor("Bootstrap");
    private static final ExecutorService BACKGROUND_EXECUTOR = makeExecutor("Main");
    private static final ExecutorService IO_POOL = makeIoExecutor();
    public static LongSupplier timeSource = System::nanoTime;
    public static final UUID NIL_UUID = new UUID(0L, 0L);
    public static final FileSystemProvider ZIP_FILE_SYSTEM_PROVIDER = FileSystemProvider.installedProviders()
        .stream()
        .filter(systemProvider -> systemProvider.getScheme().equalsIgnoreCase("jar"))
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("No jar file system provider found"));
    private static Consumer<String> thePauser = msg -> {};

    public static void preInitLog4j() {
    }

    public static <K, V> Collector<Entry<? extends K, ? extends V>, ?, Map<K, V>> toMap() {
        return Collectors.toMap(Entry::getKey, Entry::getValue);
    }

    public static <T extends Comparable<T>> String getPropertyName(Property<T> property, Object value) {
        return property.getName((T)value);
    }

    public static String makeDescriptionId(String type, @Nullable ResourceLocation id) {
        return id == null ? type + ".unregistered_sadface" : type + "." + id.getNamespace() + "." + id.getPath().replace('/', '.');
    }

    public static long getMillis() {
        return getNanos() / 1000000L;
    }

    public static long getNanos() {
        return timeSource.getAsLong();
    }

    public static long getEpochMillis() {
        return Instant.now().toEpochMilli();
    }

    private static ExecutorService makeExecutor(String serviceName) {
        int i = Mth.clamp(Runtime.getRuntime().availableProcessors() - 1, 1, getMaxThreads());
        ExecutorService executorService;
        if (i <= 0) {
            executorService = MoreExecutors.newDirectExecutorService();
        } else {
            executorService = new ForkJoinPool(i, pool -> {
                ForkJoinWorkerThread forkJoinWorkerThread = new ForkJoinWorkerThread(pool) {
                    @Override
                    protected void onTermination(Throwable throwOnTermination) {
                        if (throwOnTermination != null) {
                            Util.LOGGER.warn("{} died", this.getName(), throwOnTermination);
                        } else {
                            Util.LOGGER.debug("{} shutdown", this.getName());
                        }

                        super.onTermination(throwOnTermination);
                    }
                };
                forkJoinWorkerThread.setName("Worker-" + serviceName + "-" + WORKER_COUNT.getAndIncrement());
                return forkJoinWorkerThread;
            }, Util::onThreadException, true);
        }

        return executorService;
    }

    private static int getMaxThreads() {
        String string = System.getProperty("max.bg.threads");
        if (string != null) {
            try {
                int i = Integer.parseInt(string);
                if (i >= 1 && i <= 255) {
                    return i;
                }

                LOGGER.error("Wrong {} property value '{}'. Should be an integer value between 1 and {}.", "max.bg.threads", string, 255);
            } catch (NumberFormatException numberFormatException) {
                LOGGER.error("Could not parse {} property value '{}'. Should be an integer value between 1 and {}.", "max.bg.threads", string, 255);
            }
        }

        return 255;
    }

    public static ExecutorService bootstrapExecutor() {
        return BOOTSTRAP_EXECUTOR;
    }

    public static ExecutorService backgroundExecutor() {
        return BACKGROUND_EXECUTOR;
    }

    public static ExecutorService ioPool() {
        return IO_POOL;
    }

    public static void shutdownExecutors() {
        shutdownExecutor(BACKGROUND_EXECUTOR);
        shutdownExecutor(IO_POOL);
    }

    private static void shutdownExecutor(ExecutorService service) {
        service.shutdown();

        boolean bl;
        try {
            bl = service.awaitTermination(3L, TimeUnit.SECONDS);
        } catch (InterruptedException interruptedException) {
            bl = false;
        }

        if (!bl) {
            service.shutdownNow();
        }
    }

    private static ExecutorService makeIoExecutor() {
        return Executors.newCachedThreadPool(terminationException -> {
            Thread thread = new Thread(terminationException);
            thread.setName("IO-Worker-" + WORKER_COUNT.getAndIncrement());
            thread.setUncaughtExceptionHandler(Util::onThreadException);
            return thread;
        });
    }

    public static <T> CompletableFuture<T> failedFuture(Throwable terminationException) {
        CompletableFuture<T> completableFuture = new CompletableFuture<>();
        completableFuture.completeExceptionally(terminationException);
        return completableFuture;
    }

    public static void throwAsRuntime(Throwable throwable) {
        throw throwable instanceof RuntimeException ? (RuntimeException)throwable : new RuntimeException(throwable);
    }

    private static void onThreadException(Thread thread, Throwable throwable) {
        pauseInIde(throwable);
        if (throwable instanceof CompletionException) {
            throwable = throwable.getCause();
        }

        if (throwable instanceof ReportedException) {
            Bootstrap.realStdoutPrintln(((ReportedException)throwable).getReport().getFriendlyReport());
            System.exit(-1);
        }

        LOGGER.error(String.format("Caught exception in thread %s", thread), throwable);
    }

    @Nullable
    public static Type<?> fetchChoiceType(TypeReference type, String choiceName) {
        return !SharedConstants.CHECK_DATA_FIXER_SCHEMA ? null : doFetchChoiceType(type, choiceName);
    }

    @Nullable
    private static Type<?> doFetchChoiceType(TypeReference type, String choiceName) {
        Type<?> type2 = null;

        try {
            type2 = DataFixers.getDataFixer()
                .getSchema(DataFixUtils.makeKey(SharedConstants.getCurrentVersion().getWorldVersion()))
                .getChoiceType(type, choiceName);
        } catch (IllegalArgumentException illegalArgumentException) {
            LOGGER.error("No data fixer registered for {}", choiceName);
            if (SharedConstants.IS_RUNNING_IN_IDE) {
                throw illegalArgumentException;
            }
        }

        return type2;
    }

    public static Runnable wrapThreadWithTaskName(String name, Runnable task) {
        return SharedConstants.IS_RUNNING_IN_IDE ? () -> {
            Thread thread = Thread.currentThread();
            String string2 = thread.getName();
            thread.setName(name);

            try {
                task.run();
            } finally {
                thread.setName(string2);
            }
        } : task;
    }

    public static <V> Supplier<V> wrapThreadWithTaskName(String name, Supplier<V> task) {
        return SharedConstants.IS_RUNNING_IN_IDE ? () -> {
            Thread thread = Thread.currentThread();
            String string2 = thread.getName();
            thread.setName(name);

            try {
                return task.get();
            } finally {
                thread.setName(string2);
            }
        } : task;
    }

    public static Util.OS getPlatform() {
        String string = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (string.contains("win")) {
            return Util.OS.WINDOWS;
        } else if (string.contains("mac")) {
            return Util.OS.OSX;
        } else if (string.contains("solaris")) {
            return Util.OS.SOLARIS;
        } else if (string.contains("sunos")) {
            return Util.OS.SOLARIS;
        } else if (string.contains("linux")) {
            return Util.OS.LINUX;
        } else {
            return string.contains("unix") ? Util.OS.LINUX : Util.OS.UNKNOWN;
        }
    }

    public static Stream<String> getVmArguments() {
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        return runtimeMXBean.getInputArguments().stream().filter(arg -> arg.startsWith("-X"));
    }

    public static <T> T lastOf(List<T> list) {
        return list.get(list.size() - 1);
    }

    public static <T> T findNextInIterable(Iterable<T> iterable, @Nullable T element) {
        Iterator<T> iterator = iterable.iterator();
        T object = iterator.next();
        if (element != null) {
            T object2 = object;

            while (object2 != element) {
                if (iterator.hasNext()) {
                    object2 = iterator.next();
                }
            }

            if (iterator.hasNext()) {
                return iterator.next();
            }
        }

        return object;
    }

    public static <T> T findPreviousInIterable(Iterable<T> iterable, @Nullable T current) {
        Iterator<T> iterator = iterable.iterator();
        T object = null;

        while (iterator.hasNext()) {
            T object2 = iterator.next();
            if (object2 == current) {
                if (object == null) {
                    object = iterator.hasNext() ? Iterators.getLast(iterator) : current;
                }
                break;
            }

            object = object2;
        }

        return object;
    }

    public static <T> T make(Supplier<T> supplier) {
        return supplier.get();
    }

    public static <T> T make(T object, Consumer<T> consumer) {
        consumer.accept(object);
        return object;
    }

    public static <K> Strategy<K> identityStrategy() {
        return Util.IdentityStrategy.INSTANCE;
    }

    /**
     * Takes a list of futures and returns a future of list that completes when all of them succeed or any of them error,
     */
    public static <V> CompletableFuture<List<V>> sequence(List<? extends CompletableFuture<? extends V>> futures) {
        return futures.stream()
            .reduce(CompletableFuture.completedFuture(Lists.newArrayList()), (future2, future3) -> future3.thenCombine(future2, (object, list) -> {
                List<V> list2 = Lists.newArrayListWithCapacity(list.size() + 1);
                list2.addAll(list);
                list2.add((V)object);
                return list2;
            }), (completableFuture, completableFuture2) -> completableFuture.thenCombine(completableFuture2, (list, list2) -> {
                List<V> list3 = Lists.newArrayListWithCapacity(list.size() + list2.size());
                list3.addAll(list);
                list3.addAll(list2);
                return list3;
            }));
    }

    public static <V> CompletableFuture<List<V>> sequenceFailFast(List<? extends CompletableFuture<? extends V>> completableFutures) {
        List<V> list = Lists.newArrayListWithCapacity(completableFutures.size());
        CompletableFuture<?>[] completableFutures2 = new CompletableFuture[completableFutures.size()];
        CompletableFuture<Void> completableFuture = new CompletableFuture<>();
        completableFutures.forEach(completableFuture2 -> {
            int i = list.size();
            list.add(null);
            completableFutures2[i] = completableFuture2.whenComplete((object, throwable) -> {
                if (throwable != null) {
                    completableFuture.completeExceptionally(throwable);
                } else {
                    list.set(i, (V)object);
                }
            });
        });
        return CompletableFuture.allOf(completableFutures2).applyToEither(completableFuture, void_ -> list);
    }

    public static <T> Stream<T> toStream(Optional<? extends T> optional) {
        return DataFixUtils.orElseGet(optional.map(Stream::of), Stream::empty);
    }

    public static <T> Optional<T> ifElse(Optional<T> opt, Consumer<T> consumer, Runnable orElse) {
        if (opt.isPresent()) {
            consumer.accept(opt.get());
        } else {
            orElse.run();
        }

        return opt;
    }

    public static Runnable name(Runnable runnable, Supplier<String> supplier) {
        return runnable;
    }

    public static void logAndPauseIfInIde(String error) {
        LOGGER.error(error);
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            doPause(error);
        }
    }

    public static void logAndPauseIfInIde(String msg, Throwable err) {
        LOGGER.error(msg, err);
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            doPause(msg);
        }
    }

    public static <T extends Throwable> T pauseInIde(T throwable) {
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            LOGGER.error("Trying to throw a fatal exception, pausing in IDE", throwable);
            doPause(throwable.getMessage());
        }

        return throwable;
    }

    public static void setPause(Consumer<String> thePauser) {
        Util.thePauser = thePauser;
    }

    private static void doPause(String msg) {
        Instant instant = Instant.now();
        LOGGER.warn("Did you remember to set a breakpoint here?");
        boolean bl = Duration.between(instant, Instant.now()).toMillis() > 500L;
        if (!bl) {
            thePauser.accept(msg);
        }
    }

    public static String describeError(Throwable throwable) {
        if (throwable.getCause() != null) {
            return describeError(throwable.getCause());
        } else {
            return throwable.getMessage() != null ? throwable.getMessage() : throwable.toString();
        }
    }

    public static <T> T getRandom(T[] selections, Random rand) {
        return selections[rand.nextInt(selections.length)];
    }

    public static int getRandom(int[] selections, Random rand) {
        return selections[rand.nextInt(selections.length)];
    }

    public static <T> T getRandom(List<T> selections, Random random) {
        return selections.get(random.nextInt(selections.size()));
    }

    private static BooleanSupplier createRenamer(final Path filePath, final Path newName) {
        return new BooleanSupplier() {
            @Override
            public boolean getAsBoolean() {
                try {
                    Files.move(filePath, newName);
                    return true;
                } catch (IOException iOException) {
                    Util.LOGGER.error("Failed to rename", iOException);
                    return false;
                }
            }

            @Override
            public String toString() {
                return "rename " + filePath + " to " + newName;
            }
        };
    }

    private static BooleanSupplier createDeleter(final Path filePath) {
        return new BooleanSupplier() {
            @Override
            public boolean getAsBoolean() {
                try {
                    Files.deleteIfExists(filePath);
                    return true;
                } catch (IOException iOException) {
                    Util.LOGGER.warn("Failed to delete", iOException);
                    return false;
                }
            }

            @Override
            public String toString() {
                return "delete old " + filePath;
            }
        };
    }

    private static BooleanSupplier createFileDeletedCheck(final Path filePath) {
        return new BooleanSupplier() {
            @Override
            public boolean getAsBoolean() {
                return !Files.exists(filePath);
            }

            @Override
            public String toString() {
                return "verify that " + filePath + " is deleted";
            }
        };
    }

    private static BooleanSupplier createFileCreatedCheck(final Path filePath) {
        return new BooleanSupplier() {
            @Override
            public boolean getAsBoolean() {
                return Files.isRegularFile(filePath);
            }

            @Override
            public String toString() {
                return "verify that " + filePath + " is present";
            }
        };
    }

    private static boolean executeInSequence(BooleanSupplier... suppliers) {
        for (BooleanSupplier booleanSupplier : suppliers) {
            if (!booleanSupplier.getAsBoolean()) {
                LOGGER.warn("Failed to execute {}", booleanSupplier);
                return false;
            }
        }

        return true;
    }

    private static boolean runWithRetries(int maxTries, String actionName, BooleanSupplier... suppliers) {
        for (int i = 0; i < maxTries; i++) {
            if (executeInSequence(suppliers)) {
                return true;
            }

            LOGGER.error("Failed to {}, retrying {}/{}", actionName, i, maxTries);
        }

        LOGGER.error("Failed to {}, aborting, progress might be lost", actionName);
        return false;
    }

    public static void safeReplaceFile(File current, File latest, File oldBackup) {
        safeReplaceFile(current.toPath(), latest.toPath(), oldBackup.toPath());
    }

    public static void safeReplaceFile(Path current, Path latest, Path oldBackup) {
        int i = 10;
        if (!Files.exists(current)
            || runWithRetries(10, "create backup " + oldBackup, createDeleter(oldBackup), createRenamer(current, oldBackup), createFileCreatedCheck(oldBackup))
            )
         {
            if (runWithRetries(10, "remove old " + current, createDeleter(current), createFileDeletedCheck(current))) {
                if (!runWithRetries(10, "replace " + current + " with " + latest, createRenamer(latest, current), createFileCreatedCheck(current))) {
                    runWithRetries(10, "restore " + current + " from " + oldBackup, createRenamer(oldBackup, current), createFileCreatedCheck(current));
                }
            }
        }
    }

    public static int offsetByCodepoints(String text, int cursorPos, int direction) {
        int i = text.length();
        if (direction >= 0) {
            for (int j = 0; cursorPos < i && j < direction; j++) {
                if (Character.isHighSurrogate(text.charAt(cursorPos++)) && cursorPos < i && Character.isLowSurrogate(text.charAt(cursorPos))) {
                    cursorPos++;
                }
            }
        } else {
            for (int k = direction; cursorPos > 0 && k < 0; k++) {
                if (Character.isLowSurrogate(text.charAt(--cursorPos)) && cursorPos > 0 && Character.isHighSurrogate(text.charAt(cursorPos - 1))) {
                    cursorPos--;
                }
            }
        }

        return cursorPos;
    }

    public static Consumer<String> prefix(String prefix, Consumer<String> consumer) {
        return msg -> consumer.accept(prefix + msg);
    }

    public static DataResult<int[]> fixedSize(IntStream stream, int size) {
        int[] is = stream.limit(size + 1).toArray();
        if (is.length != size) {
            String string = "Input is not a list of " + size + " ints";
            return is.length >= size ? DataResult.error(string, Arrays.copyOf(is, size)) : DataResult.error(string);
        } else {
            return DataResult.success(is);
        }
    }

    public static <T> DataResult<List<T>> fixedSize(List<T> list, int expectedSize) {
        if (list.size() != expectedSize) {
            String string = "Input is not a list of " + expectedSize + " elements";
            return list.size() >= expectedSize ? DataResult.error(string, list.subList(0, expectedSize)) : DataResult.error(string);
        } else {
            return DataResult.success(list);
        }
    }

    public static void startTimerHackThread() {
        Thread thread = new Thread("Timer hack thread") {
            @Override
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(2147483647L);
                    } catch (InterruptedException interruptedException) {
                        Util.LOGGER.warn("Timer hack thread interrupted, that really should not happen");
                        return;
                    }
                }
            }
        };
        thread.setDaemon(true);
        thread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
        thread.start();
    }

    public static void copyBetweenDirs(Path fromDirectory, Path toDirectory, Path filePath) throws IOException {
        Path path = fromDirectory.relativize(filePath);
        Path path2 = toDirectory.resolve(path);
        Files.copy(filePath, path2);
    }

    public static String sanitizeName(String fileName, CharPredicate characterValidator) {
        return fileName.toLowerCase(Locale.ROOT)
            .chars()
            .mapToObj(strChar -> characterValidator.test((char)strChar) ? Character.toString((char)strChar) : "_")
            .collect(Collectors.joining());
    }

    public static <T, R> Function<T, R> memoize(final Function<T, R> memoFunction) {
        return new Function<T, R>() {
            private final Map<T, R> cache = Maps.newHashMap();

            @Override
            public R apply(T key) {
                return this.cache.computeIfAbsent(key, memoFunction);
            }

            @Override
            public String toString() {
                return "memoize/1[function=" + memoFunction + ", size=" + this.cache.size() + "]";
            }
        };
    }

    public static <T, U, R> BiFunction<T, U, R> memoize(final BiFunction<T, U, R> memoBiFunction) {
        return new BiFunction<T, U, R>() {
            private final Map<Pair<T, U>, R> cache = Maps.newHashMap();

            @Override
            public R apply(T key1, U key2) {
                return this.cache.computeIfAbsent(Pair.of(key1, key2), pair -> memoBiFunction.apply(pair.getFirst(), pair.getSecond()));
            }

            @Override
            public String toString() {
                return "memoize/2[function=" + memoBiFunction + ", size=" + this.cache.size() + "]";
            }
        };
    }

    static {
        System.setProperty("log4j2.formatMsgNoLookups", "true");
        LoggerContext loggerContext = LoggerContext.getContext(false);
        PropertyChangeListener propertyChangeListener = propertyChangeEvent -> {
            Configuration configuration = loggerContext.getConfiguration();
            if (configuration != null) {
                StrSubstitutor strSubstitutor = configuration.getStrSubstitutor();
                if (strSubstitutor != null) {
                    strSubstitutor.setVariableResolver(null);
                }
            }
        };
        propertyChangeListener.propertyChange(null);
        loggerContext.addPropertyChangeListener(propertyChangeListener);
    }

    enum IdentityStrategy implements Strategy<Object> {
        INSTANCE;

        @Override
        public int hashCode(Object object) {
            return System.identityHashCode(object);
        }

        @Override
        public boolean equals(Object thiz, Object other) {
            return thiz == other;
        }
    }

    public enum OS {
        LINUX("linux"),
        SOLARIS("solaris"),
        WINDOWS("windows") {
            @Override
            protected String[] getOpenUrlArguments(URL url) {
                return new String[]{"rundll32", "url.dll,FileProtocolHandler", url.toString()};
            }
        },
        OSX("mac") {
            @Override
            protected String[] getOpenUrlArguments(URL url) {
                return new String[]{"open", url.toString()};
            }
        },
        UNKNOWN("unknown");

        private final String telemetryName;

        OS(String telemetryName) {
            this.telemetryName = telemetryName;
        }

        public void openUrl(URL url) {
            try {
                Process process = AccessController.doPrivileged(() -> Runtime.getRuntime().exec(this.getOpenUrlArguments(url)));

                for (String string : IOUtils.readLines(process.getErrorStream())) {
                    Util.LOGGER.error(string);
                }

                process.getInputStream().close();
                process.getErrorStream().close();
                process.getOutputStream().close();
            } catch (PrivilegedActionException | IOException exception) {
                Util.LOGGER.error("Couldn't open url '{}'", url, exception);
            }
        }

        public void openUri(URI uri) {
            try {
                this.openUrl(uri.toURL());
            } catch (MalformedURLException malformedURLException) {
                Util.LOGGER.error("Couldn't open uri '{}'", uri, malformedURLException);
            }
        }

        public void openFile(File file) {
            try {
                this.openUrl(file.toURI().toURL());
            } catch (MalformedURLException malformedURLException) {
                Util.LOGGER.error("Couldn't open file '{}'", file, malformedURLException);
            }
        }

        protected String[] getOpenUrlArguments(URL url) {
            String string = url.toString();
            if ("file".equals(url.getProtocol())) {
                string = string.replace("file:", "file://");
            }

            return new String[]{"xdg-open", string};
        }

        public void openUri(String uri) {
            try {
                this.openUrl(new URI(uri).toURL());
            } catch (URISyntaxException | MalformedURLException | IllegalArgumentException exception) {
                Util.LOGGER.error("Couldn't open uri '{}'", uri, exception);
            }
        }

        public String telemetryName() {
            return this.telemetryName;
        }
    }
}

