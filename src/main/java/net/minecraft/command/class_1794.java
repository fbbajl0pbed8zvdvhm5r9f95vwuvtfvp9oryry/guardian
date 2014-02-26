package net.minecraft.command;

import net.minecraft.class_1970;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.text.LiteralText;

public class class_1794 extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "netstat";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.players.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var1 instanceof PlayerEntity) {
            var1.sendMessage(new LiteralText("Command is not available for players"));
        } else {
            if (var2.length <= 0 || var2[0].length() <= 1) {
                String var8 = "reads: " + ClientConnection.field_8425.method_7428();
                var8 = var8 + ", writes: " + ClientConnection.field_8425.method_7431();
                var1.sendMessage(new LiteralText(var8));
            } else if ("hottest-read".equals(var2[0])) {
                var1.sendMessage(new LiteralText(ClientConnection.field_8425.method_7436().toString()));
            } else if ("hottest-write".equals(var2[0])) {
                var1.sendMessage(new LiteralText(ClientConnection.field_8425.method_7438().toString()));
            } else if ("most-read".equals(var2[0])) {
                var1.sendMessage(new LiteralText(ClientConnection.field_8425.method_7437().toString()));
            } else if ("most-write".equals(var2[0])) {
                var1.sendMessage(new LiteralText(ClientConnection.field_8425.method_7439().toString()));
            } else if ("packet-read".equals(var2[0])) {
                if (var2.length > 1 && var2[1].length() > 0) {
                    try {
                        int var3 = Integer.parseInt(var2[1].trim());
                        class_1970 var4 = ClientConnection.field_8425.method_7429(var3);
                        this.method_6653(var1, var3, var4);
                    } catch (Exception var6) {
                        var1.sendMessage(new LiteralText("Packet " + var2[1] + " not found!"));
                    }
                } else {
                    var1.sendMessage(new LiteralText("Packet id is missing"));
                }
            } else if ("packet-write".equals(var2[0])) {
                if (var2.length > 1 && var2[1].length() > 0) {
                    try {
                        int var7 = Integer.parseInt(var2[1].trim());
                        class_1970 var10 = ClientConnection.field_8425.method_7432(var7);
                        this.method_6653(var1, var7, var10);
                    } catch (Exception var5) {
                        var1.sendMessage(new LiteralText("Packet " + var2[1] + " not found!"));
                    }
                } else {
                    var1.sendMessage(new LiteralText("Packet id is missing"));
                }
            } else if ("read-count".equals(var2[0])) {
                var1.sendMessage(new LiteralText("total-read-count" + String.valueOf(ClientConnection.field_8425.method_7434())));
            } else if ("write-count".equals(var2[0])) {
                var1.sendMessage(new LiteralText("total-write-count" + String.valueOf(ClientConnection.field_8425.method_7435())));
            } else {
                var1.sendMessage(new LiteralText("Unrecognized: " + var2[0]));
            }
        }
    }

    private void method_6653(CommandSource var1, int var2, class_1970 var3) {
        if (var3 != null) {
            var1.sendMessage(new LiteralText(var3.toString()));
        } else {
            var1.sendMessage(new LiteralText("Packet " + var2 + " not found!"));
        }
    }
}

