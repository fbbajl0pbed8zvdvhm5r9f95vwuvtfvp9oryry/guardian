package net.minecraft.world.level.block.entity;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.ProfileResult;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Services;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;

public class SkullBlockEntity extends BlockEntity {
    public static final String TAG_SKULL_OWNER = "SkullOwner";
    public static final String TAG_NOTE_BLOCK_SOUND = "note_block_sound";
    @Nullable
    private static Executor mainThreadExecutor;
    @Nullable
    private static LoadingCache<String, CompletableFuture<Optional<GameProfile>>> profileCache;
    private static final Executor CHECKED_MAIN_THREAD_EXECUTOR = runnable -> {
        Executor executor = mainThreadExecutor;
        if (executor != null) {
            executor.execute(runnable);
        }
    };
    @Nullable
    private GameProfile owner;
    @Nullable
    private ResourceLocation noteBlockSound;
    private int animationTickCount;
    private boolean isAnimating;

    public SkullBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityType.SKULL, pos, blockState);
    }

    public static void setup(final Services services, Executor mainThreadExecutor) {
        SkullBlockEntity.mainThreadExecutor = mainThreadExecutor;
        final BooleanSupplier booleanSupplier = () -> profileCache == null;
        profileCache = CacheBuilder.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(10L))
            .maximumSize(256L)
            .build(
                new CacheLoader<String, CompletableFuture<Optional<GameProfile>>>() {
                    public CompletableFuture<Optional<GameProfile>> load(String string) {
                        return booleanSupplier.getAsBoolean()
                            ? CompletableFuture.completedFuture(Optional.empty())
                            : SkullBlockEntity.loadProfile(string, services, booleanSupplier);
                    }
                }
            );
    }

    public static void clear() {
        mainThreadExecutor = null;
        profileCache = null;
    }

    static CompletableFuture<Optional<GameProfile>> loadProfile(String profileName, Services services, BooleanSupplier hasCache) {
        return services.profileCache().getAsync(profileName).thenApplyAsync(optional -> {
            if (optional.isPresent() && !hasCache.getAsBoolean()) {
                UUID uUID = optional.get().getId();
                ProfileResult profileResult = services.sessionService().fetchProfile(uUID, true);
                return profileResult != null ? Optional.ofNullable(profileResult.profile()) : optional;
            } else {
                return Optional.empty();
            }
        }, Util.backgroundExecutor());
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
                this.setOwner(new GameProfile(Util.NIL_UUID, string));
            }
        }

        if (tag.contains("note_block_sound", 8)) {
            this.noteBlockSound = ResourceLocation.tryParse(tag.getString("note_block_sound"));
        }
    }

    public static void animation(Level level, BlockPos pos, BlockState state, SkullBlockEntity blockEntity) {
        if (state.hasProperty(SkullBlock.POWERED) && state.getValue(SkullBlock.POWERED)) {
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
        if (this.owner != null && !Util.isBlank(this.owner.getName()) && !hasTextures(this.owner)) {
            fetchGameProfile(this.owner.getName()).thenAcceptAsync(optional -> {
                this.owner = optional.orElse(this.owner);
                this.setChanged();
            }, CHECKED_MAIN_THREAD_EXECUTOR);
        } else {
            this.setChanged();
        }
    }

    @Nullable
    public static GameProfile getOrResolveGameProfile(CompoundTag tag) {
        if (tag.contains("SkullOwner", 10)) {
            return NbtUtils.readGameProfile(tag.getCompound("SkullOwner"));
        }

        if (tag.contains("SkullOwner", 8)) {
            String string = tag.getString("SkullOwner");
            if (!Util.isBlank(string)) {
                tag.remove("SkullOwner");
                resolveGameProfile(tag, string);
            }
        }

        return null;
    }

    public static void resolveGameProfile(CompoundTag tag) {
        String string = tag.getString("SkullOwner");
        if (!Util.isBlank(string)) {
            resolveGameProfile(tag, string);
        }
    }

    private static void resolveGameProfile(CompoundTag tag, String profileName) {
        fetchGameProfile(profileName)
            .thenAccept(
                optional -> tag.put("SkullOwner", NbtUtils.writeGameProfile(new CompoundTag(), optional.orElse(new GameProfile(Util.NIL_UUID, profileName))))
            );
    }

    private static CompletableFuture<Optional<GameProfile>> fetchGameProfile(String profileName) {
        LoadingCache<String, CompletableFuture<Optional<GameProfile>>> loadingCache = profileCache;
        return loadingCache != null && Player.isValidUsername(profileName)
            ? loadingCache.getUnchecked(profileName)
            : CompletableFuture.completedFuture(Optional.empty());
    }

    private static boolean hasTextures(GameProfile profile) {
        return profile.getProperties().containsKey("textures");
    }
}

