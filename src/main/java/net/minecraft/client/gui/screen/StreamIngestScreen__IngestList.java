package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.twitch.IngestTester;
import net.minecraft.text.Formatting;
import tv.twitch.broadcast.IngestServer;

@Environment(EnvType.CLIENT)
class StreamIngestScreen__IngestList extends ListWidget {
    public StreamIngestScreen__IngestList(StreamIngestScreen var1) {
        super(
            StreamIngestScreen.m_7154832(var1),
            var1.width,
            var1.height,
            32,
            var1.height - 35,
            (int)(StreamIngestScreen.m_6410420(var1).textRenderer.fontHeight * 3.5)
        );
        this.f_0495945 = var1;
        this.setRenderSelectionHighlight(false);
    }

    @Override
    protected int size() {
        return StreamIngestScreen.m_4891878(this.f_0495945).getTwitchStream().getServers().length;
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        StreamIngestScreen.m_6689691(this.f_0495945).options.streamPreferredServer = StreamIngestScreen.m_8114231(this.f_0495945)
                .getTwitchStream()
                .getServers()[var1]
            .serverUrl;
        StreamIngestScreen.m_3597883(this.f_0495945).options.save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return StreamIngestScreen.m_8930151(this.f_0495945).getTwitchStream().getServers()[var1]
            .serverUrl
            .equals(StreamIngestScreen.m_7629325(this.f_0495945).options.streamPreferredServer);
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        IngestServer var8 = StreamIngestScreen.m_5994211(this.f_0495945).getTwitchStream().getServers()[var1];
        String var9 = var8.serverUrl.replaceAll("\\{stream_key\\}", "");
        String var10 = (int)var8.bitrateKbps + " kbps";
        String var11 = null;
        var2 -= 15;
        if (this.isEntrySelected(var1)) {
            var11 = Formatting.BLUE + "(Preferred)";
        } else if (var8.defaultServer) {
            var11 = Formatting.GREEN + "(Default)";
        }

        if (var8.bitrateKbps == 0.0F) {
            if (StreamIngestScreen.m_2900012(this.f_0495945).getTwitchStream().isIngestTesting()) {
                var10 = Formatting.OBFUSCATED + "1234" + Formatting.RESET + " kbps";
            } else if (StreamIngestScreen.m_9973707(this.f_0495945).getTwitchStream().m_6631627()) {
                var10 = Formatting.RED + "Down!";
            }
        } else if (StreamIngestScreen.m_7560565(this.f_0495945).getTwitchStream().isIngestTesting()) {
            IngestTester var12 = StreamIngestScreen.m_2119449(this.f_0495945).getTwitchStream().getIngestTester();
            if (var12.m_4296079() == var8) {
                if (var12.m_7651052() < 0.5) {
                    var10 = Formatting.OBFUSCATED + "1234" + Formatting.RESET + " kbps";
                } else if (var12.m_7651052() < 0.7) {
                    var10 = var10.substring(0, 1) + Formatting.OBFUSCATED + "234" + Formatting.RESET + " kbps";
                } else if (var12.m_7651052() < 0.9) {
                    var10 = var10.substring(0, 2) + Formatting.OBFUSCATED + "34" + Formatting.RESET + " kbps";
                } else {
                    var10 = var10.substring(0, 3) + Formatting.OBFUSCATED + "4" + Formatting.RESET + " kbps";
                }
            }
        }

        this.f_0495945.drawString(StreamIngestScreen.m_0864435(this.f_0495945), var8.serverName, var2 + 2, var3 + 5, 16777215);
        this.f_0495945
            .drawString(
                StreamIngestScreen.m_9488978(this.f_0495945), var9, var2 + 2, var3 + StreamIngestScreen.m_7620283(this.f_0495945).fontHeight + 5 + 3, 3158064
            );
        this.f_0495945
            .drawString(
                StreamIngestScreen.m_3386479(this.f_0495945),
                var10,
                this.getScrollbarPosition() - 5 - StreamIngestScreen.m_5463917(this.f_0495945).getWidth(var10),
                var3 + 5,
                8421504
            );
        if (var11 != null) {
            this.f_0495945
                .drawString(
                    StreamIngestScreen.m_0672057(this.f_0495945),
                    var11,
                    this.getScrollbarPosition() - 5 - StreamIngestScreen.m_4514008(this.f_0495945).getWidth(var11),
                    var3 + 5 + 3 + StreamIngestScreen.m_2389338(this.f_0495945).fontHeight,
                    8421504
                );
        }
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 15;
    }
}

