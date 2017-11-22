package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.regex.Matcher;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.server.IpBans;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class PardonIpCommand {
    private static final SimpleCommandExceptionType INVALID_IP_EXCEPTION = new SimpleCommandExceptionType("commands.pardonip.failed", "Invalid IP address");
    private static final SimpleCommandExceptionType IP_IS_NOT_BANNED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.pardonip.failed", "Nothing changed, that ip isn't banned"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("pardon-ip")
                .requires(
                    commandSourceStack -> commandSourceStack.getServer().getPlayerManager().getIpBans().isEnabled() && commandSourceStack.hasPermissions(3)
                )
                .then(
                    CommandManager.argument("target", StringArgumentType.word())
                        .suggests(
                            (commandContext, suggestionsBuilder) -> SuggestionProvider.suggestMatching(
                                commandContext.getSource().getServer().getPlayerManager().getIpBans().getNames(), suggestionsBuilder
                            )
                        )
                        .executes(commandContext -> pardon(commandContext.getSource(), StringArgumentType.getString(commandContext, "target")))
                )
        );
    }

    private static int pardon(CommandSourceStack commandSourceStack, String string) throws CommandSyntaxException {
        Matcher matcher = BanIpCommand.REGEX_PATTERN.matcher(string);
        if (!matcher.matches()) {
            throw INVALID_IP_EXCEPTION.create();
        }

        IpBans ipBans = commandSourceStack.getServer().getPlayerManager().getIpBans();
        if (!ipBans.isBanned(string)) {
            throw IP_IS_NOT_BANNED_EXCEPTION.create();
        }

        ipBans.remove(string);
        commandSourceStack.sendSuccess(new TranslatableText("commands.pardonip.success", string), true);
        return 1;
    }
}

