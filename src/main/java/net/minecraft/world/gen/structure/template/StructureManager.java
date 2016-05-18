package net.minecraft.world.gen.structure.template;

import com.google.common.collect.Maps;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.io.IOUtils;

public class StructureManager {
    private final Map<String, StructureTemplate> templates = Maps.newHashMap();
    private final String dir;

    public StructureManager() {
        this("structures");
    }

    public StructureManager(String string) {
        this.dir = string;
    }

    public StructureTemplate getOrCreate(@Nullable MinecraftServer minecraftServer, Identifier identifier) {
        StructureTemplate structureTemplate = this.getStructure(minecraftServer, identifier);
        if (structureTemplate == null) {
            structureTemplate = new StructureTemplate();
            this.templates.put(identifier.getPath(), structureTemplate);
        }

        return structureTemplate;
    }

    @Nullable
    public StructureTemplate getStructure(@Nullable MinecraftServer minecraftServer, Identifier identifier) {
        String string = identifier.getPath();
        if (this.templates.containsKey(string)) {
            return this.templates.get(string);
        }

        if (minecraftServer != null) {
            this.loadFromNbt(minecraftServer, identifier);
        } else {
            this.loadGeneratedStructure(identifier);
        }

        return this.templates.containsKey(string) ? this.templates.get(string) : null;
    }

    public boolean loadFromNbt(MinecraftServer minecraftServer, Identifier identifier) {
        String string = identifier.getPath();
        File file = minecraftServer.getFile(this.dir);
        File file2 = new File(file, string + ".nbt");
        if (!file2.exists()) {
            return this.loadGeneratedStructure(identifier);
        }

        InputStream inputStream = null;

        try {
            inputStream = new FileInputStream(file2);
            this.loadStructure(string, inputStream);
        } catch (Throwable throwable) {
            return false;
        } finally {
            IOUtils.closeQuietly(inputStream);
        }

        return true;
    }

    private boolean loadGeneratedStructure(Identifier identifier) {
        String string = identifier.getNamespace();
        String string2 = identifier.getPath();
        InputStream inputStream = null;

        try {
            inputStream = MinecraftServer.class.getResourceAsStream("/assets/" + string + "/structures/" + string2 + ".nbt");
            this.loadStructure(string2, inputStream);
        } catch (Throwable throwable) {
            return false;
        } finally {
            IOUtils.closeQuietly(inputStream);
        }

        return true;
    }

    private void loadStructure(String string, InputStream inputStream) throws IOException {
        NbtCompound nbtCompound = NbtIo.readCompressed(inputStream);
        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.readNbt(nbtCompound);
        this.templates.put(string, structureTemplate);
    }

    public boolean save(MinecraftServer minecraftServer, Identifier identifier) {
        String string = identifier.getPath();
        if (!this.templates.containsKey(string)) {
            return false;
        }

        File file = minecraftServer.getFile(this.dir);
        if (!file.exists()) {
            if (!file.mkdirs()) {
                return false;
            }
        } else if (!file.isDirectory()) {
            return false;
        }

        File file2 = new File(file, string + ".nbt");
        StructureTemplate structureTemplate = this.templates.get(string);
        OutputStream outputStream = null;

        try {
            NbtCompound nbtCompound = structureTemplate.writeNbt(new NbtCompound());
            outputStream = new FileOutputStream(file2);
            NbtIo.writeCompressed(nbtCompound, outputStream);
        } catch (Throwable throwable) {
            return false;
        } finally {
            IOUtils.closeQuietly(outputStream);
        }

        return true;
    }

    public void remove(Identifier identifier) {
        this.templates.remove(identifier.getPath());
    }
}

