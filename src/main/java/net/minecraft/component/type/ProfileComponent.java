package net.minecraft.component.type;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_11755;
import net.minecraft.class_9296$class_11756;
import net.minecraft.class_9296$class_11758;
import net.minecraft.item.tooltip.TooltipAppender;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Uuids;
import net.minecraft.util.dynamic.Codecs;

public abstract sealed class ProfileComponent implements TooltipAppender permits class_9296$class_11758, class_9296$class_11756 {
    public static final Codec<ProfileComponent> CODEC = Codec.either(Codecs.field_62070, ProfileComponent.class_11757.field_62074)
        .xmap(ProfileComponent::method_73308, ProfileComponent::method_73305);
    public static final PacketCodec<ByteBuf, ProfileComponent> PACKET_CODEC = PacketCodecs.either(
            PacketCodecs.GAME_PROFILE, ProfileComponent.class_11757.field_62075
        )
        .xmap(ProfileComponent::method_73308, ProfileComponent::method_73305);
    protected final GameProfile field_62071;

    private static ProfileComponent method_73308(Either<GameProfile, ProfileComponent.class_11757> either) {
        return either.map(
            gameProfile -> new class_9296$class_11758(Either.left(gameProfile)),
            record -> record.properties.isEmpty() && record.id.isPresent() != record.name.isPresent()
                ? record.name
                    .<ProfileComponent>map(string -> new class_9296$class_11756(Either.left(string)))
                    .orElseGet(() -> new class_9296$class_11756(Either.right(record.id.get())))
                : new class_9296$class_11758(Either.right(record))
        );
    }

    public static ProfileComponent method_73307(GameProfile gameProfile) {
        return new class_9296$class_11758(Either.left(gameProfile));
    }

    public static ProfileComponent method_73312(UUID uUID) {
        return new class_9296$class_11756(Either.right(uUID));
    }

    protected abstract Either<GameProfile, ProfileComponent.class_11757> method_73305();

    protected ProfileComponent(GameProfile gameProfile) {
        this.field_62071 = gameProfile;
    }

    public abstract CompletableFuture<GameProfile> method_73306(class_11755 var1);

    public GameProfile method_73313() {
        return this.field_62071;
    }

    static GameProfile method_73311(Optional<String> optional, Optional<UUID> optional2) {
        String string = optional.orElse("");
        UUID uUID = optional2.orElseGet(() -> Uuids.getOfflinePlayerUuid(string));
        return new GameProfile(uUID, string);
    }

    public abstract Optional<String> method_73317();

    protected record class_11757(Optional<String> name, Optional<UUID> id, PropertyMap properties) {
        private static final Codec<ProfileComponent.class_11757> field_62076 = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codecs.PLAYER_NAME.optionalFieldOf("name").forGetter(ProfileComponent.class_11757::name),
                    Uuids.INT_STREAM_CODEC.optionalFieldOf("id").forGetter(ProfileComponent.class_11757::id),
                    Codecs.GAME_PROFILE_PROPERTY_MAP.optionalFieldOf("properties", new PropertyMap()).forGetter(ProfileComponent.class_11757::properties)
                )
                .apply(instance, ProfileComponent.class_11757::new)
        );
        public static final Codec<ProfileComponent.class_11757> field_62074 = Codec.withAlternative(
            field_62076, Codecs.PLAYER_NAME, string -> new ProfileComponent.class_11757(Optional.of(string), Optional.empty(), new PropertyMap())
        );
        public static final PacketCodec<ByteBuf, ProfileComponent.class_11757> field_62075 = PacketCodec.tuple(
            PacketCodecs.field_62276.collect(PacketCodecs::optional),
            ProfileComponent.class_11757::name,
            Uuids.PACKET_CODEC.collect(PacketCodecs::optional),
            ProfileComponent.class_11757::id,
            PacketCodecs.PROPERTY_MAP,
            ProfileComponent.class_11757::properties,
            ProfileComponent.class_11757::new
        );

        private GameProfile method_73321() {
            GameProfile gameProfile = ProfileComponent.method_73311(this.name, this.id);
            gameProfile.getProperties().putAll(this.properties);
            return gameProfile;
        }
    }
}

