package net.minecraft.data.structure;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.SnbtParser;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SnbtToNbt implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private final DataGenerator generator;

    public SnbtToNbt(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run() throws IOException {
        Path path = this.generator.getOutput();

        for (Path path2 : this.generator.getInputs()) {
            Files.walk(path2).filter(pathx -> pathx.toString().endsWith(".snbt")).forEach(path3 -> this.convert(path3, this.getName(path2, path3), path));
        }
    }

    @Override
    public String getName() {
        return "SNBT -> NBT";
    }

    private String getName(Path path, Path path2) {
        String string = path.relativize(path2).toString().replaceAll("\\\\", "/");
        return string.substring(0, string.length() - ".snbt".length());
    }

    private void convert(Path path, String string, Path path2) {
        try {
            NbtCompound nbtCompound;
            try (BufferedReader bufferedReader = Files.newBufferedReader(path)) {
                nbtCompound = SnbtParser.parse(IOUtils.toString(bufferedReader));
            }

            Path path3 = path2.resolve(string + ".nbt");
            Files.createDirectories(path3.getParent());

            try (OutputStream outputStream = Files.newOutputStream(path3)) {
                NbtIo.writeCompressed(nbtCompound, outputStream);
            }

            LOGGER.info("Converted " + string + " from SNBT to NBT");
        } catch (CommandSyntaxException commandSyntaxException) {
            LOGGER.error("Couldn't convert " + string + " from SNBT to NBT at " + path + " as it's invalid SNBT", commandSyntaxException);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't convert " + string + " from SNBT to NBT at " + path, iOException);
        }
    }
}

