package net.minecraft.client.texture;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderLayerSet;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.server.GameProfileResolver;

@Environment(EnvType.CLIENT)
public class PlayerSkinCache {
    public static final RenderLayer DEFAULT_RENDER_LAYER = getRenderLayer(DefaultSkinHelper.getSteve());
    public static final Duration field_62478 = Duration.ofMinutes(5L);
    private final LoadingCache<ProfileComponent, CompletableFuture<Optional<PlayerSkinCache.Entry>>> fetchingCache = CacheBuilder.newBuilder()
        .expireAfterAccess(field_62478)
        .build(
            new CacheLoader<ProfileComponent, CompletableFuture<Optional<PlayerSkinCache.Entry>>>() {
                public CompletableFuture<Optional<PlayerSkinCache.Entry>> load(ProfileComponent profileComponent) {
                    return profileComponent.resolve(PlayerSkinCache.this.gameProfileResolver)
                        .thenCompose(
                            gameProfile -> PlayerSkinCache.this.playerSkinProvider
                                .fetchSkinTextures(gameProfile)
                                .thenApply(optional -> optional.map(skinTextures -> PlayerSkinCache.this.new Entry(gameProfile, skinTextures)))
                        );
                }
            }
        );
    private final LoadingCache<ProfileComponent, PlayerSkinCache.Entry> immediateCache = CacheBuilder.newBuilder()
        .expireAfterAccess(field_62478)
        .build(new CacheLoader<ProfileComponent, PlayerSkinCache.Entry>() {
            public PlayerSkinCache.Entry load(ProfileComponent profileComponent) {
                GameProfile gameProfile = profileComponent.getGameProfile();
                return PlayerSkinCache.this.new Entry(gameProfile, DefaultSkinHelper.getSkinTextures(gameProfile));
            }
        });
    final TextureManager field_62479;
    final PlayerSkinProvider playerSkinProvider;
    final GameProfileResolver gameProfileResolver;

    public PlayerSkinCache(TextureManager textureManager, PlayerSkinProvider playerSkinProvider, GameProfileResolver gameProfileResolver) {
        this.field_62479 = textureManager;
        this.playerSkinProvider = playerSkinProvider;
        this.gameProfileResolver = gameProfileResolver;
    }

    public PlayerSkinCache.Entry get(ProfileComponent profile) {
        PlayerSkinCache.Entry entry = this.method_74320(profile).getNow(Optional.empty()).orElse(null);
        return entry != null ? entry : this.immediateCache.getUnchecked(profile);
    }

    public Supplier<PlayerSkinCache.Entry> method_74050(ProfileComponent profileComponent) {
        PlayerSkinCache.Entry entry = this.immediateCache.getUnchecked(profileComponent);
        CompletableFuture<Optional<PlayerSkinCache.Entry>> completableFuture = this.fetchingCache.getUnchecked(profileComponent);
        Optional<PlayerSkinCache.Entry> optional = completableFuture.getNow(null);
        if (optional != null) {
            PlayerSkinCache.Entry entry2 = optional.orElse(entry);
            return () -> entry2;
        } else {
            return () -> completableFuture.getNow(Optional.empty()).orElse(entry);
        }
    }

    public CompletableFuture<Optional<PlayerSkinCache.Entry>> method_74320(ProfileComponent profileComponent) {
        return this.fetchingCache.getUnchecked(profileComponent);
    }

    static RenderLayer getRenderLayer(SkinTextures skinTextures) {
        return SkullBlockEntityRenderer.getTranslucentRenderLayer(skinTextures.texture());
    }

    @Environment(EnvType.CLIENT)
    public final class Entry {
        private final GameProfile profile;
        private final SkinTextures textures;
        @Nullable
        private RenderLayer renderLayer;
        @Nullable
        private GpuTextureView field_62482;
        @Nullable
        private TextRenderLayerSet field_62483;

        public Entry(final GameProfile gameProfile, final SkinTextures skinTextures) {
            this.profile = gameProfile;
            this.textures = skinTextures;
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

        public GpuTextureView method_74051() {
            if (this.field_62482 == null) {
                this.field_62482 = PlayerSkinCache.this.field_62479.getTexture(this.textures.texture()).getGlTextureView();
            }

            return this.field_62482;
        }

        public TextRenderLayerSet method_74052() {
            if (this.field_62483 == null) {
                this.field_62483 = TextRenderLayerSet.of(this.textures.texture());
            }

            return this.field_62483;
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

