package net.minecraft.network.protocol.game;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record ClientboundLoginPacket(int playerId, boolean hardcore, Set<ResourceKey<Level>> levels, int maxPlayers, int chunkRadius, int simulationDistance, boolean reducedDebugInfo, boolean showDeathScreen, boolean doLimitedCrafting, CommonPlayerSpawnInfo commonPlayerSpawnInfo) implements Packet<ClientGamePacketListener> {
    public ClientboundLoginPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readInt(), friendlyByteBuf.readBoolean(), (Set)friendlyByteBuf.readCollection(Sets::newHashSetWithExpectedSize, (friendlyByteBufx) -> {
            return friendlyByteBufx.readResourceKey(Registries.DIMENSION);
        }), friendlyByteBuf.readVarInt(), friendlyByteBuf.readVarInt(), friendlyByteBuf.readVarInt(), friendlyByteBuf.readBoolean(), friendlyByteBuf.readBoolean(), friendlyByteBuf.readBoolean(), new CommonPlayerSpawnInfo(friendlyByteBuf));
    }

    public ClientboundLoginPacket(int i, boolean bl, Set<ResourceKey<Level>> set, int j, int k, int l, boolean bl2, boolean bl3, boolean bl4, CommonPlayerSpawnInfo commonPlayerSpawnInfo) {
        this.playerId = i;
        this.hardcore = bl;
        this.levels = set;
        this.maxPlayers = j;
        this.chunkRadius = k;
        this.simulationDistance = l;
        this.reducedDebugInfo = bl2;
        this.showDeathScreen = bl3;
        this.doLimitedCrafting = bl4;
        this.commonPlayerSpawnInfo = commonPlayerSpawnInfo;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeInt(this.playerId);
        friendlyByteBuf.writeBoolean(this.hardcore);
        friendlyByteBuf.writeCollection(this.levels, FriendlyByteBuf::writeResourceKey);
        friendlyByteBuf.writeVarInt(this.maxPlayers);
        friendlyByteBuf.writeVarInt(this.chunkRadius);
        friendlyByteBuf.writeVarInt(this.simulationDistance);
        friendlyByteBuf.writeBoolean(this.reducedDebugInfo);
        friendlyByteBuf.writeBoolean(this.showDeathScreen);
        friendlyByteBuf.writeBoolean(this.doLimitedCrafting);
        this.commonPlayerSpawnInfo.write(friendlyByteBuf);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleLogin(this);
    }

    public int playerId() {
        return this.playerId;
    }

    public boolean hardcore() {
        return this.hardcore;
    }

    public Set<ResourceKey<Level>> levels() {
        return this.levels;
    }

    public int maxPlayers() {
        return this.maxPlayers;
    }

    public int chunkRadius() {
        return this.chunkRadius;
    }

    public int simulationDistance() {
        return this.simulationDistance;
    }

    public boolean reducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    public boolean showDeathScreen() {
        return this.showDeathScreen;
    }

    public boolean doLimitedCrafting() {
        return this.doLimitedCrafting;
    }

    public CommonPlayerSpawnInfo commonPlayerSpawnInfo() {
        return this.commonPlayerSpawnInfo;
    }
}

