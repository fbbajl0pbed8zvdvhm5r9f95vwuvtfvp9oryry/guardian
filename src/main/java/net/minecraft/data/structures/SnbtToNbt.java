package net.minecraft.data.structures;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SnbtToNbt implements DataProvider {
    @Nullable
    private static final Path DUMP_SNBT_TO = null;
    private static final Logger LOGGER = LogManager.getLogger();
    private final DataGenerator generator;
    private final List<Filter> filters = Lists.newArrayList();

    public SnbtToNbt(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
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

    public void run(HashCache hashCache) throws IOException {
        Path path = this.generator.getOutputFolder();
        List<CompletableFuture<TaskResult>> list = Lists.newArrayList();
        Iterator var4 = this.generator.getInputFolders().iterator();

        while(var4.hasNext()) {
            Path path2 = (Path)var4.next();
            Files.walk(path2).filter((pathx) -> {
                return pathx.toString().endsWith(".snbt");
            }).forEach((path2x) -> {
                list.add(CompletableFuture.supplyAsync(() -> {
                    return this.readStructure(path2x, this.getName(path2, path2x));
                }, Util.backgroundExecutor()));
            });
        }

        boolean bl = false;
        Iterator var10 = list.iterator();

        while(var10.hasNext()) {
            CompletableFuture<TaskResult> completableFuture = (CompletableFuture)var10.next();

            try {
                this.storeStructureIfChanged(hashCache, (TaskResult)completableFuture.get(), path);
            } catch (Exception var8) {
                LOGGER.error((String)"Failed to process structure", (Throwable)var8);
                bl = true;
            }
        }

        if (bl) {
            throw new IllegalStateException("Failed to convert all structures, aborting");
        }
    }

    public String getName() {
        return "SNBT -> NBT";
    }

    private String getName(Path path, Path path2) {
        String string = path.relativize(path2).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".snbt".length());
    }

    private TaskResult readStructure(Path path, String string) {
        try {
            BufferedReader bufferedReader = Files.newBufferedReader(path);
            Throwable var4 = null;

            TaskResult var11;
            try {
                String string2 = IOUtils.toString((Reader)bufferedReader);
                CompoundTag compoundTag = this.applyFilters(string, NbtUtils.snbtToStructure(string2));
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                NbtIo.writeCompressed(compoundTag, (OutputStream)byteArrayOutputStream);
                byte[] bs = byteArrayOutputStream.toByteArray();
                String string3 = SHA1.hashBytes(bs).toString();
                String string5;
                if (DUMP_SNBT_TO != null) {
                    string5 = NbtUtils.structureToSnbt(compoundTag);
                } else {
                    string5 = null;
                }

                var11 = new TaskResult(string, bs, string5, string3);
            } catch (Throwable var21) {
                var4 = var21;
                throw var21;
            } finally {
                if (bufferedReader != null) {
                    if (var4 != null) {
                        try {
                            bufferedReader.close();
                        } catch (Throwable var20) {
                            var4.addSuppressed(var20);
                        }
                    } else {
                        bufferedReader.close();
                    }
                }

            }

            return var11;
        } catch (Throwable var23) {
            throw new StructureConversionException(path, var23);
        }
    }

    private void storeStructureIfChanged(HashCache hashCache, TaskResult taskResult, Path path) {
        Path path3;
        if (taskResult.snbtPayload != null) {
            path3 = DUMP_SNBT_TO.resolve(taskResult.name + ".snbt");

            try {
                NbtToSnbt.writeSnbt(path3, taskResult.snbtPayload);
            } catch (IOException var18) {
                LOGGER.error((String)"Couldn't write structure SNBT {} at {}", (Object)taskResult.name, path3, var18);
            }
        }

        path3 = path.resolve(taskResult.name + ".nbt");

        try {
            if (!Objects.equals(hashCache.getHash(path3), taskResult.hash) || !Files.exists(path3, new LinkOption[0])) {
                Files.createDirectories(path3.getParent());
                OutputStream outputStream = Files.newOutputStream(path3);
                Throwable var6 = null;

                try {
                    outputStream.write(taskResult.payload);
                } catch (Throwable var17) {
                    var6 = var17;
                    throw var17;
                } finally {
                    if (outputStream != null) {
                        if (var6 != null) {
                            try {
                                outputStream.close();
                            } catch (Throwable var16) {
                                var6.addSuppressed(var16);
                            }
                        } else {
                            outputStream.close();
                        }
                    }

                }
            }

            hashCache.putNew(path3, taskResult.hash);
        } catch (IOException var20) {
            LOGGER.error((String)"Couldn't write structure {} at {}", (Object)taskResult.name, path3, var20);
        }

    }

    static class StructureConversionException extends RuntimeException {
        public StructureConversionException(Path path, Throwable throwable) {
            super(path.toAbsolutePath().toString(), throwable);
        }
    }

    @FunctionalInterface
    public interface Filter {
        CompoundTag apply(String var1, CompoundTag var2);
    }

    static class TaskResult {
        private final String name;
        private final byte[] payload;
        @Nullable
        private final String snbtPayload;
        private final String hash;

        public TaskResult(String string, byte[] bs, @Nullable String string2, String string3) {
            this.name = string;
            this.payload = bs;
            this.snbtPayload = string2;
            this.hash = string3;
        }
    }
}

