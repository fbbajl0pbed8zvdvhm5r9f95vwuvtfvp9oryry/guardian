package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2290;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.PacketByteBuf;

public class TeamS2CPacket implements Packet {
    private String teamName = "";
    private String displayName = "";
    private String playerPrefix = "";
    private String nameTagVisibilityRule = "";
    private String visibilityRule = class_2290.ALWAYS.field_10281;
    private int teamFormatting = -1;
    private Collection playerList = Lists.newArrayList();
    private int mode;
    private int flags;

    public TeamS2CPacket() {
    }

    public TeamS2CPacket(Team var1, int var2) {
        this.teamName = var1.getName();
        this.mode = var2;
        if (var2 == 0 || var2 == 2) {
            this.displayName = var1.getDisplayName();
            this.playerPrefix = var1.getPrefix();
            this.nameTagVisibilityRule = var1.getSuffix();
            this.flags = var1.getFriendlyFlagsBitwise();
            this.visibilityRule = var1.method_9363().field_10281;
            this.teamFormatting = var1.getFormatting().getColorIndex();
        }

        if (var2 == 0) {
            this.playerList.addAll(var1.getPlayerList());
        }
    }

    public TeamS2CPacket(Team var1, Collection var2, int var3) {
        if (var3 != 3 && var3 != 4) {
            throw new IllegalArgumentException("Method must be join or leave for player constructor");
        }

        if (var2 != null && !var2.isEmpty()) {
            this.mode = var3;
            this.teamName = var1.getName();
            this.playerList.addAll(var2);
        } else {
            throw new IllegalArgumentException("Players cannot be null/empty");
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.teamName = var1.readString(16);
        this.mode = var1.readByte();
        if (this.mode == 0 || this.mode == 2) {
            this.displayName = var1.readString(32);
            this.playerPrefix = var1.readString(16);
            this.nameTagVisibilityRule = var1.readString(16);
            this.flags = var1.readByte();
            this.visibilityRule = var1.readString(32);
            this.teamFormatting = var1.readByte();
        }

        if (this.mode == 0 || this.mode == 3 || this.mode == 4) {
            int var2 = var1.readVarInt();

            for (int var3 = 0; var3 < var2; var3++) {
                this.playerList.add(var1.readString(40));
            }
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.teamName);
        var1.writeByte(this.mode);
        if (this.mode == 0 || this.mode == 2) {
            var1.writeString(this.displayName);
            var1.writeString(this.playerPrefix);
            var1.writeString(this.nameTagVisibilityRule);
            var1.writeByte(this.flags);
            var1.writeString(this.visibilityRule);
            var1.writeByte(this.teamFormatting);
        }

        if (this.mode == 0 || this.mode == 3 || this.mode == 4) {
            var1.writeVarInt(this.playerList.size());

            for (String var3 : this.playerList) {
                var1.writeString(var3);
            }
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onTeam(this);
    }

    @Environment(EnvType.CLIENT)
    public String getTeamName() {
        return this.teamName;
    }

    @Environment(EnvType.CLIENT)
    public String getDisplayName() {
        return this.displayName;
    }

    @Environment(EnvType.CLIENT)
    public String getPlayerPrefix() {
        return this.playerPrefix;
    }

    @Environment(EnvType.CLIENT)
    public String getNameTagVisibilityRule() {
        return this.nameTagVisibilityRule;
    }

    @Environment(EnvType.CLIENT)
    public Collection getPlayerList() {
        return this.playerList;
    }

    @Environment(EnvType.CLIENT)
    public int getMode() {
        return this.mode;
    }

    @Environment(EnvType.CLIENT)
    public int getFlags() {
        return this.flags;
    }

    @Environment(EnvType.CLIENT)
    public int getFormatting() {
        return this.teamFormatting;
    }

    @Environment(EnvType.CLIENT)
    public String getVisibilityRule() {
        return this.visibilityRule;
    }
}

