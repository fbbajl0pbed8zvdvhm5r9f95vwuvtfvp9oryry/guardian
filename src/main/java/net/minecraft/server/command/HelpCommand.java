package net.minecraft.server.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.Command;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
import net.minecraft.command.NotFoundException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.Formatting;

public class HelpCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "help";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.help.usage";
    }

    @Override
    public List getAliases() {
        return Arrays.asList("?");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        List var3 = this.method_3863(var1);
        byte var4 = 7;
        int var5 = (var3.size() - 1) / var4;
        int var6 = 0;

        try {
            var6 = var2.length == 0 ? 0 : getClampedInt(var1, var2[0], 1, var5 + 1) - 1;
        } catch (InvalidNumberException var10) {
            Map var8 = this.method_3862();
            Command var9 = (Command)var8.get(var2[0]);
            if (var9 != null) {
                throw new IncorrectUsageException(var9.getUsageTranslationKey(var1));
            }

            throw new NotFoundException();
        }

        int var7 = Math.min((var6 + 1) * var4, var3.size());
        var1.method_5505(ChatMessage.createTranslateMessage("commands.help.header", var6 + 1, var5 + 1).setColor(Formatting.DARK_GREEN));

        for (int var12 = var6 * var4; var12 < var7; var12++) {
            Command var13 = (Command)var3.get(var12);
            var1.method_5505(ChatMessage.createTranslateMessage(var13.getUsageTranslationKey(var1)));
        }

        if (var6 == 0 && var1 instanceof PlayerEntity) {
            var1.method_5505(ChatMessage.createTranslateMessage("commands.help.footer").setColor(Formatting.GREEN));
        }
    }

    protected List method_3863(CommandSource var1) {
        List var2 = MinecraftServer.getServer().getCommandManager().method_3309(var1);
        Collections.sort(var2);
        return var2;
    }

    protected Map method_3862() {
        return MinecraftServer.getServer().getCommandManager().getCommandMap();
    }
}

