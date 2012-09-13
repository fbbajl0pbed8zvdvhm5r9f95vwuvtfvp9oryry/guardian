package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.BlockEntityUpdatePacket;
import net.minecraft.network.packet.Packet;

public class SkullBlockEntity extends BlockEntity {
    private int skullType;
    private int rotation;
    private String extraType = "";

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putByte("SkullType", (byte)(this.skullType & 0xFF));
        var1.putByte("Rot", (byte)(this.rotation & 0xFF));
        var1.putString("ExtraType", this.extraType);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.skullType = var1.getByte("SkullType");
        this.rotation = var1.getByte("Rot");
        if (var1.contains("ExtraType")) {
            this.extraType = var1.getString("ExtraType");
        }
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        return new BlockEntityUpdatePacket(this.x, this.y, this.z, 4, var1);
    }

    public void setSkullType(int var1, String var2) {
        this.skullType = var1;
        this.extraType = var2;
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

    @Environment(EnvType.CLIENT)
    public String getExtraType() {
        return this.extraType;
    }
}

