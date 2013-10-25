package net.minecraft.server.command;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;

public class MessageCommand extends AbstractCommand {
    @Override
    public List getAliases() {
        return Arrays.asList("w", "msg");
    }

    @Override
    public String getCommandName() {
        return "tell";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.message.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.message.usage");
        }

        ServerPlayerEntity var3 = getPlayer(var1, var2[0]);
        if (var3 == null) {
            throw new PlayerNotFoundException();
        }

        if (var3 == var1) {
            throw new PlayerNotFoundException("commands.message.sameTarget");
        }

        Text var4 = method_8406(var1, var2, 1, !(var1 instanceof PlayerEntity));
        TranslatableText var5 = new TranslatableText("commands.message.display.incoming", var1.getName(), var4.copy());
        TranslatableText var6 = new TranslatableText("commands.message.display.outgoing", var3.getName(), var4.copy());
        var5.getStyle().setFormatting(Formatting.GRAY).setItalic(true);
        var6.getStyle().setFormatting(Formatting.GRAY).setItalic(true);
        var3.sendMessage(var5);
        var1.sendMessage(var6);
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

