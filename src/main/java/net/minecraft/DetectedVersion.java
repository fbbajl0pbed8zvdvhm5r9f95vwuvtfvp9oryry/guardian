package net.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.bridge.game.GameVersion;
import com.mojang.bridge.game.PackType;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.UUID;
import net.minecraft.util.GsonHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DetectedVersion implements GameVersion {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final GameVersion BUILT_IN = new DetectedVersion();
    private final String id;
    private final String name;
    private final boolean stable;
    private final int worldVersion;
    private final int protocolVersion;
    private final int resourcePackVersion;
    private final int dataPackVersion;
    private final Date buildTime;
    private final String releaseTarget;

    private DetectedVersion() {
        this.id = UUID.randomUUID().toString().replaceAll("-", "");
        this.name = "1.17.1";
        this.stable = true;
        this.worldVersion = 2730;
        this.protocolVersion = SharedConstants.getProtocolVersion();
        this.resourcePackVersion = 7;
        this.dataPackVersion = 7;
        this.buildTime = new Date();
        this.releaseTarget = "1.17.1";
    }

    private DetectedVersion(JsonObject json) {
        this.id = GsonHelper.getAsString(json, "id");
        this.name = GsonHelper.getAsString(json, "name");
        this.releaseTarget = GsonHelper.getAsString(json, "release_target");
        this.stable = GsonHelper.getAsBoolean(json, "stable");
        this.worldVersion = GsonHelper.getAsInt(json, "world_version");
        this.protocolVersion = GsonHelper.getAsInt(json, "protocol_version");
        JsonObject jsonObject = GsonHelper.getAsJsonObject(json, "pack_version");
        this.resourcePackVersion = GsonHelper.getAsInt(jsonObject, "resource");
        this.dataPackVersion = GsonHelper.getAsInt(jsonObject, "data");
        this.buildTime = Date.from(ZonedDateTime.parse(GsonHelper.getAsString(json, "build_time")).toInstant());
    }

    /**
     * Creates a new instance containing game version data from version.json (or fallback data if necessary).
     * 
     * For getting data, use {@link SharedConstants#getVersion} instead, as that is cached.
     */
    public static GameVersion tryDetectVersion() {
        try (InputStream inputStream = DetectedVersion.class.getResourceAsStream("/version.json")) {
            if (inputStream == null) {
                LOGGER.warn("Missing version information!");
                return BUILT_IN;
            }

            try (InputStreamReader inputStreamReader = new InputStreamReader(inputStream)) {
                return new DetectedVersion(GsonHelper.parse(inputStreamReader));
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
    public int getPackVersion(PackType type) {
        return type == PackType.DATA ? this.dataPackVersion : this.resourcePackVersion;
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

