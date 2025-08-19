package net.minecraft.client.texture;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.server.GameProfileResolver;

@Environment(EnvType.CLIENT)
public class PlayerSkinCache {
    public static final RenderLayer DEFAULT_RENDER_LAYER = getRenderLayer(DefaultSkinHelper.getSteve());
    private final LoadingCache<ProfileComponent, CompletableFuture<PlayerSkinCache.Entry>> fetchingCache = CacheBuilder.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(5L))
        .build(
            new CacheLoader<ProfileComponent, CompletableFuture<PlayerSkinCache.Entry>>() {
                public CompletableFuture<PlayerSkinCache.Entry> load(ProfileComponent profileComponent) {
                    return profileComponent.resolve(PlayerSkinCache.this.gameProfileResolver)
                        .thenCompose(
                            profile -> PlayerSkinCache.this.playerSkinProvider
                                .fetchSkinTextures(profile)
                                .thenApply(
                                    optionalSkinTextures -> optionalSkinTextures.<PlayerSkinCache.Entry>map(
                                            skinTextures -> new PlayerSkinCache.Entry(profile, skinTextures)
                                        )
                                        .orElse(null)
                                )
                        );
                }
            }
        );
    private final LoadingCache<ProfileComponent, PlayerSkinCache.Entry> immediateCache = CacheBuilder.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(5L))
        .build(new CacheLoader<ProfileComponent, PlayerSkinCache.Entry>() {
            public PlayerSkinCache.Entry load(ProfileComponent profileComponent) {
                GameProfile gameProfile = profileComponent.getGameProfile();
                return new PlayerSkinCache.Entry(gameProfile, DefaultSkinHelper.getSkinTextures(gameProfile));
            }
        });
    final PlayerSkinProvider playerSkinProvider;
    final GameProfileResolver gameProfileResolver;

    public PlayerSkinCache(PlayerSkinProvider playerSkinProvider, GameProfileResolver gameProfileResolver) {
        this.playerSkinProvider = playerSkinProvider;
        this.gameProfileResolver = gameProfileResolver;
    }

    public PlayerSkinCache.Entry get(ProfileComponent profile) {
        PlayerSkinCache.Entry entry = this.fetchingCache.getUnchecked(profile).getNow(null);
        return entry != null ? entry : this.immediateCache.getUnchecked(profile);
    }

    static RenderLayer getRenderLayer(SkinTextures skinTextures) {
        return SkullBlockEntityRenderer.getTranslucentRenderLayer(skinTextures.texture());
    }

    @Environment(EnvType.CLIENT)
    public static final class Entry {
        private final GameProfile profile;
        private final SkinTextures textures;
        @Nullable
        private RenderLayer renderLayer;

        public Entry(GameProfile profile, SkinTextures textures) {
            this.profile = profile;
            this.textures = textures;
        }

        public GameProfile getProfile() {
            return this.profile;
        }

        public SkinTextures getTextures() {
            return this.textures;
        }

        public RenderLayer getRenderLayer() {
            if (this.renderLayer == null) {
                this.renderLayer = PlayerSkinCache.getRenderLayer(this.textures);
            }

            return this.renderLayer;
        }

        @Override
        public boolean equals(Object o) {
            return this == o || o instanceof PlayerSkinCache.Entry entry && this.profile.equals(entry.profile) && this.textures.equals(entry.textures);
        }

        @Override
        public int hashCode() {
            int i = 1;
            i = 31 * i + this.profile.hashCode();
            return 31 * i + this.textures.hashCode();
        }
    }
}

