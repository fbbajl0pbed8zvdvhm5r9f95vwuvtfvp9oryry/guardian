package net.minecraft.server.dedicated.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.storage.exception.SessionLockException;

public class SaveAllCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "save-all";
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.save.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        commandSource.sendMessage(new TranslatableText("commands.save.start"));
        if (minecraftServer.getPlayerManager() != null) {
            minecraftServer.getPlayerManager().saveAll();
        }

        try {
            for (int i = 0; i < minecraftServer.worlds.length; i++) {
                if (minecraftServer.worlds[i] != null) {
                    ServerWorld serverWorld = minecraftServer.worlds[i];
                    boolean bl = serverWorld.savingDisabled;
                    serverWorld.savingDisabled = false;
                    serverWorld.save(true, null);
                    serverWorld.savingDisabled = bl;
                }
            }

            if (strings.length > 0 && "flush".equals(strings[0])) {
                commandSource.sendMessage(new TranslatableText("commands.save.flushStart"));

                for (int j = 0; j < minecraftServer.worlds.length; j++) {
                    if (minecraftServer.worlds[j] != null) {
                        ServerWorld serverWorld2 = minecraftServer.worlds[j];
                        boolean bl2 = serverWorld2.savingDisabled;
                        serverWorld2.savingDisabled = false;
                        serverWorld2.flushChunks();
                        serverWorld2.savingDisabled = bl2;
                    }
                }

                commandSource.sendMessage(new TranslatableText("commands.save.flushEnd"));
            }
        } catch (SessionLockException sessionLockException) {
            sendSuccess(commandSource, this, "commands.save.failed", sessionLockException.getMessage());
            return;
        }

        sendSuccess(commandSource, this, "commands.save.success");
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, "flush") : Collections.emptyList();
    }
}

