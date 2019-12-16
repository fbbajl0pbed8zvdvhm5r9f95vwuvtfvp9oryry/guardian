package net.minecraft.data.dev;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.data.DataCache;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NbtProvider implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private final DataGenerator root;

    public NbtProvider(DataGenerator dataGenerator) {
        this.root = dataGenerator;
    }

    @Override
    public void run(DataCache dataCache) throws IOException {
        Path path = this.root.getOutput();

        for (Path path2 : this.root.getInputs()) {
            Files.walk(path2)
                .filter(pathx -> pathx.toString().endsWith(".nbt"))
                .forEach(path3 -> convertNbtToSnbt(path3, this.getLocation(path2, path3), path));
        }
    }

    @Override
    public String getName() {
        return "NBT to SNBT";
    }

    private String getLocation(Path targetPath, Path rootPath) {
        String string = targetPath.relativize(rootPath).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".nbt".length());
    }

    @Nullable
    public static Path convertNbtToSnbt(Path inputPath, String location, Path outputPath) {
        try {
            CompoundTag compoundTag = NbtIo.readCompressed(Files.newInputStream(inputPath));
            Text text = compoundTag.toText("    ", 0);
            String string = text.getString() + "\n";
            Path path = outputPath.resolve(location + ".snbt");
            Files.createDirectories(path.getParent());

            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path)) {
                bufferedWriter.write(string);
            }

            LOGGER.info("Converted {} from NBT to SNBT", location);
            return path;
        } catch (IOException iOException) {
            LOGGER.error("Couldn't convert {} from NBT to SNBT at {}", location, inputPath, iOException);
            return null;
        }
    }
}

