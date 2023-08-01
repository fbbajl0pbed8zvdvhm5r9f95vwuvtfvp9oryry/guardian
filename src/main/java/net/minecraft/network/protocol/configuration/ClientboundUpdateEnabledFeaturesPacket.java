package net.minecraft.network.protocol.configuration;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;

public record ClientboundUpdateEnabledFeaturesPacket(Set<ResourceLocation> features) implements Packet<ClientConfigurationPacketListener> {
    public ClientboundUpdateEnabledFeaturesPacket(FriendlyByteBuf friendlyByteBuf) {
        this((Set)friendlyByteBuf.readCollection(HashSet::new, FriendlyByteBuf::readResourceLocation));
    }

    public ClientboundUpdateEnabledFeaturesPacket(Set<ResourceLocation> set) {
        this.features = set;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeCollection(this.features, FriendlyByteBuf::writeResourceLocation);
    }

    public void handle(ClientConfigurationPacketListener clientConfigurationPacketListener) {
        clientConfigurationPacketListener.handleEnabledFeatures(this);
    }

    public Set<ResourceLocation> features() {
        return this.features;
    }
}

