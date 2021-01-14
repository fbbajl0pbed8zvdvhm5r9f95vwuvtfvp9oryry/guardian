package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.player.Abilities;

public class ClientboundPlayerAbilitiesPacket implements Packet<ClientGamePacketListener> {
    private boolean invulnerable;
    private boolean isFlying;
    private boolean canFly;
    private boolean instabuild;
    private float flyingSpeed;
    private float walkingSpeed;

    public ClientboundPlayerAbilitiesPacket() {
    }

    public ClientboundPlayerAbilitiesPacket(Abilities abilities) {
        this.invulnerable = abilities.invulnerable;
        this.isFlying = abilities.flying;
        this.canFly = abilities.mayfly;
        this.instabuild = abilities.instabuild;
        this.flyingSpeed = abilities.getFlyingSpeed();
        this.walkingSpeed = abilities.getWalkingSpeed();
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        byte b = friendlyByteBuf.readByte();
        this.invulnerable = (b & 1) != 0;
        this.isFlying = (b & 2) != 0;
        this.canFly = (b & 4) != 0;
        this.instabuild = (b & 8) != 0;
        this.flyingSpeed = friendlyByteBuf.readFloat();
        this.walkingSpeed = friendlyByteBuf.readFloat();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        byte b = 0;
        if (this.invulnerable) {
            b = (byte)(b | 1);
        }

        if (this.isFlying) {
            b = (byte)(b | 2);
        }

        if (this.canFly) {
            b = (byte)(b | 4);
        }

        if (this.instabuild) {
            b = (byte)(b | 8);
        }

        buffer.writeByte(b);
        buffer.writeFloat(this.flyingSpeed);
        buffer.writeFloat(this.walkingSpeed);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handlePlayerAbilities(this);
    }

    @Environment(EnvType.CLIENT)
    public boolean isInvulnerable() {
        return this.invulnerable;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFlying() {
        return this.isFlying;
    }

    @Environment(EnvType.CLIENT)
    public boolean canFly() {
        return this.canFly;
    }

    @Environment(EnvType.CLIENT)
    public boolean canInstabuild() {
        return this.instabuild;
    }

    @Environment(EnvType.CLIENT)
    public float getFlyingSpeed() {
        return this.flyingSpeed;
    }

    @Environment(EnvType.CLIENT)
    public float getWalkingSpeed() {
        return this.walkingSpeed;
    }
}

