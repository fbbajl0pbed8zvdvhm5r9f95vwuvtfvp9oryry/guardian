package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.team.AbstractTeam__Visibility;
import net.minecraft.scoreboard.team.Team;

public class TeamS2CPacket implements Packet {
    private String name = "";
    private String displayName = "";
    private String prefix = "";
    private String suffix = "";
    private String nameTagVisibility = AbstractTeam__Visibility.ALWAYS.key;
    private int color = -1;
    private Collection members = Lists.newArrayList();
    private int action;
    private int flags;

    public TeamS2CPacket() {
    }

    public TeamS2CPacket(Team var1, int var2) {
        this.name = var1.getName();
        this.action = var2;
        if (var2 == 0 || var2 == 2) {
            this.displayName = var1.getDisplayName();
            this.prefix = var1.getPrefix();
            this.suffix = var1.getSuffix();
            this.flags = var1.packFriendlyFlags();
            this.nameTagVisibility = var1.getNameTagVisibility().key;
            this.color = var1.getColor().getId();
        }

        if (var2 == 0) {
            this.members.addAll(var1.getMembers());
        }
    }

    public TeamS2CPacket(Team var1, Collection var2, int var3) {
        if (var3 != 3 && var3 != 4) {
            throw new IllegalArgumentException("Method must be join or leave for player constructor");
        }

        if (var2 != null && !var2.isEmpty()) {
            this.action = var3;
            this.name = var1.getName();
            this.members.addAll(var2);
        } else {
            throw new IllegalArgumentException("Players cannot be null/empty");
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.name = var1.readString(16);
        this.action = var1.readByte();
        if (this.action == 0 || this.action == 2) {
            this.displayName = var1.readString(32);
            this.prefix = var1.readString(16);
            this.suffix = var1.readString(16);
            this.flags = var1.readByte();
            this.nameTagVisibility = var1.readString(32);
            this.color = var1.readByte();
        }

        if (this.action == 0 || this.action == 3 || this.action == 4) {
            int var2 = var1.readVarInt();

            for (int var3 = 0; var3 < var2; var3++) {
                this.members.add(var1.readString(40));
            }
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.name);
        var1.writeByte(this.action);
        if (this.action == 0 || this.action == 2) {
            var1.writeString(this.displayName);
            var1.writeString(this.prefix);
            var1.writeString(this.suffix);
            var1.writeByte(this.flags);
            var1.writeString(this.nameTagVisibility);
            var1.writeByte(this.color);
        }

        if (this.action == 0 || this.action == 3 || this.action == 4) {
            var1.writeVarInt(this.members.size());

            for (String var3 : this.members) {
                var1.writeString(var3);
            }
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleTeam(this);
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
    public Collection getMembers() {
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
}

