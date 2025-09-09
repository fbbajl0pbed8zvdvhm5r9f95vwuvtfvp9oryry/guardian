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
import java.util.function.Consumer;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.item.Item;
import net.minecraft.item.tooltip.TooltipAppender;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.server.GameProfileResolver;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.util.Uuids;
import net.minecraft.util.dynamic.Codecs;

public abstract sealed class ProfileComponent implements TooltipAppender permits ProfileComponent.Static, ProfileComponent.Dynamic {
    private static final GameProfile EMPTY = new GameProfile(Util.NIL_UUID, "");
    public static final Codec<ProfileComponent> CODEC = Codec.either(Codecs.INT_STREAM_UUID_GAME_PROFILE_CODEC, ProfileComponent.Data.CODEC)
        .xmap(ProfileComponent::ofDispatched, ProfileComponent::get);
    public static final PacketCodec<ByteBuf, ProfileComponent> PACKET_CODEC = PacketCodecs.either(PacketCodecs.GAME_PROFILE, ProfileComponent.Data.PACKET_CODEC)
        .xmap(ProfileComponent::ofDispatched, ProfileComponent::get);
    protected final GameProfile profile;

    private static ProfileComponent ofDispatched(Either<GameProfile, ProfileComponent.Data> profileOrData) {
        return profileOrData.map(
            profile -> new ProfileComponent.Static(Either.left(profile)),
            data -> data.properties.isEmpty() && data.id.isPresent() != data.name.isPresent()
                ? data.name
                    .<ProfileComponent>map(name -> new ProfileComponent.Dynamic(Either.left(name)))
                    .orElseGet(() -> new ProfileComponent.Dynamic(Either.right(data.id.get())))
                : new ProfileComponent.Static(Either.right(data))
        );
    }

    public static ProfileComponent ofStatic(GameProfile profile) {
        return new ProfileComponent.Static(Either.left(profile));
    }

    public static ProfileComponent ofDynamic(UUID id) {
        return new ProfileComponent.Dynamic(Either.right(id));
    }

    protected abstract Either<GameProfile, ProfileComponent.Data> get();

    protected ProfileComponent(GameProfile profile) {
        this.profile = profile;
    }

    public abstract CompletableFuture<GameProfile> resolve(GameProfileResolver resolver);

    public GameProfile getGameProfile() {
        return this.profile;
    }

    static GameProfile createGameProfile(Optional<String> name, Optional<UUID> id, PropertyMap properties) {
        if (name.isEmpty() && id.isEmpty()) {
            return EMPTY;
        }

        String string = name.orElse("");
        UUID uUID = id.orElseGet(() -> Uuids.getOfflinePlayerUuid(string));
        return new GameProfile(uUID, string, properties);
    }

    public abstract Optional<String> getName();

    protected record Data(Optional<String> name, Optional<UUID> id, PropertyMap properties) {
        private static final Codec<ProfileComponent.Data> RECORD_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codecs.PLAYER_NAME.optionalFieldOf("name").forGetter(ProfileComponent.Data::name),
                    Uuids.INT_STREAM_CODEC.optionalFieldOf("id").forGetter(ProfileComponent.Data::id),
                    Codecs.GAME_PROFILE_PROPERTY_MAP.optionalFieldOf("properties", PropertyMap.EMPTY).forGetter(ProfileComponent.Data::properties)
                )
                .apply(instance, ProfileComponent.Data::new)
        );
        public static final Codec<ProfileComponent.Data> CODEC = Codec.withAlternative(
            RECORD_CODEC, Codecs.PLAYER_NAME, name -> new ProfileComponent.Data(Optional.of(name), Optional.empty(), PropertyMap.EMPTY)
        );
        public static final PacketCodec<ByteBuf, ProfileComponent.Data> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.PLAYER_NAME.collect(PacketCodecs::optional),
            ProfileComponent.Data::name,
            Uuids.PACKET_CODEC.collect(PacketCodecs::optional),
            ProfileComponent.Data::id,
            PacketCodecs.PROPERTY_MAP,
            ProfileComponent.Data::properties,
            ProfileComponent.Data::new
        );

        private GameProfile createGameProfile() {
            return ProfileComponent.createGameProfile(this.name, this.id, this.properties);
        }
    }

    public static final class Dynamic extends ProfileComponent {
        private static final Text TEXT = Text.translatable("component.profile.dynamic").formatted(Formatting.GRAY);
        private final Either<String, UUID> nameOrId;

        Dynamic(Either<String, UUID> nameOrId) {
            super(ProfileComponent.createGameProfile(nameOrId.left(), nameOrId.right(), PropertyMap.EMPTY));
            this.nameOrId = nameOrId;
        }

        @Override
        public Optional<String> getName() {
            return this.nameOrId.left();
        }

        @Override
        public boolean equals(Object o) {
            return this == o || o instanceof ProfileComponent.Dynamic dynamic && this.nameOrId.equals(dynamic.nameOrId);
        }

        @Override
        public int hashCode() {
            return this.nameOrId.hashCode();
        }

        @Override
        protected Either<GameProfile, ProfileComponent.Data> get() {
            return Either.right(new ProfileComponent.Data(this.nameOrId.left(), this.nameOrId.right(), PropertyMap.EMPTY));
        }

        @Override
        public CompletableFuture<GameProfile> resolve(GameProfileResolver resolver) {
            return CompletableFuture.supplyAsync(() -> resolver.getProfile(this.nameOrId).orElse(this.profile), Util.getDownloadWorkerExecutor());
        }

        @Override
        public void appendTooltip(Item.TooltipContext context, Consumer<Text> textConsumer, TooltipType type, ComponentsAccess components) {
            textConsumer.accept(TEXT);
        }
    }

    public static final class Static extends ProfileComponent {
        private final Either<GameProfile, ProfileComponent.Data> profileOrData;

        Static(Either<GameProfile, ProfileComponent.Data> profileOrData) {
            super(profileOrData.map(profile -> (GameProfile)profile, ProfileComponent.Data::createGameProfile));
            this.profileOrData = profileOrData;
        }

        @Override
        public CompletableFuture<GameProfile> resolve(GameProfileResolver resolver) {
            return CompletableFuture.completedFuture(this.profile);
        }

        @Override
        protected Either<GameProfile, ProfileComponent.Data> get() {
            return this.profileOrData;
        }

        @Override
        public Optional<String> getName() {
            return this.profileOrData.map(profile -> Optional.of(profile.name()), data -> data.name);
        }

        @Override
        public boolean equals(Object o) {
            return this == o || o instanceof ProfileComponent.Static static_ && this.profileOrData.equals(static_.profileOrData);
        }

        @Override
        public int hashCode() {
            return this.profileOrData.hashCode();
        }

        @Override
        public void appendTooltip(Item.TooltipContext context, Consumer<Text> textConsumer, TooltipType type, ComponentsAccess components) {
        }
    }
}

