package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.WorldSettings__GameMode;

public class PlayerInfoS2CPacket implements Packet {
    private PlayerInfoS2CPacket__Action action;
    private final List entries = Lists.newArrayList();

    public PlayerInfoS2CPacket() {
    }

    public PlayerInfoS2CPacket(PlayerInfoS2CPacket__Action var1, ServerPlayerEntity... var2) {
        this.action = var1;

        for (ServerPlayerEntity var6 : var2) {
            this.entries.add(new PlayerInfoS2CPacket__Entry(this, var6.getGameProfile(), var6.ping, var6.interactionManager.getGameMode()));
        }
    }

    public PlayerInfoS2CPacket(PlayerInfoS2CPacket__Action var1, Iterable var2) {
        this.action = var1;

        for (ServerPlayerEntity var4 : var2) {
            this.entries.add(new PlayerInfoS2CPacket__Entry(this, var4.getGameProfile(), var4.ping, var4.interactionManager.getGameMode()));
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.action = (PlayerInfoS2CPacket__Action)var1.readEnum(PlayerInfoS2CPacket__Action.class);
        int var2 = var1.readVarInt();

        for (int var3 = 0; var3 < var2; var3++) {
            GameProfile var4 = null;
            int var5 = 0;
            WorldSettings__GameMode var6 = null;
            switch (this.action) {
                case ADD_PLAYER:
                    var4 = new GameProfile(var1.readUuid(), var1.readString(16));
                    int var7 = var1.readVarInt();
                    int var8 = 0;

                    for (; var8 < var7; var8++) {
                        String var9 = var1.readString(32767);
                        String var10 = var1.readString(32767);
                        if (var1.readBoolean()) {
                            var4.getProperties().put(var9, new Property(var9, var10, var1.readString(32767)));
                        } else {
                            var4.getProperties().put(var9, new Property(var9, var10));
                        }
                    }

                    var6 = WorldSettings__GameMode.byId(var1.readVarInt());
                    var5 = var1.readVarInt();
                    break;
                case UPDATE_GAME_MODE:
                    var4 = new GameProfile(var1.readUuid(), null);
                    var6 = WorldSettings__GameMode.byId(var1.readVarInt());
                    break;
                case UPDATE_PING:
                    var4 = new GameProfile(var1.readUuid(), null);
                    var5 = var1.readVarInt();
                    break;
                case REMOVE_PLAYER:
                    var4 = new GameProfile(var1.readUuid(), null);
            }

            this.entries.add(new PlayerInfoS2CPacket__Entry(this, var4, var5, var6));
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeEnum(this.action);
        var1.writeVarInt(this.entries.size());

        for (PlayerInfoS2CPacket__Entry var3 : this.entries) {
            switch (this.action) {
                case ADD_PLAYER:
                    var1.writeUuid(var3.getProfile().getId());
                    var1.writeString(var3.getProfile().getName());
                    var1.writeVarInt(var3.getProfile().getProperties().size());

                    for (Property var5 : var3.getProfile().getProperties().values()) {
                        var1.writeString(var5.getName());
                        var1.writeString(var5.getValue());
                        if (var5.hasSignature()) {
                            var1.writeBoolean(true);
                            var1.writeString(var5.getSignature());
                        } else {
                            var1.writeBoolean(false);
                        }
                    }

                    var1.writeVarInt(var3.getGameMode().getId());
                    var1.writeVarInt(var3.getPing());
                    break;
                case UPDATE_GAME_MODE:
                    var1.writeUuid(var3.getProfile().getId());
                    var1.writeVarInt(var3.getGameMode().getId());
                    break;
                case UPDATE_PING:
                    var1.writeUuid(var3.getProfile().getId());
                    var1.writeVarInt(var3.getPing());
                    break;
                case REMOVE_PLAYER:
                    var1.writeUuid(var3.getProfile().getId());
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

