package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.WorldSettings__GameMode;

public class PlayerInfoS2CPacket extends Packet {
    private PlayerInfoS2CPacket__Action action;
    private List entries = Lists.newArrayList();

    public PlayerInfoS2CPacket() {
    }

    public PlayerInfoS2CPacket(PlayerInfoS2CPacket__Action var1, ServerPlayerEntity... var2) {
        this.action = var1;

        for (ServerPlayerEntity var6 : var2) {
            this.entries.add(new PlayerInfoS2CPacket__Entry(this, var6.getUuid(), var6.getName(), var6.ping, var6.interactionManager.getGameMode()));
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.action = PlayerInfoS2CPacket__Action.m_62423051()[var1.readVarInt()];
        int var2 = var1.readVarInt();

        for (int var3 = 0; var3 < var2; var3++) {
            UUID var4 = var1.readUuid();
            String var5 = null;
            int var6 = 0;
            WorldSettings__GameMode var7 = null;
            switch (this.action) {
                case ADD_PLAYER:
                    var5 = var1.readString(16);
                    var7 = WorldSettings__GameMode.byId(var1.readVarInt());
                    var6 = var1.readVarInt();
                    break;
                case UPDATE_GAME_MODE:
                    var7 = WorldSettings__GameMode.byId(var1.readVarInt());
                    break;
                case UPDATE_PING:
                    var6 = var1.readVarInt();
            }

            this.entries.add(new PlayerInfoS2CPacket__Entry(this, var4, var5, var6, var7));
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(PlayerInfoS2CPacket__Action.m_76919283(this.action));
        var1.writeVarInt(this.entries.size());

        for (PlayerInfoS2CPacket__Entry var3 : this.entries) {
            var1.writeUuid(var3.getUuid());
            switch (this.action) {
                case ADD_PLAYER:
                    var1.writeString(var3.getName());
                    var1.writeVarInt(var3.getGameMode().getId());
                    var1.writeVarInt(var3.getPing());
                    break;
                case UPDATE_GAME_MODE:
                    var1.writeVarInt(var3.getGameMode().getId());
                    break;
                case UPDATE_PING:
                    var1.writeVarInt(var3.getPing());
            }
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerInfo(this);
    }

    @Environment(EnvType.CLIENT)
    public List getEntries() {
        return this.entries;
    }

    @Environment(EnvType.CLIENT)
    public PlayerInfoS2CPacket__Action getAction() {
        return this.action;
    }
}

