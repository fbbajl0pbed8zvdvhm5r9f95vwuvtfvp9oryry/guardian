package net.minecraft.client.renderer;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.world.item.component.ResolvableProfile;

@Environment(EnvType.CLIENT)
public class PlayerSkinRenderCache {
    public static final RenderType DEFAULT_PLAYER_SKIN_RENDER_TYPE = playerSkinRenderType(DefaultPlayerSkin.getDefaultSkin());
    private final LoadingCache<ResolvableProfile, CompletableFuture<PlayerSkinRenderCache.RenderInfo>> renderInfoCache = CacheBuilder.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(5L))
        .build(
            new CacheLoader<ResolvableProfile, CompletableFuture<PlayerSkinRenderCache.RenderInfo>>() {
                public CompletableFuture<PlayerSkinRenderCache.RenderInfo> load(ResolvableProfile resolvableProfile) {
                    return resolvableProfile.resolveProfile(PlayerSkinRenderCache.this.profileResolver)
                        .thenCompose(
                            gameProfile -> PlayerSkinRenderCache.this.skinManager
                                .get(gameProfile)
                                .thenApply(
                                    optional -> optional.<PlayerSkinRenderCache.RenderInfo>map(
                                            playerSkin -> new PlayerSkinRenderCache.RenderInfo(gameProfile, playerSkin)
                                        )
                                        .orElse(null)
                                )
                        );
                }
            }
        );
    private final LoadingCache<ResolvableProfile, PlayerSkinRenderCache.RenderInfo> defaultSkinCache = CacheBuilder.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(5L))
        .build(new CacheLoader<ResolvableProfile, PlayerSkinRenderCache.RenderInfo>() {
            public PlayerSkinRenderCache.RenderInfo load(ResolvableProfile resolvableProfile) {
                GameProfile gameProfile = resolvableProfile.partialProfile();
                return new PlayerSkinRenderCache.RenderInfo(gameProfile, DefaultPlayerSkin.get(gameProfile));
            }
        });
    final SkinManager skinManager;
    final ProfileResolver profileResolver;

    public PlayerSkinRenderCache(SkinManager skinManager, ProfileResolver profileResolver) {
        this.skinManager = skinManager;
        this.profileResolver = profileResolver;
    }

    public PlayerSkinRenderCache.RenderInfo getOrDefault(ResolvableProfile resolvableProfile) {
        PlayerSkinRenderCache.RenderInfo renderInfo = this.renderInfoCache.getUnchecked(resolvableProfile).getNow(null);
        return renderInfo != null ? renderInfo : this.defaultSkinCache.getUnchecked(resolvableProfile);
    }

    static RenderType playerSkinRenderType(PlayerSkin playerSkin) {
        return SkullBlockRenderer.getPlayerSkinRenderType(playerSkin.texture());
    }

    @Environment(EnvType.CLIENT)
    public static final class RenderInfo {
        private final GameProfile gameProfile;
        private final PlayerSkin playerSkin;
        @Nullable
        private RenderType itemRenderType;

        public RenderInfo(GameProfile gameProfile, PlayerSkin playerSkin) {
            this.gameProfile = gameProfile;
            this.playerSkin = playerSkin;
        }

        public GameProfile gameProfile() {
            return this.gameProfile;
        }

        public PlayerSkin playerSkin() {
            return this.playerSkin;
        }

        public RenderType renderType() {
            if (this.itemRenderType == null) {
                this.itemRenderType = PlayerSkinRenderCache.playerSkinRenderType(this.playerSkin);
            }

            return this.itemRenderType;
        }

        @Override
        public boolean equals(Object object) {
            return this == object
                || object instanceof PlayerSkinRenderCache.RenderInfo renderInfo
                    && this.gameProfile.equals(renderInfo.gameProfile)
                    && this.playerSkin.equals(renderInfo.playerSkin);
        }

        @Override
        public int hashCode() {
            int i = 1;
            i = 31 * i + this.gameProfile.hashCode();
            return 31 * i + this.playerSkin.hashCode();
        }
    }
}

