package net.minecraft.data.structures;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NbtToSnbt implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private final DataGenerator generator;

    public NbtToSnbt(DataGenerator generator) {
        this.generator = generator;
    }

    /**
     * Performs this provider's action.
     */
    @Override
    public void run(HashCache cache) throws IOException {
        Path path = this.generator.getOutputFolder();

        for (Path path2 : this.generator.getInputFolders()) {
            Files.walk(path2).filter(pathx -> pathx.toString().endsWith(".nbt")).forEach(path3 -> convertStructure(path3, this.getName(path2, path3), path));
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
    public static Path convertStructure(Path snbtPath, String name, Path nbtPath) {
        try {
            CompoundTag compoundTag = NbtIo.readCompressed(Files.newInputStream(snbtPath));
            Component component = compoundTag.getPrettyDisplay("    ", 0);
            String string = component.getString() + "\n";
            Path path = nbtPath.resolve(name + ".snbt");
            Files.createDirectories(path.getParent());

            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                bufferedWriter.write(string);
            }

            LOGGER.info("Converted {} from NBT to SNBT", name);
            return path;
        } catch (IOException iOException) {
            LOGGER.error("Couldn't convert {} from NBT to SNBT at {}", name, snbtPath, iOException);
            return null;
        }
    }
}

