package net.minecraft.client.network.packet;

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
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.Identifier;
import net.minecraft.util.PacketByteBuf;

public class AdvancementUpdateS2CPacket implements Packet<ClientPlayPacketListener> {
    private boolean clearCurrent;
    private Map<Identifier, Advancement.Task> toEarn;
    private Set<Identifier> toRemove;
    private Map<Identifier, AdvancementProgress> toSetProgress;

    public AdvancementUpdateS2CPacket() {
    }

    public AdvancementUpdateS2CPacket(boolean bl, Collection<Advancement> collection, Set<Identifier> set, Map<Identifier, AdvancementProgress> map) {
        this.clearCurrent = bl;
        this.toEarn = Maps.newHashMap();

        for (Advancement advancement : collection) {
            this.toEarn.put(advancement.getId(), advancement.createTask());
        }

        this.toRemove = set;
        this.toSetProgress = Maps.newHashMap(map);
    }

    public void method_11925(ClientPlayPacketListener clientPlayPacketListener) {
        clientPlayPacketListener.onAdvancements(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.clearCurrent = packetByteBuf.readBoolean();
        this.toEarn = Maps.newHashMap();
        this.toRemove = Sets.newLinkedHashSet();
        this.toSetProgress = Maps.newHashMap();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            Identifier identifier = packetByteBuf.readIdentifier();
            Advancement.Task task = Advancement.Task.fromPacket(packetByteBuf);
            this.toEarn.put(identifier, task);
        }

        i = packetByteBuf.readVarInt();

        for (int k = 0; k < i; k++) {
            Identifier identifier2 = packetByteBuf.readIdentifier();
            this.toRemove.add(identifier2);
        }

        i = packetByteBuf.readVarInt();

        for (int l = 0; l < i; l++) {
            Identifier identifier3 = packetByteBuf.readIdentifier();
            this.toSetProgress.put(identifier3, AdvancementProgress.fromPacket(packetByteBuf));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBoolean(this.clearCurrent);
        packetByteBuf.writeVarInt(this.toEarn.size());

        for (Entry<Identifier, Advancement.Task> entry : this.toEarn.entrySet()) {
            Identifier identifier = entry.getKey();
            Advancement.Task task = entry.getValue();
            packetByteBuf.writeIdentifier(identifier);
            task.toPacket(packetByteBuf);
        }

        packetByteBuf.writeVarInt(this.toRemove.size());

        for (Identifier identifier2 : this.toRemove) {
            packetByteBuf.writeIdentifier(identifier2);
        }

        packetByteBuf.writeVarInt(this.toSetProgress.size());

        for (Entry<Identifier, AdvancementProgress> entry2 : this.toSetProgress.entrySet()) {
            packetByteBuf.writeIdentifier(entry2.getKey());
            entry2.getValue().toPacket(packetByteBuf);
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<Identifier, Advancement.Task> getAdvancementsToEarn() {
        return this.toEarn;
    }

    @Environment(EnvType.CLIENT)
    public Set<Identifier> getAdvancementIdsToRemove() {
        return this.toRemove;
    }

    @Environment(EnvType.CLIENT)
    public Map<Identifier, AdvancementProgress> getAdvancementsToProgress() {
        return this.toSetProgress;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldClearCurrent() {
        return this.clearCurrent;
    }
}

