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
import net.minecraft.text.ChatMessage;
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

        String var4 = method_4636(var1, var2, 1, !(var1 instanceof PlayerEntity));
        var3.method_5505(
            ChatMessage.createTranslateMessage("commands.message.display.incoming", var1.getUsername(), var4).setColor(Formatting.GRAY).setItalic(true)
        );
        var1.method_5505(
            ChatMessage.createTranslateMessage("commands.message.display.outgoing", var3.getUsername(), var4).setColor(Formatting.GRAY).setItalic(true)
        );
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

