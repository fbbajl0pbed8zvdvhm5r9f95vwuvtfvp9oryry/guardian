package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class ClientboundUpdateAttributesPacket implements Packet<ClientGamePacketListener> {
    private final int entityId;
    private final List<ClientboundUpdateAttributesPacket.AttributeSnapshot> attributes;

    public ClientboundUpdateAttributesPacket(int entityId, Collection<AttributeInstance> attributes) {
        this.entityId = entityId;
        this.attributes = Lists.newArrayList();

        for (AttributeInstance attributeInstance : attributes) {
            this.attributes
                .add(
                    new ClientboundUpdateAttributesPacket.AttributeSnapshot(
                        attributeInstance.getAttribute(), attributeInstance.getBaseValue(), attributeInstance.getModifiers()
                    )
                );
        }
    }

    public ClientboundUpdateAttributesPacket(FriendlyByteBuf buffer) {
        this.entityId = buffer.readVarInt();
        this.attributes = buffer.readList(
            friendlyByteBuf -> {
                ResourceLocation resourceLocation = friendlyByteBuf.readResourceLocation();
                Attribute attribute = BuiltInRegistries.ATTRIBUTE.get(resourceLocation);
                double d = friendlyByteBuf.readDouble();
                List<AttributeModifier> list = friendlyByteBuf.readList(
                    friendlyByteBufx -> new AttributeModifier(
                        friendlyByteBufx.readUUID(),
                        "Unknown synced attribute modifier",
                        friendlyByteBufx.readDouble(),
                        AttributeModifier.Operation.fromValue(friendlyByteBufx.readByte())
                    )
                );
                return new ClientboundUpdateAttributesPacket.AttributeSnapshot(attribute, d, list);
            }
        );
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeCollection(this.attributes, (friendlyByteBuf, attributeSnapshot) -> {
            friendlyByteBuf.writeResourceLocation(BuiltInRegistries.ATTRIBUTE.getKey(attributeSnapshot.getAttribute()));
            friendlyByteBuf.writeDouble(attributeSnapshot.getBase());
            friendlyByteBuf.writeCollection(attributeSnapshot.getModifiers(), (friendlyByteBufx, attributeModifier) -> {
                friendlyByteBufx.writeUUID(attributeModifier.getId());
                friendlyByteBufx.writeDouble(attributeModifier.getAmount());
                friendlyByteBufx.writeByte(attributeModifier.getOperation().toValue());
            });
        });
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleUpdateAttributes(this);
    }

    public int getEntityId() {
        return this.entityId;
    }

    public List<ClientboundUpdateAttributesPacket.AttributeSnapshot> getValues() {
        return this.attributes;
    }

    public static class AttributeSnapshot {
        private final Attribute attribute;
        private final double base;
        private final Collection<AttributeModifier> modifiers;

        public AttributeSnapshot(Attribute attribute, double base, Collection<AttributeModifier> modifiers) {
            this.attribute = attribute;
            this.base = base;
            this.modifiers = modifiers;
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

