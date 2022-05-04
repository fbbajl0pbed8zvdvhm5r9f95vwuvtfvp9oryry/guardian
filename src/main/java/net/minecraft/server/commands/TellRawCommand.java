package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerPlayer;

public class TellRawCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("tellraw").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("targets", EntityArgument.players()).then(Commands.argument("message", ComponentArgument.textComponent()).executes((commandContext) -> {
            int i = 0;

            for(Iterator var2 = EntityArgument.getPlayers(commandContext, "targets").iterator(); var2.hasNext(); ++i) {
                ServerPlayer serverPlayer = (ServerPlayer)var2.next();
                serverPlayer.sendSystemMessage(ComponentUtils.updateForEntity((CommandSourceStack)commandContext.getSource(), (Component)ComponentArgument.getComponent(commandContext, "message"), serverPlayer, 0), ChatType.TELLRAW_COMMAND);
            }

            return i;
        }))));
    }
}

