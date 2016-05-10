package net.minecraft.structure;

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
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import org.apache.commons.io.IOUtils;

public class class_2763 {
    private final Map<String, Structure> field_13022 = Maps.newHashMap();
    private final String field_13023;

    public class_2763() {
        this("structures");
    }

    public class_2763(String string) {
        this.field_13023 = string;
    }

    public Structure method_11861(@Nullable MinecraftServer server, Identifier identifier) {
        String string = identifier.getPath();
        if (this.field_13022.containsKey(string)) {
            return this.field_13022.get(string);
        }

        if (server != null) {
            this.method_11862(server, identifier);
        } else {
            this.method_11860(identifier);
        }

        if (this.field_13022.containsKey(string)) {
            return this.field_13022.get(string);
        }

        Structure structure = new Structure();
        this.field_13022.put(string, structure);
        return structure;
    }

    public boolean method_11862(MinecraftServer minecraftServer, Identifier identifier) {
        String string = identifier.getPath();
        File file = minecraftServer.getFile(this.field_13023);
        File file2 = new File(file, string + ".nbt");
        if (!file2.exists()) {
            return this.method_11860(identifier);
        }

        InputStream inputStream = null;

        try {
            inputStream = new FileInputStream(file2);
            this.method_11859(string, inputStream);
        } catch (Throwable throwable) {
            return false;
        } finally {
            IOUtils.closeQuietly(inputStream);
        }

        return true;
    }

    private boolean method_11860(Identifier identifier) {
        String string = identifier.getNamespace();
        String string2 = identifier.getPath();
        InputStream inputStream = null;

        try {
            inputStream = MinecraftServer.class.getResourceAsStream("/assets/" + string + "/structures/" + string2 + ".nbt");
            this.method_11859(string2, inputStream);
        } catch (Throwable throwable) {
            return false;
        } finally {
            IOUtils.closeQuietly(inputStream);
        }

        return true;
    }

    private void method_11859(String string, InputStream inputStream) throws IOException {
        NbtCompound nbtCompound = NbtIo.readCompressed(inputStream);
        Structure structure = new Structure();
        structure.method_11897(nbtCompound);
        this.field_13022.put(string, structure);
    }

    public boolean method_11863(MinecraftServer minecraftServer, Identifier identifier) {
        String string = identifier.getPath();
        if (!this.field_13022.containsKey(string)) {
            return false;
        }

        File file = minecraftServer.getFile(this.field_13023);
        if (!file.exists()) {
            if (!file.mkdirs()) {
                return false;
            }
        } else if (!file.isDirectory()) {
            return false;
        }

        File file2 = new File(file, string + ".nbt");
        Structure structure = this.field_13022.get(string);
        OutputStream outputStream = null;

        try {
            NbtCompound nbtCompound = structure.method_11891(new NbtCompound());
            outputStream = new FileOutputStream(file2);
            NbtIo.writeCompressed(nbtCompound, outputStream);
        } catch (Throwable throwable) {
            return false;
        } finally {
            IOUtils.closeQuietly(outputStream);
        }

        return true;
    }
}

