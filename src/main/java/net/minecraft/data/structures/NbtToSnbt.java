package net.minecraft.data.structures;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import org.slf4j.Logger;

public class NbtToSnbt implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final DataGenerator generator;

    public NbtToSnbt(DataGenerator generator) {
        this.generator = generator;
    }

    @Override
    public void run(CachedOutput output) throws IOException {
        Path path = this.generator.getOutputFolder();

        for (Path path2 : this.generator.getInputFolders()) {
            Files.walk(path2)
                .filter(pathx -> pathx.toString().endsWith(".nbt"))
                .forEach(path3 -> convertStructure(output, path3, this.getName(path2, path3), path));
        }
    }

    /**
     * Gets a name for this provider, to use in logging.
     */
    @Override
    public String getName() {
        return "NBT to SNBT";
    }

    /**
     * Gets the name of the given NBT file, based on its path and the input directory. The result does not have the ".nbt" extension.
     */
    private String getName(Path inputFolder, Path file) {
        String string = inputFolder.relativize(file).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".nbt".length());
    }

    @Nullable
    public static Path convertStructure(CachedOutput output, Path nbtPath, String name, Path directoryPath) {
        try (InputStream inputStream = Files.newInputStream(nbtPath)) {
            Path path = directoryPath.resolve(name + ".snbt");
            writeSnbt(output, path, NbtUtils.structureToSnbt(NbtIo.readCompressed(inputStream)));
            LOGGER.info("Converted {} from NBT to SNBT", name);
            return path;
        } catch (IOException iOException) {
            LOGGER.error("Couldn't convert {} from NBT to SNBT at {}", name, nbtPath, iOException);
            return null;
        }
    }

    public static void writeSnbt(CachedOutput output, Path path, String contents) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        HashingOutputStream hashingOutputStream = new HashingOutputStream(Hashing.sha1(), byteArrayOutputStream);
        hashingOutputStream.write(contents.getBytes(StandardCharsets.UTF_8));
        hashingOutputStream.write(10);
        output.writeIfNeeded(path, byteArrayOutputStream.toByteArray(), hashingOutputStream.hash());
    }
}

