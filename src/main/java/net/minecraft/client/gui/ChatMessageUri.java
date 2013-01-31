package net.minecraft.client.gui;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.text.StringUtils;

@Environment(EnvType.CLIENT)
public class ChatMessageUri {
    public static final Pattern URI_PATTERN = Pattern.compile("^(?:(https?)://)?([-\\w_\\.]{2,}\\.[a-z]{2,4})(/\\S*)?$");
    private final TextRenderer textRenderer;
    private final ChatMessage message;
    private final int width;
    private final int height;
    private final String trimmedMessage;
    private final String rawUri;

    public ChatMessageUri(TextRenderer var1, ChatMessage var2, int var3, int var4) {
        this.textRenderer = var1;
        this.message = var2;
        this.width = var3;
        this.height = var4;
        this.trimmedMessage = var1.trim(var2.getText(), var3);
        this.rawUri = this.findUri();
    }

    public String getRawUri() {
        return this.rawUri;
    }

    public URI getUri() {
        String var1 = this.getRawUri();
        if (var1 == null) {
            return null;
        }

        Matcher var2 = URI_PATTERN.matcher(var1);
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

    private String findUri() {
        int var1 = this.trimmedMessage.lastIndexOf(" ", this.trimmedMessage.length()) + 1;
        if (var1 < 0) {
            var1 = 0;
        }

        int var2 = this.message.getText().indexOf(" ", var1);
        if (var2 < 0) {
            var2 = this.message.getText().length();
        }

        return StringUtils.stripFormatting(this.message.getText().substring(var1, var2));
    }
}

