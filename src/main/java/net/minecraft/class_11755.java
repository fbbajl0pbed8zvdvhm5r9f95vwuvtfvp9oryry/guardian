package net.minecraft;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.datafixers.util.Either;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.NameToIdCache;
import net.minecraft.util.StringHelper;

public interface class_11755 {
    Optional<GameProfile> method_73289(String string);

    Optional<GameProfile> method_73290(UUID uUID);

    default Optional<GameProfile> method_73288(Either<String, UUID> either) {
        return either.map(this::method_73289, this::method_73290);
    }

    class class_11579 implements class_11755 {
        private final LoadingCache<String, Optional<GameProfile>> field_61355;
        final LoadingCache<UUID, Optional<GameProfile>> field_61356;

        public class_11579(final MinecraftSessionService minecraftSessionService, final NameToIdCache nameToIdCache) {
            this.field_61356 = CacheBuilder.newBuilder()
                .expireAfterAccess(Duration.ofMinutes(10L))
                .maximumSize(256L)
                .build(new CacheLoader<UUID, Optional<GameProfile>>() {
                    public Optional<GameProfile> load(UUID uUID) {
                        ProfileResult profileResult = minecraftSessionService.fetchProfile(uUID, true);
                        return Optional.ofNullable(profileResult).map(ProfileResult::profile);
                    }
                });
            this.field_61355 = CacheBuilder.newBuilder()
                .expireAfterAccess(Duration.ofMinutes(10L))
                .maximumSize(256L)
                .build(new CacheLoader<String, Optional<GameProfile>>() {
                    public Optional<GameProfile> load(String string) {
                        return nameToIdCache.findByName(string).flatMap(playerConfigEntry -> class_11579.this.field_61356.getUnchecked(playerConfigEntry.id()));
                    }
                });
        }

        @Override
        public Optional<GameProfile> method_73289(String string) {
            return StringHelper.isValidPlayerName(string) ? this.field_61355.getUnchecked(string) : Optional.empty();
        }

        @Override
        public Optional<GameProfile> method_73290(UUID uUID) {
            return this.field_61356.getUnchecked(uUID);
        }
    }
}

