package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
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
    private final int entityId;
    private final List<AttributeSnapshot> attributes;

    public ClientboundUpdateAttributesPacket(int i, Collection<AttributeInstance> collection) {
        this.entityId = i;
        this.attributes = Lists.newArrayList();
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            AttributeInstance attributeInstance = (AttributeInstance)var3.next();
            this.attributes.add(new AttributeSnapshot(attributeInstance.getAttribute(), attributeInstance.getBaseValue(), attributeInstance.getModifiers()));
        }

    }

    public ClientboundUpdateAttributesPacket(FriendlyByteBuf friendlyByteBuf) {
        this.entityId = friendlyByteBuf.readVarInt();
        this.attributes = friendlyByteBuf.readList((friendlyByteBufx) -> {
            ResourceLocation resourceLocation = friendlyByteBufx.readResourceLocation();
            Attribute attribute = (Attribute)Registry.ATTRIBUTE.get(resourceLocation);
            double d = friendlyByteBufx.readDouble();
            List<AttributeModifier> list = friendlyByteBufx.readList((friendlyByteBuf) -> {
                return new AttributeModifier(friendlyByteBuf.readUUID(), "Unknown synced attribute modifier", friendlyByteBuf.readDouble(), AttributeModifier.Operation.fromValue(friendlyByteBuf.readByte()));
            });
            return new AttributeSnapshot(attribute, d, list);
        });
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeVarInt(this.entityId);
        friendlyByteBuf.writeCollection(this.attributes, (friendlyByteBufx, attributeSnapshot) -> {
            friendlyByteBufx.writeResourceLocation(Registry.ATTRIBUTE.getKey(attributeSnapshot.getAttribute()));
            friendlyByteBufx.writeDouble(attributeSnapshot.getBase());
            friendlyByteBufx.writeCollection(attributeSnapshot.getModifiers(), (friendlyByteBuf, attributeModifier) -> {
                friendlyByteBuf.writeUUID(attributeModifier.getId());
                friendlyByteBuf.writeDouble(attributeModifier.getAmount());
                friendlyByteBuf.writeByte(attributeModifier.getOperation().toValue());
            });
        });
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleUpdateAttributes(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    public List<AttributeSnapshot> getValues() {
        return this.attributes;
    }

    public static class AttributeSnapshot {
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

