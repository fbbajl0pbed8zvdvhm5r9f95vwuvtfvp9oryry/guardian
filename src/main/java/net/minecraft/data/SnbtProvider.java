package net.minecraft.data;

import com.google.common.collect.Lists;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.data.dev.NbtProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.Util;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class SnbtProvider implements DataProvider {
    @Nullable
    private static final Path DEBUG_OUTPUT_DIRECTORY = null;
    private static final Logger LOGGER = LogUtils.getLogger();
    private final DataGenerator root;
    private final List<SnbtProvider.Tweaker> write = Lists.newArrayList();

    public SnbtProvider(DataGenerator generator) {
        this.root = generator;
    }

    public SnbtProvider addWriter(SnbtProvider.Tweaker tweaker) {
        this.write.add(tweaker);
        return this;
    }

    private NbtCompound write(String key, NbtCompound compound) {
        NbtCompound nbtCompound = compound;

        for (SnbtProvider.Tweaker tweaker : this.write) {
            nbtCompound = tweaker.write(key, nbtCompound);
        }

        return nbtCompound;
    }

    @Override
    public void run(DataWriter cache) throws IOException {
        Path path = this.root.getOutput();
        List<CompletableFuture<SnbtProvider.CompressedData>> list = Lists.newArrayList();

        for (Path path2 : this.root.getInputs()) {
            Files.walk(path2)
                .filter(pathx -> pathx.toString().endsWith(".snbt"))
                .forEach(
                    path2x -> list.add(
                        CompletableFuture.supplyAsync(() -> this.toCompressedNbt(path2x, this.getFileName(path2, path2x)), Util.getMainWorkerExecutor())
                    )
                );
        }

        boolean bl = false;

        for (CompletableFuture<SnbtProvider.CompressedData> completableFuture : list) {
            try {
                this.write(cache, completableFuture.get(), path);
            } catch (Exception exception) {
                LOGGER.error("Failed to process structure", exception);
                bl = true;
            }
        }

        if (bl) {
            throw new IllegalStateException("Failed to convert all structures, aborting");
        }
    }

    @Override
    public String getName() {
        return "SNBT -> NBT";
    }

    private String getFileName(Path root, Path file) {
        String string = root.relativize(file).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".snbt".length());
    }

    private SnbtProvider.CompressedData toCompressedNbt(Path path, String name) {
        try (BufferedReader bufferedReader = Files.newBufferedReader(path)) {
            String string = IOUtils.toString(bufferedReader);
            NbtCompound nbtCompound = this.write(name, NbtHelper.fromNbtProviderString(string));
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            HashingOutputStream hashingOutputStream = new HashingOutputStream(Hashing.sha1(), byteArrayOutputStream);
            NbtIo.writeCompressed(nbtCompound, hashingOutputStream);
            byte[] bs = byteArrayOutputStream.toByteArray();
            HashCode hashCode = hashingOutputStream.hash();
            String string2;
            if (DEBUG_OUTPUT_DIRECTORY != null) {
                string2 = NbtHelper.toNbtProviderString(nbtCompound);
            } else {
                string2 = null;
            }

            return new SnbtProvider.CompressedData(name, bs, string2, hashCode);
        } catch (Throwable throwable) {
            throw new SnbtProvider.CompressionException(path, throwable);
        }
    }

    private void write(DataWriter cache, SnbtProvider.CompressedData data, Path root) {
        if (data.snbtContent != null) {
            Path path = DEBUG_OUTPUT_DIRECTORY.resolve(data.name + ".snbt");

            try {
                NbtProvider.writeTo(DataWriter.field_39439, path, data.snbtContent);
            } catch (IOException iOException) {
                LOGGER.error("Couldn't write structure SNBT {} at {}", data.name, path, iOException);
            }
        }

        Path path2 = root.resolve(data.name + ".nbt");

        try {
            cache.write(path2, data.bytes, data.sha1);
        } catch (IOException iOException2) {
            LOGGER.error("Couldn't write structure {} at {}", data.name, path2, iOException2);
        }
    }

    record CompressedData(String name, byte[] bytes, @Nullable String snbtContent, HashCode sha1) {
    }

    static class CompressionException extends RuntimeException {
        public CompressionException(Path path, Throwable cause) {
            super(path.toAbsolutePath().toString(), cause);
        }
    }

    @FunctionalInterface
    public interface Tweaker {
        NbtCompound write(String name, NbtCompound nbt);
    }
}

