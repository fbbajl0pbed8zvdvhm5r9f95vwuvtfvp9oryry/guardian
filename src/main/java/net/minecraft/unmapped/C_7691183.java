package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.bridge.game.GameVersion;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.UUID;
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_7691183 implements GameVersion {
    private static final Logger f_7487020 = LogManager.getLogger();
    private final String f_0478879;
    private final String f_0587859;
    private final boolean f_1682480;
    private final int f_8459649;
    private final int f_0176069;
    private final int f_0826832;
    private final Date f_0915136;
    private final String f_7035257;

    public C_7691183() {
        this.f_0478879 = UUID.randomUUID().toString().replaceAll("-", "");
        this.f_0587859 = "1.14.1 Pre-Release 2";
        this.f_1682480 = false;
        this.f_8459649 = 1956;
        this.f_0176069 = 479;
        this.f_0826832 = 4;
        this.f_0915136 = new Date();
        this.f_7035257 = "1.14.1";
    }

    protected C_7691183(JsonObject jsonObject) {
        this.f_0478879 = JsonUtils.getString(jsonObject, "id");
        this.f_0587859 = JsonUtils.getString(jsonObject, "name");
        this.f_7035257 = JsonUtils.getString(jsonObject, "release_target");
        this.f_1682480 = JsonUtils.getBoolean(jsonObject, "stable");
        this.f_8459649 = JsonUtils.getInteger(jsonObject, "world_version");
        this.f_0176069 = JsonUtils.getInteger(jsonObject, "protocol_version");
        this.f_0826832 = JsonUtils.getInteger(jsonObject, "pack_version");
        this.f_0915136 = Date.from(ZonedDateTime.parse(JsonUtils.getString(jsonObject, "build_time")).toInstant());
    }

    public static GameVersion m_3290895() {
        try (InputStream inputStream = C_7691183.class.getResourceAsStream("/version.json")) {
            if (inputStream == null) {
                f_7487020.warn("Missing version information!");
                return new C_7691183();
            }

            try (InputStreamReader inputStreamReader = new InputStreamReader(inputStream)) {
                return new C_7691183(JsonUtils.getJsonObject(inputStreamReader));
            }
        } catch (IOException | JsonParseException exception) {
            throw new IllegalStateException("Game version information is corrupt", exception);
        }
    }

    @Override
    public String getId() {
        return this.f_0478879;
    }

    @Override
    public String getName() {
        return this.f_0587859;
    }

    @Override
    public String getReleaseTarget() {
        return this.f_7035257;
    }

    @Override
    public int getWorldVersion() {
        return this.f_8459649;
    }

    @Override
    public int getProtocolVersion() {
        return this.f_0176069;
    }

    @Override
    public int getPackVersion() {
        return this.f_0826832;
    }

    @Override
    public Date getBuildTime() {
        return this.f_0915136;
    }

    @Override
    public boolean isStable() {
        return this.f_1682480;
    }
}

