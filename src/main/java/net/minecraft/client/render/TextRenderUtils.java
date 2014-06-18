package net.minecraft.client.render;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class TextRenderUtils {
    public static String prepareText(String var0) {
        return Minecraft.getInstance().options.chatColors ? var0 : Formatting.strip(var0);
    }

    public static List wrapText(Text var0, int var1, TextRenderer var2, boolean var3) {
        int var4 = 0;
        LiteralText var5 = new LiteralText("");
        ArrayList var6 = Lists.newArrayList();
        ArrayList var7 = Lists.newArrayList(var0);

        for (int var8 = 0; var8 < var7.size(); var8++) {
            Text var9 = (Text)var7.get(var8);
            String var10 = var9.getContent();
            boolean var11 = false;
            if (var10.contains("\n")) {
                int var12 = var10.indexOf(10);
                String var13 = var10.substring(var12 + 1);
                var10 = var10.substring(0, var12 + 1);
                LiteralText var14 = new LiteralText(var13);
                var14.setStyle(var9.getStyle().deepCopy());
                var7.add(var8 + 1, var14);
                var11 = true;
            }

            String var20 = prepareText(var9.getStyle().asString() + var10);
            String var22 = var20.endsWith("\n") ? var20.substring(0, var20.length() - 1) : var20;
            int var23 = var2.getWidth(var22);
            LiteralText var15 = new LiteralText(var22);
            var15.setStyle(var9.getStyle().deepCopy());
            if (var4 + var23 > var1) {
                String var16 = var2.trim(var20, var1 - var4, false);
                String var17 = var16.length() < var20.length() ? var20.substring(var16.length()) : null;
                if (var17 != null && var17.length() > 0) {
                    int var18 = var16.lastIndexOf(" ");
                    if (var18 >= 0 && var2.getWidth(var20.substring(0, var18)) > 0) {
                        var16 = var20.substring(0, var18);
                        if (var3) {
                            var18++;
                        }

                        var17 = var20.substring(var18);
                    }

                    LiteralText var19 = new LiteralText(var17);
                    var19.setStyle(var9.getStyle().deepCopy());
                    var7.add(var8 + 1, var19);
                }

                var20 = var16;
                var23 = var2.getWidth(var20);
                var15 = new LiteralText(var20);
                var15.setStyle(var9.getStyle().deepCopy());
                var11 = true;
            }

            if (var4 + var23 <= var1) {
                var4 += var23;
                var5.append(var15);
            } else {
                var11 = true;
            }

            if (var11) {
                var6.add(var5);
                var4 = 0;
                var5 = new LiteralText("");
            }
        }

        var6.add(var5);
        return var6;
    }
}

