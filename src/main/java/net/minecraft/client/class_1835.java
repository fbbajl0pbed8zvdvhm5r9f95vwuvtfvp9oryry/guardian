package net.minecraft.client;

import java.io.Serializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StreamIngestScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.twitch.TwitchStream;
import net.minecraft.util.Formatting;
import tv.twitch.broadcast.IngestServer;

@Environment(EnvType.CLIENT)
class class_1835 extends ListWidget {
    public class_1835(StreamIngestScreen var1, MinecraftClient var2) {
        super(var2, var1.width, var1.height, 32, var1.height - 35, (int)(var2.textRenderer.fontHeight * 3.5));
        this.field_7862 = var1;
        this.setRenderSelection(false);
    }

    @Override
    protected int getEntryCount() {
        return this.client.getTwitchStreamProvider().getIngestServers().length;
    }

    @Override
    protected void selectEntry(int var1, boolean var2, int var3, int var4) {
        this.client.options.currentTexturePackName = this.client.getTwitchStreamProvider().getIngestServers()[var1].serverUrl;
        this.client.options.save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return this.client.getTwitchStreamProvider().getIngestServers()[var1].serverUrl.equals(this.client.options.currentTexturePackName);
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        IngestServer var7 = this.client.getTwitchStreamProvider().getIngestServers()[var1];
        Serializable var8 = var7.serverUrl.replaceAll("\\{stream_key\\}", "");
        String var9 = (int)var7.bitrateKbps + " kbps";
        String var10 = null;
        TwitchStream var11 = this.client.getTwitchStreamProvider().getTwitchStream();
        if (var11 != null) {
            if (var7 == var11.getIngestServer()) {
                var8 = Formatting.GREEN + var8;
                var9 = (int)(var11.getTestCompletePercentage() * 100.0F) + "%";
            } else if (var1 < var11.getAvailableServers()) {
                if (var7.bitrateKbps == 0.0F) {
                    var9 = Formatting.RED + "Down!";
                }
            } else {
                var9 = Formatting.OBFUSCATED + "1234" + Formatting.RESET + " kbps";
            }
        } else if (var7.bitrateKbps == 0.0F) {
            var9 = Formatting.RED + "Down!";
        }

        var2 -= 15;
        if (this.isEntrySelected(var1)) {
            var10 = Formatting.BLUE + "(Preferred)";
        } else if (var7.defaultServer) {
            var10 = Formatting.GREEN + "(Default)";
        }

        this.field_7862.drawWithShadow(StreamIngestScreen.method_6821(this.field_7862), var7.serverName, var2 + 2, var3 + 5, 16777215);
        this.field_7862
            .drawWithShadow(
                StreamIngestScreen.method_6822(this.field_7862),
                var8,
                var2 + 2,
                var3 + StreamIngestScreen.method_6823(this.field_7862).fontHeight + 5 + 3,
                3158064
            );
        this.field_7862
            .drawWithShadow(
                StreamIngestScreen.method_6824(this.field_7862),
                var9,
                this.getScrollbarPosition() - 5 - StreamIngestScreen.method_6825(this.field_7862).getStringWidth(var9),
                var3 + 5,
                8421504
            );
        if (var10 != null) {
            this.field_7862
                .drawWithShadow(
                    StreamIngestScreen.method_6826(this.field_7862),
                    var10,
                    this.getScrollbarPosition() - 5 - StreamIngestScreen.method_6827(this.field_7862).getStringWidth(var10),
                    var3 + 5 + 3 + StreamIngestScreen.method_6828(this.field_7862).fontHeight,
                    8421504
                );
        }
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 15;
    }
}

