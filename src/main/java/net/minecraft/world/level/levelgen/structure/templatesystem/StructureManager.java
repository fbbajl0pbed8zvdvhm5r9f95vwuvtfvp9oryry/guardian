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

    public StructureManager(ResourceManager resourceManager, LevelStorageSource.LevelStorageAccess levelStorageAccess, DataFixer dataFixer) {
        this.resourceManager = resourceManager;
        this.fixerUpper = dataFixer;
        this.generatedDir = levelStorageAccess.getLevelPath(LevelResource.GENERATED_DIR).normalize();
    }

    public StructureTemplate getOrCreate(ResourceLocation resourceLocation) {
        Optional<StructureTemplate> optional = this.get(resourceLocation);
        if (optional.isPresent()) {
            return optional.get();
        }

        StructureTemplate structureTemplate = new StructureTemplate();
        this.structureRepository.put(resourceLocation, Optional.of(structureTemplate));
        return structureTemplate;
    }

    public Optional<StructureTemplate> get(ResourceLocation resourceLocation) {
        return this.structureRepository.computeIfAbsent(resourceLocation, resourceLocationx -> {
            Optional<StructureTemplate> optional = this.loadFromGenerated(resourceLocationx);
            return optional.isPresent() ? optional : this.loadFromResource(resourceLocationx);
        });
    }

    public void onResourceManagerReload(ResourceManager resourceManager) {
        this.resourceManager = resourceManager;
        this.structureRepository.clear();
    }

    private Optional<StructureTemplate> loadFromResource(ResourceLocation resourceLocation) {
        ResourceLocation resourceLocation2 = new ResourceLocation(resourceLocation.getNamespace(), "structures/" + resourceLocation.getPath() + ".nbt");

        try (Resource resource = this.resourceManager.getResource(resourceLocation2)) {
            return Optional.of(this.readStructure(resource.getInputStream()));
        } catch (FileNotFoundException fileNotFoundException) {
            return Optional.empty();
        } catch (Throwable throwable) {
            LOGGER.error("Couldn't load structure {}: {}", resourceLocation, throwable.toString());
            return Optional.empty();
        }
    }

    private Optional<StructureTemplate> loadFromGenerated(ResourceLocation resourceLocation) {
        if (!this.generatedDir.toFile().isDirectory()) {
            return Optional.empty();
        }

        Path path = this.createAndValidatePathToStructure(resourceLocation, ".nbt");

        try (InputStream inputStream = new FileInputStream(path.toFile())) {
            return Optional.of(this.readStructure(inputStream));
        } catch (FileNotFoundException fileNotFoundException) {
            return Optional.empty();
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load structure from {}", path, iOException);
            return Optional.empty();
        }
    }

    private StructureTemplate readStructure(InputStream inputStream) throws IOException {
        CompoundTag compoundTag = NbtIo.readCompressed(inputStream);
        return this.readStructure(compoundTag);
    }

    public StructureTemplate readStructure(CompoundTag compoundTag) {
        if (!compoundTag.contains("DataVersion", 99)) {
            compoundTag.putInt("DataVersion", 500);
        }

        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.load(NbtUtils.update(this.fixerUpper, DataFixTypes.STRUCTURE, compoundTag, compoundTag.getInt("DataVersion")));
        return structureTemplate;
    }

    public boolean save(ResourceLocation resourceLocation) {
        Optional<StructureTemplate> optional = this.structureRepository.get(resourceLocation);
        if (!optional.isPresent()) {
            return false;
        }

        StructureTemplate structureTemplate = optional.get();
        Path path = this.createAndValidatePathToStructure(resourceLocation, ".nbt");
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

    public Path createPathToStructure(ResourceLocation resourceLocation, String string) {
        try {
            Path path = this.generatedDir.resolve(resourceLocation.getNamespace());
            Path path2 = path.resolve("structures");
            return FileUtil.createPathToResource(path2, resourceLocation.getPath(), string);
        } catch (InvalidPathException invalidPathException) {
            throw new ResourceLocationException("Invalid resource path: " + resourceLocation, invalidPathException);
        }
    }

    private Path createAndValidatePathToStructure(ResourceLocation resourceLocation, String string) {
        if (resourceLocation.getPath().contains("//")) {
            throw new ResourceLocationException("Invalid resource path: " + resourceLocation);
        } else {
            Path path = this.createPathToStructure(resourceLocation, string);
            if (path.startsWith(this.generatedDir) && FileUtil.isPathNormalized(path) && FileUtil.isPathPortable(path)) {
                return path;
            } else {
                throw new ResourceLocationException("Invalid resource path: " + path);
            }
        }
    }

    public void remove(ResourceLocation resourceLocation) {
        this.structureRepository.remove(resourceLocation);
    }
}

