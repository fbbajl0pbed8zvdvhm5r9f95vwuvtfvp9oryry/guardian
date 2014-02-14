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
            var3.sendMessage(updateForEntity(var5, var3));
        } catch (JsonParseException var7) {
            Throwable var6 = ExceptionUtils.getRootCause(var7);
            throw new CommandSyntaxException("commands.tellraw.jsonException", var6 == null ? "" : var6.getMessage());
        }
    }

    private static Text updateForEntity(Text var0, Entity var1) {
        ScoreText var2 = null;
        if (var0 instanceof ScoreText) {
            ScoreText var3 = (ScoreText)var0;
            var2 = var3.getOwner().equals("*") ? new ScoreText(var1.getName(), var3.getObjective()) : new ScoreText(var3.getOwner(), var3.getObjective());
        } else if (var0 instanceof LiteralText) {
            var2 = new LiteralText(((LiteralText)var0).getRawString());
        } else {
            if (!(var0 instanceof TranslatableText)) {
                return var0;
            }

            var2 = new TranslatableText(((TranslatableText)var0).getKey(), ((TranslatableText)var0).getArgs());
        }

        var2.setStyle(var0.getStyle().deepCopy());

        for (Text var4 : var0.getSiblings()) {
            var2.append(updateForEntity(var4, var1));
        }

        return var2;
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

