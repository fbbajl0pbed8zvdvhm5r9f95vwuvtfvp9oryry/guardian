package net.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.bridge.game.GameVersion;
import com.mojang.bridge.game.PackType;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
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
        this.name = "21w03a";
        this.stable = false;
        this.worldVersion = 2689;
        this.protocolVersion = SharedConstants.getProtocolVersion();
        this.resourcePackVersion = 7;
        this.dataPackVersion = 7;
        this.buildTime = new Date();
        this.releaseTarget = "1.17";
    }

    private DetectedVersion(JsonObject jsonObject) {
        this.id = GsonHelper.getAsString(jsonObject, "id");
        this.name = GsonHelper.getAsString(jsonObject, "name");
        this.releaseTarget = GsonHelper.getAsString(jsonObject, "release_target");
        this.stable = GsonHelper.getAsBoolean(jsonObject, "stable");
        this.worldVersion = GsonHelper.getAsInt(jsonObject, "world_version");
        this.protocolVersion = GsonHelper.getAsInt(jsonObject, "protocol_version");
        JsonObject jsonObject2 = GsonHelper.getAsJsonObject(jsonObject, "pack_version");
        this.resourcePackVersion = GsonHelper.getAsInt(jsonObject2, "resource");
        this.dataPackVersion = GsonHelper.getAsInt(jsonObject2, "data");
        this.buildTime = Date.from(ZonedDateTime.parse(GsonHelper.getAsString(jsonObject, "build_time")).toInstant());
    }

    public static GameVersion tryDetectVersion() {
        try {
            InputStream inputStream = DetectedVersion.class.getResourceAsStream("/version.json");
            Throwable var1 = null;

            GameVersion var2;
            try {
                if (inputStream != null) {
                    InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
                    Throwable var3 = null;

                    try {
                        Object var4;
                        try {
                            var4 = new DetectedVersion(GsonHelper.parse((Reader)inputStreamReader));
                            return (GameVersion)var4;
                        } catch (Throwable var30) {
                            var4 = var30;
                            var3 = var30;
                            throw var30;
                        }
                    } finally {
                        if (inputStreamReader != null) {
                            if (var3 != null) {
                                try {
                                    inputStreamReader.close();
                                } catch (Throwable var29) {
                                    var3.addSuppressed(var29);
                                }
                            } else {
                                inputStreamReader.close();
                            }
                        }

                    }
                }

                LOGGER.warn("Missing version information!");
                var2 = BUILT_IN;
            } catch (Throwable var32) {
                var1 = var32;
                throw var32;
            } finally {
                if (inputStream != null) {
                    if (var1 != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable var28) {
                            var1.addSuppressed(var28);
                        }
                    } else {
                        inputStream.close();
                    }
                }

            }

            return var2;
        } catch (JsonParseException | IOException var34) {
            throw new IllegalStateException("Game version information is corrupt", var34);
        }
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getReleaseTarget() {
        return this.releaseTarget;
    }

    public int getWorldVersion() {
        return this.worldVersion;
    }

    public int getProtocolVersion() {
        return this.protocolVersion;
    }

    public int getPackVersion(PackType packType) {
        return packType == PackType.DATA ? this.dataPackVersion : this.resourcePackVersion;
    }

    public Date getBuildTime() {
        return this.buildTime;
    }

    public boolean isStable() {
        return this.stable;
    }
}

