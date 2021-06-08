package net.minecraft.network.protocol.game;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;

public class ClientboundUpdateAdvancementsPacket implements Packet<ClientGamePacketListener> {
    private final boolean reset;
    private final Map<ResourceLocation, Advancement.Builder> added;
    private final Set<ResourceLocation> removed;
    private final Map<ResourceLocation, AdvancementProgress> progress;

    public ClientboundUpdateAdvancementsPacket(
        boolean reset, Collection<Advancement> added, Set<ResourceLocation> removed, Map<ResourceLocation, AdvancementProgress> progress
    ) {
        this.reset = reset;
        Builder<ResourceLocation, Advancement.Builder> builder = ImmutableMap.builder();

        for (Advancement advancement : added) {
            builder.put(advancement.getId(), advancement.deconstruct());
        }

        this.added = builder.build();
        this.removed = ImmutableSet.copyOf(removed);
        this.progress = ImmutableMap.copyOf(progress);
    }

    public ClientboundUpdateAdvancementsPacket(FriendlyByteBuf buffer) {
        this.reset = buffer.readBoolean();
        this.added = buffer.readMap(FriendlyByteBuf::readResourceLocation, Advancement.Builder::fromNetwork);
        this.removed = buffer.readCollection(Sets::newLinkedHashSetWithExpectedSize, FriendlyByteBuf::readResourceLocation);
        this.progress = buffer.readMap(FriendlyByteBuf::readResourceLocation, AdvancementProgress::fromNetwork);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.reset);
        buffer.writeMap(this.added, FriendlyByteBuf::writeResourceLocation, (friendlyByteBuf, builder) -> builder.serializeToNetwork(friendlyByteBuf));
        buffer.writeCollection(this.removed, FriendlyByteBuf::writeResourceLocation);
        buffer.writeMap(
            this.progress,
            FriendlyByteBuf::writeResourceLocation,
            (friendlyByteBuf, advancementProgress) -> advancementProgress.serializeToNetwork(friendlyByteBuf)
        );
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleUpdateAdvancementsPacket(this);
    }

    public Map<ResourceLocation, Advancement.Builder> getAdded() {
        return this.added;
    }

    public Set<ResourceLocation> getRemoved() {
        return this.removed;
    }

    public Map<ResourceLocation, AdvancementProgress> getProgress() {
        return this.progress;
    }

    public boolean shouldReset() {
        return this.reset;
    }
}

