package net.minecraft.server.dedicated.command;

import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.server.IpBanEntry;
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

public class BanIpCommand extends AbstractCommand {
    public static final Pattern REGEX_PATTERN = Pattern.compile(
        "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$"
    );

    @Override
    public String getName() {
        return "ban-ip";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public boolean canUse(MinecraftServer minecraftServer, CommandSource commandSource) {
        return minecraftServer.getPlayerManager().getIpBans().isEnabled() && super.canUse(minecraftServer, commandSource);
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.banip.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length >= 1 && strings[0].length() > 1) {
            Text text = strings.length >= 2 ? parseText(commandSource, strings, 1) : null;
            Matcher matcher = REGEX_PATTERN.matcher(strings[0]);
            if (matcher.matches()) {
                this.banIp(minecraftServer, commandSource, strings[0], text == null ? null : text.getString());
            } else {
                ServerPlayerEntity serverPlayerEntity = minecraftServer.getPlayerManager().get(strings[0]);
                if (serverPlayerEntity == null) {
                    throw new PlayerNotFoundException("commands.banip.invalid");
                }

                this.banIp(minecraftServer, commandSource, serverPlayerEntity.getIp(), text == null ? null : text.getString());
            }
        } else {
            throw new IncorrectUsageException("commands.banip.usage");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
    }

    protected void banIp(MinecraftServer minecraftServer, CommandSource commandSource, String string, @Nullable String string2) {
        IpBanEntry ipBanEntry = new IpBanEntry(string, null, commandSource.getName(), null, string2);
        minecraftServer.getPlayerManager().getIpBans().add(ipBanEntry);
        List<ServerPlayerEntity> list = minecraftServer.getPlayerManager().getAtIp(string);
        String[] strings = new String[list.size()];
        int i = 0;

        for (ServerPlayerEntity serverPlayerEntity : list) {
            serverPlayerEntity.networkHandler.sendDisconnect(new TranslatableText("multiplayer.disconnect.ip_banned"));
            strings[i++] = serverPlayerEntity.getName();
        }

        if (list.isEmpty()) {
            sendSuccess(commandSource, this, "commands.banip.success", string);
        } else {
            sendSuccess(commandSource, this, "commands.banip.success.players", string, listArgs(strings));
        }
    }
}

