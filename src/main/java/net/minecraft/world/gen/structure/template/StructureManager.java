package net.minecraft.world.gen.structure.template;

import com.google.common.collect.Maps;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructureManager implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<Identifier, StructureTemplate> templates = Maps.newHashMap();
    private final DataFixerUpper dfu;
    private final MinecraftServer server;
    private final File generatedDir;

    public StructureManager(MinecraftServer minecraftServer, File file, DataFixerUpper dataFixerUpper) {
        this.server = minecraftServer;
        this.dfu = dataFixerUpper;
        this.generatedDir = new File(file, "generated/");
        minecraftServer.getResourceManager().addListener(this);
    }

    public StructureTemplate getOrCreate(Identifier identifier) {
        StructureTemplate structureTemplate = this.getStructure(identifier);
        if (structureTemplate == null) {
            structureTemplate = new StructureTemplate();
            this.templates.put(identifier, structureTemplate);
        }

        return structureTemplate;
    }

    @Nullable
    public StructureTemplate getStructure(Identifier identifier) {
        if (!this.templates.containsKey(identifier) && !this.loadGeneratedStructure(identifier)) {
            try (Resource resource = this.server
                    .getResourceManager()
                    .getResource(new Identifier(identifier.getNamespace(), "structures/" + identifier.getPath() + ".nbt"))) {
                this.loadStructure(identifier, resource.asStream());
            } catch (Throwable throwable) {
                LOGGER.error("Couldn't load structure {}: {}", identifier, throwable.toString());
            }
        }

        return this.templates.get(identifier);
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.templates.clear();
    }

    private boolean loadGeneratedStructure(Identifier identifier) {
        if (!this.generatedDir.isDirectory()) {
            return false;
        }

        File file = new File(this.generatedDir, identifier.getNamespace() + "/" + "structures/" + identifier.getPath() + ".nbt");

        try (InputStream inputStream = new FileInputStream(file)) {
            this.loadStructure(identifier, inputStream);
            return true;
        } catch (FileNotFoundException fileNotFoundException) {
            return false;
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load structure from " + file, iOException);
            return false;
        }
    }

    private void loadStructure(Identifier identifier, InputStream inputStream) throws IOException {
        NbtCompound nbtCompound = NbtIo.readCompressed(inputStream);
        if (!nbtCompound.contains("DataVersion", 99)) {
            nbtCompound.putInt("DataVersion", 500);
        }

        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.readNbt(this.dfu.m_19773155(References.STRUCTURE, nbtCompound));
        this.templates.put(identifier, structureTemplate);
    }

    public boolean save(Identifier identifier) {
        StructureTemplate structureTemplate = this.templates.get(identifier);
        if (structureTemplate == null) {
            return false;
        }

        File file = new File(this.generatedDir, identifier.getNamespace() + "/" + "structures/" + identifier.getPath() + ".nbt");
        File file2 = file.getParentFile();
        if (file2 != null && !file2.isDirectory() && !file2.mkdirs()) {
            LOGGER.error("Could not create directory for generated structures at " + file2);
            return false;
        }

        NbtCompound nbtCompound = structureTemplate.writeNbt(new NbtCompound());

        try (OutputStream outputStream = new FileOutputStream(file)) {
            NbtIo.writeCompressed(nbtCompound, outputStream);
            return true;
        } catch (Throwable throwable) {
            return false;
        }
    }

    public void remove(Identifier identifier) {
        this.templates.remove(identifier);
    }
}

