package net.minecraft.data.structure;

import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.SnbtParser;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SnbtToNbt implements DataProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private final DataGenerator generator;
    private final List<SnbtToNbt.C_5724941> f_5580261 = Lists.newArrayList();

    public SnbtToNbt(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    public SnbtToNbt m_2715821(SnbtToNbt.C_5724941 c_5724941) {
        this.f_5580261.add(c_5724941);
        return this;
    }

    private NbtCompound m_9119775(String string, NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = nbtCompound;

        for (SnbtToNbt.C_5724941 c_5724941 : this.f_5580261) {
            nbtCompound2 = c_5724941.m_6632966(string, nbtCompound2);
        }

        return nbtCompound2;
    }

    @Override
    public void run(HashCache hashCache) throws IOException {
        Path path = this.generator.getOutput();

        for (Path path2 : this.generator.getInputs()) {
            Files.walk(path2)
                .filter(pathx -> pathx.toString().endsWith(".snbt"))
                .forEach(path3 -> this.convert(hashCache, path3, this.getName(path2, path3), path));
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

    private void convert(HashCache hashCache, Path path, String string, Path path2) {
        try {
            Path path3 = path2.resolve(string + ".nbt");

            try (BufferedReader bufferedReader = Files.newBufferedReader(path)) {
                String string2 = IOUtils.toString(bufferedReader);
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                NbtIo.writeCompressed(this.m_9119775(string, SnbtParser.parse(string2)), byteArrayOutputStream);
                String string3 = SHA1.hashBytes(byteArrayOutputStream.toByteArray()).toString();
                if (!Objects.equals(hashCache.get(path3), string3) || !Files.exists(path3)) {
                    Files.createDirectories(path3.getParent());

                    try (OutputStream outputStream = Files.newOutputStream(path3)) {
                        outputStream.write(byteArrayOutputStream.toByteArray());
                    }
                }

                hashCache.put(path3, string3);
            }
        } catch (CommandSyntaxException commandSyntaxException) {
            LOGGER.error("Couldn't convert {} from SNBT to NBT at {} as it's invalid SNBT", string, path, commandSyntaxException);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't convert {} from SNBT to NBT at {}", string, path, iOException);
        }
    }

    @FunctionalInterface
    public interface C_5724941 {
        NbtCompound m_6632966(String string, NbtCompound nbtCompound);
    }
}

