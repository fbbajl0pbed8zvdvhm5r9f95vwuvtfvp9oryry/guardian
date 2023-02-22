package net.minecraft.network.protocol.status;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;

public record ServerStatus(Component description, Optional<Players> players, Optional<Version> version, Optional<Favicon> favicon, boolean enforcesSecureChat) {
    public static final Codec<ServerStatus> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.COMPONENT.optionalFieldOf("description", CommonComponents.EMPTY).forGetter(ServerStatus::description), ServerStatus.Players.CODEC.optionalFieldOf("players").forGetter(ServerStatus::players), ServerStatus.Version.CODEC.optionalFieldOf("version").forGetter(ServerStatus::version), ServerStatus.Favicon.CODEC.optionalFieldOf("favicon").forGetter(ServerStatus::favicon), Codec.BOOL.optionalFieldOf("enforcesSecureChat", false).forGetter(ServerStatus::enforcesSecureChat)).apply(instance, (Function5)(ServerStatus::new));
    });

    public ServerStatus(Component component, Optional<Players> optional, Optional<Version> optional2, Optional<Favicon> optional3, boolean bl) {
        this.description = component;
        this.players = optional;
        this.version = optional2;
        this.favicon = optional3;
        this.enforcesSecureChat = bl;
    }

    public Component description() {
        return this.description;
    }

    public Optional<Players> players() {
        return this.players;
    }

    public Optional<Version> version() {
        return this.version;
    }

    public Optional<Favicon> favicon() {
        return this.favicon;
    }

    public boolean enforcesSecureChat() {
        return this.enforcesSecureChat;
    }

    public static record Players(int max, int online, List<GameProfile> sample) {
        private static final Codec<GameProfile> PROFILE_CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(GameProfile::getId), Codec.STRING.fieldOf("name").forGetter(GameProfile::getName)).apply(instance, (BiFunction)(GameProfile::new));
        });
        public static final Codec<Players> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.INT.fieldOf("max").forGetter(Players::max), Codec.INT.fieldOf("online").forGetter(Players::online), PROFILE_CODEC.listOf().optionalFieldOf("sample", List.of()).forGetter(Players::sample)).apply(instance, (Function3)(Players::new));
        });

        public Players(int i, int j, List<GameProfile> list) {
            this.max = i;
            this.online = j;
            this.sample = list;
        }

        public int max() {
            return this.max;
        }

        public int online() {
            return this.online;
        }

        public List<GameProfile> sample() {
            return this.sample;
        }
    }

    public static record Version(String name, int protocol) {
        public static final Codec<Version> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.STRING.fieldOf("name").forGetter(Version::name), Codec.INT.fieldOf("protocol").forGetter(Version::protocol)).apply(instance, (BiFunction)(Version::new));
        });

        public Version(String string, int i) {
            this.name = string;
            this.protocol = i;
        }

        public static Version current() {
            WorldVersion worldVersion = SharedConstants.getCurrentVersion();
            return new Version(worldVersion.getName(), worldVersion.getProtocolVersion());
        }

        public String name() {
            return this.name;
        }

        public int protocol() {
            return this.protocol;
        }
    }

    public static record Favicon(byte[] iconBytes) {
        public static final int WIDTH = 64;
        public static final int HEIGHT = 64;
        private static final String PREFIX = "data:image/png;base64,";
        public static final Codec<Favicon> CODEC;

        public Favicon(byte[] bs) {
            this.iconBytes = bs;
        }

        public byte[] iconBytes() {
            return this.iconBytes;
        }

        static {
            CODEC = Codec.STRING.comapFlatMap((string) -> {
                if (!string.startsWith("data:image/png;base64,")) {
                    return DataResult.error(() -> {
                        return "Unknown format";
                    });
                } else {
                    try {
                        String string2 = string.substring("data:image/png;base64,".length()).replaceAll("\n", "");
                        byte[] bs = Base64.getDecoder().decode(string2.getBytes(StandardCharsets.UTF_8));
                        return DataResult.success(new Favicon(bs));
                    } catch (IllegalArgumentException var3) {
                        return DataResult.error(() -> {
                            return "Malformed base64 server icon";
                        });
                    }
                }
            }, (favicon) -> {
                String var10000 = new String(Base64.getEncoder().encode(favicon.iconBytes), StandardCharsets.UTF_8);
                return "data:image/png;base64," + var10000;
            });
        }
    }
}

