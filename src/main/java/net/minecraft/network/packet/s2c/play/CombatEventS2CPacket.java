package net.minecraft.network.packet.s2c.play;

import net.minecraft.class_2577;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class CombatEventS2CPacket implements Packet {
    public class_2577 field_11625;
    public int entityId;
    public int attackerEntityId;
    public int timeSinceLastAttack;
    public String deathMessage;

    public CombatEventS2CPacket() {
    }

    public CombatEventS2CPacket(DamageTracker var1, class_2577 var2) {
        this.field_11625 = var2;
        LivingEntity var3 = var1.getLastAttacker();
        switch (var2) {
            case END_COMBAT:
                this.timeSinceLastAttack = var1.getTimeSinceLastAttack();
                this.attackerEntityId = var3 == null ? -1 : var3.getEntityId();
                break;
            case ENTITY_DIED:
                this.entityId = var1.getEntity().getEntityId();
                this.attackerEntityId = var3 == null ? -1 : var3.getEntityId();
                this.deathMessage = var1.getDeathMessage().asUnformattedString();
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_11625 = (class_2577)var1.readEnumConstant(class_2577.class);
        if (this.field_11625 == class_2577.END_COMBAT) {
            this.timeSinceLastAttack = var1.readVarInt();
            this.attackerEntityId = var1.readInt();
        } else if (this.field_11625 == class_2577.ENTITY_DIED) {
            this.entityId = var1.readVarInt();
            this.attackerEntityId = var1.readInt();
            this.deathMessage = var1.readString(32767);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeEnum(this.field_11625);
        if (this.field_11625 == class_2577.END_COMBAT) {
            var1.writeVarInt(this.timeSinceLastAttack);
            var1.writeInt(this.attackerEntityId);
        } else if (this.field_11625 == class_2577.ENTITY_DIED) {
            var1.writeVarInt(this.entityId);
            var1.writeInt(this.attackerEntityId);
            var1.writeString(this.deathMessage);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onCombatEvent(this);
    }
}

