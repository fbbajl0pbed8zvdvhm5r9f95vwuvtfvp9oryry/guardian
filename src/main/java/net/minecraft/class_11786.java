package net.minecraft;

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
import net.minecraft.client.texture.PlayerSkinProvider;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.component.type.ProfileComponent;

@Environment(EnvType.CLIENT)
public class class_11786 {
    public static final RenderLayer field_62215 = method_73496(DefaultSkinHelper.getSteve());
    private final LoadingCache<ProfileComponent, CompletableFuture<class_11786.class_11787>> field_62216 = CacheBuilder.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(5L))
        .build(
            new CacheLoader<ProfileComponent, CompletableFuture<class_11786.class_11787>>() {
                public CompletableFuture<class_11786.class_11787> load(ProfileComponent profileComponent) {
                    return profileComponent.method_73306(class_11786.this.field_62219)
                        .thenCompose(
                            gameProfile -> class_11786.this.field_62218
                                .fetchSkinTextures(gameProfile)
                                .thenApply(
                                    optional -> optional.<class_11786.class_11787>map(skinTextures -> new class_11786.class_11787(gameProfile, skinTextures))
                                        .orElse(null)
                                )
                        );
                }
            }
        );
    private final LoadingCache<ProfileComponent, class_11786.class_11787> field_62217 = CacheBuilder.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(5L))
        .build(new CacheLoader<ProfileComponent, class_11786.class_11787>() {
            public class_11786.class_11787 load(ProfileComponent profileComponent) {
                GameProfile gameProfile = profileComponent.method_73313();
                return new class_11786.class_11787(gameProfile, DefaultSkinHelper.getSkinTextures(gameProfile));
            }
        });
    final PlayerSkinProvider field_62218;
    final class_11755 field_62219;

    public class_11786(PlayerSkinProvider playerSkinProvider, class_11755 lvt2) {
        this.field_62218 = playerSkinProvider;
        this.field_62219 = lvt2;
    }

    public class_11786.class_11787 method_73495(ProfileComponent profileComponent) {
        class_11786.class_11787 lvt2 = this.field_62216.getUnchecked(profileComponent).getNow(null);
        return lvt2 != null ? lvt2 : this.field_62217.getUnchecked(profileComponent);
    }

    static RenderLayer method_73496(SkinTextures skinTextures) {
        return SkullBlockEntityRenderer.getTranslucentRenderLayer(skinTextures.texture());
    }

    @Environment(EnvType.CLIENT)
    public static final class class_11787 {
        private final GameProfile field_62221;
        private final SkinTextures field_62222;
        @Nullable
        private RenderLayer field_62223;

        public class_11787(GameProfile gameProfile, SkinTextures skinTextures) {
            this.field_62221 = gameProfile;
            this.field_62222 = skinTextures;
        }

        public GameProfile method_73502() {
            return this.field_62221;
        }

        public SkinTextures method_73503() {
            return this.field_62222;
        }

        public RenderLayer method_73504() {
            if (this.field_62223 == null) {
                this.field_62223 = class_11786.method_73496(this.field_62222);
            }

            return this.field_62223;
        }

        @Override
        public boolean equals(Object object) {
            return this == object
                || object instanceof class_11786.class_11787 lvt2 && this.field_62221.equals(lvt2.field_62221) && this.field_62222.equals(lvt2.field_62222);
        }

        @Override
        public int hashCode() {
            int i = 1;
            i = 31 * i + this.field_62221.hashCode();
            return 31 * i + this.field_62222.hashCode();
        }
    }
}

