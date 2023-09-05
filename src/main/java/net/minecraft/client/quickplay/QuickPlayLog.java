package net.minecraft.client.quickplay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.datafixers.util.Function3;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class QuickPlayLog {
    private static final QuickPlayLog INACTIVE = new QuickPlayLog("") {
        public void log(Minecraft minecraft) {
        }

        public void setWorldData(Type type, String string, String string2) {
        }
    };
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = (new GsonBuilder()).create();
    private final Path path;
    @Nullable
    private QuickPlayWorld worldData;

    QuickPlayLog(String string) {
        this.path = Minecraft.getInstance().gameDirectory.toPath().resolve(string);
    }

    public static QuickPlayLog of(@Nullable String string) {
        return string == null ? INACTIVE : new QuickPlayLog(string);
    }

    public void setWorldData(Type type, String string, String string2) {
        this.worldData = new QuickPlayWorld(type, string, string2);
    }

    public void log(Minecraft minecraft) {
        if (minecraft.gameMode != null && this.worldData != null) {
            Util.ioPool().execute(() -> {
                try {
                    Files.deleteIfExists(this.path);
                } catch (IOException var3) {
                    LOGGER.error((String)"Failed to delete quickplay log file {}", (Object)this.path, (Object)var3);
                }

                QuickPlayEntry quickPlayEntry = new QuickPlayEntry(this.worldData, Instant.now(), minecraft.gameMode.getPlayerMode());
                DataResult var10000 = Codec.list(QuickPlayLog.QuickPlayEntry.CODEC).encodeStart(JsonOps.INSTANCE, List.of(quickPlayEntry));
                Logger var10002 = LOGGER;
                Objects.requireNonNull(var10002);
                var10000.resultOrPartial(Util.prefix("Quick Play: ", var10002::error)).ifPresent((jsonElement) -> {
                    try {
                        Files.createDirectories(this.path.getParent());
                        Files.writeString(this.path, GSON.toJson(jsonElement));
                    } catch (IOException var3) {
                        LOGGER.error((String)"Failed to write to quickplay log file {}", (Object)this.path, (Object)var3);
                    }

                });
            });
        } else {
            LOGGER.error("Failed to log session for quickplay. Missing world data or gamemode");
        }
    }

    @Environment(EnvType.CLIENT)
    private static record QuickPlayWorld(Type type, String id, String name) {
        public static final MapCodec<QuickPlayWorld> MAP_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(QuickPlayLog.Type.CODEC.fieldOf("type").forGetter(QuickPlayWorld::type), ExtraCodecs.ESCAPED_STRING.fieldOf("id").forGetter(QuickPlayWorld::id), Codec.STRING.fieldOf("name").forGetter(QuickPlayWorld::name)).apply(instance, (Function3)(QuickPlayWorld::new));
        });

        QuickPlayWorld(Type type, String string, String string2) {
            this.type = type;
            this.id = string;
            this.name = string2;
        }

        public Type type() {
            return this.type;
        }

        public String id() {
            return this.id;
        }

        public String name() {
            return this.name;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Type implements StringRepresentable {
        SINGLEPLAYER("singleplayer"),
        MULTIPLAYER("multiplayer"),
        REALMS("realms");

        static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);
        private final String name;

        private Type(String string) {
            this.name = string;
        }

        public String getSerializedName() {
            return this.name;
        }
    }

    @Environment(EnvType.CLIENT)
    static record QuickPlayEntry(QuickPlayWorld quickPlayWorld, Instant lastPlayedTime, GameType gamemode) {
        public static final Codec<QuickPlayEntry> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(QuickPlayLog.QuickPlayWorld.MAP_CODEC.forGetter(QuickPlayEntry::quickPlayWorld), ExtraCodecs.INSTANT_ISO8601.fieldOf("lastPlayedTime").forGetter(QuickPlayEntry::lastPlayedTime), GameType.CODEC.fieldOf("gamemode").forGetter(QuickPlayEntry::gamemode)).apply(instance, (Function3)(QuickPlayEntry::new));
        });

        QuickPlayEntry(QuickPlayWorld quickPlayWorld, Instant instant, GameType gameType) {
            this.quickPlayWorld = quickPlayWorld;
            this.lastPlayedTime = instant;
            this.gamemode = gameType;
        }

        public QuickPlayWorld quickPlayWorld() {
            return this.quickPlayWorld;
        }

        public Instant lastPlayedTime() {
            return this.lastPlayedTime;
        }

        public GameType gamemode() {
            return this.gamemode;
        }
    }
}

