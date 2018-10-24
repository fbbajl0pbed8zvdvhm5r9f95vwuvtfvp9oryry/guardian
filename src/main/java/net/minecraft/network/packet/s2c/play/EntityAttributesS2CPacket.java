package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityAttributesS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private final List<EntityAttributesS2CPacket.Entry> entries = Lists.newArrayList();

    public EntityAttributesS2CPacket() {
    }

    public EntityAttributesS2CPacket(int i, Collection<EntityAttributeInstance> collection) {
        this.id = i;

        for (EntityAttributeInstance entityAttributeInstance : collection) {
            this.entries
                .add(
                    new EntityAttributesS2CPacket.Entry(
                        entityAttributeInstance.getAttribute().getName(), entityAttributeInstance.getBase(), entityAttributeInstance.getModifiers()
                    )
                );
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        int i = packetByteBuf.readInt();

        for (int j = 0; j < i; j++) {
            String string = packetByteBuf.readString(64);
            double d = packetByteBuf.readDouble();
            List<AttributeModifier> list = Lists.newArrayList();
            int k = packetByteBuf.readVarInt();

            for (int l = 0; l < k; l++) {
                UUID uUID = packetByteBuf.readUuid();
                list.add(
                    new AttributeModifier(
                        uUID,
                        "Unknown synced attribute modifier",
                        packetByteBuf.readDouble(),
                        AttributeModifier.C_61314145.m_35395144(packetByteBuf.readByte())
                    )
                );
            }

            this.entries.add(new EntityAttributesS2CPacket.Entry(string, d, list));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeInt(this.entries.size());

        for (EntityAttributesS2CPacket.Entry entry : this.entries) {
            packetByteBuf.writeString(entry.getId());
            packetByteBuf.writeDouble(entry.getBaseValue());
            packetByteBuf.writeVarInt(entry.getModifiers().size());

            for (AttributeModifier attributeModifier : entry.getModifiers()) {
                packetByteBuf.writeUuid(attributeModifier.getId());
                packetByteBuf.writeDouble(attributeModifier.get());
                packetByteBuf.writeByte(attributeModifier.getOperation().m_90750444());
            }
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityAttributes(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public List<EntityAttributesS2CPacket.Entry> getEntries() {
        return this.entries;
    }

    public class Entry {
        private final String id;
        private final double baseValue;
        private final Collection<AttributeModifier> modifiers;

        public Entry(String string, double d, Collection<AttributeModifier> collection) {
            this.id = string;
            this.baseValue = d;
            this.modifiers = collection;
        }

        public String getId() {
            return this.id;
        }

        public double getBaseValue() {
            return this.baseValue;
        }

        public Collection<AttributeModifier> getModifiers() {
            return this.modifiers;
        }
    }
}

