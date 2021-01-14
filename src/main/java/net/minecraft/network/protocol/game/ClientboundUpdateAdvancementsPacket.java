package net.minecraft.network.protocol.game;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;

public class ClientboundUpdateAdvancementsPacket implements Packet<ClientGamePacketListener> {
    private boolean reset;
    private Map<ResourceLocation, Advancement.Builder> added;
    private Set<ResourceLocation> removed;
    private Map<ResourceLocation, AdvancementProgress> progress;

    public ClientboundUpdateAdvancementsPacket() {
    }

    public ClientboundUpdateAdvancementsPacket(
        boolean reset, Collection<Advancement> added, Set<ResourceLocation> removed, Map<ResourceLocation, AdvancementProgress> progress
    ) {
        this.reset = reset;
        this.added = Maps.newHashMap();

        for (Advancement advancement : added) {
            this.added.put(advancement.getId(), advancement.deconstruct());
        }

        this.removed = removed;
        this.progress = Maps.newHashMap(progress);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleUpdateAdvancementsPacket(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.reset = friendlyByteBuf.readBoolean();
        this.added = Maps.newHashMap();
        this.removed = Sets.newLinkedHashSet();
        this.progress = Maps.newHashMap();
        int i = friendlyByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            ResourceLocation resourceLocation = friendlyByteBuf.readResourceLocation();
            Advancement.Builder builder = Advancement.Builder.fromNetwork(friendlyByteBuf);
            this.added.put(resourceLocation, builder);
        }

        i = friendlyByteBuf.readVarInt();

        for (int k = 0; k < i; k++) {
            ResourceLocation resourceLocation2 = friendlyByteBuf.readResourceLocation();
            this.removed.add(resourceLocation2);
        }

        i = friendlyByteBuf.readVarInt();

        for (int l = 0; l < i; l++) {
            ResourceLocation resourceLocation3 = friendlyByteBuf.readResourceLocation();
            this.progress.put(resourceLocation3, AdvancementProgress.fromNetwork(friendlyByteBuf));
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeBoolean(this.reset);
        buffer.writeVarInt(this.added.size());

        for (Entry<ResourceLocation, Advancement.Builder> entry : this.added.entrySet()) {
            ResourceLocation resourceLocation = entry.getKey();
            Advancement.Builder builder = entry.getValue();
            buffer.writeResourceLocation(resourceLocation);
            builder.serializeToNetwork(buffer);
        }

        buffer.writeVarInt(this.removed.size());

        for (ResourceLocation resourceLocation2 : this.removed) {
            buffer.writeResourceLocation(resourceLocation2);
        }

        buffer.writeVarInt(this.progress.size());

        for (Entry<ResourceLocation, AdvancementProgress> entry2 : this.progress.entrySet()) {
            buffer.writeResourceLocation(entry2.getKey());
            entry2.getValue().serializeToNetwork(buffer);
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<ResourceLocation, Advancement.Builder> getAdded() {
        return this.added;
    }

    @Environment(EnvType.CLIENT)
    public Set<ResourceLocation> getRemoved() {
        return this.removed;
    }

    @Environment(EnvType.CLIENT)
    public Map<ResourceLocation, AdvancementProgress> getProgress() {
        return this.progress;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldReset() {
        return this.reset;
    }
}

