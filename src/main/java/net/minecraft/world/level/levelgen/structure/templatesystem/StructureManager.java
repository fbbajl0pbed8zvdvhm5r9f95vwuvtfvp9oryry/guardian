package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import net.minecraft.FileUtil;
import net.minecraft.ResourceLocationException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructureManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String STRUCTURE_DIRECTORY_NAME = "structures";
    private static final String STRUCTURE_FILE_EXTENSION = ".nbt";
    private static final String STRUCTURE_TEXT_FILE_EXTENSION = ".snbt";
    private final Map<ResourceLocation, Optional<StructureTemplate>> structureRepository = Maps.newConcurrentMap();
    private final DataFixer fixerUpper;
    private ResourceManager resourceManager;
    private final Path generatedDir;

    public StructureManager(ResourceManager resourceManager, LevelStorageSource.LevelStorageAccess levelStorage, DataFixer fixerUpper) {
        this.resourceManager = resourceManager;
        this.fixerUpper = fixerUpper;
        this.generatedDir = levelStorage.getLevelPath(LevelResource.GENERATED_DIR).normalize();
    }

    public StructureTemplate getOrCreate(ResourceLocation id) {
        Optional<StructureTemplate> optional = this.get(id);
        if (optional.isPresent()) {
            return optional.get();
        }

        StructureTemplate structureTemplate = new StructureTemplate();
        this.structureRepository.put(id, Optional.of(structureTemplate));
        return structureTemplate;
    }

    public Optional<StructureTemplate> get(ResourceLocation id) {
        return this.structureRepository.computeIfAbsent(id, key -> {
            Optional<StructureTemplate> optional = this.loadFromGenerated(key);
            return optional.isPresent() ? optional : this.loadFromResource(key);
        });
    }

    public void onResourceManagerReload(ResourceManager resourceManager) {
        this.resourceManager = resourceManager;
        this.structureRepository.clear();
    }

    private Optional<StructureTemplate> loadFromResource(ResourceLocation id) {
        ResourceLocation resourceLocation = new ResourceLocation(id.getNamespace(), "structures/" + id.getPath() + ".nbt");

        try (Resource resource = this.resourceManager.getResource(resourceLocation)) {
            return Optional.of(this.readStructure(resource.getInputStream()));
        } catch (FileNotFoundException fileNotFoundException) {
            return Optional.empty();
        } catch (Throwable throwable) {
            LOGGER.error("Couldn't load structure {}: {}", id, throwable.toString());
            return Optional.empty();
        }
    }

    private Optional<StructureTemplate> loadFromGenerated(ResourceLocation id) {
        if (!this.generatedDir.toFile().isDirectory()) {
            return Optional.empty();
        }

        Path path = this.createAndValidatePathToStructure(id, ".nbt");

        try (InputStream inputStream = new FileInputStream(path.toFile())) {
            return Optional.of(this.readStructure(inputStream));
        } catch (FileNotFoundException fileNotFoundException) {
            return Optional.empty();
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load structure from {}", path, iOException);
            return Optional.empty();
        }
    }

    private StructureTemplate readStructure(InputStream stream) throws IOException {
        CompoundTag compoundTag = NbtIo.readCompressed(stream);
        return this.readStructure(compoundTag);
    }

    public StructureTemplate readStructure(CompoundTag tag) {
        if (!tag.contains("DataVersion", 99)) {
            tag.putInt("DataVersion", 500);
        }

        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.load(NbtUtils.update(this.fixerUpper, DataFixTypes.STRUCTURE, tag, tag.getInt("DataVersion")));
        return structureTemplate;
    }

    public boolean save(ResourceLocation id) {
        Optional<StructureTemplate> optional = this.structureRepository.get(id);
        if (!optional.isPresent()) {
            return false;
        }

        StructureTemplate structureTemplate = optional.get();
        Path path = this.createAndValidatePathToStructure(id, ".nbt");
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

        CompoundTag compoundTag = structureTemplate.save(new CompoundTag());

        try (OutputStream outputStream = new FileOutputStream(path.toFile())) {
            NbtIo.writeCompressed(compoundTag, outputStream);
            return true;
        } catch (Throwable throwable) {
            return false;
        }
    }

    public Path createPathToStructure(ResourceLocation id, String extension) {
        try {
            Path path = this.generatedDir.resolve(id.getNamespace());
            Path path2 = path.resolve("structures");
            return FileUtil.createPathToResource(path2, id.getPath(), extension);
        } catch (InvalidPathException invalidPathException) {
            throw new ResourceLocationException("Invalid resource path: " + id, invalidPathException);
        }
    }

    private Path createAndValidatePathToStructure(ResourceLocation id, String extension) {
        if (id.getPath().contains("//")) {
            throw new ResourceLocationException("Invalid resource path: " + id);
        } else {
            Path path = this.createPathToStructure(id, extension);
            if (path.startsWith(this.generatedDir) && FileUtil.isPathNormalized(path) && FileUtil.isPathPortable(path)) {
                return path;
            } else {
                throw new ResourceLocationException("Invalid resource path: " + path);
            }
        }
    }

    public void remove(ResourceLocation id) {
        this.structureRepository.remove(id);
    }
}

