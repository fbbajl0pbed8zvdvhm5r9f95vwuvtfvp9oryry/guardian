package net.minecraft.block.entity;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatUtil;

public class SkullBlockEntity extends BlockEntity {
    private int skullType;
    private int rot;
    private GameProfile owner = null;

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putByte("SkullType", (byte)(this.skullType & 0xFF));
        var1.putByte("Rot", (byte)(this.rot & 0xFF));
        if (this.owner != null) {
            NbtCompound var2 = new NbtCompound();
            NbtHelper.fromGameProfile(var2, this.owner);
            var1.put("Owner", var2);
        }
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.skullType = var1.getByte("SkullType");
        this.rot = var1.getByte("Rot");
        if (this.skullType == 3) {
            if (var1.contains("Owner", 10)) {
                this.owner = NbtHelper.toGameProfile(var1.getCompound("Owner"));
            } else if (var1.contains("ExtraType", 8)) {
                String var2 = var1.getString("ExtraType");
                if (!ChatUtil.isEmpty(var2)) {
                    this.owner = new GameProfile(null, var2);
                    this.loadOwnerProperties();
                }
            }
        }
    }

    public GameProfile getOwner() {
        return this.owner;
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.pos, 4, var1);
    }

    public void setSkullType(int var1) {
        this.skullType = var1;
        this.owner = null;
    }

    public void setOwnerAndType(GameProfile var1) {
        this.skullType = 3;
        this.owner = var1;
        this.loadOwnerProperties();
    }

    private void loadOwnerProperties() {
        this.owner = loadProperties(this.owner);
        this.markDirty();
    }

    public static GameProfile loadProperties(GameProfile var0) {
        if (var0 != null && !ChatUtil.isEmpty(var0.getName())) {
            if (var0.isComplete() && var0.getProperties().containsKey("textures")) {
                return var0;
            }

            if (MinecraftServer.getServer() == null) {
                return var0;
            }

            GameProfile var1 = MinecraftServer.getServer().getUserCache().findByName(var0.getName());
            if (var1 == null) {
                return var0;
            }

            Property var2 = Iterables.getFirst(var1.getProperties().get("textures"), null);
            if (var2 == null) {
                var1 = MinecraftServer.getServer().getSessionService().fillProfileProperties(var1, true);
            }

            return var1;
        } else {
            return var0;
        }
    }

    public int getSkullType() {
        return this.skullType;
    }

    @Environment(EnvType.CLIENT)
    public int getRotation() {
        return this.rot;
    }

    public void setRotation(int var1) {
        this.rot = var1;
    }
}

