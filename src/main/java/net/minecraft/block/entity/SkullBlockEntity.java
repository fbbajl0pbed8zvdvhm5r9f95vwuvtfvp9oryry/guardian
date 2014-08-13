package net.minecraft.block.entity;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.StringUtils;

public class SkullBlockEntity extends BlockEntity {
    private int skullType;
    private int rotation;
    private GameProfile profile = null;

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putByte("SkullType", (byte)(this.skullType & 0xFF));
        var1.putByte("Rot", (byte)(this.rotation & 0xFF));
        if (this.profile != null) {
            NbtCompound var2 = new NbtCompound();
            NbtUtils.writeProfile(var2, this.profile);
            var1.put("Owner", var2);
        }
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.skullType = var1.getByte("SkullType");
        this.rotation = var1.getByte("Rot");
        if (this.skullType == 3) {
            if (var1.contains("Owner", 10)) {
                this.profile = NbtUtils.readProfile(var1.getCompound("Owner"));
            } else if (var1.contains("ExtraType", 8)) {
                String var2 = var1.getString("ExtraType");
                if (!StringUtils.isStringEmpty(var2)) {
                    this.profile = new GameProfile(null, var2);
                    this.updateProfile();
                }
            }
        }
    }

    public GameProfile getProfile() {
        return this.profile;
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.pos, 4, var1);
    }

    public void setSkullType(int var1) {
        this.skullType = var1;
        this.profile = null;
    }

    public void setProfile(GameProfile var1) {
        this.skullType = 3;
        this.profile = var1;
        this.updateProfile();
    }

    private void updateProfile() {
        this.profile = updateProfile(this.profile);
        this.markDirty();
    }

    public static GameProfile updateProfile(GameProfile var0) {
        if (var0 != null && !StringUtils.isStringEmpty(var0.getName())) {
            if (var0.isComplete() && var0.getProperties().containsKey("textures")) {
                return var0;
            }

            if (MinecraftServer.getInstance() == null) {
                return var0;
            }

            GameProfile var1 = MinecraftServer.getInstance().getGameProfileCache().get(var0.getName());
            if (var1 == null) {
                return var0;
            }

            Property var2 = Iterables.getFirst(var1.getProperties().get("textures"), null);
            if (var2 == null) {
                var1 = MinecraftServer.getInstance().getSessionService().fillProfileProperties(var1, true);
            }

            return var1;
        } else {
            return var0;
        }
    }

    public int getType() {
        return this.skullType;
    }

    @Environment(EnvType.CLIENT)
    public int getRotation() {
        return this.rotation;
    }

    public void setRotation(int var1) {
        this.rotation = var1;
    }
}

