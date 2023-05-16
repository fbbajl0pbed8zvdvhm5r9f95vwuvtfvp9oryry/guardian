package net.minecraft.server.commands;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.world.entity.player.Player;

public class WardenSpawnTrackerCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("warden_spawn_tracker").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.literal("clear").executes((commandContext) -> {
            return resetTracker((CommandSourceStack)commandContext.getSource(), ImmutableList.of(((CommandSourceStack)commandContext.getSource()).getPlayerOrException()));
        }))).then(Commands.literal("set").then(Commands.argument("warning_level", IntegerArgumentType.integer(0, 4)).executes((commandContext) -> {
            return setWarningLevel((CommandSourceStack)commandContext.getSource(), ImmutableList.of(((CommandSourceStack)commandContext.getSource()).getPlayerOrException()), IntegerArgumentType.getInteger(commandContext, "warning_level"));
        }))));
    }

    private static int setWarningLevel(CommandSourceStack commandSourceStack, Collection<? extends Player> collection, int i) {
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            Player player = (Player)var3.next();
            player.getWardenSpawnTracker().ifPresent((wardenSpawnTracker) -> {
                wardenSpawnTracker.setWarningLevel(i);
            });
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.warden_spawn_tracker.set.success.single", ((Player)collection.iterator().next()).getDisplayName());
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.warden_spawn_tracker.set.success.multiple", collection.size());
            }, true);
        }

        return collection.size();
    }

    private static int resetTracker(CommandSourceStack commandSourceStack, Collection<? extends Player> collection) {
        Iterator var2 = collection.iterator();

        while(var2.hasNext()) {
            Player player = (Player)var2.next();
            player.getWardenSpawnTracker().ifPresent(WardenSpawnTracker::reset);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.warden_spawn_tracker.clear.success.single", ((Player)collection.iterator().next()).getDisplayName());
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.warden_spawn_tracker.clear.success.multiple", collection.size());
            }, true);
        }

        return collection.size();
    }
}

