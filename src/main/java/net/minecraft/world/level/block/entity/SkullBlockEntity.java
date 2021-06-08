package net.minecraft.world.level.block.entity;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import java.util.function.Consumer;
import javax.annotation.Nullable;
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
    private GameProfile owner;
    private int mouthTickCount;
    private boolean isMovingMouth;

    public SkullBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.SKULL, blockPos, blockState);
    }

    public static void setProfileCache(GameProfileCache profileCache) {
        SkullBlockEntity.profileCache = profileCache;
    }

    public static void setSessionService(MinecraftSessionService sessionService) {
        SkullBlockEntity.sessionService = sessionService;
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
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        if (compoundTag.contains("SkullOwner", 10)) {
            this.setOwner(NbtUtils.readGameProfile(compoundTag.getCompound("SkullOwner")));
        } else if (compoundTag.contains("ExtraType", 8)) {
            String string = compoundTag.getString("ExtraType");
            if (!StringUtil.isNullOrEmpty(string)) {
                this.setOwner(new GameProfile(null, string));
            }
        }
    }

    public static void dragonHeadAnimation(Level level, BlockPos blockPos, BlockState blockState, SkullBlockEntity skullBlockEntity) {
        if (level.hasNeighborSignal(blockPos)) {
            skullBlockEntity.isMovingMouth = true;
            skullBlockEntity.mouthTickCount++;
        } else {
            skullBlockEntity.isMovingMouth = false;
        }
    }

    public float getMouthAnimation(float f) {
        return this.isMovingMouth ? this.mouthTickCount + f : this.mouthTickCount;
    }

    @Nullable
    public GameProfile getOwnerProfile() {
        return this.owner;
    }

    /**
     * Retrieves packet to send to the client whenever this Tile Entity is resynced via World.notifyBlockUpdate. For modded TE's, this packet comes back to you clientside in {@link #onDataPacket}
     */
    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 4, this.getUpdateTag());
    }

    /**
     * Get an NBT compound to sync to the client with SPacketChunkData, used for initial loading of the chunk or when many blocks change at once. This compound comes back to you clientside in {@link handleUpdateTag}
     */
    @Override
    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    public void setOwner(@Nullable GameProfile playerProfile) {
        synchronized (this) {
            this.owner = playerProfile;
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
            profileCache.getAsync(gameProfile.getName(), gameProfilex -> {
                Property property = Iterables.getFirst(gameProfilex.getProperties().get("textures"), null);
                if (property == null) {
                    gameProfilex = sessionService.fillProfileProperties(gameProfilex, true);
                }

                profileCache.add(gameProfilex);
                consumer.accept(gameProfilex);
            });
        } else {
            consumer.accept(gameProfile);
        }
    }
}

