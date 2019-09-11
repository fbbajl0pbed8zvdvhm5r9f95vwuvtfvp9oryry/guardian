package net.minecraft.structure;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import java.io.File;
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
import net.minecraft.datafixers.DataFixTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloadListener;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.FileNameUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.InvalidIdentifierException;
import net.minecraft.util.TagHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructureManager implements SynchronousResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<Identifier, Structure> structures = Maps.newHashMap();
    private final DataFixer dataFixer;
    private final MinecraftServer server;
    private final Path generatedPath;

    public StructureManager(MinecraftServer minecraftServer, File file, DataFixer dataFixer) {
        this.server = minecraftServer;
        this.dataFixer = dataFixer;
        this.generatedPath = file.toPath().resolve("generated").normalize();
        minecraftServer.getDataManager().registerListener(this);
    }

    public Structure getStructureOrBlank(Identifier identifier) {
        Structure structure = this.getStructure(identifier);
        if (structure == null) {
            structure = new Structure();
            this.structures.put(identifier, structure);
        }

        return structure;
    }

    @Nullable
    public Structure getStructure(Identifier identifier) {
        return this.structures.computeIfAbsent(identifier, identifierx -> {
            Structure structure = this.loadStructureFromFile(identifierx);
            return structure != null ? structure : this.loadStructureFromResource(identifierx);
        });
    }

    @Override
    public void apply(ResourceManager resourceManager) {
        this.structures.clear();
    }

    @Nullable
    private Structure loadStructureFromResource(Identifier identifier) {
        Identifier identifier2 = new Identifier(identifier.getNamespace(), "structures/" + identifier.getPath() + ".nbt");

        try (Resource resource = this.server.getDataManager().getResource(identifier2)) {
            return this.readStructure(resource.getInputStream());
        } catch (FileNotFoundException fileNotFoundException) {
            return null;
        } catch (Throwable throwable) {
            LOGGER.error("Couldn't load structure {}: {}", identifier, throwable.toString());
            return null;
        }
    }

    @Nullable
    private Structure loadStructureFromFile(Identifier identifier) {
        if (!this.generatedPath.toFile().isDirectory()) {
            return null;
        }

        Path path = this.getAndCheckStructurePath(identifier, ".nbt");

        try (InputStream inputStream = new FileInputStream(path.toFile())) {
            return this.readStructure(inputStream);
        } catch (FileNotFoundException fileNotFoundException) {
            return null;
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load structure from {}", path, iOException);
            return null;
        }
    }

    private Structure readStructure(InputStream inputStream) throws IOException {
        CompoundTag compoundTag = NbtIo.readCompressed(inputStream);
        return this.createStructure(compoundTag);
    }

    public Structure createStructure(CompoundTag compoundTag) {
        if (!compoundTag.containsKey("DataVersion", 99)) {
            compoundTag.putInt("DataVersion", 500);
        }

        Structure structure = new Structure();
        structure.fromTag(TagHelper.update(this.dataFixer, DataFixTypes.STRUCTURE, compoundTag, compoundTag.getInt("DataVersion")));
        return structure;
    }

    public boolean saveStructure(Identifier identifier) {
        Structure structure = this.structures.get(identifier);
        if (structure == null) {
            return false;
        }

        Path path = this.getAndCheckStructurePath(identifier, ".nbt");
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

        CompoundTag compoundTag = structure.toTag(new CompoundTag());

        try (OutputStream outputStream = new FileOutputStream(path.toFile())) {
            NbtIo.writeCompressed(compoundTag, outputStream);
            return true;
        } catch (Throwable throwable) {
            return false;
        }
    }

    public Path getStructurePath(Identifier identifier, String string) {
        try {
            Path path = this.generatedPath.resolve(identifier.getNamespace());
            Path path2 = path.resolve("structures");
            return FileNameUtil.getResourcePath(path2, identifier.getPath(), string);
        } catch (InvalidPathException invalidPathException) {
            throw new InvalidIdentifierException("Invalid resource path: " + identifier, invalidPathException);
        }
    }

    private Path getAndCheckStructurePath(Identifier identifier, String string) {
        if (identifier.getPath().contains("//")) {
            throw new InvalidIdentifierException("Invalid resource path: " + identifier);
        } else {
            Path path = this.getStructurePath(identifier, string);
            if (path.startsWith(this.generatedPath) && FileNameUtil.isNormal(path) && FileNameUtil.isAllowedName(path)) {
                return path;
            } else {
                throw new InvalidIdentifierException("Invalid resource path: " + path);
            }
        }
    }

    public void unloadStructure(Identifier identifier) {
        this.structures.remove(identifier);
    }
}

