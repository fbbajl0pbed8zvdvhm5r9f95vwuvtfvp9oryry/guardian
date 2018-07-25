package net.minecraft.world.gen.structure.template;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixTypes;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.IdentifierException;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructureManager implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<Identifier, StructureTemplate> templates = Maps.newHashMap();
    private final DataFixer dfu;
    private final MinecraftServer server;
    private final Path generatedDir;

    public StructureManager(MinecraftServer minecraftServer, File file, DataFixer dataFixer) {
        this.server = minecraftServer;
        this.dfu = dataFixer;
        this.generatedDir = file.toPath().resolve("generated").normalize();
        minecraftServer.getResourceManager().addListener(this);
    }

    public StructureTemplate getOrCreate(Identifier identifier) {
        StructureTemplate structureTemplate = this.get(identifier);
        if (structureTemplate == null) {
            structureTemplate = new StructureTemplate();
            this.templates.put(identifier, structureTemplate);
        }

        return structureTemplate;
    }

    @Nullable
    public StructureTemplate get(Identifier identifier) {
        return this.templates.computeIfAbsent(identifier, identifierx -> {
            StructureTemplate structureTemplate = this.loadGeneratedStructure(identifierx);
            return structureTemplate != null ? structureTemplate : this.getStructure(identifierx);
        });
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.templates.clear();
    }

    @Nullable
    private StructureTemplate getStructure(Identifier identifier) {
        Identifier identifier2 = new Identifier(identifier.getNamespace(), "structures/" + identifier.getPath() + ".nbt");

        try (Resource resource = this.server.getResourceManager().getResource(identifier2)) {
            return this.loadStructure(resource.asStream());
        } catch (FileNotFoundException fileNotFoundException) {
            return null;
        } catch (Throwable throwable) {
            LOGGER.error("Couldn't load structure {}: {}", identifier, throwable.toString());
            return null;
        }
    }

    @Nullable
    private StructureTemplate loadGeneratedStructure(Identifier identifier) {
        if (!this.generatedDir.toFile().isDirectory()) {
            return null;
        }

        Path path = this.getAndValidateLoccation(identifier, ".nbt");

        try (InputStream inputStream = new FileInputStream(path.toFile())) {
            return this.loadStructure(inputStream);
        } catch (FileNotFoundException fileNotFoundException) {
            return null;
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load structure from {}", path, iOException);
            return null;
        }
    }

    private StructureTemplate loadStructure(InputStream inputStream) throws IOException {
        NbtCompound nbtCompound = NbtIo.readCompressed(inputStream);
        if (!nbtCompound.contains("DataVersion", 99)) {
            nbtCompound.putInt("DataVersion", 500);
        }

        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.readNbt(NbtUtils.fix(this.dfu, DataFixTypes.STRUCTURE, nbtCompound, nbtCompound.getInt("DataVersion")));
        return structureTemplate;
    }

    public boolean save(Identifier identifier) {
        StructureTemplate structureTemplate = this.templates.get(identifier);
        if (structureTemplate == null) {
            return false;
        }

        Path path = this.getAndValidateLoccation(identifier, ".nbt");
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

        NbtCompound nbtCompound = structureTemplate.writeNbt(new NbtCompound());

        try (OutputStream outputStream = new FileOutputStream(path.toFile())) {
            NbtIo.writeCompressed(nbtCompound, outputStream);
            return true;
        } catch (Throwable throwable) {
            return false;
        }
    }

    private Path getLocation(Identifier identifier, String string) {
        try {
            Path path = this.generatedDir.resolve(identifier.getNamespace());
            Path path2 = path.resolve("structures");
            return Utils.m_60216741(path2, identifier.getPath(), string);
        } catch (InvalidPathException invalidPathException) {
            throw new IdentifierException("Invalid resource path: " + identifier, invalidPathException);
        }
    }

    private Path getAndValidateLoccation(Identifier identifier, String string) {
        if (identifier.getPath().contains("//")) {
            throw new IdentifierException("Invalid resource path: " + identifier);
        } else {
            Path path = this.getLocation(identifier, string);
            if (path.startsWith(this.generatedDir) && Utils.isNormalized(path) && Utils.isLegalPath(path)) {
                return path;
            } else {
                throw new IdentifierException("Invalid resource path: " + path);
            }
        }
    }

    public void remove(Identifier identifier) {
        this.templates.remove(identifier);
    }
}

