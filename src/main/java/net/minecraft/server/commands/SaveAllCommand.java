package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.MinecraftServer;

public class SaveAllCommand {
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(new TranslatableComponent("commands.save.failed"));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("save-all")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(4))
                .executes(commandContext -> saveAll(commandContext.getSource(), false))
                .then(Commands.literal("flush").executes(commandContext -> saveAll(commandContext.getSource(), true)))
        );
    }

    private static int saveAll(CommandSourceStack source, boolean flush) throws CommandSyntaxException {
        source.sendSuccess(new TranslatableComponent("commands.save.saving"), false);
        MinecraftServer minecraftServer = source.getServer();
        minecraftServer.getPlayerList().saveAll();
        boolean bl = minecraftServer.saveAllChunks(true, flush, true);
        if (!bl) {
            throw ERROR_FAILED.create();
        }

        source.sendSuccess(new TranslatableComponent("commands.save.success"), true);
        return 1;
    }
}

