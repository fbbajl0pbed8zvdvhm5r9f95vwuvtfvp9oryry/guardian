package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class SaveAllCommand {
    private static final SimpleCommandExceptionType COULD_NOT_SAVE_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("commands.save.failed"));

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
        minecraftServer.getPlayerManager().saveAll();
        boolean bl2 = minecraftServer.saveWorlds(true, bl, true);
        if (!bl2) {
            throw COULD_NOT_SAVE_EXCEPTION.create();
        }

        commandSourceStack.sendSuccess(new TranslatableText("commands.save.success"), true);
        return 1;
    }
}

