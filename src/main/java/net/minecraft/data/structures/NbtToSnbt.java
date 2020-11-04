package net.minecraft.data.structures;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import javax.annotation.Nullable;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NbtToSnbt implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private final DataGenerator generator;

    public NbtToSnbt(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    public void run(HashCache hashCache) throws IOException {
        Path path = this.generator.getOutputFolder();
        Iterator var3 = this.generator.getInputFolders().iterator();

        while(var3.hasNext()) {
            Path path2 = (Path)var3.next();
            Files.walk(path2).filter((pathx) -> {
                return pathx.toString().endsWith(".nbt");
            }).forEach((path3) -> {
                convertStructure(path3, this.getName(path2, path3), path);
            });
        }

    }

    public String getName() {
        return "NBT to SNBT";
    }

    private String getName(Path path, Path path2) {
        String string = path.relativize(path2).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".nbt".length());
    }

    @Nullable
    public static Path convertStructure(Path path, String string, Path path2) {
        try {
            writeSnbt(path2.resolve(string + ".snbt"), NbtUtils.structureToSnbt(NbtIo.readCompressed(Files.newInputStream(path))));
            LOGGER.info((String)"Converted {} from NBT to SNBT", (Object)string);
            return path2.resolve(string + ".snbt");
        } catch (IOException var4) {
            LOGGER.error((String)"Couldn't convert {} from NBT to SNBT at {}", (Object)string, path, var4);
            return null;
        }
    }

    public static void writeSnbt(Path path, String string) throws IOException {
        Files.createDirectories(path.getParent());
        BufferedWriter bufferedWriter = Files.newBufferedWriter(path);
        Throwable var3 = null;

        try {
            bufferedWriter.write(string);
            bufferedWriter.write(10);
        } catch (Throwable var12) {
            var3 = var12;
            throw var12;
        } finally {
            if (bufferedWriter != null) {
                if (var3 != null) {
                    try {
                        bufferedWriter.close();
                    } catch (Throwable var11) {
                        var3.addSuppressed(var11);
                    }
                } else {
                    bufferedWriter.close();
                }
            }

        }

    }
}

