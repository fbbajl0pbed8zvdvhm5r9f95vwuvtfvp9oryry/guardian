package net.minecraft.data.structures;

import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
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
import net.minecraft.nbt.TagParser;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SnbtToNbt implements DataProvider {
    @Nullable
    private static final Path dumpSnbtTo = null;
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

        Util.sequence(list).join().stream().filter(Objects::nonNull).forEach(taskResult -> this.storeStructureIfChanged(cache, taskResult, path));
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

    @Nullable
    private SnbtToNbt.TaskResult readStructure(Path filePath, String fileName) {
        try (BufferedReader bufferedReader = Files.newBufferedReader(filePath)) {
            String string = IOUtils.toString(bufferedReader);
            CompoundTag compoundTag = this.applyFilters(fileName, TagParser.parseTag(string));
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            NbtIo.writeCompressed(compoundTag, byteArrayOutputStream);
            byte[] bs = byteArrayOutputStream.toByteArray();
            String string2 = SHA1.hashBytes(bs).toString();
            String string3;
            if (dumpSnbtTo != null) {
                string3 = compoundTag.getPrettyDisplay("    ", 0).getString() + "\n";
            } else {
                string3 = null;
            }

            return new SnbtToNbt.TaskResult(fileName, bs, string3, string2);
        } catch (CommandSyntaxException commandSyntaxException) {
            LOGGER.error("Couldn't convert {} from SNBT to NBT at {} as it's invalid SNBT", fileName, filePath, commandSyntaxException);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't convert {} from SNBT to NBT at {}", fileName, filePath, iOException);
        }

        return null;
    }

    private void storeStructureIfChanged(HashCache cache, SnbtToNbt.TaskResult taskResult, Path directoryPath) {
        if (taskResult.snbtPayload != null) {
            Path path = dumpSnbtTo.resolve(taskResult.name + ".snbt");

            try {
                FileUtils.write(path.toFile(), taskResult.snbtPayload, StandardCharsets.UTF_8);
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

    static class TaskResult {
        private final String name;
        private final byte[] payload;
        @Nullable
        private final String snbtPayload;
        private final String hash;

        public TaskResult(String name, byte[] payload, @Nullable String snbtPayload, String hash) {
            this.name = name;
            this.payload = payload;
            this.snbtPayload = snbtPayload;
            this.hash = hash;
        }
    }
}

