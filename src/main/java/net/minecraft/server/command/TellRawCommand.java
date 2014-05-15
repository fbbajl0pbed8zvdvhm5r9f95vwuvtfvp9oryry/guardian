package net.minecraft.server.command;

import com.google.gson.JsonParseException;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandSyntaxException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.ScoreText;
import net.minecraft.text.SelectorText;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;
import net.minecraft.text.TranslatableText;
import org.apache.commons.lang3.exception.ExceptionUtils;

public class TellRawCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "tellraw";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.tellraw.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.tellraw.usage");
        }

        ServerPlayerEntity var3 = parsePlayer(var1, var2[0]);
        String var4 = parseString(var2, 1);

        try {
            Text var5 = Text__Serializer.fromJson(var4);
            var3.sendMessage(updateForEntity(var1, var5, var3));
        } catch (JsonParseException var7) {
            Throwable var6 = ExceptionUtils.getRootCause(var7);
            throw new CommandSyntaxException("commands.tellraw.jsonException", var6 == null ? "" : var6.getMessage());
        }
    }

    public static Text updateForEntity(CommandSource var0, Text var1, Entity var2) {
        ScoreText var3 = null;
        if (var1 instanceof ScoreText) {
            ScoreText var4 = (ScoreText)var1;
            var3 = var4.getOwner().equals("*") ? new ScoreText(var2.getName(), var4.getObjective()) : new ScoreText(var4.getOwner(), var4.getObjective());
        } else if (var1 instanceof SelectorText) {
            String var7 = ((SelectorText)var1).getPattern();
            var3 = TargetSelector.getSelectionAsText(var0, var7);
        } else if (var1 instanceof LiteralText) {
            var3 = new LiteralText(((LiteralText)var1).getRawString());
        } else {
            if (!(var1 instanceof TranslatableText)) {
                return var1;
            }

            var3 = new TranslatableText(((TranslatableText)var1).getKey(), ((TranslatableText)var1).getArgs());
        }

        var3.setStyle(var1.getStyle().deepCopy());

        for (Text var5 : var1.getSiblings()) {
            var3.append(updateForEntity(var0, var5, var2));
        }

        return var3;
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

