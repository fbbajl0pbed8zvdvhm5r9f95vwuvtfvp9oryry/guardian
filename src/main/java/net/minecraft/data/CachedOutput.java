package net.minecraft.data;

import com.google.common.hash.HashCode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public interface CachedOutput {
    CachedOutput NO_CACHE = (path, bs, hashCode) -> {
        Files.createDirectories(path.getParent());
        Files.write(path, bs);
    };

    void writeIfNeeded(Path filePath, byte[] data, HashCode hashCode) throws IOException;
}

