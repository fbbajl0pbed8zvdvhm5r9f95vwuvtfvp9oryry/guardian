package net.minecraft.client.network;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.PlayerSkinCache;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.world.ClientWorld;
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
    public static final SkinTextures field_62927 = convertMannequinInfoToPlayerSkin(MannequinEntity.DEFAULT_INFO);
    private final ClientPlayerLikeState state = new ClientPlayerLikeState();
    @Nullable
    private CompletableFuture<Optional<SkinTextures>> skinLookup;
    private SkinTextures skin = field_62927;
    private final PlayerSkinCache skinCache;

    public static void method_74702(PlayerSkinCache playerSkinCache) {
        MannequinEntity.FACTORY = (entityType, world) -> world instanceof ClientWorld
            ? new ClientMannequinEntity(world, playerSkinCache)
            : new MannequinEntity(entityType, world);
    }

    public ClientMannequinEntity(World world, PlayerSkinCache skinCache) {
        super(world);
        this.skinCache = skinCache;
    }

    @Override
    public void tick() {
        super.tick();
        this.state.tick(this.getPos(), this.getVelocity());
        if (this.skinLookup != null && this.skinLookup.isDone()) {
            try {
                this.skinLookup.get().ifPresent(this::method_74704);
                this.skinLookup = null;
            } catch (Exception exception) {
                LOGGER.error("Error when trying to look up skin", exception);
            }
        }
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (data.equals(PROFILE)) {
            this.method_74700();
        }
    }

    private void method_74700() {
        if (this.skinLookup != null) {
            CompletableFuture<Optional<SkinTextures>> completableFuture = this.skinLookup;
            this.skinLookup = null;
            completableFuture.cancel(false);
        }

        this.getMannequinProfile()
            .ifRight(
                profileComponent -> this.skinLookup = this.skinCache
                    .getFuture(profileComponent)
                    .thenApply(optional -> optional.map(PlayerSkinCache.Entry::getTextures))
            )
            .ifLeft(mannequinInfo -> this.method_74704(convertMannequinInfoToPlayerSkin(mannequinInfo)));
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

    private void method_74704(SkinTextures skinTextures) {
        this.skin = skinTextures;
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

