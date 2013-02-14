package net.minecraft.server.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;

public class TellCommand extends AbstractCommand {
    @Override
    public List<String> getAliases() {
        return Arrays.asList("w", "msg");
    }

    @Override
    public String getName() {
        return "tell";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.message.usage");
        }

        ServerPlayerEntity var3 = parsePlayer(var1, var2[0]);
        if (var3 == null) {
            throw new PlayerNotFoundException();
        }

        if (var3 == var1) {
            throw new PlayerNotFoundException("commands.message.sameTarget");
        }

        String var4 = parseText(var1, var2, 1, !(var1 instanceof PlayerEntity));
        var3.sendMessage(Formatting.GRAY + "" + Formatting.ITALIC + var3.sendMessage("commands.message.display.incoming", var1.getCommandSourceName(), var4));
        var1.sendMessage(Formatting.GRAY + "" + Formatting.ITALIC + var1.sendMessage("commands.message.display.outgoing", var3.getCommandSourceName(), var4));
    }

    @Override
    public List<String> getSuggestions(CommandSource var1, String[] var2) {
        return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

