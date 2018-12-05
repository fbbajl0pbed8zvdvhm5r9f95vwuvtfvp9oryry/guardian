package net.minecraft.unmapped;

import com.google.common.base.Charsets;
import com.mojang.datafixers.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import org.apache.commons.io.IOUtils;

public class C_9515196 implements DataProvider {
    private final DataGenerator f_7128461;

    public C_9515196(DataGenerator dataGenerator) {
        this.f_7128461 = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) throws IOException {
        for (Path path : this.f_7128461.getInputs()) {
            Path path2 = path.resolve("data/minecraft/structures/");
            if (Files.isDirectory(path2)) {
                m_8509465(DataFixes.getDataFixer(), path2);
            }
        }
    }

    @Override
    public String getName() {
        return "Structure validator";
    }

    private static void m_8509465(DataFixer dataFixer, Path path) throws IOException {
        try (Stream<Path> stream = Files.walk(path)) {
            stream.forEach(pathx -> {
                if (Files.isRegularFile(pathx)) {
                    m_8481114(dataFixer, pathx);
                }
            });
        }
    }

    private static void m_8481114(DataFixer dataFixer, Path path) {
        try {
            String string = path.getFileName().toString();
            if (string.endsWith(".snbt")) {
                m_1820985(dataFixer, path);
            } else {
                if (!string.endsWith(".nbt")) {
                    throw new IllegalArgumentException("Unrecognized format of file");
                }

                m_7813099(dataFixer, path);
            }
        } catch (Exception exception) {
            throw new C_9515196.C_8360204(path, exception);
        }
    }

    private static void m_1820985(DataFixer dataFixer, Path path) throws Exception {
        NbtCompound nbtCompound;
        try (InputStream inputStream = Files.newInputStream(path)) {
            String string = IOUtils.toString(inputStream, Charsets.UTF_8);
            nbtCompound = SnbtParser.parse(string);
        }

        m_6255621(dataFixer, m_0043212(nbtCompound));
    }

    private static void m_7813099(DataFixer dataFixer, Path path) throws Exception {
        NbtCompound nbtCompound;
        try (InputStream inputStream = Files.newInputStream(path)) {
            nbtCompound = NbtIo.readCompressed(inputStream);
        }

        m_6255621(dataFixer, m_0043212(nbtCompound));
    }

    private static NbtCompound m_0043212(NbtCompound nbtCompound) {
        if (!nbtCompound.contains("DataVersion", 99)) {
            nbtCompound.putInt("DataVersion", 500);
        }

        return nbtCompound;
    }

    private static NbtCompound m_6255621(DataFixer dataFixer, NbtCompound nbtCompound) {
        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.readNbt(NbtUtils.fix(dataFixer, DataFixTypes.STRUCTURE, nbtCompound, nbtCompound.getInt("DataVersion")));
        return structureTemplate.writeNbt(new NbtCompound());
    }

    static class C_8360204 extends RuntimeException {
        public C_8360204(Path path, Throwable throwable) {
            super("Failed to process file: " + path.toAbsolutePath().toString(), throwable);
        }
    }
}

