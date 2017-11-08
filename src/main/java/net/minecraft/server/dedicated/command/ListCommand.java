package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import java.util.List;
import net.minecraft.command.argument.EntitySelector;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;

public class ListCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(CommandManager.literal("list").executes(commandContext -> listPlayers(commandContext.getSource())));
    }

    private static int listPlayers(CommandSourceStack commandSourceStack) {
        PlayerManager playerManager = commandSourceStack.getServer().getPlayerManager();
        List<ServerPlayerEntity> list = playerManager.getAll();
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.list.players", list.size(), playerManager.getMaxCount(), EntitySelector.joinNames(list)), false
        );
        return list.size();
    }
}

