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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Services;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SkullBlockEntity extends BlockEntity {
    public static final String TAG_SKULL_OWNER = "SkullOwner";
    public static final String TAG_NOTE_BLOCK_SOUND = "note_block_sound";
    @Nullable
    private static GameProfileCache profileCache;
    @Nullable
    private static MinecraftSessionService sessionService;
    @Nullable
    private static Executor mainThreadExecutor;
    @Nullable
    private GameProfile owner;
    @Nullable
    private ResourceLocation noteBlockSound;
    private int animationTickCount;
    private boolean isAnimating;

    public SkullBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityType.SKULL, pos, blockState);
    }

    public static void setup(Services services, Executor mainThreadExecutor) {
        profileCache = services.profileCache();
        sessionService = services.sessionService();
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

        if (this.noteBlockSound != null) {
            tag.putString("note_block_sound", this.noteBlockSound.toString());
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

        if (tag.contains("note_block_sound", 8)) {
            this.noteBlockSound = ResourceLocation.tryParse(tag.getString("note_block_sound"));
        }
    }

    public static void animation(Level level, BlockPos pos, BlockState state, SkullBlockEntity blockEntity) {
        if (level.hasNeighborSignal(pos)) {
            blockEntity.isAnimating = true;
            blockEntity.animationTickCount++;
        } else {
            blockEntity.isAnimating = false;
        }
    }

    public float getAnimation(float partialTick) {
        return this.isAnimating ? this.animationTickCount + partialTick : this.animationTickCount;
    }

    @Nullable
    public GameProfile getOwnerProfile() {
        return this.owner;
    }

    @Nullable
    public ResourceLocation getNoteBlockSound() {
        return this.noteBlockSound;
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
                    MinecraftSessionService minecraftSessionService = sessionService;
                    if (minecraftSessionService == null) {
                        return;
                    }

                    optionalProfile = minecraftSessionService.fillProfileProperties(optionalProfile, true);
                }

                GameProfile gameProfile = optionalProfile;
                Executor executor = mainThreadExecutor;
                if (executor != null) {
                    executor.execute(() -> {
                        GameProfileCache gameProfileCache = profileCache;
                        if (gameProfileCache != null) {
                            gameProfileCache.add(gameProfile);
                            profileConsumer.accept(gameProfile);
                        }
                    });
                }
            }, () -> {
                Executor executor = mainThreadExecutor;
                if (executor != null) {
                    executor.execute(() -> profileConsumer.accept(profile));
                }
            })));
        } else {
            profileConsumer.accept(profile);
        }
    }
}

