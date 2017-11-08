package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.storage.exception.SessionLockException;

public class SaveAllCommand {
    private static final SimpleCommandExceptionType COULD_NOT_SAVE_EXCEPTION = new SimpleCommandExceptionType(
        "commands.save.failed", "Unable to save the game (is there enough disk space?)"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("save-all")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(4))
                .executes(commandContext -> save(commandContext.getSource(), false))
                .then(CommandManager.literal("flush").executes(commandContext -> save(commandContext.getSource(), true)))
        );
    }

    private static int save(CommandSourceStack commandSourceStack, boolean bl) throws CommandSyntaxException {
        commandSourceStack.sendSuccess(new TranslatableText("commands.save.saving"), false);
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        boolean bl2 = false;
        minecraftServer.getPlayerManager().saveAll();

        for (ServerWorld serverWorld : minecraftServer.worlds) {
            if (serverWorld != null && save(serverWorld, bl)) {
                bl2 = true;
            }
        }

        if (!bl2) {
            throw COULD_NOT_SAVE_EXCEPTION.create();
        }

        commandSourceStack.sendSuccess(new TranslatableText("commands.save.success"), true);
        return 1;
    }

    private static boolean save(ServerWorld serverWorld, boolean bl) {
        boolean bl2 = serverWorld.savingDisabled;
        serverWorld.savingDisabled = false;

        try {
            serverWorld.save(true, null);
            if (bl) {
                serverWorld.flushChunks();
            }
        } catch (SessionLockException sessionLockException) {
            return false;
        } finally {
            serverWorld.savingDisabled = bl2;
        }

        return true;
    }
}

