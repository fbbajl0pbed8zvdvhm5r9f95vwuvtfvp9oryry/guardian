package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerBanEntry;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class BanCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "ban";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.ban.usage";
    }

    @Override
    public boolean canUse(MinecraftServer minecraftServer, CommandSource commandSource) {
        return minecraftServer.getPlayerManager().getBans().isEnabled() && super.canUse(minecraftServer, commandSource);
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length >= 1 && strings[0].length() > 0) {
            GameProfile gameProfile = minecraftServer.getGameProfileCache().get(strings[0]);
            if (gameProfile == null) {
                throw new CommandException("commands.ban.failed", strings[0]);
            }

            String string = null;
            if (strings.length >= 2) {
                string = parseText(commandSource, strings, 1).getString();
            }

            PlayerBanEntry playerBanEntry = new PlayerBanEntry(gameProfile, null, commandSource.getName(), null, string);
            minecraftServer.getPlayerManager().getBans().add(playerBanEntry);
            ServerPlayerEntity serverPlayerEntity = minecraftServer.getPlayerManager().get(strings[0]);
            if (serverPlayerEntity != null) {
                serverPlayerEntity.networkHandler.sendDisconnect(new TranslatableText("multiplayer.disconnect.banned"));
            }

            sendSuccess(commandSource, this, "commands.ban.success", strings[0]);
        } else {
            throw new IncorrectUsageException("commands.ban.usage");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length >= 1 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
    }
}

