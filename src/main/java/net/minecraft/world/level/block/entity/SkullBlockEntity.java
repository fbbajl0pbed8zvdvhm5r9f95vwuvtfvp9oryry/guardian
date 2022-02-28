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

    public SkullBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityType.SKULL, pos, blockState);
    }

    public static void setup(GameProfileCache profileCache, MinecraftSessionService sessionService, Executor mainThreadExecutor) {
        SkullBlockEntity.profileCache = profileCache;
        SkullBlockEntity.sessionService = sessionService;
        SkullBlockEntity.mainThreadExecutor = mainThreadExecutor;
    }

    public static void clear() {
        profileCache = null;
        sessionService = null;
        mainThreadExecutor = null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (this.owner != null) {
            CompoundTag compoundTag = new CompoundTag();
            NbtUtils.writeGameProfile(compoundTag, this.owner);
            tag.put("SkullOwner", compoundTag);
        }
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

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    public void setOwner(@Nullable GameProfile owner) {
        synchronized (this) {
            this.owner = owner;
        }

        this.updateOwnerProfile();
    }

    private void updateOwnerProfile() {
        updateGameprofile(this.owner, owner -> {
            this.owner = owner;
            this.setChanged();
        });
    }

    public static void updateGameprofile(@Nullable GameProfile profile, Consumer<GameProfile> profileConsumer) {
        if (profile != null
            && !StringUtil.isNullOrEmpty(profile.getName())
            && (!profile.isComplete() || !profile.getProperties().containsKey("textures"))
            && profileCache != null
            && sessionService != null) {
            profileCache.getAsync(profile.getName(), optional -> Util.backgroundExecutor().execute(() -> Util.ifElse(optional, optionalProfile -> {
                Property property = Iterables.getFirst(optionalProfile.getProperties().get("textures"), null);
                if (property == null) {
                    optionalProfile = sessionService.fillProfileProperties(optionalProfile, true);
                }

                GameProfile gameProfile = optionalProfile;
                mainThreadExecutor.execute(() -> {
                    profileCache.add(gameProfile);
                    profileConsumer.accept(gameProfile);
                });
            }, () -> mainThreadExecutor.execute(() -> profileConsumer.accept(profile)))));
        } else {
            profileConsumer.accept(profile);
        }
    }
}

