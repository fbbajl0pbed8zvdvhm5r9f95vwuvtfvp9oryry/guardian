package net.minecraft.server.command;

import com.google.gson.JsonParseException;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandSyntaxException;
import net.minecraft.server.command.exception.EntityNotFoundException;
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
        Text var3 = null;
        if (var1 instanceof ScoreText) {
            ScoreText var4 = (ScoreText)var1;
            String var5 = var4.getOwner();
            if (TargetSelector.isValid(var5)) {
                List var6 = TargetSelector.select(var0, var5, Entity.class);
                if (var6.size() != 1) {
                    throw new EntityNotFoundException();
                }

                var5 = ((Entity)var6.get(0)).getName();
            }

            var3 = var5.equals("*") ? new ScoreText(var2.getName(), var4.getObjective()) : new ScoreText(var5, var4.getObjective());
        } else if (var1 instanceof SelectorText) {
            String var8 = ((SelectorText)var1).getPattern();
            var3 = TargetSelector.getSelectionAsText(var0, var8);
        } else if (var1 instanceof LiteralText) {
            var3 = new LiteralText(((LiteralText)var1).getRawString());
        } else {
            if (!(var1 instanceof TranslatableText)) {
                return var1;
            }

            Object[] var9 = ((TranslatableText)var1).getArgs();

            for (int var11 = 0; var11 < var9.length; var11++) {
                Object var13 = var9[var11];
                if (var13 instanceof Text) {
                    var9[var11] = updateForEntity(var0, (Text)var13, var2);
                }
            }

            var3 = new TranslatableText(((TranslatableText)var1).getKey(), var9);
        }

        var3.setStyle(var1.getStyle().deepCopy());

        for (Text var12 : var1.getSiblings()) {
            var3.append(updateForEntity(var0, var12, var2));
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

