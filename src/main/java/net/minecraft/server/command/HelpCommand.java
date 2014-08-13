package net.minecraft.server.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandNotFoundException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent__Action;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class HelpCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "help";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.help.usage";
    }

    @Override
    public List getAliases() {
        return Arrays.asList("?");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        List var3 = this.getAvailableCommands(var1);
        byte var4 = 7;
        int var5 = (var3.size() - 1) / 7;
        int var6 = 0;

        try {
            var6 = var2.length == 0 ? 0 : parseInt(var2[0], 1, var5 + 1) - 1;
        } catch (InvalidNumberException var12) {
            Map var8 = this.getCommands();
            Command var9 = (Command)var8.get(var2[0]);
            if (var9 != null) {
                throw new IncorrectUsageException(var9.getUsage(var1));
            }

            if (MathHelper.parseInt(var2[0], -1) != -1) {
                throw var12;
            }

            throw new CommandNotFoundException();
        }

        int var7 = Math.min((var6 + 1) * 7, var3.size());
        TranslatableText var14 = new TranslatableText("commands.help.header", var6 + 1, var5 + 1);
        var14.getStyle().setColor(Formatting.DARK_GREEN);
        var1.sendMessage(var14);

        for (int var15 = var6 * 7; var15 < var7; var15++) {
            Command var10 = (Command)var3.get(var15);
            TranslatableText var11 = new TranslatableText(var10.getUsage(var1));
            var11.getStyle().setClickEvent(new ClickEvent(ClickEvent__Action.SUGGEST_COMMAND, "/" + var10.getName() + " "));
            var1.sendMessage(var11);
        }

        if (var6 == 0 && var1 instanceof PlayerEntity) {
            TranslatableText var16 = new TranslatableText("commands.help.footer");
            var16.getStyle().setColor(Formatting.GREEN);
            var1.sendMessage(var16);
        }
    }

    protected List getAvailableCommands(CommandSource var1) {
        List var2 = MinecraftServer.getInstance().getCommandHandler().getAvailableCommands(var1);
        Collections.sort(var2);
        return var2;
    }

    protected Map getCommands() {
        return MinecraftServer.getInstance().getCommandHandler().getCommands();
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            Set var4 = this.getCommands().keySet();
            return suggestMatching(var2, var4.toArray(new String[var4.size()]));
        } else {
            return null;
        }
    }
}

