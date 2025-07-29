package net.minecraft.world.item.component;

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
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.Services;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringUtil;

public record ResolvableProfile(Optional<String> name, Optional<UUID> id, PropertyMap properties, GameProfile gameProfile) {
    @Nullable
    private static volatile ResolvableProfile.Resolver resolver;
    @Nullable
    private static volatile Executor mainThreadExecutor;
    public static final Executor CHECKED_MAIN_THREAD_EXECUTOR = runnable -> {
        Executor executor = mainThreadExecutor;
        if (executor != null) {
            executor.execute(runnable);
        }
    };
    private static final Codec<ResolvableProfile> FULL_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ExtraCodecs.PLAYER_NAME.optionalFieldOf("name").forGetter(ResolvableProfile::name),
                UUIDUtil.CODEC.optionalFieldOf("id").forGetter(ResolvableProfile::id),
                ExtraCodecs.PROPERTY_MAP.optionalFieldOf("properties", new PropertyMap()).forGetter(ResolvableProfile::properties)
            )
            .apply(instance, ResolvableProfile::new)
    );
    public static final Codec<ResolvableProfile> CODEC = Codec.withAlternative(
        FULL_CODEC, ExtraCodecs.PLAYER_NAME, string -> new ResolvableProfile(Optional.of(string), Optional.empty(), new PropertyMap())
    );
    public static final StreamCodec<ByteBuf, ResolvableProfile> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.stringUtf8(16).apply(ByteBufCodecs::optional),
        ResolvableProfile::name,
        UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs::optional),
        ResolvableProfile::id,
        ByteBufCodecs.GAME_PROFILE_PROPERTIES,
        ResolvableProfile::properties,
        ResolvableProfile::new
    );

    public ResolvableProfile(Optional<String> optional, Optional<UUID> optional2, PropertyMap propertyMap) {
        this(optional, optional2, propertyMap, createGameProfile(optional2, optional, propertyMap));
    }

    public ResolvableProfile(GameProfile gameProfile) {
        this(Optional.of(gameProfile.getName()), Optional.of(gameProfile.getId()), gameProfile.getProperties(), gameProfile);
    }

    @Nullable
    public ResolvableProfile pollResolve() {
        if (this.isResolved()) {
            return this;
        }

        Optional<GameProfile> optional = this.fetchProfile().getNow(null);
        return optional != null ? this.createProfile(optional) : null;
    }

    public CompletableFuture<ResolvableProfile> resolve() {
        return this.isResolved() ? CompletableFuture.completedFuture(this) : this.fetchProfile().thenApply(this::createProfile);
    }

    private CompletableFuture<Optional<GameProfile>> fetchProfile() {
        ResolvableProfile.Resolver resolver = ResolvableProfile.resolver;
        return resolver == null ? CompletableFuture.completedFuture(Optional.empty()) : resolver.fetchProfile(this);
    }

    private ResolvableProfile createProfile(Optional<GameProfile> optional) {
        return new ResolvableProfile(optional.orElseGet(() -> createGameProfile(this.id, this.name)));
    }

    private static GameProfile createGameProfile(Optional<UUID> optional, Optional<String> optional2) {
        return new GameProfile(optional.orElse(Util.NIL_UUID), optional2.orElse(""));
    }

    private static GameProfile createGameProfile(Optional<UUID> optional, Optional<String> optional2, PropertyMap propertyMap) {
        GameProfile gameProfile = createGameProfile(optional, optional2);
        gameProfile.getProperties().putAll(propertyMap);
        return gameProfile;
    }

    public boolean isResolved() {
        return !this.properties.isEmpty() ? true : this.id.isPresent() == this.name.isPresent();
    }

    public static void setupResolver(Services services, Executor executor) {
        resolver = new ResolvableProfile.Resolver(services);
        mainThreadExecutor = executor;
    }

    public static void clearResolver() {
        resolver = null;
        mainThreadExecutor = null;
    }

    public static class Resolver {
        private final LoadingCache<String, CompletableFuture<Optional<GameProfile>>> profileCacheByName;
        final LoadingCache<UUID, CompletableFuture<Optional<GameProfile>>> profileCacheById;

        Resolver(final Services services) {
            this.profileCacheById = CacheBuilder.newBuilder()
                .expireAfterAccess(Duration.ofMinutes(10L))
                .maximumSize(256L)
                .build(new CacheLoader<UUID, CompletableFuture<Optional<GameProfile>>>() {
                    public CompletableFuture<Optional<GameProfile>> load(UUID uUID) {
                        return CompletableFuture.supplyAsync(() -> {
                            ProfileResult profileResult = services.sessionService().fetchProfile(uUID, true);
                            return Optional.ofNullable(profileResult).map(ProfileResult::profile);
                        }, Util.backgroundExecutor().forName("fetchProfile"));
                    }
                });
            this.profileCacheByName = CacheBuilder.newBuilder()
                .expireAfterAccess(Duration.ofMinutes(10L))
                .maximumSize(256L)
                .build(
                    new CacheLoader<String, CompletableFuture<Optional<GameProfile>>>() {
                        public CompletableFuture<Optional<GameProfile>> load(String string) {
                            return services.nameToIdCache()
                                .getAsync(string)
                                .thenCompose(
                                    optional -> optional.<CompletionStage<Optional<GameProfile>>>map(
                                            nameAndId -> Resolver.this.profileCacheById.getUnchecked(nameAndId.id())
                                        )
                                        .orElseGet(() -> CompletableFuture.completedFuture(Optional.empty()))
                                );
                        }
                    }
                );
        }

        CompletableFuture<Optional<GameProfile>> fetchProfile(ResolvableProfile resolvableProfile) {
            if (resolvableProfile.id().isPresent()) {
                return this.profileCacheById.getUnchecked(resolvableProfile.id().get());
            }

            String string = resolvableProfile.name().orElseThrow();
            return StringUtil.isValidPlayerName(string) ? this.profileCacheByName.getUnchecked(string) : CompletableFuture.completedFuture(Optional.empty());
        }
    }
}

