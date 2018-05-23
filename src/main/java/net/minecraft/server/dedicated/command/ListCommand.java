package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import java.util.List;
import java.util.function.Function;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class ListCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("list")
                .executes(commandContext -> listPlayers(commandContext.getSource()))
                .then(CommandManager.literal("uuids").executes(commandContext -> listPlayersWithUuid(commandContext.getSource())))
        );
    }

    private static int listPlayers(CommandSourceStack commandSourceStack) {
        return listPlayers(commandSourceStack, PlayerEntity::getDisplayName);
    }

    private static int listPlayersWithUuid(CommandSourceStack commandSourceStack) {
        return listPlayers(commandSourceStack, PlayerEntity::getDisplayNameWithUuid);
    }

    private static int listPlayers(CommandSourceStack commandSourceStack, Function<ServerPlayerEntity, Text> function) {
        PlayerManager playerManager = commandSourceStack.getServer().getPlayerManager();
        List<ServerPlayerEntity> list = playerManager.getAll();
        Text text = TextUtils.join(list, function);
        commandSourceStack.sendSuccess(new TranslatableText("commands.list.players", list.size(), playerManager.getMaxCount(), text), false);
        return list.size();
    }
}

