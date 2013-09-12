package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.storage.exception.SessionLockException;

public class SaveAllCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "save-all";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 4;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.save.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        MinecraftServer var3 = MinecraftServer.getInstance();
        var1.sendMessage(new TranslatableText("commands.save.start"));
        if (var3.getPlayerManager() != null) {
            var3.getPlayerManager().saveAll();
        }

        try {
            for (int var4 = 0; var4 < var3.worlds.length; var4++) {
                if (var3.worlds[var4] != null) {
                    ServerWorld var5 = var3.worlds[var4];
                    boolean var6 = var5.savingDisabled;
                    var5.savingDisabled = false;
                    var5.save(true, null);
                    var5.savingDisabled = var6;
                }
            }

            if (var2.length > 0 && "flush".equals(var2[0])) {
                var1.sendMessage(new TranslatableText("commands.save.flushStart"));

                for (int var8 = 0; var8 < var3.worlds.length; var8++) {
                    if (var3.worlds[var8] != null) {
                        ServerWorld var9 = var3.worlds[var8];
                        boolean var10 = var9.savingDisabled;
                        var9.savingDisabled = false;
                        var9.flushChunks();
                        var9.savingDisabled = var10;
                    }
                }

                var1.sendMessage(new TranslatableText("commands.save.flushEnd"));
            }
        } catch (SessionLockException var7) {
            sendSuccess(var1, "commands.save.failed", var7.getMessage());
            return;
        }

        sendSuccess(var1, "commands.save.success");
    }
}

