package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.TextArgument;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TextUtils;

public class TellRawCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("tellraw")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("targets", EntityArgument.players())
                        .then(
                            CommandManager.argument("message", TextArgument.text())
                                .executes(
                                    commandContext -> {
                                        int i = 0;

                                        for (ServerPlayerEntity serverPlayerEntity : EntityArgument.getPlayers(commandContext, "targets")) {
                                            serverPlayerEntity.sendMessage(
                                                TextUtils.updateForEntity(
                                                    commandContext.getSource(), TextArgument.getText(commandContext, "message"), serverPlayerEntity
                                                )
                                            );
                                            i++;
                                        }

                                        return i;
                                    }
                                )
                        )
                )
        );
    }
}

