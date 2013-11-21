package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.StreamIngestScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.twitch.TwitchStream;
import net.minecraft.util.Formatting;
import tv.twitch.broadcast.IngestServer;

@Environment(EnvType.CLIENT)
class class_1835 extends ListWidget {
    public class_1835(StreamIngestScreen var1) {
        super(
            StreamIngestScreen.method_6811(var1),
            var1.field_22535,
            var1.field_22536,
            32,
            var1.field_22536 - 35,
            (int)(StreamIngestScreen.method_6812(var1).textRenderer.fontHeight * 3.5)
        );
        this.field_7862 = var1;
        this.method_21903(false);
    }

    @Override
    protected int method_21905() {
        return StreamIngestScreen.method_6813(this.field_7862).getTwitchStreamProvider().getIngestServers().length;
    }

    @Override
    protected void method_21901(int var1, boolean var2, int var3, int var4) {
        StreamIngestScreen.method_6814(this.field_7862).options.currentTexturePackName = StreamIngestScreen.method_6815(this.field_7862)
                .getTwitchStreamProvider()
                .getIngestServers()[var1]
            .serverUrl;
        StreamIngestScreen.method_6816(this.field_7862).options.save();
    }

    @Override
    protected boolean method_21895(int var1) {
        return StreamIngestScreen.method_6818(this.field_7862).getTwitchStreamProvider().getIngestServers()[var1]
            .serverUrl
            .equals(StreamIngestScreen.method_6817(this.field_7862).options.currentTexturePackName);
    }

    @Override
    protected void method_21894() {
    }

    @Override
    protected void method_21899(int var1, int var2, int var3, int var4, Tessellator var5, int var6, int var7) {
        IngestServer var8 = StreamIngestScreen.method_6819(this.field_7862).getTwitchStreamProvider().getIngestServers()[var1];
        String var9 = var8.serverUrl.replaceAll("\\{stream_key\\}", "");
        String var10 = (int)var8.bitrateKbps + " kbps";
        String var11 = null;
        var2 -= 15;
        if (this.method_21895(var1)) {
            var11 = Formatting.BLUE + "(Preferred)";
        } else if (var8.defaultServer) {
            var11 = Formatting.GREEN + "(Default)";
        }

        if (var8.bitrateKbps == 0.0F) {
            if (StreamIngestScreen.method_6820(this.field_7862).getTwitchStreamProvider().isTesting()) {
                var10 = Formatting.OBFUSCATED + "1234" + Formatting.RESET + " kbps";
            } else if (StreamIngestScreen.method_22424(this.field_7862).getTwitchStreamProvider().method_22427()) {
                var10 = Formatting.RED + "Down!";
            }
        } else if (StreamIngestScreen.method_22425(this.field_7862).getTwitchStreamProvider().isTesting()) {
            TwitchStream var12 = StreamIngestScreen.method_22426(this.field_7862).getTwitchStreamProvider().getTwitchStream();
            if (var12.getIngestServer() == var8) {
                if (var12.getTestCompletePercentage() < 0.5) {
                    var10 = Formatting.OBFUSCATED + "1234" + Formatting.RESET + " kbps";
                } else if (var12.getTestCompletePercentage() < 0.7) {
                    var10 = var10.substring(0, 1) + Formatting.OBFUSCATED + "234" + Formatting.RESET + " kbps";
                } else if (var12.getTestCompletePercentage() < 0.9) {
                    var10 = var10.substring(0, 2) + Formatting.OBFUSCATED + "34" + Formatting.RESET + " kbps";
                } else {
                    var10 = var10.substring(0, 3) + Formatting.OBFUSCATED + "4" + Formatting.RESET + " kbps";
                }
            }
        }

        this.field_7862.method_21884(StreamIngestScreen.method_6821(this.field_7862), var8.serverName, var2 + 2, var3 + 5, 16777215);
        this.field_7862
            .method_21884(
                StreamIngestScreen.method_6822(this.field_7862),
                var9,
                var2 + 2,
                var3 + StreamIngestScreen.method_6823(this.field_7862).fontHeight + 5 + 3,
                3158064
            );
        this.field_7862
            .method_21884(
                StreamIngestScreen.method_6824(this.field_7862),
                var10,
                this.method_21912() - 5 - StreamIngestScreen.method_6825(this.field_7862).getStringWidth(var10),
                var3 + 5,
                8421504
            );
        if (var11 != null) {
            this.field_7862
                .method_21884(
                    StreamIngestScreen.method_6826(this.field_7862),
                    var11,
                    this.method_21912() - 5 - StreamIngestScreen.method_6827(this.field_7862).getStringWidth(var11),
                    var3 + 5 + 3 + StreamIngestScreen.method_6828(this.field_7862).fontHeight,
                    8421504
                );
        }
    }

    @Override
    protected int method_21912() {
        return super.method_21912() + 15;
    }
}

