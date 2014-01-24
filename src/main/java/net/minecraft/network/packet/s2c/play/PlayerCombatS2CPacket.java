package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerCombatS2CPacket extends Packet {
    public PlayerCombatS2CPacket__Event event;
    public int playerId;
    public int killerId;
    public int duration;
    public String message;

    public PlayerCombatS2CPacket() {
    }

    public PlayerCombatS2CPacket(DamageTracker var1, PlayerCombatS2CPacket__Event var2) {
        this.event = var2;
        LivingEntity var3 = var1.getInitialAttacker();
        switch (var2) {
            case END_COMBAT:
                this.duration = var1.getDuration();
                this.killerId = var3 == null ? -1 : var3.getNetworkId();
                break;
            case ENTITY_DIED:
                this.playerId = var1.getPlayer().getNetworkId();
                this.killerId = var3 == null ? -1 : var3.getNetworkId();
                this.message = var1.getDeathMessage().getString();
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.event = (PlayerCombatS2CPacket__Event)PlayerCombatS2CPacket__Event.BY_ID.get(Integer.valueOf(var1.readUnsignedByte()));
        if (this.event == PlayerCombatS2CPacket__Event.END_COMBAT) {
            this.duration = var1.readVarInt();
            this.killerId = var1.readInt();
        } else if (this.event == PlayerCombatS2CPacket__Event.ENTITY_DIED) {
            this.playerId = var1.readVarInt();
            this.killerId = var1.readInt();
            this.message = var1.readString(32767);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.event.id);
        if (this.event == PlayerCombatS2CPacket__Event.END_COMBAT) {
            var1.writeVarInt(this.duration);
            var1.writeInt(this.killerId);
        } else if (this.event == PlayerCombatS2CPacket__Event.ENTITY_DIED) {
            var1.writeVarInt(this.playerId);
            var1.writeInt(this.killerId);
            var1.writeString(this.message);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerCombat(this);
    }

    @Override
    public String asString() {
        return "event="
            + this.event
            + ", playerId="
            + this.playerId
            + ", entityId="
            + this.killerId
            + ", duration="
            + this.duration
            + ", message='"
            + this.message
            + '\'';
    }
}

