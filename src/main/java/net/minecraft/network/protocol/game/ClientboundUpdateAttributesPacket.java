package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class ClientboundUpdateAttributesPacket implements Packet<ClientGamePacketListener> {
    private int entityId;
    private final List<ClientboundUpdateAttributesPacket.AttributeSnapshot> attributes = Lists.newArrayList();

    public ClientboundUpdateAttributesPacket() {
    }

    public ClientboundUpdateAttributesPacket(int entityId, Collection<AttributeInstance> attributes) {
        this.entityId = entityId;

        for (AttributeInstance attributeInstance : attributes) {
            this.attributes
                .add(
                    new ClientboundUpdateAttributesPacket.AttributeSnapshot(
                        attributeInstance.getAttribute(), attributeInstance.getBaseValue(), attributeInstance.getModifiers()
                    )
                );
        }
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.entityId = friendlyByteBuf.readVarInt();
        int i = friendlyByteBuf.readInt();

        for (int j = 0; j < i; j++) {
            ResourceLocation resourceLocation = friendlyByteBuf.readResourceLocation();
            Attribute attribute = Registry.ATTRIBUTE.get(resourceLocation);
            double d = friendlyByteBuf.readDouble();
            List<AttributeModifier> list = Lists.newArrayList();
            int k = friendlyByteBuf.readVarInt();

            for (int l = 0; l < k; l++) {
                UUID uUID = friendlyByteBuf.readUUID();
                list.add(
                    new AttributeModifier(
                        uUID,
                        "Unknown synced attribute modifier",
                        friendlyByteBuf.readDouble(),
                        AttributeModifier.Operation.fromValue(friendlyByteBuf.readByte())
                    )
                );
            }

            this.attributes.add(new ClientboundUpdateAttributesPacket.AttributeSnapshot(attribute, d, list));
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.entityId);
        buffer.writeInt(this.attributes.size());

        for (ClientboundUpdateAttributesPacket.AttributeSnapshot attributeSnapshot : this.attributes) {
            buffer.writeResourceLocation(Registry.ATTRIBUTE.getKey(attributeSnapshot.getAttribute()));
            buffer.writeDouble(attributeSnapshot.getBase());
            buffer.writeVarInt(attributeSnapshot.getModifiers().size());

            for (AttributeModifier attributeModifier : attributeSnapshot.getModifiers()) {
                buffer.writeUUID(attributeModifier.getId());
                buffer.writeDouble(attributeModifier.getAmount());
                buffer.writeByte(attributeModifier.getOperation().toValue());
            }
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleUpdateAttributes(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    public List<ClientboundUpdateAttributesPacket.AttributeSnapshot> getValues() {
        return this.attributes;
    }

    public class AttributeSnapshot {
        private final Attribute attribute;
        private final double base;
        private final Collection<AttributeModifier> modifiers;

        public AttributeSnapshot(Attribute attribute, double d, Collection<AttributeModifier> collection) {
            this.attribute = attribute;
            this.base = d;
            this.modifiers = collection;
        }

        public Attribute getAttribute() {
            return this.attribute;
        }

        public double getBase() {
            return this.base;
        }

        public Collection<AttributeModifier> getModifiers() {
            return this.modifiers;
        }
    }
}

