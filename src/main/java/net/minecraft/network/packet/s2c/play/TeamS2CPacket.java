package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;

public class TeamS2CPacket implements Packet<ClientPlayPacketHandler> {
    private String name = "";
    private String displayName = "";
    private String prefix = "";
    private String suffix = "";
    private String nameTagVisibility = AbstractTeam.Visibility.ALWAYS.key;
    private String collisionRule = AbstractTeam.CollisionRule.ALWAYS.key;
    private int color = -1;
    private final Collection<String> members = Lists.newArrayList();
    private int action;
    private int flags;

    public TeamS2CPacket() {
    }

    public TeamS2CPacket(Team team, int i) {
        this.name = team.getName();
        this.action = i;
        if (i == 0 || i == 2) {
            this.displayName = team.getDisplayName();
            this.prefix = team.getPrefix();
            this.suffix = team.getSuffix();
            this.flags = team.packFriendlyFlags();
            this.nameTagVisibility = team.getNameTagVisibility().key;
            this.collisionRule = team.getCollisionRule().key;
            this.color = team.getColor().getId();
        }

        if (i == 0) {
            this.members.addAll(team.getMembers());
        }
    }

    public TeamS2CPacket(Team team, Collection<String> collection, int i) {
        if (i != 3 && i != 4) {
            throw new IllegalArgumentException("Method must be join or leave for player constructor");
        }

        if (collection != null && !collection.isEmpty()) {
            this.action = i;
            this.name = team.getName();
            this.members.addAll(collection);
        } else {
            throw new IllegalArgumentException("Players cannot be null/empty");
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.name = packetByteBuf.readString(16);
        this.action = packetByteBuf.readByte();
        if (this.action == 0 || this.action == 2) {
            this.displayName = packetByteBuf.readString(32);
            this.prefix = packetByteBuf.readString(16);
            this.suffix = packetByteBuf.readString(16);
            this.flags = packetByteBuf.readByte();
            this.nameTagVisibility = packetByteBuf.readString(32);
            this.collisionRule = packetByteBuf.readString(32);
            this.color = packetByteBuf.readByte();
        }

        if (this.action == 0 || this.action == 3 || this.action == 4) {
            int i = packetByteBuf.readVarInt();

            for (int j = 0; j < i; j++) {
                this.members.add(packetByteBuf.readString(40));
            }
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.name);
        packetByteBuf.writeByte(this.action);
        if (this.action == 0 || this.action == 2) {
            packetByteBuf.writeString(this.displayName);
            packetByteBuf.writeString(this.prefix);
            packetByteBuf.writeString(this.suffix);
            packetByteBuf.writeByte(this.flags);
            packetByteBuf.writeString(this.nameTagVisibility);
            packetByteBuf.writeString(this.collisionRule);
            packetByteBuf.writeByte(this.color);
        }

        if (this.action == 0 || this.action == 3 || this.action == 4) {
            packetByteBuf.writeVarInt(this.members.size());

            for (String string : this.members) {
                packetByteBuf.writeString(string);
            }
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleTeam(this);
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public String getDisplayName() {
        return this.displayName;
    }

    @Environment(EnvType.CLIENT)
    public String getPrefix() {
        return this.prefix;
    }

    @Environment(EnvType.CLIENT)
    public String getSuffix() {
        return this.suffix;
    }

    @Environment(EnvType.CLIENT)
    public Collection<String> getMembers() {
        return this.members;
    }

    @Environment(EnvType.CLIENT)
    public int getAction() {
        return this.action;
    }

    @Environment(EnvType.CLIENT)
    public int getFlags() {
        return this.flags;
    }

    @Environment(EnvType.CLIENT)
    public int getColor() {
        return this.color;
    }

    @Environment(EnvType.CLIENT)
    public String getNameTagVisibility() {
        return this.nameTagVisibility;
    }

    @Environment(EnvType.CLIENT)
    public String getCollisionRule() {
        return this.collisionRule;
    }
}

