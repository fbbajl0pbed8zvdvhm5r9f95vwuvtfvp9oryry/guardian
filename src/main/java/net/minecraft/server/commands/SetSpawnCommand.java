package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;

public class SetSpawnCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("spawnpoint").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).executes((commandContext) -> {
            return setSpawn((CommandSourceStack)commandContext.getSource(), Collections.singleton(((CommandSourceStack)commandContext.getSource()).getPlayerOrException()), new BlockPos(((CommandSourceStack)commandContext.getSource()).getPosition()));
        })).then(((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.players()).executes((commandContext) -> {
            return setSpawn((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), new BlockPos(((CommandSourceStack)commandContext.getSource()).getPosition()));
        })).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes((commandContext) -> {
            return setSpawn((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), BlockPosArgument.getOrLoadBlockPos(commandContext, "pos"));
        }))));
    }

    private static int setSpawn(CommandSourceStack commandSourceStack, Collection<ServerPlayer> collection, BlockPos blockPos) {
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var3.next();
            serverPlayer.setRespawnPosition(blockPos, true, false);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.spawnpoint.success.single", new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ(), ((ServerPlayer)collection.iterator().next()).getDisplayName()}), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.spawnpoint.success.multiple", new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ(), collection.size()}), true);
        }

        return collection.size();
    }
}

