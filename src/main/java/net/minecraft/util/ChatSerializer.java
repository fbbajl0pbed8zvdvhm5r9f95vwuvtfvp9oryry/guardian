package net.minecraft.util;

import java.util.List;
import net.minecraft.command.CommandSource;
import net.minecraft.command.EntityNotFoundException;
import net.minecraft.entity.Entity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.ScoreText;
import net.minecraft.text.SelectorText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class ChatSerializer {
    public static Text process(CommandSource var0, Text var1, Entity var2) {
        ScoreText var3 = null;
        if (var1 instanceof ScoreText) {
            ScoreText var4 = (ScoreText)var1;
            String var5 = var4.getName();
            if (PlayerSelector.method_4091(var5)) {
                List var6 = PlayerSelector.method_10866(var0, var5, Entity.class);
                if (var6.size() != 1) {
                    throw new EntityNotFoundException();
                }

                var5 = ((Entity)var6.get(0)).getTranslationKey();
            }

            var3 = var2 != null && var5.equals("*") ? new ScoreText(var2.getTranslationKey(), var4.getObjective()) : new ScoreText(var5, var4.getObjective());
            var3.setScore(var4.computeValue());
        } else if (var1 instanceof SelectorText) {
            String var8 = ((SelectorText)var1).getPattern();
            var3 = PlayerSelector.method_6362(var0, var8);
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
                    var9[var11] = process(var0, (Text)var13, var2);
                }
            }

            var3 = new TranslatableText(((TranslatableText)var1).getKey(), var9);
        }

        Style var10 = var1.getStyle();
        if (var10 != null) {
            var3.setStyle(var10.deepCopy());
        }

        for (Text var14 : var1.getSiblings()) {
            var3.append(process(var0, var14, var2));
        }

        return var3;
    }
}

