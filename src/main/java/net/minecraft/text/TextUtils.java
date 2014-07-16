package net.minecraft.text;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.TargetSelector;
import net.minecraft.server.command.exception.EntityNotFoundException;
import net.minecraft.server.command.source.CommandSource;

public class TextUtils {
    public static Text updateForEntity(CommandSource var0, Text var1, Entity var2) {
        ScoreText var3 = null;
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

            var3 = var2 != null && var5.equals("*") ? new ScoreText(var2.getName(), var4.getObjective()) : new ScoreText(var5, var4.getObjective());
            var3.setValue(var4.getContent());
        } else if (var1 instanceof SelectorText) {
            String var8 = ((SelectorText)var1).getPattern();
            var3 = TargetSelector.getSelectionAsText(var0, var8);
            if (var3 == null) {
                var3 = new LiteralText("");
            }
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

        Style var10 = var1.getStyle();
        if (var10 != null) {
            var3.setStyle(var10.deepCopy());
        }

        for (Text var14 : var1.getSiblings()) {
            var3.append(updateForEntity(var0, var14, var2));
        }

        return var3;
    }
}

