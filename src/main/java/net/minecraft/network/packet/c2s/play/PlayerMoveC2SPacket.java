package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class PlayerMoveC2SPacket extends Packet {
    public double x;
    public double collisionY;
    public double z;
    public double y;
    public float yaw;
    public float pitch;
    public boolean onGround;
    public boolean changePosition;
    public boolean changeLook;

    public PlayerMoveC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMoveC2SPacket(boolean var1) {
        this.onGround = var1;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPlayerMove(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.onGround = var1.read() != 0;
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.write(this.onGround ? 1 : 0);
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        return true;
    }
}

