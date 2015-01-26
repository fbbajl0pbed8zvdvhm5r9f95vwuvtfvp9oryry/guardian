package net.minecraft.client.render;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class TextRenderUtils {
    public static String prepareText(String string, boolean bl) {
        return !bl && !Minecraft.getInstance().options.chatColors ? Formatting.strip(string) : string;
    }

    public static List<Text> wrapText(Text text, int i, TextRenderer textRenderer, boolean bl, boolean bl2) {
        int j = 0;
        Text text2 = new LiteralText("");
        List<Text> list = Lists.newArrayList();
        List<Text> list2 = Lists.newArrayList(text);

        for (int k = 0; k < list2.size(); k++) {
            Text text3 = list2.get(k);
            String string = text3.getContent();
            boolean bl3 = false;
            if (string.contains("\n")) {
                int l = string.indexOf(10);
                String string2 = string.substring(l + 1);
                string = string.substring(0, l + 1);
                LiteralText literalText = new LiteralText(string2);
                literalText.setStyle(text3.getStyle().deepCopy());
                list2.add(k + 1, literalText);
                bl3 = true;
            }

            String string3 = prepareText(text3.getStyle().asString() + string, bl2);
            String string4 = string3.endsWith("\n") ? string3.substring(0, string3.length() - 1) : string3;
            int m = textRenderer.getWidth(string4);
            LiteralText literalText2 = new LiteralText(string4);
            literalText2.setStyle(text3.getStyle().deepCopy());
            if (j + m > i) {
                String string5 = textRenderer.trim(string3, i - j, false);
                String string6 = string5.length() < string3.length() ? string3.substring(string5.length()) : null;
                if (string6 != null && string6.length() > 0) {
                    int n = string5.lastIndexOf(" ");
                    if (n >= 0 && textRenderer.getWidth(string3.substring(0, n)) > 0) {
                        string5 = string3.substring(0, n);
                        if (bl) {
                            n++;
                        }

                        string6 = string3.substring(n);
                    } else if (j > 0 && !string3.contains(" ")) {
                        string5 = "";
                        string6 = string3;
                    }

                    LiteralText literalText3 = new LiteralText(string6);
                    literalText3.setStyle(text3.getStyle().deepCopy());
                    list2.add(k + 1, literalText3);
                }

                string3 = string5;
                m = textRenderer.getWidth(string3);
                literalText2 = new LiteralText(string3);
                literalText2.setStyle(text3.getStyle().deepCopy());
                bl3 = true;
            }

            if (j + m <= i) {
                j += m;
                text2.append(literalText2);
            } else {
                bl3 = true;
            }

            if (bl3) {
                list.add(text2);
                j = 0;
                text2 = new LiteralText("");
            }
        }

        list.add(text2);
        return list;
    }
}

