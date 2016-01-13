package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class PlayerCombatS2CPacket implements Packet<ClientPlayPacketHandler> {
    public PlayerCombatS2CPacket.Event event;
    public int playerId;
    public int killerId;
    public int duration;
    public Text message;

    public PlayerCombatS2CPacket() {
    }

    public PlayerCombatS2CPacket(DamageTracker damageTracker, PlayerCombatS2CPacket.Event event) {
        this(damageTracker, event, true);
    }

    public PlayerCombatS2CPacket(DamageTracker damageTracker, PlayerCombatS2CPacket.Event event, boolean bl) {
        this.event = event;
        LivingEntity livingEntity = damageTracker.getInitialAttacker();
        switch (event) {
            case END_COMBAT:
                this.duration = damageTracker.getDuration();
                this.killerId = livingEntity == null ? -1 : livingEntity.getNetworkId();
                break;
            case ENTITY_DIED:
                this.playerId = damageTracker.getPlayer().getNetworkId();
                this.killerId = livingEntity == null ? -1 : livingEntity.getNetworkId();
                if (bl) {
                    this.message = damageTracker.getDeathMessage();
                } else {
                    this.message = new LiteralText("");
                }
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.event = packetByteBuf.readEnum(PlayerCombatS2CPacket.Event.class);
        if (this.event == PlayerCombatS2CPacket.Event.END_COMBAT) {
            this.duration = packetByteBuf.readVarInt();
            this.killerId = packetByteBuf.readInt();
        } else if (this.event == PlayerCombatS2CPacket.Event.ENTITY_DIED) {
            this.playerId = packetByteBuf.readVarInt();
            this.killerId = packetByteBuf.readInt();
            this.message = packetByteBuf.readText();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.event);
        if (this.event == PlayerCombatS2CPacket.Event.END_COMBAT) {
            packetByteBuf.writeVarInt(this.duration);
            packetByteBuf.writeInt(this.killerId);
        } else if (this.event == PlayerCombatS2CPacket.Event.ENTITY_DIED) {
            packetByteBuf.writeVarInt(this.playerId);
            packetByteBuf.writeInt(this.killerId);
            packetByteBuf.writeText(this.message);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlayerCombat(this);
    }

    public enum Event {
        ENTER_COMBAT,
        END_COMBAT,
        ENTITY_DIED;
    }
}

