package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class WhitelistCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "whitelist";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.whitelist.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.whitelist.usage");
        }

        if (strings[0].equals("on")) {
            minecraftServer.getPlayerManager().setEnforceWhitelist(true);
            sendSuccess(commandSource, this, "commands.whitelist.enabled");
        } else if (strings[0].equals("off")) {
            minecraftServer.getPlayerManager().setEnforceWhitelist(false);
            sendSuccess(commandSource, this, "commands.whitelist.disabled");
        } else if (strings[0].equals("list")) {
            commandSource.sendMessage(
                new TranslatableText(
                    "commands.whitelist.list",
                    minecraftServer.getPlayerManager().getWhitelistNames().length,
                    minecraftServer.getPlayerManager().getSavedIds().length
                )
            );
            String[] strings2 = minecraftServer.getPlayerManager().getWhitelistNames();
            commandSource.sendMessage(new LiteralText(listArgs(strings2)));
        } else if (strings[0].equals("add")) {
            if (strings.length < 2) {
                throw new IncorrectUsageException("commands.whitelist.add.usage");
            }

            GameProfile gameProfile = minecraftServer.getGameProfileCache().get(strings[1]);
            if (gameProfile == null) {
                throw new CommandException("commands.whitelist.add.failed", strings[1]);
            }

            minecraftServer.getPlayerManager().addToWhitelist(gameProfile);
            sendSuccess(commandSource, this, "commands.whitelist.add.success", strings[1]);
        } else if (strings[0].equals("remove")) {
            if (strings.length < 2) {
                throw new IncorrectUsageException("commands.whitelist.remove.usage");
            }

            GameProfile gameProfile2 = minecraftServer.getPlayerManager().getWhitelist().getProfile(strings[1]);
            if (gameProfile2 == null) {
                throw new CommandException("commands.whitelist.remove.failed", strings[1]);
            }

            minecraftServer.getPlayerManager().removeFromWhitelist(gameProfile2);
            sendSuccess(commandSource, this, "commands.whitelist.remove.success", strings[1]);
        } else if (strings[0].equals("reload")) {
            minecraftServer.getPlayerManager().reloadWhitelist();
            sendSuccess(commandSource, this, "commands.whitelist.reloaded");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "on", "off", "list", "add", "remove", "reload");
        }

        if (strings.length == 2) {
            if (strings[0].equals("remove")) {
                return suggestMatching(strings, minecraftServer.getPlayerManager().getWhitelistNames());
            }

            if (strings[0].equals("add")) {
                return suggestMatching(strings, minecraftServer.getGameProfileCache().getNames());
            }
        }

        return Collections.emptyList();
    }
}

