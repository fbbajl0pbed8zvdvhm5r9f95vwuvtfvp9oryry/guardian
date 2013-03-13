package net.minecraft.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.scoreboard.Team;

public class class_1539 extends Packet {
    public String teamName = "";
    public String displayName = "";
    public String prefix = "";
    public String suffix = "";
    public Collection playerNames = new ArrayList();
    public int operation = 0;
    public int friendlyFlagsBitwise;

    public class_1539() {
    }

    public class_1539(Team var1, int var2) {
        this.teamName = var1.method_4854();
        this.operation = var2;
        if (var2 == 0 || var2 == 2) {
            this.displayName = var1.getDisplayName();
            this.prefix = var1.getPrefix();
            this.suffix = var1.getSuffix();
            this.friendlyFlagsBitwise = var1.getFriendlyFlagsBitwise();
        }

        if (var2 == 0) {
            this.playerNames.addAll(var1.getPlayerList());
        }
    }

    public class_1539(Team var1, Collection var2, int var3) {
        if (var3 != 3 && var3 != 4) {
            throw new IllegalArgumentException("Method must be join or leave for player constructor");
        }

        if (var2 != null && !var2.isEmpty()) {
            this.operation = var3;
            this.teamName = var1.method_4854();
            this.playerNames.addAll(var2);
        } else {
            throw new IllegalArgumentException("Players cannot be null/empty");
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.teamName = getString(var1, 16);
        this.operation = var1.readByte();
        if (this.operation == 0 || this.operation == 2) {
            this.displayName = getString(var1, 32);
            this.prefix = getString(var1, 16);
            this.suffix = getString(var1, 16);
            this.friendlyFlagsBitwise = var1.readByte();
        }

        if (this.operation == 0 || this.operation == 3 || this.operation == 4) {
            short var2 = var1.readShort();

            for (int var3 = 0; var3 < var2; var3++) {
                this.playerNames.add(getString(var1, 16));
            }
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.teamName, var1);
        var1.writeByte(this.operation);
        if (this.operation == 0 || this.operation == 2) {
            putString(this.displayName, var1);
            putString(this.prefix, var1);
            putString(this.suffix, var1);
            var1.writeByte(this.friendlyFlagsBitwise);
        }

        if (this.operation == 0 || this.operation == 3 || this.operation == 4) {
            var1.writeShort(this.playerNames.size());

            for (String var3 : this.playerNames) {
                putString(var3, var1);
            }
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onTeam(this);
    }

    @Override
    public int getSize() {
        return 3 + this.teamName.length();
    }
}

