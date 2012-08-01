package net.minecraft.client;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.util.ChatUtil;

@Environment(EnvType.CLIENT)
public class class_373 {
    public static final Pattern field_1173 = Pattern.compile("^(?:(https?)://)?([-\\w_\\.]{2,}\\.[a-z]{2,3})(/\\S*)?$");
    private final TextRenderer textRenderer;
    private final ChatHudLine messageLine;
    private final int field_1176;
    private final int field_1177;
    private final String field_1178;
    private final String field_1179;

    public class_373(TextRenderer var1, ChatHudLine var2, int var3, int var4) {
        this.textRenderer = var1;
        this.messageLine = var2;
        this.field_1176 = var3;
        this.field_1177 = var4;
        this.field_1178 = var1.trimToWidth(var2.getMessage(), var3);
        this.field_1179 = this.method_996();
    }

    public String method_994() {
        return this.field_1179;
    }

    public URI method_995() {
        String var1 = this.method_994();
        if (var1 == null) {
            return null;
        }

        Matcher var2 = field_1173.matcher(var1);
        if (var2.matches()) {
            try {
                String var3 = var2.group(0);
                if (var2.group(1) == null) {
                    var3 = "http://" + var3;
                }

                return new URI(var3);
            } catch (URISyntaxException var4) {
                Logger.getLogger("Minecraft").log(Level.SEVERE, "Couldn't create URI from chat", var4);
            }
        }

        return null;
    }

    private String method_996() {
        int var1 = this.field_1178.lastIndexOf(" ", this.field_1178.length()) + 1;
        if (var1 < 0) {
            var1 = 0;
        }

        int var2 = this.messageLine.getMessage().indexOf(" ", var1);
        if (var2 < 0) {
            var2 = this.messageLine.getMessage().length();
        }

        return ChatUtil.stripTextFormat(this.messageLine.getMessage().substring(var1, var2));
    }
}

