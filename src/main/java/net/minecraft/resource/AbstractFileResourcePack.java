package net.minecraft.resource;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4454;
import net.minecraft.class_4455;
import net.minecraft.class_4457;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class AbstractFileResourcePack implements class_4454 {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final File base;

    public AbstractFileResourcePack(File file) {
        this.base = file;
    }

    private static String method_21325(class_4455 enum_, Identifier identifier) {
        return String.format("%s/%s/%s", enum_.method_21331(), identifier.getNamespace(), identifier.getPath());
    }

    protected static String relativize(File base, File target) {
        return base.toURI().relativize(target.toURI()).getPath();
    }

    @Override
    public InputStream method_5897(class_4455 enum_, Identifier identifier) throws IOException {
        return this.openFile(method_21325(enum_, identifier));
    }

    @Override
    public boolean method_5900(class_4455 enum_, Identifier identifier) {
        return this.containsFile(method_21325(enum_, identifier));
    }

    protected abstract InputStream openFile(String name) throws IOException;

    @Environment(EnvType.CLIENT)
    @Override
    public InputStream method_21330(String string) throws IOException {
        if (!string.contains("/") && !string.contains("\\")) {
            return this.openFile(string);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    protected abstract boolean containsFile(String name);

    protected void warnNonLowercaseNamespace(String namespace) {
        LOGGER.warn("ResourcePack: ignored non-lowercase namespace: {} in {}", namespace, this.base);
    }

    @Nullable
    @Override
    public <T> T method_21329(class_4457<T> lvt1) throws IOException {
        return method_21324(lvt1, this.openFile("pack.mcmeta"));
    }

    @Nullable
    public static <T> T method_21324(class_4457<T> lvt0, InputStream inputStream) {
        JsonObject jsonObject;
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            jsonObject = JsonHelper.method_21500(bufferedReader);
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Couldn't load {} metadata", lvt0.method_5956(), exception);
            return null;
        }

        if (!jsonObject.has(lvt0.method_5956())) {
            return null;
        }

        try {
            return lvt0.method_21335(JsonHelper.getObject(jsonObject, lvt0.method_5956()));
        } catch (JsonParseException jsonParseException) {
            LOGGER.error("Couldn't load {} metadata", lvt0.method_5956(), jsonParseException);
            return null;
        }
    }

    @Override
    public String method_5899() {
        return this.base.getName();
    }
}

