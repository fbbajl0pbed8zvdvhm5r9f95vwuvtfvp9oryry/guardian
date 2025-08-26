package net.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.UUID;
import net.minecraft.resource.PackVersion;
import net.minecraft.util.JsonHelper;
import org.slf4j.Logger;

public class MinecraftVersion {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final GameVersion CURRENT = method_73080(UUID.randomUUID().toString().replaceAll("-", ""), "Development Version");

    public static GameVersion method_73080(String string, String string2) {
        return method_73081(string, string2, false);
    }

    public static GameVersion method_73081(String string, String string2, boolean bl) {
        return new GameVersion.Impl(
            string, string2, new SaveVersion(4542, "main"), SharedConstants.getProtocolVersion(), PackVersion.of(67, 0), PackVersion.of(85, 0), new Date(), bl
        );
    }

    private static GameVersion fromJson(JsonObject json) {
        JsonObject jsonObject = JsonHelper.getObject(json, "pack_version");
        return new GameVersion.Impl(
            JsonHelper.getString(json, "id"),
            JsonHelper.getString(json, "name"),
            new SaveVersion(JsonHelper.getInt(json, "world_version"), JsonHelper.getString(json, "series_id", "main")),
            JsonHelper.getInt(json, "protocol_version"),
            PackVersion.of(JsonHelper.getInt(jsonObject, "resource_major"), JsonHelper.getInt(jsonObject, "resource_minor")),
            PackVersion.of(JsonHelper.getInt(jsonObject, "data_major"), JsonHelper.getInt(jsonObject, "data_minor")),
            Date.from(ZonedDateTime.parse(JsonHelper.getString(json, "build_time")).toInstant()),
            JsonHelper.getBoolean(json, "stable")
        );
    }

    public static GameVersion create() {
        try (InputStream inputStream = MinecraftVersion.class.getResourceAsStream("/version.json")) {
            if (inputStream == null) {
                LOGGER.warn("Missing version information!");
                return CURRENT;
            }

            try (InputStreamReader inputStreamReader = new InputStreamReader(inputStream)) {
                return fromJson(JsonHelper.deserialize(inputStreamReader));
            }
        } catch (IOException | JsonParseException exception) {
            throw new IllegalStateException("Game version information is corrupt", exception);
        }
    }
}

