package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class SpawnPointCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("spawnpoint")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .executes(
                    commandContext -> setSpawnPoint(
                        commandContext.getSource(),
                        Collections.singleton(commandContext.getSource().getPlayerOrThrow()),
                        new BlockPos(commandContext.getSource().getPos())
                    )
                )
                .then(
                    CommandManager.argument("targets", EntityArgument.players())
                        .executes(
                            commandContext -> setSpawnPoint(
                                commandContext.getSource(),
                                EntityArgument.getPlayers(commandContext, "targets"),
                                new BlockPos(commandContext.getSource().getPos())
                            )
                        )
                        .then(
                            CommandManager.argument("pos", BlockPosArgument.blockPos())
                                .executes(
                                    commandContext -> setSpawnPoint(
                                        commandContext.getSource(),
                                        EntityArgument.getPlayers(commandContext, "targets"),
                                        BlockPosArgument.getBlockPos(commandContext, "pos")
                                    )
                                )
                        )
                )
        );
    }

    private static int setSpawnPoint(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection, BlockPos blockPos) {
        for (ServerPlayerEntity serverPlayerEntity : collection) {
            serverPlayerEntity.setSpawnPoint(blockPos, true);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.spawnpoint.success.single", blockPos.getX(), blockPos.getY(), blockPos.getZ(), collection.iterator().next().getDisplayName()
                ),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.spawnpoint.success.multiple", blockPos.getX(), blockPos.getY(), blockPos.getZ(), collection.size()), true
            );
        }

        return collection.size();
    }
}

