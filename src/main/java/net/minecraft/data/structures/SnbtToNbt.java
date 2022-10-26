package net.minecraft.data.structures;

import com.google.common.collect.Lists;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class SnbtToNbt implements DataProvider {
    @Nullable
    private static final Path DUMP_SNBT_TO = null;
    private static final Logger LOGGER = LogUtils.getLogger();
    private final PackOutput output;
    private final Iterable<Path> inputFolders;
    private final List<Filter> filters = Lists.newArrayList();

    public SnbtToNbt(PackOutput packOutput, Iterable<Path> iterable) {
        this.output = packOutput;
        this.inputFolders = iterable;
    }

    public SnbtToNbt addFilter(Filter filter) {
        this.filters.add(filter);
        return this;
    }

    private CompoundTag applyFilters(String string, CompoundTag compoundTag) {
        CompoundTag compoundTag2 = compoundTag;

        Filter filter;
        for(Iterator var4 = this.filters.iterator(); var4.hasNext(); compoundTag2 = filter.apply(string, compoundTag2)) {
            filter = (Filter)var4.next();
        }

        return compoundTag2;
    }

    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        Path path = this.output.getOutputFolder();
        List<CompletableFuture<?>> list = Lists.newArrayList();
        Iterator var4 = this.inputFolders.iterator();

        while(var4.hasNext()) {
            Path path2 = (Path)var4.next();
            list.add(CompletableFuture.supplyAsync(() -> {
                try {
                    Stream<Path> stream = Files.walk(path2);

                    CompletableFuture var5;
                    try {
                        var5 = CompletableFuture.allOf((CompletableFuture[])stream.filter((pathx) -> {
                            return pathx.toString().endsWith(".snbt");
                        }).map((path3) -> {
                            return CompletableFuture.runAsync(() -> {
                                TaskResult taskResult = this.readStructure(path3, this.getName(path2, path3));
                                this.storeStructureIfChanged(cachedOutput, taskResult, path);
                            }, Util.backgroundExecutor());
                        }).toArray((i) -> {
                            return new CompletableFuture[i];
                        }));
                    } catch (Throwable var8) {
                        if (stream != null) {
                            try {
                                stream.close();
                            } catch (Throwable var7) {
                                var8.addSuppressed(var7);
                            }
                        }

                        throw var8;
                    }

                    if (stream != null) {
                        stream.close();
                    }

                    return var5;
                } catch (Exception var9) {
                    throw new RuntimeException("Failed to read structure input directory, aborting", var9);
                }
            }, Util.backgroundExecutor()).thenCompose((completableFuture) -> {
                return completableFuture;
            }));
        }

        return Util.sequenceFailFast(list);
    }

    public final String getName() {
        return "SNBT -> NBT";
    }

    private String getName(Path path, Path path2) {
        String string = path.relativize(path2).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".snbt".length());
    }

    private TaskResult readStructure(Path path, String string) {
        try {
            BufferedReader bufferedReader = Files.newBufferedReader(path);

            TaskResult var11;
            try {
                String string2 = IOUtils.toString((Reader)bufferedReader);
                CompoundTag compoundTag = this.applyFilters(string, NbtUtils.snbtToStructure(string2));
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                HashingOutputStream hashingOutputStream = new HashingOutputStream(Hashing.sha1(), byteArrayOutputStream);
                NbtIo.writeCompressed(compoundTag, (OutputStream)hashingOutputStream);
                byte[] bs = byteArrayOutputStream.toByteArray();
                HashCode hashCode = hashingOutputStream.hash();
                String string4;
                if (DUMP_SNBT_TO != null) {
                    string4 = NbtUtils.structureToSnbt(compoundTag);
                } else {
                    string4 = null;
                }

                var11 = new TaskResult(string, bs, string4, hashCode);
            } catch (Throwable var13) {
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable var12) {
                        var13.addSuppressed(var12);
                    }
                }

                throw var13;
            }

            if (bufferedReader != null) {
                bufferedReader.close();
            }

            return var11;
        } catch (Throwable var14) {
            throw new StructureConversionException(path, var14);
        }
    }

    private void storeStructureIfChanged(CachedOutput cachedOutput, TaskResult taskResult, Path path) {
        Path path3;
        if (taskResult.snbtPayload != null) {
            path3 = DUMP_SNBT_TO.resolve(taskResult.name + ".snbt");

            try {
                NbtToSnbt.writeSnbt(CachedOutput.NO_CACHE, path3, taskResult.snbtPayload);
            } catch (IOException var7) {
                LOGGER.error("Couldn't write structure SNBT {} at {}", taskResult.name, path3, var7);
            }
        }

        path3 = path.resolve(taskResult.name + ".nbt");

        try {
            cachedOutput.writeIfNeeded(path3, taskResult.payload, taskResult.hash);
        } catch (IOException var6) {
            LOGGER.error("Couldn't write structure {} at {}", taskResult.name, path3, var6);
        }

    }

    @FunctionalInterface
    public interface Filter {
        CompoundTag apply(String var1, CompoundTag var2);
    }

    static record TaskResult(String name, byte[] payload, @Nullable String snbtPayload, HashCode hash) {
        TaskResult(String string, byte[] bs, @Nullable String string2, HashCode hashCode) {
            this.name = string;
            this.payload = bs;
            this.snbtPayload = string2;
            this.hash = hashCode;
        }

        public String name() {
            return this.name;
        }

        public byte[] payload() {
            return this.payload;
        }

        @Nullable
        public String snbtPayload() {
            return this.snbtPayload;
        }

        public HashCode hash() {
            return this.hash;
        }
    }

    static class StructureConversionException extends RuntimeException {
        public StructureConversionException(Path path, Throwable throwable) {
            super(path.toAbsolutePath().toString(), throwable);
        }
    }
}

