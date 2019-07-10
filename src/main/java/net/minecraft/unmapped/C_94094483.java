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

public class C_94094483 implements GameVersion {
    private static final Logger f_14513212 = LogManager.getLogger();
    private final String f_74722073;
    private final String f_16998363;
    private final boolean f_40811605;
    private final int f_90589729;
    private final int f_72830526;
    private final int f_77893702;
    private final Date f_77082574;
    private final String f_84778784;

    public C_94094483() {
        this.f_74722073 = UUID.randomUUID().toString().replaceAll("-", "");
        this.f_16998363 = "1.14.4 Pre-Release 4";
        this.f_40811605 = false;
        this.f_90589729 = 1972;
        this.f_72830526 = 494;
        this.f_77893702 = 4;
        this.f_77082574 = new Date();
        this.f_84778784 = "1.14.4";
    }

    protected C_94094483(JsonObject jsonObject) {
        this.f_74722073 = JsonUtils.getString(jsonObject, "id");
        this.f_16998363 = JsonUtils.getString(jsonObject, "name");
        this.f_84778784 = JsonUtils.getString(jsonObject, "release_target");
        this.f_40811605 = JsonUtils.getBoolean(jsonObject, "stable");
        this.f_90589729 = JsonUtils.getInteger(jsonObject, "world_version");
        this.f_72830526 = JsonUtils.getInteger(jsonObject, "protocol_version");
        this.f_77893702 = JsonUtils.getInteger(jsonObject, "pack_version");
        this.f_77082574 = Date.from(ZonedDateTime.parse(JsonUtils.getString(jsonObject, "build_time")).toInstant());
    }

    public static GameVersion m_36908319() {
        try (InputStream inputStream = C_94094483.class.getResourceAsStream("/version.json")) {
            if (inputStream == null) {
                f_14513212.warn("Missing version information!");
                return new C_94094483();
            }

            try (InputStreamReader inputStreamReader = new InputStreamReader(inputStream)) {
                return new C_94094483(JsonUtils.getJsonObject(inputStreamReader));
            }
        } catch (IOException | JsonParseException exception) {
            throw new IllegalStateException("Game version information is corrupt", exception);
        }
    }

    @Override
    public String getId() {
        return this.f_74722073;
    }

    @Override
    public String getName() {
        return this.f_16998363;
    }

    @Override
    public String getReleaseTarget() {
        return this.f_84778784;
    }

    @Override
    public int getWorldVersion() {
        return this.f_90589729;
    }

    @Override
    public int getProtocolVersion() {
        return this.f_72830526;
    }

    @Override
    public int getPackVersion() {
        return this.f_77893702;
    }

    @Override
    public Date getBuildTime() {
        return this.f_77082574;
    }

    @Override
    public boolean isStable() {
        return this.f_40811605;
    }
}

