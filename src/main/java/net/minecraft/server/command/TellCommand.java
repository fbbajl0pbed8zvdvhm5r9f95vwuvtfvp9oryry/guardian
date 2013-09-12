package net.minecraft.server.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class TellCommand extends AbstractCommand {
    @Override
    public List getAliases() {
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
    public String getUsage(CommandSource var1) {
        return "commands.message.usage";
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

        Text var4 = parseText(var1, var2, 1, !(var1 instanceof PlayerEntity));
        TranslatableText var5 = new TranslatableText("commands.message.display.incoming", var1.getDisplayName(), var4.copy());
        TranslatableText var6 = new TranslatableText("commands.message.display.outgoing", var3.getDisplayName(), var4.copy());
        var5.getStyle().setColor(Formatting.GRAY).setItalic(true);
        var6.getStyle().setColor(Formatting.GRAY).setItalic(true);
        var3.sendMessage(var5);
        var1.sendMessage(var6);
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

