package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.command.argument.EntitySelector;
import net.minecraft.command.argument.MessageArgument;
import net.minecraft.server.IpBanEntry;
import net.minecraft.server.IpBans;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class BanIpCommand {
    public static final Pattern REGEX_PATTERN = Pattern.compile(
        "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$"
    );
    private static final SimpleCommandExceptionType INVALID_IP_EXCEPTION = new SimpleCommandExceptionType(
        "commands.banip.invalid", "Invalid IP address or unknown player"
    );
    private static final SimpleCommandExceptionType COULD_NOT_BAN_IP_EXCEPTION = new SimpleCommandExceptionType(
        "commands.banip.failed", "Nothing changed, that IP is already banned"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("ban-ip")
                .requires(
                    commandSourceStack -> commandSourceStack.getServer().getPlayerManager().getIpBans().isEnabled() && commandSourceStack.hasPermissions(3)
                )
                .then(
                    CommandManager.argument("target", StringArgumentType.word())
                        .executes(commandContext -> banIpOrName(commandContext.getSource(), StringArgumentType.getString(commandContext, "target"), null))
                        .then(
                            CommandManager.argument("reason", MessageArgument.message())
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

    private static int banIpOrName(CommandSourceStack commandSourceStack, String string, @Nullable Text text) throws CommandSyntaxException {
        Matcher matcher = REGEX_PATTERN.matcher(string);
        if (matcher.matches()) {
            return banIp(commandSourceStack, string, text);
        } else {
            ServerPlayerEntity serverPlayerEntity = commandSourceStack.getServer().getPlayerManager().get(string);
            if (serverPlayerEntity != null) {
                return banIp(commandSourceStack, serverPlayerEntity.getIp(), text);
            } else {
                throw INVALID_IP_EXCEPTION.create();
            }
        }
    }

    private static int banIp(CommandSourceStack commandSourceStack, String string, @Nullable Text text) throws CommandSyntaxException {
        IpBans ipBans = commandSourceStack.getServer().getPlayerManager().getIpBans();
        if (ipBans.isBanned(string)) {
            throw COULD_NOT_BAN_IP_EXCEPTION.create();
        }

        List<ServerPlayerEntity> list = commandSourceStack.getServer().getPlayerManager().getAtIp(string);
        IpBanEntry ipBanEntry = new IpBanEntry(string, null, commandSourceStack.getName(), null, text == null ? null : text.getString());
        ipBans.add(ipBanEntry);
        commandSourceStack.sendSuccess(new TranslatableText("commands.banip.success", string, ipBanEntry.getReason()), true);
        if (!list.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.banip.info", list.size(), EntitySelector.joinNames(list)), true);
        }

        for (ServerPlayerEntity serverPlayerEntity : list) {
            serverPlayerEntity.networkHandler.sendDisconnect(new TranslatableText("multiplayer.disconnect.ip_banned"));
        }

        return list.size();
    }
}

