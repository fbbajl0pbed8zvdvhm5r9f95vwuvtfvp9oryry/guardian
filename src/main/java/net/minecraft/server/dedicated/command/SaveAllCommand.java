package net.minecraft.server.dedicated.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ChatMessage;
import net.minecraft.world.level.storage.WorldSaveException;

public class SaveAllCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "save-all";
    }

    @Override
    public int getPermissionLevel() {
        return 4;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.save.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        MinecraftServer var3 = MinecraftServer.getServer();
        var1.method_5505(ChatMessage.createTranslateMessage("commands.save.start"));
        if (var3.getPlayerManager() != null) {
            var3.getPlayerManager().saveAllPlayerData();
        }

        try {
            for (int var4 = 0; var4 < var3.worlds.length; var4++) {
                if (var3.worlds[var4] != null) {
                    ServerWorld var5 = var3.worlds[var4];
                    boolean var6 = var5.savingDisabled;
                    var5.savingDisabled = false;
                    var5.method_2138(true, null);
                    var5.savingDisabled = var6;
                }
            }

            if (var2.length > 0 && "flush".equals(var2[0])) {
                var1.method_5505(ChatMessage.createTranslateMessage("commands.save.flushStart"));

                for (int var8 = 0; var8 < var3.worlds.length; var8++) {
                    if (var3.worlds[var8] != null) {
                        ServerWorld var9 = var3.worlds[var8];
                        boolean var10 = var9.savingDisabled;
                        var9.savingDisabled = false;
                        var9.method_5323();
                        var9.savingDisabled = var10;
                    }
                }

                var1.method_5505(ChatMessage.createTranslateMessage("commands.save.flushEnd"));
            }
        } catch (WorldSaveException var7) {
            method_2890(var1, "commands.save.failed", var7.getMessage());
            return;
        }

        method_2890(var1, "commands.save.success");
    }
}

