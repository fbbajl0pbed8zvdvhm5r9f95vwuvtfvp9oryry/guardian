package net.minecraft.server.dedicated.command;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.IpBanEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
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
    public boolean canUse(CommandSource commandSource) {
        return MinecraftServer.getInstance().getPlayerManager().getIpBans().isEnabled() && super.canUse(commandSource);
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.banip.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length >= 1 && strings[0].length() > 1) {
            Text text = strings.length >= 2 ? parseText(commandSource, strings, 1) : null;
            Matcher matcher = REGEX_PATTERN.matcher(strings[0]);
            if (matcher.matches()) {
                this.banIp(commandSource, strings[0], text == null ? null : text.getString());
            } else {
                ServerPlayerEntity serverPlayerEntity = MinecraftServer.getInstance().getPlayerManager().get(strings[0]);
                if (serverPlayerEntity == null) {
                    throw new PlayerNotFoundException("commands.banip.invalid");
                }

                this.banIp(commandSource, serverPlayerEntity.getIp(), text == null ? null : text.getString());
            }
        } else {
            throw new IncorrectUsageException("commands.banip.usage");
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, MinecraftServer.getInstance().getPlayerNames()) : null;
    }

    protected void banIp(CommandSource commandSource, String string, String string2) {
        IpBanEntry ipBanEntry = new IpBanEntry(string, null, commandSource.getName(), null, string2);
        MinecraftServer.getInstance().getPlayerManager().getIpBans().add(ipBanEntry);
        List<ServerPlayerEntity> list = MinecraftServer.getInstance().getPlayerManager().getAtIp(string);
        String[] strings = new String[list.size()];
        int i = 0;

        for (ServerPlayerEntity serverPlayerEntity : list) {
            serverPlayerEntity.networkHandler.disconnect("You have been IP banned.");
            strings[i++] = serverPlayerEntity.getName();
        }

        if (list.isEmpty()) {
            sendSuccess(commandSource, this, "commands.banip.success", string);
        } else {
            sendSuccess(commandSource, this, "commands.banip.success.players", string, listArgs(strings));
        }
    }
}

