package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.server.MinecraftServer;

public class SayCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "say";
    }

    @Override
    public int getPermissionLevel() {
        return 1;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return var1.translate("commands.say.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 0 && var2[0].length() > 0) {
            String var3 = method_4636(var1, var2, 0, true);
            MinecraftServer.getServer().getPlayerManager().sendToAll(new ChatMessageS2CPacket(String.format("[%s] %s", var1.getUsername(), var3)));
        } else {
            throw new IncorrectUsageException("commands.say.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length >= 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }
}

