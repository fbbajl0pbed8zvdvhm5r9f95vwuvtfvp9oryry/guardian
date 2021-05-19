package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;

public class ListPlayersCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("list").executes((commandContext) -> {
            return listPlayers((CommandSourceStack)commandContext.getSource());
        })).then(Commands.literal("uuids").executes((commandContext) -> {
            return listPlayersWithUuids((CommandSourceStack)commandContext.getSource());
        })));
    }

    private static int listPlayers(CommandSourceStack commandSourceStack) {
        return format(commandSourceStack, Player::getDisplayName);
    }

    private static int listPlayersWithUuids(CommandSourceStack commandSourceStack) {
        return format(commandSourceStack, (serverPlayer) -> {
            return new TranslatableComponent("commands.list.nameAndId", new Object[]{serverPlayer.getName(), serverPlayer.getGameProfile().getId()});
        });
    }

    private static int format(CommandSourceStack commandSourceStack, Function<ServerPlayer, Component> function) {
        PlayerList playerList = commandSourceStack.getServer().getPlayerList();
        List<ServerPlayer> list = playerList.getPlayers();
        Component component = ComponentUtils.formatList(list, (Function)function);
        commandSourceStack.sendSuccess(new TranslatableComponent("commands.list.players", new Object[]{list.size(), playerList.getMaxPlayers(), component}), false);
        return list.size();
    }
}

