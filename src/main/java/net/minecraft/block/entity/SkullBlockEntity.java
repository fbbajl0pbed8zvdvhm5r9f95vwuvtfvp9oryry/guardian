package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;

public class SkullBlockEntity extends BlockEntity {
    private int skullType;
    private int rot;
    private String field_7500 = "";

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putByte("SkullType", (byte)(this.skullType & 0xFF));
        var1.putByte("Rot", (byte)(this.rot & 0xFF));
        var1.putString("ExtraType", this.field_7500);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.skullType = var1.getByte("SkullType");
        this.rot = var1.getByte("Rot");
        if (var1.contains("ExtraType", 8)) {
            this.field_7500 = var1.getString("ExtraType");
        }
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.x, this.y, this.z, 4, var1);
    }

    public void method_22357(int var1, String var2) {
        this.skullType = var1;
        this.field_7500 = var2;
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

    public String method_6526() {
        return this.field_7500;
    }
}

