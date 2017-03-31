package net.minecraft.block.entity;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.SkullBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.GameProfileCache;
import net.minecraft.text.StringUtils;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.Direction;

public class SkullBlockEntity extends BlockEntity implements Tickable {
    private int skullType;
    private int rotation;
    private GameProfile profile;
    private int animationTicks;
    private boolean isAnimating;
    private static GameProfileCache playerCache;
    private static MinecraftSessionService sessionService;

    public static void setPlayerCache(GameProfileCache gameProfileCache) {
        playerCache = gameProfileCache;
    }

    public static void setSessionService(MinecraftSessionService minecraftSessionService) {
        sessionService = minecraftSessionService;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putByte("SkullType", (byte)(this.skullType & 0xFF));
        nbtCompound.putByte("Rot", (byte)(this.rotation & 0xFF));
        if (this.profile != null) {
            NbtCompound nbtCompound2 = new NbtCompound();
            NbtUtils.writeProfile(nbtCompound2, this.profile);
            nbtCompound.put("Owner", nbtCompound2);
        }

        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.skullType = nbtCompound.getByte("SkullType");
        this.rotation = nbtCompound.getByte("Rot");
        if (this.skullType == 3) {
            if (nbtCompound.contains("Owner", 10)) {
                this.profile = NbtUtils.readProfile(nbtCompound.getCompound("Owner"));
            } else if (nbtCompound.contains("ExtraType", 8)) {
                String string = nbtCompound.getString("ExtraType");
                if (!StringUtils.isStringEmpty(string)) {
                    this.profile = new GameProfile(null, string);
                    this.updateProfile();
                }
            }
        }
    }

    @Override
    public void tick() {
        if (this.skullType == 5) {
            if (this.world.hasNeighborSignal(this.pos)) {
                this.isAnimating = true;
                this.animationTicks++;
            } else {
                this.isAnimating = false;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getAnimationProgress(float f) {
        return this.isAnimating ? this.animationTicks + f : this.animationTicks;
    }

    @Nullable
    public GameProfile getProfile() {
        return this.profile;
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 4, this.toNbt());
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
    }

    public void setSkullType(int i) {
        this.skullType = i;
        this.profile = null;
    }

    public void setProfile(@Nullable GameProfile gameProfile) {
        this.skullType = 3;
        this.profile = gameProfile;
        this.updateProfile();
    }

    private void updateProfile() {
        this.profile = updateProfile(this.profile);
        this.markDirty();
    }

    public static GameProfile updateProfile(GameProfile gameProfile) {
        if (gameProfile != null && !StringUtils.isStringEmpty(gameProfile.getName())) {
            if (gameProfile.isComplete() && gameProfile.getProperties().containsKey("textures")) {
                return gameProfile;
            }

            if (playerCache != null && sessionService != null) {
                GameProfile gameProfile2 = playerCache.get(gameProfile.getName());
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

    public int getType() {
        return this.skullType;
    }

    @Environment(EnvType.CLIENT)
    public int getRotation() {
        return this.rotation;
    }

    public void setRotation(int i) {
        this.rotation = i;
    }

    @Override
    public void mirror(BlockMirror blockMirror) {
        if (this.world != null && this.world.getBlockState(this.getPos()).get(SkullBlock.FACING) == Direction.UP) {
            this.rotation = blockMirror.apply(this.rotation, 16);
        }
    }

    @Override
    public void rotate(BlockRotation blockRotation) {
        if (this.world != null && this.world.getBlockState(this.getPos()).get(SkullBlock.FACING) == Direction.UP) {
            this.rotation = blockRotation.apply(this.rotation, 16);
        }
    }
}

