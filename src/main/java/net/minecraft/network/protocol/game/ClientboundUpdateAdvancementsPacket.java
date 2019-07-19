package net.minecraft.network.protocol.game;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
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

    public ClientboundUpdateAdvancementsPacket(boolean bl, Collection<Advancement> collection, Set<ResourceLocation> set, Map<ResourceLocation, AdvancementProgress> map) {
        this.reset = bl;
        this.added = Maps.newHashMap();
        Iterator var5 = collection.iterator();

        while(var5.hasNext()) {
            Advancement advancement = (Advancement)var5.next();
            this.added.put(advancement.getId(), advancement.deconstruct());
        }

        this.removed = set;
        this.progress = Maps.newHashMap(map);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleUpdateAdvancementsPacket(this);
    }

    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.reset = friendlyByteBuf.readBoolean();
        this.added = Maps.newHashMap();
        this.removed = Sets.newLinkedHashSet();
        this.progress = Maps.newHashMap();
        int i = friendlyByteBuf.readVarInt();

        int l;
        ResourceLocation resourceLocation3;
        for(l = 0; l < i; ++l) {
            resourceLocation3 = friendlyByteBuf.readResourceLocation();
            Advancement.Builder builder = Advancement.Builder.fromNetwork(friendlyByteBuf);
            this.added.put(resourceLocation3, builder);
        }

        i = friendlyByteBuf.readVarInt();

        for(l = 0; l < i; ++l) {
            resourceLocation3 = friendlyByteBuf.readResourceLocation();
            this.removed.add(resourceLocation3);
        }

        i = friendlyByteBuf.readVarInt();

        for(l = 0; l < i; ++l) {
            resourceLocation3 = friendlyByteBuf.readResourceLocation();
            this.progress.put(resourceLocation3, AdvancementProgress.fromNetwork(friendlyByteBuf));
        }

    }

    public void write(FriendlyByteBuf friendlyByteBuf) throws IOException {
        friendlyByteBuf.writeBoolean(this.reset);
        friendlyByteBuf.writeVarInt(this.added.size());
        Iterator var2 = this.added.entrySet().iterator();

        Map.Entry entry2;
        while(var2.hasNext()) {
            entry2 = (Map.Entry)var2.next();
            ResourceLocation resourceLocation = (ResourceLocation)entry2.getKey();
            Advancement.Builder builder = (Advancement.Builder)entry2.getValue();
            friendlyByteBuf.writeResourceLocation(resourceLocation);
            builder.serializeToNetwork(friendlyByteBuf);
        }

        friendlyByteBuf.writeVarInt(this.removed.size());
        var2 = this.removed.iterator();

        while(var2.hasNext()) {
            ResourceLocation resourceLocation2 = (ResourceLocation)var2.next();
            friendlyByteBuf.writeResourceLocation(resourceLocation2);
        }

        friendlyByteBuf.writeVarInt(this.progress.size());
        var2 = this.progress.entrySet().iterator();

        while(var2.hasNext()) {
            entry2 = (Map.Entry)var2.next();
            friendlyByteBuf.writeResourceLocation((ResourceLocation)entry2.getKey());
            ((AdvancementProgress)entry2.getValue()).serializeToNetwork(friendlyByteBuf);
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

