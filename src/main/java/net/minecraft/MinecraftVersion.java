package net.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.bridge.game.GameVersion;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.UUID;
import net.minecraft.util.JsonHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MinecraftVersion implements GameVersion {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final GameVersion field_25319 = new MinecraftVersion();
    private final String id;
    private final String name;
    private final boolean stable;
    private final int worldVersion;
    private final int protocolVersion;
    private final int packVersion;
    private final Date buildTime;
    private final String releaseTarget;

    private MinecraftVersion() {
        this.id = UUID.randomUUID().toString().replaceAll("-", "");
        this.name = "1.16.4-pre2";
        this.stable = false;
        this.worldVersion = 2582;
        this.protocolVersion = SharedConstants.method_31372();
        this.packVersion = 6;
        this.buildTime = new Date();
        this.releaseTarget = "1.16.4";
    }

    private MinecraftVersion(JsonObject jsonObject) {
        this.id = JsonHelper.getString(jsonObject, "id");
        this.name = JsonHelper.getString(jsonObject, "name");
        this.releaseTarget = JsonHelper.getString(jsonObject, "release_target");
        this.stable = JsonHelper.getBoolean(jsonObject, "stable");
        this.worldVersion = JsonHelper.getInt(jsonObject, "world_version");
        this.protocolVersion = JsonHelper.getInt(jsonObject, "protocol_version");
        this.packVersion = JsonHelper.getInt(jsonObject, "pack_version");
        this.buildTime = Date.from(ZonedDateTime.parse(JsonHelper.getString(jsonObject, "build_time")).toInstant());
    }

    public static GameVersion create() {
        try (InputStream inputStream = MinecraftVersion.class.getResourceAsStream("/version.json")) {
            if (inputStream == null) {
                LOGGER.warn("Missing version information!");
                return field_25319;
            }

            try (InputStreamReader inputStreamReader = new InputStreamReader(inputStream)) {
                return new MinecraftVersion(JsonHelper.deserialize(inputStreamReader));
            }
        } catch (IOException | JsonParseException exception) {
            throw new IllegalStateException("Game version information is corrupt", exception);
        }
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getReleaseTarget() {
        return this.releaseTarget;
    }

    @Override
    public int getWorldVersion() {
        return this.worldVersion;
    }

    @Override
    public int getProtocolVersion() {
        return this.protocolVersion;
    }

    @Override
    public int getPackVersion() {
        return this.packVersion;
    }

    @Override
    public Date getBuildTime() {
        return this.buildTime;
    }

    @Override
    public boolean isStable() {
        return this.stable;
    }
}

