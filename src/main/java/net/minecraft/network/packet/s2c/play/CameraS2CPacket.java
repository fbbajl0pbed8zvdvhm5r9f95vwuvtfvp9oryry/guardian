package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class CameraS2CPacket extends Packet {
    public int id;

    public CameraS2CPacket() {
    }

    public CameraS2CPacket(Entity var1) {
        this.id = var1.getNetworkId();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleCamera(this);
    }

    @Environment(EnvType.CLIENT)
    public Entity getCamera(World var1) {
        return var1.getEntity(this.id);
    }

    @Override
    public String asString() {
        return "cameraId=" + this.id;
    }
}

