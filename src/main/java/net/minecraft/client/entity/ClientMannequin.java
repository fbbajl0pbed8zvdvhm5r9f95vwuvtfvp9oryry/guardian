package net.minecraft.client.entity;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.decoration.MannequinProfile;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientMannequin extends Mannequin implements ClientAvatarEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component BELOW_NAME_TAG = Component.translatable("entity.minecraft.mannequin.label");
    public static final PlayerSkin DEFAULT_SKIN = mannequinProfileToPlayerSkin(Mannequin.DEFAULT_PROFILE);
    private final ClientAvatarState avatarState = new ClientAvatarState();
    @Nullable
    private CompletableFuture<Optional<PlayerSkin>> skinLookup;
    private PlayerSkin skin = DEFAULT_SKIN;
    private final PlayerSkinRenderCache skinRenderCache;

    public static void registerOverrides(PlayerSkinRenderCache playerSkinRenderCache) {
        Mannequin.constructor = (entityType, level) -> level instanceof ClientLevel
            ? new ClientMannequin(level, playerSkinRenderCache)
            : new Mannequin(entityType, level);
    }

    public ClientMannequin(Level level, PlayerSkinRenderCache playerSkinRenderCache) {
        super(level);
        this.skinRenderCache = playerSkinRenderCache;
    }

    @Override
    public void tick() {
        super.tick();
        this.avatarState.tick(this.position(), this.getDeltaMovement());
        if (this.skinLookup != null && this.skinLookup.isDone()) {
            try {
                this.skinLookup.get().ifPresent(this::setSkin);
                this.skinLookup = null;
            } catch (Exception exception) {
                LOGGER.error("Error when trying to look up skin", exception);
            }
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
        super.onSyncedDataUpdated(entityDataAccessor);
        if (entityDataAccessor.equals(DATA_PROFILE)) {
            this.updateSkin();
        }
    }

    private void updateSkin() {
        if (this.skinLookup != null) {
            CompletableFuture<Optional<PlayerSkin>> completableFuture = this.skinLookup;
            this.skinLookup = null;
            completableFuture.cancel(false);
        }

        this.getProfile()
            .ifRight(
                resolvableProfile -> this.skinLookup = this.skinRenderCache
                    .lookup(resolvableProfile)
                    .thenApply(optional -> optional.map(PlayerSkinRenderCache.RenderInfo::playerSkin))
            )
            .ifLeft(mannequinProfile -> this.setSkin(mannequinProfileToPlayerSkin(mannequinProfile)));
    }

    private static PlayerSkin mannequinProfileToPlayerSkin(MannequinProfile mannequinProfile) {
        return new PlayerSkin(
            mapTexture(mannequinProfile.texture()),
            null,
            mannequinProfile.capeTexture().map(ClientMannequin::mapTexture).orElse(null),
            mannequinProfile.elytraTexture().map(ClientMannequin::mapTexture).orElse(null),
            mannequinProfile.model(),
            false
        );
    }

    private static ResourceLocation mapTexture(ResourceLocation resourceLocation) {
        return resourceLocation.withPath(string -> "textures/" + string + ".png");
    }

    @Override
    public ClientAvatarState avatarState() {
        return this.avatarState;
    }

    @Override
    public PlayerSkin getSkin() {
        return this.skin;
    }

    private void setSkin(PlayerSkin playerSkin) {
        this.skin = playerSkin;
    }

    @Nullable
    @Override
    public Component belowNameDisplay() {
        return BELOW_NAME_TAG;
    }

    @Nullable
    @Override
    public Parrot.Variant getParrotVariantOnShoulder(boolean bl) {
        return null;
    }

    @Override
    public boolean showExtraEars() {
        return false;
    }
}

