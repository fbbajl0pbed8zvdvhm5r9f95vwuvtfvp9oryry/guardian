package net.minecraft.server.dedicated.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class KickCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "kick";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.kick.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length > 0 && strings[0].length() > 1) {
            ServerPlayerEntity serverPlayerEntity = minecraftServer.getPlayerManager().get(strings[0]);
            if (serverPlayerEntity == null) {
                throw new PlayerNotFoundException("commands.generic.player.notFound", strings[0]);
            }

            if (strings.length >= 2) {
                Text text = parseText(commandSource, strings, 1);
                serverPlayerEntity.networkHandler.sendDisconnect(text);
                sendSuccess(commandSource, this, "commands.kick.success.reason", serverPlayerEntity.getName(), text.getString());
            } else {
                serverPlayerEntity.networkHandler.sendDisconnect(new TranslatableText("multiplayer.disconnect.kicked"));
                sendSuccess(commandSource, this, "commands.kick.success", serverPlayerEntity.getName());
            }
        } else {
            throw new IncorrectUsageException("commands.kick.usage");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length >= 1 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
    }
}

