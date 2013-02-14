package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.network.PacketHandler;
import net.minecraft.scoreboard.team.Team;

public class TeamPacket extends Packet {
    public String name = "";
    public String displayName = "";
    public String prefix = "";
    public String suffix = "";
    public Collection<String> members = new ArrayList<>();
    public int action = 0;
    public boolean f_55588520 = false;

    public TeamPacket() {
    }

    public TeamPacket(Team var1, int var2) {
        this.name = var1.getName();
        this.action = var2;
        if (var2 == 0 || var2 == 2) {
            this.displayName = var1.getDisplayName();
            this.prefix = var1.getPrefix();
            this.suffix = var1.getSuffix();
            this.f_55588520 = var1.allowFriendlyFire();
        }

        if (var2 == 0) {
            this.members.addAll(var1.getMembers());
        }
    }

    public TeamPacket(Team var1, Collection<String> var2, int var3) {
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
    public void read(DataInputStream var1) {
        this.name = readString(var1, 16);
        this.action = var1.readByte();
        if (this.action == 0 || this.action == 2) {
            this.displayName = readString(var1, 32);
            this.prefix = readString(var1, 16);
            this.suffix = readString(var1, 16);
            this.f_55588520 = var1.readBoolean();
        }

        if (this.action == 0 || this.action == 3 || this.action == 4) {
            short var2 = var1.readShort();

            for (int var3 = 0; var3 < var2; var3++) {
                this.members.add(readString(var1, 16));
            }
        }
    }

    @Override
    public void write(DataOutputStream var1) {
        writeString(this.name, var1);
        var1.writeByte(this.action);
        if (this.action == 0 || this.action == 2) {
            writeString(this.displayName, var1);
            writeString(this.prefix, var1);
            writeString(this.suffix, var1);
            var1.writeBoolean(this.f_55588520);
        }

        if (this.action == 0 || this.action == 3 || this.action == 4) {
            var1.writeShort(this.members.size());

            for (String var3 : this.members) {
                writeString(var3, var1);
            }
        }
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleTeam(this);
    }

    @Override
    public int getSize() {
        return 3 + this.name.length();
    }
}

