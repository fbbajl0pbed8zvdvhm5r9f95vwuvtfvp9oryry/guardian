package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class PlayerInputC2SPacket extends Packet {
    private float sideways;
    private float forward;
    private boolean jumping;
    private boolean sneaking;

    public PlayerInputC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInputC2SPacket(float var1, float var2, boolean var3, boolean var4) {
        this.sideways = var1;
        this.forward = var2;
        this.jumping = var3;
        this.sneaking = var4;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.sideways = var1.readFloat();
        this.forward = var1.readFloat();
        this.jumping = var1.readBoolean();
        this.sneaking = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeFloat(this.sideways);
        var1.writeFloat(this.forward);
        var1.writeBoolean(this.jumping);
        var1.writeBoolean(this.sneaking);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onPlayerInput(this);
    }

    public float getSideways() {
        return this.sideways;
    }

    public float getForward() {
        return this.forward;
    }

    public boolean isJumping() {
        return this.jumping;
    }

    public boolean isSneaking() {
        return this.sneaking;
    }
}

