package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;

public class UpdateAdvancementsS2CPacket implements Packet<ClientPlayPacketHandler> {
    private boolean reset = false;
    private Map<Identifier, Advancement.Builder> added;
    private Set<Identifier> removed;
    private Map<Identifier, AdvancementProgress> progress;

    public UpdateAdvancementsS2CPacket() {
    }

    public UpdateAdvancementsS2CPacket(boolean bl, Collection<Advancement> collection, Set<Identifier> set, Map<Identifier, AdvancementProgress> map) {
        this.reset = bl;
        this.added = Maps.newHashMap();

        for (Advancement advancement : collection) {
            this.added.put(advancement.getId(), advancement.builder());
        }

        this.removed = set;
        this.progress = Maps.newHashMap(map);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleUpdateAdvancements(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.reset = packetByteBuf.readBoolean();
        this.added = Maps.newHashMap();
        this.removed = Sets.newLinkedHashSet();
        this.progress = Maps.newHashMap();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            Identifier identifier = packetByteBuf.readIdentifier();
            Advancement.Builder builder = Advancement.Builder.deserialize(packetByteBuf);
            this.added.put(identifier, builder);
        }

        i = packetByteBuf.readVarInt();

        for (int k = 0; k < i; k++) {
            Identifier identifier2 = packetByteBuf.readIdentifier();
            this.removed.add(identifier2);
        }

        i = packetByteBuf.readVarInt();

        for (int l = 0; l < i; l++) {
            Identifier identifier3 = packetByteBuf.readIdentifier();
            this.progress.put(identifier3, AdvancementProgress.deserialize(packetByteBuf));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.reset);
        packetByteBuf.writeVarInt(this.added.size());

        for (Entry<Identifier, Advancement.Builder> entry : this.added.entrySet()) {
            Identifier identifier = entry.getKey();
            Advancement.Builder builder = entry.getValue();
            packetByteBuf.writeIdentifier(identifier);
            builder.serialize(packetByteBuf);
        }

        packetByteBuf.writeVarInt(this.removed.size());

        for (Identifier identifier2 : this.removed) {
            packetByteBuf.writeIdentifier(identifier2);
        }

        packetByteBuf.writeVarInt(this.progress.size());

        for (Entry<Identifier, AdvancementProgress> entry2 : this.progress.entrySet()) {
            packetByteBuf.writeIdentifier(entry2.getKey());
            entry2.getValue().serialize(packetByteBuf);
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<Identifier, Advancement.Builder> getAdded() {
        return this.added;
    }

    @Environment(EnvType.CLIENT)
    public Set<Identifier> getRemoved() {
        return this.removed;
    }

    @Environment(EnvType.CLIENT)
    public Map<Identifier, AdvancementProgress> getProgress() {
        return this.progress;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldReset() {
        return this.reset;
    }
}

