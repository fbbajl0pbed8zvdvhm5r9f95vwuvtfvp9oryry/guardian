package net.minecraft.data.structures;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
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
    private final List<SnbtToNbt.Filter> filters = Lists.newArrayList();

    public SnbtToNbt(DataGenerator generator) {
        this.generator = generator;
    }

    public SnbtToNbt addFilter(SnbtToNbt.Filter filter) {
        this.filters.add(filter);
        return this;
    }

    private CompoundTag applyFilters(String fileName, CompoundTag tag) {
        CompoundTag compoundTag = tag;

        for (SnbtToNbt.Filter filter : this.filters) {
            compoundTag = filter.apply(fileName, compoundTag);
        }

        return compoundTag;
    }

    /**
     * Performs this provider's action.
     */
    @Override
    public void run(HashCache cache) throws IOException {
        Path path = this.generator.getOutputFolder();
        List<CompletableFuture<SnbtToNbt.TaskResult>> list = Lists.newArrayList();

        for (Path path2 : this.generator.getInputFolders()) {
            Files.walk(path2)
                .filter(pathx -> pathx.toString().endsWith(".snbt"))
                .forEach(
                    path2x -> list.add(CompletableFuture.supplyAsync(() -> this.readStructure(path2x, this.getName(path2, path2x)), Util.backgroundExecutor()))
                );
        }

        boolean bl = false;

        for (CompletableFuture<SnbtToNbt.TaskResult> completableFuture : list) {
            try {
                this.storeStructureIfChanged(cache, completableFuture.get(), path);
            } catch (Exception exception) {
                LOGGER.error("Failed to process structure", exception);
                bl = true;
            }
        }

        if (bl) {
            throw new IllegalStateException("Failed to convert all structures, aborting");
        }
    }

    /**
     * Gets a name for this provider, to use in logging.
     */
    @Override
    public String getName() {
        return "SNBT -> NBT";
    }

    /**
     * Gets the name of the given SNBT file, based on its path and the input directory. The result does not have the ".snbt" extension.
     */
    private String getName(Path inputFolder, Path file) {
        String string = inputFolder.relativize(file).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".snbt".length());
    }

    private SnbtToNbt.TaskResult readStructure(Path filePath, String fileName) {
        try (BufferedReader bufferedReader = Files.newBufferedReader(filePath)) {
            String string = IOUtils.toString(bufferedReader);
            CompoundTag compoundTag = this.applyFilters(fileName, NbtUtils.snbtToStructure(string));
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            NbtIo.writeCompressed(compoundTag, byteArrayOutputStream);
            byte[] bs = byteArrayOutputStream.toByteArray();
            String string2 = SHA1.hashBytes(bs).toString();
            String string3;
            if (DUMP_SNBT_TO != null) {
                string3 = NbtUtils.structureToSnbt(compoundTag);
            } else {
                string3 = null;
            }

            return new SnbtToNbt.TaskResult(fileName, bs, string3, string2);
        } catch (Throwable throwable) {
            throw new SnbtToNbt.StructureConversionException(filePath, throwable);
        }
    }

    private void storeStructureIfChanged(HashCache cache, SnbtToNbt.TaskResult taskResult, Path directoryPath) {
        if (taskResult.snbtPayload != null) {
            Path path = DUMP_SNBT_TO.resolve(taskResult.name + ".snbt");

            try {
                NbtToSnbt.writeSnbt(path, taskResult.snbtPayload);
            } catch (IOException iOException) {
                LOGGER.error("Couldn't write structure SNBT {} at {}", taskResult.name, path, iOException);
            }
        }

        Path path2 = directoryPath.resolve(taskResult.name + ".nbt");

        try {
            if (!Objects.equals(cache.getHash(path2), taskResult.hash) || !Files.exists(path2)) {
                Files.createDirectories(path2.getParent());

                try (OutputStream outputStream = Files.newOutputStream(path2)) {
                    outputStream.write(taskResult.payload);
                }
            }

            cache.putNew(path2, taskResult.hash);
        } catch (IOException iOException2) {
            LOGGER.error("Couldn't write structure {} at {}", taskResult.name, path2, iOException2);
        }
    }

    @FunctionalInterface
    public interface Filter {
        CompoundTag apply(String structureLocationPath, CompoundTag tag);
    }

    /**
     * Wraps exceptions thrown while reading structures to include the path of the structure in the exception message.
     */
    static class StructureConversionException extends RuntimeException {
        public StructureConversionException(Path path, Throwable cause) {
            super(path.toAbsolutePath().toString(), cause);
        }
    }

    static class TaskResult {
        final String name;
        final byte[] payload;
        @Nullable
        final String snbtPayload;
        final String hash;

        public TaskResult(String name, byte[] payload, @Nullable String snbtPayload, String hash) {
            this.name = name;
            this.payload = payload;
            this.snbtPayload = snbtPayload;
            this.hash = hash;
        }
    }
}

