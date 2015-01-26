package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.living.player.PlayerAbilities;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerAbilitiesS2CPacket implements Packet<ClientPlayPacketHandler> {
    private boolean invulnerable;
    private boolean flying;
    private boolean allowFlying;
    private boolean creativeMode;
    private float flySpeed;
    private float walkSpeed;

    public PlayerAbilitiesS2CPacket() {
    }

    public PlayerAbilitiesS2CPacket(PlayerAbilities playerAbilities) {
        this.setInvulnerable(playerAbilities.invulnerable);
        this.setFlying(playerAbilities.flying);
        this.setAllowFlying(playerAbilities.canFly);
        this.setCreativeMode(playerAbilities.creativeMode);
        this.setFlySpeed(playerAbilities.getFlySpeed());
        this.setWalkSpeed(playerAbilities.getWalkSpeed());
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        byte b = packetByteBuf.readByte();
        this.setInvulnerable((b & 1) > 0);
        this.setFlying((b & 2) > 0);
        this.setAllowFlying((b & 4) > 0);
        this.setCreativeMode((b & 8) > 0);
        this.setFlySpeed(packetByteBuf.readFloat());
        this.setWalkSpeed(packetByteBuf.readFloat());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        byte b = 0;
        if (this.isInvulnerable()) {
            b = (byte)(b | 1);
        }

        if (this.isFlying()) {
            b = (byte)(b | 2);
        }

        if (this.allowsFlying()) {
            b = (byte)(b | 4);
        }

        if (this.isCreativeMode()) {
            b = (byte)(b | 8);
        }

        packetByteBuf.writeByte(b);
        packetByteBuf.writeFloat(this.flySpeed);
        packetByteBuf.writeFloat(this.walkSpeed);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlayerAbilities(this);
    }

    public boolean isInvulnerable() {
        return this.invulnerable;
    }

    public void setInvulnerable(boolean bl) {
        this.invulnerable = bl;
    }

    public boolean isFlying() {
        return this.flying;
    }

    public void setFlying(boolean bl) {
        this.flying = bl;
    }

    public boolean allowsFlying() {
        return this.allowFlying;
    }

    public void setAllowFlying(boolean bl) {
        this.allowFlying = bl;
    }

    public boolean isCreativeMode() {
        return this.creativeMode;
    }

    public void setCreativeMode(boolean bl) {
        this.creativeMode = bl;
    }

    @Environment(EnvType.CLIENT)
    public float getFlySpeed() {
        return this.flySpeed;
    }

    public void setFlySpeed(float f) {
        this.flySpeed = f;
    }

    public void setWalkSpeed(float f) {
        this.walkSpeed = f;
    }

    @Environment(EnvType.CLIENT)
    public float getWalkSpeed() {
        return this.walkSpeed;
    }
}

