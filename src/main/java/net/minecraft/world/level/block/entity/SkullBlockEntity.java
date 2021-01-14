package net.minecraft.world.level.block.entity;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SkullBlockEntity extends BlockEntity implements TickableBlockEntity {
    @Nullable
    private static GameProfileCache profileCache;
    @Nullable
    private static MinecraftSessionService sessionService;
    @Nullable
    private GameProfile owner;
    private int mouthTickCount;
    private boolean isMovingMouth;

    public SkullBlockEntity() {
        super(BlockEntityType.SKULL);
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
    public void load(BlockState blockState, CompoundTag compoundTag) {
        super.load(blockState, compoundTag);
        if (compoundTag.contains("SkullOwner", 10)) {
            this.setOwner(NbtUtils.readGameProfile(compoundTag.getCompound("SkullOwner")));
        } else if (compoundTag.contains("ExtraType", 8)) {
            String string = compoundTag.getString("ExtraType");
            if (!StringUtil.isNullOrEmpty(string)) {
                this.setOwner(new GameProfile(null, string));
            }
        }
    }

    @Override
    public void tick() {
        BlockState blockState = this.getBlockState();
        if (blockState.is(Blocks.DRAGON_HEAD) || blockState.is(Blocks.DRAGON_WALL_HEAD)) {
            if (this.level.hasNeighborSignal(this.worldPosition)) {
                this.isMovingMouth = true;
                this.mouthTickCount++;
            } else {
                this.isMovingMouth = false;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getMouthAnimation(float partialTicks) {
        return this.isMovingMouth ? this.mouthTickCount + partialTicks : this.mouthTickCount;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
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

    public void setOwner(@Nullable GameProfile owner) {
        this.owner = owner;
        this.updateOwnerProfile();
    }

    private void updateOwnerProfile() {
        this.owner = updateGameprofile(this.owner);
        this.setChanged();
    }

    @Nullable
    public static GameProfile updateGameprofile(@Nullable GameProfile gameProfile) {
        if (gameProfile != null && !StringUtil.isNullOrEmpty(gameProfile.getName())) {
            if (gameProfile.isComplete() && gameProfile.getProperties().containsKey("textures")) {
                return gameProfile;
            }

            if (profileCache != null && sessionService != null) {
                GameProfile gameProfile2 = profileCache.get(gameProfile.getName());
                if (gameProfile2 == null) {
                    return gameProfile;
                }

                Property property = Iterables.getFirst(gameProfile2.getProperties().get("textures"), null);
                if (property == null) {
                    gameProfile2 = sessionService.fillProfileProperties(gameProfile2, true);
                }

                return gameProfile2;
            } else {
                return gameProfile;
            }
        } else {
            return gameProfile;
        }
    }
}

