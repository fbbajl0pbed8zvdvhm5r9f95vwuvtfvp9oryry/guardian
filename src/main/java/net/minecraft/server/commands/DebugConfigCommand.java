package net.minecraft.server.commands;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

public class DebugConfigCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("debugconfig").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(3);
        })).then(Commands.literal("config").then(Commands.argument("target", EntityArgument.player()).executes((commandContext) -> {
            return config((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayer(commandContext, "target"));
        })))).then(Commands.literal("unconfig").then(Commands.argument("target", UuidArgument.uuid()).suggests((commandContext, suggestionsBuilder) -> {
            return SharedSuggestionProvider.suggest(getUuidsInConfig(((CommandSourceStack)commandContext.getSource()).getServer()), suggestionsBuilder);
        }).executes((commandContext) -> {
            return unconfig((CommandSourceStack)commandContext.getSource(), UuidArgument.getUuid(commandContext, "target"));
        }))));
    }

    private static Iterable<String> getUuidsInConfig(MinecraftServer minecraftServer) {
        Set<String> set = new HashSet();
        Iterator var2 = minecraftServer.getConnection().getConnections().iterator();

        while(var2.hasNext()) {
            Connection connection = (Connection)var2.next();
            PacketListener var5 = connection.getPacketListener();
            if (var5 instanceof ServerConfigurationPacketListenerImpl serverConfigurationPacketListenerImpl) {
                set.add(serverConfigurationPacketListenerImpl.getOwner().getId().toString());
            }
        }

        return set;
    }

    private static int config(CommandSourceStack commandSourceStack, ServerPlayer serverPlayer) {
        GameProfile gameProfile = serverPlayer.getGameProfile();
        serverPlayer.connection.switchToConfig();
        commandSourceStack.sendSuccess(() -> {
            String var10000 = gameProfile.getName();
            return Component.literal("Switched player " + var10000 + "(" + gameProfile.getId() + ") to config mode");
        }, false);
        return 1;
    }

    private static int unconfig(CommandSourceStack commandSourceStack, UUID uUID) {
        Iterator var2 = commandSourceStack.getServer().getConnection().getConnections().iterator();

        while(var2.hasNext()) {
            Connection connection = (Connection)var2.next();
            PacketListener var5 = connection.getPacketListener();
            if (var5 instanceof ServerConfigurationPacketListenerImpl serverConfigurationPacketListenerImpl) {
                if (serverConfigurationPacketListenerImpl.getOwner().getId().equals(uUID)) {
                    serverConfigurationPacketListenerImpl.returnToWorld();
                }
            }
        }

        commandSourceStack.sendFailure(Component.literal("Can't find player to unconfig"));
        return 0;
    }
}

