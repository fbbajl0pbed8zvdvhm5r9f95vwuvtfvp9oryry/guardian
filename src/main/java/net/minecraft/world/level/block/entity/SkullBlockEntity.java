package net.minecraft.world.level.block.entity;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SkullBlockEntity extends BlockEntity {
    public static final String TAG_SKULL_OWNER = "SkullOwner";
    @Nullable
    private static GameProfileCache profileCache;
    @Nullable
    private static MinecraftSessionService sessionService;
    @Nullable
    private static Executor mainThreadExecutor;
    @Nullable
    private GameProfile owner;
    private int mouthTickCount;
    private boolean isMovingMouth;

    public SkullBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(BlockEntityType.SKULL, worldPosition, blockState);
    }

    public static void setProfileCache(GameProfileCache profileCache) {
        SkullBlockEntity.profileCache = profileCache;
    }

    public static void setSessionService(MinecraftSessionService sessionService) {
        SkullBlockEntity.sessionService = sessionService;
    }

    public static void setMainThreadExecutor(Executor executor) {
        mainThreadExecutor = executor;
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        super.save(compound);
        if (this.owner != null) {
            CompoundTag compoundTag = new CompoundTag();
            NbtUtils.writeGameProfile(compoundTag, this.owner);
            compound.put("SkullOwner", compoundTag);
        }

        return compound;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("SkullOwner", 10)) {
            this.setOwner(NbtUtils.readGameProfile(tag.getCompound("SkullOwner")));
        } else if (tag.contains("ExtraType", 8)) {
            String string = tag.getString("ExtraType");
            if (!StringUtil.isNullOrEmpty(string)) {
                this.setOwner(new GameProfile(null, string));
            }
        }
    }

    public static void dragonHeadAnimation(Level level, BlockPos pos, BlockState state, SkullBlockEntity blockEntity) {
        if (level.hasNeighborSignal(pos)) {
            blockEntity.isMovingMouth = true;
            blockEntity.mouthTickCount++;
        } else {
            blockEntity.isMovingMouth = false;
        }
    }

    public float getMouthAnimation(float partialTicks) {
        return this.isMovingMouth ? this.mouthTickCount + partialTicks : this.mouthTickCount;
    }

    @Nullable
    public GameProfile getOwnerProfile() {
        return this.owner;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 4, this.getUpdateTag());
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    public void setOwner(@Nullable GameProfile owner) {
        synchronized (this) {
            this.owner = owner;
        }

        this.updateOwnerProfile();
    }

    private void updateOwnerProfile() {
        updateGameprofile(this.owner, gameProfile -> {
            this.owner = gameProfile;
            this.setChanged();
        });
    }

    public static void updateGameprofile(@Nullable GameProfile gameProfile, Consumer<GameProfile> consumer) {
        if (gameProfile != null
            && !StringUtil.isNullOrEmpty(gameProfile.getName())
            && (!gameProfile.isComplete() || !gameProfile.getProperties().containsKey("textures"))
            && profileCache != null
            && sessionService != null) {
            profileCache.getAsync(gameProfile.getName(), optional -> Util.backgroundExecutor().execute(() -> Util.ifElse(optional, gameProfilexxx -> {
                Property property = Iterables.getFirst(gameProfilexxx.getProperties().get("textures"), null);
                if (property == null) {
                    gameProfilexxx = sessionService.fillProfileProperties(gameProfilexxx, true);
                }

                GameProfile gameProfile2 = gameProfilexxx;
                mainThreadExecutor.execute(() -> {
                    profileCache.add(gameProfile2);
                    consumer.accept(gameProfile2);
                });
            }, () -> mainThreadExecutor.execute(() -> consumer.accept(gameProfile)))));
        } else {
            consumer.accept(gameProfile);
        }
    }
}

