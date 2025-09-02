package net.minecraft.client.network;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.PlayerSkinCache;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.decoration.MannequinEntity;
import net.minecraft.entity.decoration.MannequinInfo;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientMannequinEntity extends MannequinEntity implements ClientPlayerLikeEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Text NAME_TAG = Text.translatable("entity.minecraft.mannequin.label");
    private final ClientPlayerLikeState state = new ClientPlayerLikeState();
    @Nullable
    private CompletableFuture<Optional<SkinTextures>> skinLookup;
    private SkinTextures skin;
    private final PlayerSkinCache skinCache;

    public ClientMannequinEntity(World world, PlayerSkinCache skinCache) {
        super(world);
        this.skinCache = skinCache;
        this.skin = DefaultSkinHelper.getSteve();
    }

    @Override
    public void tick() {
        super.tick();
        this.state.tick(this.getPos(), this.getVelocity());
        if (this.skinLookup != null && this.skinLookup.isDone()) {
            try {
                this.skinLookup.get().ifPresent(skin -> this.skin = skin);
                this.skinLookup = null;
            } catch (Exception exception) {
                LOGGER.error("Error when trying to look up skin", exception);
            }
        }
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (data == PROFILE) {
            this.getMannequinProfile()
                .ifRight(
                    profile -> this.skinLookup = this.skinCache.getFuture(profile).thenApply(renderInfo -> renderInfo.map(PlayerSkinCache.Entry::getTextures))
                )
                .ifLeft(profile -> this.skin = convertMannequinInfoToPlayerSkin(profile));
        }
    }

    private static SkinTextures convertMannequinInfoToPlayerSkin(MannequinInfo info) {
        return new SkinTextures(
            mapTexture(info.texture()),
            null,
            info.capeTexture().map(ClientMannequinEntity::mapTexture).orElse(null),
            info.elytraTexture().map(ClientMannequinEntity::mapTexture).orElse(null),
            info.model(),
            false
        );
    }

    private static Identifier mapTexture(Identifier path) {
        return path.withPath(s -> "textures/" + s + ".png");
    }

    @Override
    public ClientPlayerLikeState getState() {
        return this.state;
    }

    @Override
    public SkinTextures getSkinTextures() {
        return this.skin;
    }

    @Nullable
    @Override
    public Text getMannequinName() {
        return NAME_TAG;
    }

    @Nullable
    @Override
    public ParrotEntity.Variant getShoulderParrotVariant(boolean leftShoulder) {
        return null;
    }

    @Override
    public boolean hasExtraEars() {
        return false;
    }
}

