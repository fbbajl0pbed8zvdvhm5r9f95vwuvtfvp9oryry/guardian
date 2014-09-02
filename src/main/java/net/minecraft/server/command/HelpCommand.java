package net.minecraft.server.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.Command;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
import net.minecraft.command.NotFoundException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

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
        int var5 = (var3.size() - 1) / 7;
        int var6 = 0;

        try {
            var6 = var2.length == 0 ? 0 : parseClampedInt(var2[0], 1, var5 + 1) - 1;
        } catch (InvalidNumberException var12) {
            Map var8 = this.method_3862();
            Command var9 = (Command)var8.get(var2[0]);
            if (var9 != null) {
                throw new IncorrectUsageException(var9.getUsageTranslationKey(var1));
            }

            if (MathHelper.parseInt(var2[0], -1) != -1) {
                throw var12;
            }

            throw new NotFoundException();
        }

        int var7 = Math.min((var6 + 1) * 7, var3.size());
        TranslatableText var14 = new TranslatableText("commands.help.header", var6 + 1, var5 + 1);
        var14.getStyle().setFormatting(Formatting.DARK_GREEN);
        var1.sendMessage(var14);

        for (int var15 = var6 * 7; var15 < var7; var15++) {
            Command var10 = (Command)var3.get(var15);
            TranslatableText var11 = new TranslatableText(var10.getUsageTranslationKey(var1));
            var11.getStyle().setClickEvent(new ClickEvent(ClickEventAction.SUGGEST_COMMAND, "/" + var10.getCommandName() + " "));
            var1.sendMessage(var11);
        }

        if (var6 == 0 && var1 instanceof PlayerEntity) {
            TranslatableText var16 = new TranslatableText("commands.help.footer");
            var16.getStyle().setFormatting(Formatting.GREEN);
            var1.sendMessage(var16);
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

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            Set var4 = this.method_3862().keySet();
            return method_2894(var2, var4.toArray(new String[var4.size()]));
        } else {
            return null;
        }
    }
}

