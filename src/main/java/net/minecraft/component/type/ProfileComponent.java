package net.minecraft.component.type;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.ApiServices;
import net.minecraft.util.StringHelper;
import net.minecraft.util.Util;
import net.minecraft.util.Uuids;
import net.minecraft.util.dynamic.Codecs;

public record ProfileComponent(Optional<String> name, Optional<UUID> uuid, PropertyMap properties, GameProfile gameProfile) {
    @Nullable
    private static volatile ProfileComponent.class_11579 field_61353;
    @Nullable
    private static volatile Executor field_61354;
    public static final Executor field_61352 = runnable -> {
        Executor executor = field_61354;
        if (executor != null) {
            executor.execute(runnable);
        }
    };
    private static final Codec<ProfileComponent> BASE_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codecs.PLAYER_NAME.optionalFieldOf("name").forGetter(ProfileComponent::name),
                Uuids.INT_STREAM_CODEC.optionalFieldOf("id").forGetter(ProfileComponent::uuid),
                Codecs.GAME_PROFILE_PROPERTY_MAP.optionalFieldOf("properties", new PropertyMap()).forGetter(ProfileComponent::properties)
            )
            .apply(instance, ProfileComponent::new)
    );
    public static final Codec<ProfileComponent> CODEC = Codec.withAlternative(
        BASE_CODEC, Codecs.PLAYER_NAME, name -> new ProfileComponent(Optional.of(name), Optional.empty(), new PropertyMap())
    );
    public static final PacketCodec<ByteBuf, ProfileComponent> PACKET_CODEC = PacketCodec.tuple(
        PacketCodecs.string(16).collect(PacketCodecs::optional),
        ProfileComponent::name,
        Uuids.PACKET_CODEC.collect(PacketCodecs::optional),
        ProfileComponent::uuid,
        PacketCodecs.PROPERTY_MAP,
        ProfileComponent::properties,
        ProfileComponent::new
    );

    public ProfileComponent(Optional<String> name, Optional<UUID> uuid, PropertyMap properties) {
        this(name, uuid, properties, createProfile(uuid, name, properties));
    }

    public ProfileComponent(GameProfile gameProfile) {
        this(Optional.of(gameProfile.getName()), Optional.of(gameProfile.getId()), gameProfile.getProperties(), gameProfile);
    }

    @Nullable
    public ProfileComponent resolve() {
        if (this.isCompleted()) {
            return this;
        }

        Optional<GameProfile> optional = this.method_72522().getNow(null);
        return optional != null ? this.resolve(optional) : null;
    }

    public CompletableFuture<ProfileComponent> getFuture() {
        return this.isCompleted() ? CompletableFuture.completedFuture(this) : this.method_72522().thenApply(this::resolve);
    }

    private CompletableFuture<Optional<GameProfile>> method_72522() {
        ProfileComponent.class_11579 lvt1 = field_61353;
        return lvt1 == null ? CompletableFuture.completedFuture(Optional.empty()) : lvt1.method_72523(this);
    }

    private ProfileComponent resolve(Optional<GameProfile> profile) {
        return new ProfileComponent(profile.orElseGet(() -> createProfile(this.uuid, this.name)));
    }

    private static GameProfile createProfile(Optional<UUID> uuid, Optional<String> name) {
        return new GameProfile(uuid.orElse(Util.NIL_UUID), name.orElse(""));
    }

    private static GameProfile createProfile(Optional<UUID> uuid, Optional<String> name, PropertyMap properties) {
        GameProfile gameProfile = createProfile(uuid, name);
        gameProfile.getProperties().putAll(properties);
        return gameProfile;
    }

    public boolean isCompleted() {
        return !this.properties.isEmpty() ? true : this.uuid.isPresent() == this.name.isPresent();
    }

    public static void method_72519(ApiServices apiServices, Executor executor) {
        field_61353 = new ProfileComponent.class_11579(apiServices);
        field_61354 = executor;
    }

    public static void method_72521() {
        field_61353 = null;
        field_61354 = null;
    }

    public static class class_11579 {
        private final LoadingCache<String, CompletableFuture<Optional<GameProfile>>> field_61355;
        final LoadingCache<UUID, CompletableFuture<Optional<GameProfile>>> field_61356;

        class_11579(final ApiServices apiServices) {
            this.field_61356 = CacheBuilder.newBuilder()
                .expireAfterAccess(Duration.ofMinutes(10L))
                .maximumSize(256L)
                .build(new CacheLoader<UUID, CompletableFuture<Optional<GameProfile>>>() {
                    public CompletableFuture<Optional<GameProfile>> load(UUID uUID) {
                        return CompletableFuture.supplyAsync(() -> {
                            ProfileResult profileResult = apiServices.sessionService().fetchProfile(uUID, true);
                            return Optional.ofNullable(profileResult).map(ProfileResult::profile);
                        }, Util.getMainWorkerExecutor().named("fetchProfile"));
                    }
                });
            this.field_61355 = CacheBuilder.newBuilder()
                .expireAfterAccess(Duration.ofMinutes(10L))
                .maximumSize(256L)
                .build(
                    new CacheLoader<String, CompletableFuture<Optional<GameProfile>>>() {
                        public CompletableFuture<Optional<GameProfile>> load(String string) {
                            return apiServices.nameToIdCache()
                                .findByNameAsync(string)
                                .thenCompose(
                                    optional -> optional.<CompletionStage<Optional<GameProfile>>>map(
                                            playerConfigEntry -> class_11579.this.field_61356.getUnchecked(playerConfigEntry.id())
                                        )
                                        .orElseGet(() -> CompletableFuture.completedFuture(Optional.empty()))
                                );
                        }
                    }
                );
        }

        CompletableFuture<Optional<GameProfile>> method_72523(ProfileComponent profileComponent) {
            if (profileComponent.uuid().isPresent()) {
                return this.field_61356.getUnchecked(profileComponent.uuid().get());
            }

            String string = profileComponent.name().orElseThrow();
            return StringHelper.isValidPlayerName(string) ? this.field_61355.getUnchecked(string) : CompletableFuture.completedFuture(Optional.empty());
        }
    }
}

