package net.minecraft.client.util;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
public class Texts {
    public static String getRenderChatMessage(String var0, boolean var1) {
        return !var1 && !MinecraftClient.getInstance().options.chatColor ? Formatting.strip(var0) : var0;
    }

    public static List wrapLines(Text var0, int var1, TextRenderer var2, boolean var3, boolean var4) {
        int var5 = 0;
        LiteralText var6 = new LiteralText("");
        ArrayList var7 = Lists.newArrayList();
        ArrayList var8 = Lists.newArrayList(var0);

        for (int var9 = 0; var9 < var8.size(); var9++) {
            Text var10 = (Text)var8.get(var9);
            String var11 = var10.computeValue();
            boolean var12 = false;
            if (var11.contains("\n")) {
                int var13 = var11.indexOf(10);
                String var14 = var11.substring(var13 + 1);
                var11 = var11.substring(0, var13 + 1);
                LiteralText var15 = new LiteralText(var14);
                var15.setStyle(var10.getStyle().deepCopy());
                var8.add(var9 + 1, var15);
                var12 = true;
            }

            String var21 = getRenderChatMessage(var10.getStyle().asString() + var11, var4);
            String var23 = var21.endsWith("\n") ? var21.substring(0, var21.length() - 1) : var21;
            int var24 = var2.getStringWidth(var23);
            LiteralText var16 = new LiteralText(var23);
            var16.setStyle(var10.getStyle().deepCopy());
            if (var5 + var24 > var1) {
                String var17 = var2.trimToWidth(var21, var1 - var5, false);
                String var18 = var17.length() < var21.length() ? var21.substring(var17.length()) : null;
                if (var18 != null && var18.length() > 0) {
                    int var19 = var17.lastIndexOf(" ");
                    if (var19 >= 0 && var2.getStringWidth(var21.substring(0, var19)) > 0) {
                        var17 = var21.substring(0, var19);
                        if (var3) {
                            var19++;
                        }

                        var18 = var21.substring(var19);
                    } else if (var5 > 0 && !var21.contains(" ")) {
                        var17 = "";
                        var18 = var21;
                    }

                    LiteralText var20 = new LiteralText(var18);
                    var20.setStyle(var10.getStyle().deepCopy());
                    var8.add(var9 + 1, var20);
                }

                var21 = var17;
                var24 = var2.getStringWidth(var21);
                var16 = new LiteralText(var21);
                var16.setStyle(var10.getStyle().deepCopy());
                var12 = true;
            }

            if (var5 + var24 <= var1) {
                var5 += var24;
                var6.append(var16);
            } else {
                var12 = true;
            }

            if (var12) {
                var7.add(var6);
                var5 = 0;
                var6 = new LiteralText("");
            }
        }

        var7.add(var6);
        return var7;
    }
}

