package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.IpBanList;
import net.minecraft.server.players.IpBanListEntry;

public class BanIpCommands {
    public static final Pattern IP_ADDRESS_PATTERN = Pattern.compile(
        "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$"
    );
    private static final SimpleCommandExceptionType ERROR_INVALID_IP = new SimpleCommandExceptionType(new TranslatableComponent("commands.banip.invalid"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_BANNED = new SimpleCommandExceptionType(new TranslatableComponent("commands.banip.failed"));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("ban-ip")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(3))
                .then(
                    Commands.argument("target", StringArgumentType.word())
                        .executes(commandContext -> banIpOrName(commandContext.getSource(), StringArgumentType.getString(commandContext, "target"), null))
                        .then(
                            Commands.argument("reason", MessageArgument.message())
                                .executes(
                                    commandContext -> banIpOrName(
                                        commandContext.getSource(),
                                        StringArgumentType.getString(commandContext, "target"),
                                        MessageArgument.getMessage(commandContext, "reason")
                                    )
                                )
                        )
                )
        );
    }

    private static int banIpOrName(CommandSourceStack source, String username, @Nullable Component reason) throws CommandSyntaxException {
        Matcher matcher = IP_ADDRESS_PATTERN.matcher(username);
        if (matcher.matches()) {
            return banIp(source, username, reason);
        } else {
            ServerPlayer serverPlayer = source.getServer().getPlayerList().getPlayerByName(username);
            if (serverPlayer != null) {
                return banIp(source, serverPlayer.getIpAddress(), reason);
            } else {
                throw ERROR_INVALID_IP.create();
            }
        }
    }

    private static int banIp(CommandSourceStack source, String ip, @Nullable Component reason) throws CommandSyntaxException {
        IpBanList ipBanList = source.getServer().getPlayerList().getIpBans();
        if (ipBanList.isBanned(ip)) {
            throw ERROR_ALREADY_BANNED.create();
        }

        List<ServerPlayer> list = source.getServer().getPlayerList().getPlayersWithAddress(ip);
        IpBanListEntry ipBanListEntry = new IpBanListEntry(ip, null, source.getTextName(), null, reason == null ? null : reason.getString());
        ipBanList.add(ipBanListEntry);
        source.sendSuccess(new TranslatableComponent("commands.banip.success", ip, ipBanListEntry.getReason()), true);
        if (!list.isEmpty()) {
            source.sendSuccess(new TranslatableComponent("commands.banip.info", list.size(), EntitySelector.joinNames(list)), true);
        }

        for (ServerPlayer serverPlayer : list) {
            serverPlayer.connection.disconnect(new TranslatableComponent("multiplayer.disconnect.ip_banned"));
        }

        return list.size();
    }
}

