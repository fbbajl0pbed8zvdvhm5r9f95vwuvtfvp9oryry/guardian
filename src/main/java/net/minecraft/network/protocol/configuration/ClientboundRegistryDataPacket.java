package net.minecraft.network.protocol.configuration;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.RegistryOps;

public record ClientboundRegistryDataPacket(RegistryAccess.Frozen registryHolder) implements Packet<ClientConfigurationPacketListener> {
    private static final RegistryOps<Tag> BUILTIN_CONTEXT_OPS;

    public ClientboundRegistryDataPacket(FriendlyByteBuf friendlyByteBuf) {
        this(((RegistryAccess)friendlyByteBuf.readWithCodecTrusted(BUILTIN_CONTEXT_OPS, RegistrySynchronization.NETWORK_CODEC)).freeze());
    }

    public ClientboundRegistryDataPacket(RegistryAccess.Frozen frozen) {
        this.registryHolder = frozen;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeWithCodec(BUILTIN_CONTEXT_OPS, RegistrySynchronization.NETWORK_CODEC, this.registryHolder);
    }

    public void handle(ClientConfigurationPacketListener clientConfigurationPacketListener) {
        clientConfigurationPacketListener.handleRegistryData(this);
    }

    public RegistryAccess.Frozen registryHolder() {
        return this.registryHolder;
    }

    static {
        BUILTIN_CONTEXT_OPS = RegistryOps.create(NbtOps.INSTANCE, (HolderLookup.Provider)RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    }
}

