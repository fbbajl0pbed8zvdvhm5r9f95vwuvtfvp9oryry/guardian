package net.minecraft.server.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class MessageCommand extends AbstractCommand {
    @Override
    public boolean isAccessible(CommandSource var1) {
        return (!MinecraftServer.getServer().isSinglePlayer() || MinecraftServer.getServer().getCurrentPlayerCount() > 1) && super.isAccessible(var1);
    }

    @Override
    public List getAliases() {
        return Arrays.asList("w", "msg");
    }

    @Override
    public String getCommandName() {
        return "tell";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.message.usage");
        }

        ServerPlayerEntity var3 = MinecraftServer.getServer().getPlayerManager().getPlayer(var2[0]);
        if (var3 == null) {
            throw new PlayerNotFoundException();
        }

        if (var3 == var1) {
            throw new PlayerNotFoundException("commands.message.sameTarget");
        }

        String var4 = method_2892(var2, 1);
        var3.method_3331("§7§o" + var3.translate("commands.message.display.incoming", var1.getUsername(), var4));
        var1.method_3331("§7§o" + var1.translate("commands.message.display.outgoing", var3.getUsername(), var4));
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
    }
}

