package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.math.MathHelper;

public class ExperienceOrbSpawnS2CPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public int experience;

    public ExperienceOrbSpawnS2CPacket() {
    }

    public ExperienceOrbSpawnS2CPacket(ExperienceOrbEntity var1) {
        this.id = var1.id;
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.experience = var1.getExperienceAmount();
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.experience = var1.readShort();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeShort(this.experience);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onExperienceOrbSpawn(this);
    }

    @Override
    public int getSize() {
        return 18;
    }
}

