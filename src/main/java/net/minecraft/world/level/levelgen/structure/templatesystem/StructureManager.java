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
import javax.annotation.Nullable;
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
    private final Map<ResourceLocation, StructureTemplate> structureRepository = Maps.newHashMap();
    private final DataFixer fixerUpper;
    private ResourceManager resourceManager;
    private final Path generatedDir;

    public StructureManager(ResourceManager resourceManager, LevelStorageSource.LevelStorageAccess levelStorage, DataFixer fixerUpper) {
        this.resourceManager = resourceManager;
        this.fixerUpper = fixerUpper;
        this.generatedDir = levelStorage.getLevelPath(LevelResource.GENERATED_DIR).normalize();
    }

    public StructureTemplate getOrCreate(ResourceLocation structureTemplate) {
        StructureTemplate structureTemplate2 = this.get(structureTemplate);
        if (structureTemplate2 == null) {
            structureTemplate2 = new StructureTemplate();
            this.structureRepository.put(structureTemplate, structureTemplate2);
        }

        return structureTemplate2;
    }

    @Nullable
    public StructureTemplate get(ResourceLocation resourceLocation) {
        return this.structureRepository.computeIfAbsent(resourceLocation, resourceLocationx -> {
            StructureTemplate structureTemplate = this.loadFromGenerated(resourceLocationx);
            return structureTemplate != null ? structureTemplate : this.loadFromResource(resourceLocationx);
        });
    }

    public void onResourceManagerReload(ResourceManager resourceManager) {
        this.resourceManager = resourceManager;
        this.structureRepository.clear();
    }

    @Nullable
    private StructureTemplate loadFromResource(ResourceLocation resourceLocation) {
        ResourceLocation resourceLocation2 = new ResourceLocation(resourceLocation.getNamespace(), "structures/" + resourceLocation.getPath() + ".nbt");

        try (Resource resource = this.resourceManager.getResource(resourceLocation2)) {
            return this.readStructure(resource.getInputStream());
        } catch (FileNotFoundException fileNotFoundException) {
            return null;
        } catch (Throwable throwable) {
            LOGGER.error("Couldn't load structure {}: {}", resourceLocation, throwable.toString());
            return null;
        }
    }

    @Nullable
    private StructureTemplate loadFromGenerated(ResourceLocation resourceLocation) {
        if (!this.generatedDir.toFile().isDirectory()) {
            return null;
        }

        Path path = this.createAndValidatePathToStructure(resourceLocation, ".nbt");

        try (InputStream inputStream = new FileInputStream(path.toFile())) {
            return this.readStructure(inputStream);
        } catch (FileNotFoundException fileNotFoundException) {
            return null;
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load structure from {}", path, iOException);
            return null;
        }
    }

    private StructureTemplate readStructure(InputStream inputStream) throws IOException {
        CompoundTag compoundTag = NbtIo.readCompressed(inputStream);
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

    public boolean save(ResourceLocation structureTemplate) {
        StructureTemplate structureTemplate2 = this.structureRepository.get(structureTemplate);
        if (structureTemplate2 == null) {
            return false;
        }

        Path path = this.createAndValidatePathToStructure(structureTemplate, ".nbt");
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

        CompoundTag compoundTag = structureTemplate2.save(new CompoundTag());

        try (OutputStream outputStream = new FileOutputStream(path.toFile())) {
            NbtIo.writeCompressed(compoundTag, outputStream);
            return true;
        } catch (Throwable throwable) {
            return false;
        }
    }

    public Path createPathToStructure(ResourceLocation structureTemplate, String ext) {
        try {
            Path path = this.generatedDir.resolve(structureTemplate.getNamespace());
            Path path2 = path.resolve("structures");
            return FileUtil.createPathToResource(path2, structureTemplate.getPath(), ext);
        } catch (InvalidPathException invalidPathException) {
            throw new ResourceLocationException("Invalid resource path: " + structureTemplate, invalidPathException);
        }
    }

    private Path createAndValidatePathToStructure(ResourceLocation structureTemplate, String ext) {
        if (structureTemplate.getPath().contains("//")) {
            throw new ResourceLocationException("Invalid resource path: " + structureTemplate);
        } else {
            Path path = this.createPathToStructure(structureTemplate, ext);
            if (path.startsWith(this.generatedDir) && FileUtil.isPathNormalized(path) && FileUtil.isPathPortable(path)) {
                return path;
            } else {
                throw new ResourceLocationException("Invalid resource path: " + path);
            }
        }
    }

    public void remove(ResourceLocation templatePath) {
        this.structureRepository.remove(templatePath);
    }
}

