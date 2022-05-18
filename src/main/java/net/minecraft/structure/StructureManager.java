package net.minecraft.structure;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.class_3485$class_7513;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.FileNameUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.InvalidIdentifierException;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.level.storage.LevelStorage;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

public class StructureManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String STRUCTURES_DIRECTORY = "structures";
    private static final String field_39416 = "gameteststructures";
    private static final String NBT_FILE_EXTENSION = ".nbt";
    private static final String SNBT_FILE_EXTENSION = ".snbt";
    private final Map<Identifier, Optional<Structure>> structures = Maps.newConcurrentMap();
    private final DataFixer dataFixer;
    private ResourceManager resourceManager;
    private final Path generatedPath;
    private final List<StructureManager.class_7514> field_39417;

    public StructureManager(ResourceManager resourceManager, LevelStorage.Session session, DataFixer dataFixer) {
        this.resourceManager = resourceManager;
        this.dataFixer = dataFixer;
        this.generatedPath = session.getDirectory(WorldSavePath.GENERATED).normalize();
        Builder<StructureManager.class_7514> builder = ImmutableList.builder();
        builder.add(new StructureManager.class_7514(this::loadStructureFromFile, this::method_44243));
        if (SharedConstants.isDevelopment) {
            builder.add(new StructureManager.class_7514(this::method_44246, this::method_44241));
        }

        builder.add(new StructureManager.class_7514(this::loadStructureFromResource, this::method_44239));
        this.field_39417 = builder.build();
    }

    public Structure getStructureOrBlank(Identifier id) {
        Optional<Structure> optional = this.getStructure(id);
        if (optional.isPresent()) {
            return optional.get();
        }

        Structure structure = new Structure();
        this.structures.put(id, Optional.of(structure));
        return structure;
    }

    public Optional<Structure> getStructure(Identifier id) {
        return this.structures.computeIfAbsent(id, this::method_44245);
    }

    public Stream<Identifier> method_44226() {
        return this.field_39417.stream().flatMap(record -> record.lister().get()).distinct();
    }

    private Optional<Structure> method_44245(Identifier identifier) {
        for (StructureManager.class_7514 record : this.field_39417) {
            try {
                Optional<Structure> optional = record.loader().apply(identifier);
                if (optional.isPresent()) {
                    return optional;
                }
            } catch (Exception var5) {
            }
        }

        return Optional.empty();
    }

    public void setResourceManager(ResourceManager resourceManager) {
        this.resourceManager = resourceManager;
        this.structures.clear();
    }

    private Optional<Structure> loadStructureFromResource(Identifier id) {
        Identifier identifier = new Identifier(id.getNamespace(), "structures/" + id.getPath() + ".nbt");
        return this.method_44231(() -> this.resourceManager.open(identifier), throwable -> LOGGER.error("Couldn't load structure {}", id, throwable));
    }

    private Stream<Identifier> method_44239() {
        return this.resourceManager
            .findResources("structures", identifier -> true)
            .keySet()
            .stream()
            .map(
                identifier -> new Identifier(
                    identifier.getNamespace(), identifier.getPath().substring("structures".length() + 1, identifier.getPath().length() - ".nbt".length())
                )
            );
    }

    private Optional<Structure> method_44246(Identifier identifier) {
        return this.method_44230(identifier, Paths.get("gameteststructures"));
    }

    private Stream<Identifier> method_44241() {
        return this.method_44236(Paths.get("gameteststructures"), "minecraft", ".snbt");
    }

    private Optional<Structure> loadStructureFromFile(Identifier id) {
        if (!Files.isDirectory(this.generatedPath)) {
            return Optional.empty();
        }

        Path path = getAndCheckStructurePath(this.generatedPath, id, ".nbt");
        return this.method_44231(() -> new FileInputStream(path.toFile()), throwable -> LOGGER.error("Couldn't load structure from {}", path, throwable));
    }

    private Stream<Identifier> method_44243() {
        if (!Files.isDirectory(this.generatedPath)) {
            return Stream.empty();
        }

        try {
            return Files.list(this.generatedPath).filter(path -> Files.isDirectory(path)).flatMap(path -> this.method_44235(path));
        } catch (IOException iOException) {
            return Stream.empty();
        }
    }

    private Stream<Identifier> method_44235(Path path) {
        Path path2 = path.resolve("structures");
        return this.method_44236(path2, path.getFileName().toString(), ".nbt");
    }

    private Stream<Identifier> method_44236(Path path, String string, String string2) {
        if (!Files.isDirectory(path)) {
            return Stream.empty();
        }

        int i = string2.length();
        Function<String, String> function = stringx -> stringx.substring(0, stringx.length() - i);

        try {
            return Files.walk(path).filter(pathx -> pathx.toString().endsWith(string2)).mapMulti((path2, consumer) -> {
                try {
                    consumer.accept(new Identifier(string, function.apply(this.method_44238(path, path2))));
                } catch (InvalidIdentifierException invalidIdentifierException) {
                    LOGGER.error("Invalid location while listing pack contents", invalidIdentifierException);
                }
            });
        } catch (IOException iOException) {
            LOGGER.error("Failed to list folder contents", iOException);
            return Stream.empty();
        }
    }

    private String method_44238(Path path, Path path2) {
        return path.relativize(path2).toString().replace(File.separator, "/");
    }

    private Optional<Structure> method_44230(Identifier identifier, Path path) {
        if (!Files.isDirectory(path)) {
            return Optional.empty();
        }

        Path path2 = FileNameUtil.getResourcePath(path, identifier.getPath(), ".snbt");

        try (BufferedReader bufferedReader = Files.newBufferedReader(path2)) {
            String string = IOUtils.toString(bufferedReader);
            return Optional.of(this.createStructure(NbtHelper.fromNbtProviderString(string)));
        } catch (NoSuchFileException noSuchFileException) {
            return Optional.empty();
        } catch (IOException | CommandSyntaxException exception) {
            LOGGER.error("Couldn't load structure from {}", path2, exception);
            return Optional.empty();
        }
    }

    private Optional<Structure> method_44231(class_3485$class_7513 lvt1, Consumer<Throwable> consumer) {
        try (InputStream inputStream = lvt1.open()) {
            return Optional.of(this.readStructure(inputStream));
        } catch (FileNotFoundException fileNotFoundException) {
            return Optional.empty();
        } catch (Throwable throwable) {
            consumer.accept(throwable);
            return Optional.empty();
        }
    }

    private Structure readStructure(InputStream structureInputStream) throws IOException {
        NbtCompound nbtCompound = NbtIo.readCompressed(structureInputStream);
        return this.createStructure(nbtCompound);
    }

    public Structure createStructure(NbtCompound nbt) {
        if (!nbt.contains("DataVersion", NbtElement.NUMBER_TYPE)) {
            nbt.putInt("DataVersion", 500);
        }

        Structure structure = new Structure();
        structure.readNbt(NbtHelper.update(this.dataFixer, DataFixTypes.STRUCTURE, nbt, nbt.getInt("DataVersion")));
        return structure;
    }

    public boolean saveStructure(Identifier id) {
        Optional<Structure> optional = this.structures.get(id);
        if (!optional.isPresent()) {
            return false;
        }

        Structure structure = optional.get();
        Path path = getAndCheckStructurePath(this.generatedPath, id, ".nbt");
        Path path2 = path.getParent();
        if (path2 == null) {
            return false;
        }

        try {
            Files.createDirectories(Files.exists(path2) ? path2.toRealPath() : path2);
        } catch (IOException iOException) {
            LOGGER.error("Failed to create parent directory: {}", path2);
            return false;
        }

        NbtCompound nbtCompound = structure.writeNbt(new NbtCompound());

        try (OutputStream outputStream = new FileOutputStream(path.toFile())) {
            NbtIo.writeCompressed(nbtCompound, outputStream);
            return true;
        } catch (Throwable throwable) {
            return false;
        }
    }

    public Path method_44228(Identifier identifier, String string) {
        return getStructurePath(this.generatedPath, identifier, string);
    }

    public static Path getStructurePath(Path path, Identifier id, String extension) {
        try {
            Path path2 = path.resolve(id.getNamespace());
            Path path3 = path2.resolve("structures");
            return FileNameUtil.getResourcePath(path3, id.getPath(), extension);
        } catch (InvalidPathException invalidPathException) {
            throw new InvalidIdentifierException("Invalid resource path: " + id, invalidPathException);
        }
    }

    private static Path getAndCheckStructurePath(Path path, Identifier id, String extension) {
        if (id.getPath().contains("//")) {
            throw new InvalidIdentifierException("Invalid resource path: " + id);
        } else {
            Path path2 = getStructurePath(path, id, extension);
            if (path2.startsWith(path) && FileNameUtil.isNormal(path2) && FileNameUtil.isAllowedName(path2)) {
                return path2;
            } else {
                throw new InvalidIdentifierException("Invalid resource path: " + path2);
            }
        }
    }

    public void unloadStructure(Identifier id) {
        this.structures.remove(id);
    }

    record class_7514(Function<Identifier, Optional<Structure>> loader, Supplier<Stream<Identifier>> lister) {
    }
}

