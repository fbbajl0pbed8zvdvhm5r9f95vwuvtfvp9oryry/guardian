package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class PlayerMovePacket extends Packet {
    public double x;
    public double minY;
    public double z;
    public double y;
    public float yaw;
    public float pitch;
    public boolean onGround;
    public boolean hasPos;
    public boolean hasAngles;

    public PlayerMovePacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovePacket(boolean var1) {
        this.onGround = var1;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerMove(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.onGround = var1.read() != 0;
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.write(this.onGround ? 1 : 0);
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        return true;
    }
}

