package net.minecraft.client.util;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

@Environment(EnvType.CLIENT)
public class TextComponentUtil {
    public static String method_1849(String string, boolean bl) {
        return !bl && !MinecraftClient.getInstance().options.chatColors ? ChatFormat.stripFormatting(string) : string;
    }

    public static List<Component> wrapLines(Component component, int i, TextRenderer textRenderer, boolean bl, boolean bl2) {
        int j = 0;
        Component component2 = new TextComponent("");
        List<Component> list = Lists.newArrayList();
        List<Component> list2 = Lists.newArrayList(component);

        for (int k = 0; k < list2.size(); k++) {
            Component component3 = list2.get(k);
            String string = component3.getText();
            boolean bl3 = false;
            if (string.contains("\n")) {
                int l = string.indexOf(10);
                String string2 = string.substring(l + 1);
                string = string.substring(0, l + 1);
                Component component4 = new TextComponent(string2).setStyle(component3.getStyle().clone());
                list2.add(k + 1, component4);
                bl3 = true;
            }

            String string3 = method_1849(component3.getStyle().getFormatString() + string, bl2);
            String string4 = string3.endsWith("\n") ? string3.substring(0, string3.length() - 1) : string3;
            int m = textRenderer.getStringWidth(string4);
            Component component5 = new TextComponent(string4).setStyle(component3.getStyle().clone());
            if (j + m > i) {
                String string5 = textRenderer.trimToWidth(string3, i - j, false);
                String string6 = string5.length() < string3.length() ? string3.substring(string5.length()) : null;
                if (string6 != null && !string6.isEmpty()) {
                    int n = string6.charAt(0) != ' ' ? string5.lastIndexOf(32) : string5.length();
                    if (n >= 0 && textRenderer.getStringWidth(string3.substring(0, n)) > 0) {
                        string5 = string3.substring(0, n);
                        if (bl) {
                            n++;
                        }

                        string6 = string3.substring(n);
                    } else if (j > 0 && !string3.contains(" ")) {
                        string5 = "";
                        string6 = string3;
                    }

                    Component component6 = new TextComponent(string6).setStyle(component3.getStyle().clone());
                    list2.add(k + 1, component6);
                }

                string3 = string5;
                m = textRenderer.getStringWidth(string3);
                component5 = new TextComponent(string3);
                component5.setStyle(component3.getStyle().clone());
                bl3 = true;
            }

            if (j + m <= i) {
                j += m;
                component2.append(component5);
            } else {
                bl3 = true;
            }

            if (bl3) {
                list.add(component2);
                j = 0;
                component2 = new TextComponent("");
            }
        }

        list.add(component2);
        return list;
    }
}

