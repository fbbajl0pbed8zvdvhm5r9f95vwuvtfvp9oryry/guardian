package net.minecraft.client.gui.screen;

import java.io.Serializable;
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
            StreamIngestScreen.m_32569102(var1),
            var1.width,
            var1.height,
            32,
            var1.height - 35,
            (int)(StreamIngestScreen.m_78626535(var1).textRenderer.fontHeight * 3.5)
        );
        this.f_22810170 = var1;
        this.setRenderSelectionHighlight(false);
    }

    @Override
    protected int size() {
        return StreamIngestScreen.m_97855882(this.f_22810170).getTwitchStream().getServers().length;
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        StreamIngestScreen.m_24128993(this.f_22810170).options.streamPreferredServer = StreamIngestScreen.m_59144643(this.f_22810170)
                .getTwitchStream()
                .getServers()[var1]
            .serverUrl;
        StreamIngestScreen.m_66949945(this.f_22810170).options.save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return StreamIngestScreen.m_42548910(this.f_22810170).getTwitchStream().getServers()[var1]
            .serverUrl
            .equals(StreamIngestScreen.m_74272597(this.f_22810170).options.streamPreferredServer);
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5, int var6, int var7) {
        IngestServer var8 = StreamIngestScreen.m_83746043(this.f_22810170).getTwitchStream().getServers()[var1];
        Serializable var9 = var8.serverUrl.replaceAll("\\{stream_key\\}", "");
        String var10 = (int)var8.bitrateKbps + " kbps";
        String var11 = null;
        IngestTester var12 = StreamIngestScreen.m_40454620(this.f_22810170).getTwitchStream().getIngestTester();
        if (var12 != null) {
            if (var8 == var12.m_94088754()) {
                var9 = Formatting.GREEN + var9;
                var10 = (int)(var12.m_61103647() * 100.0F) + "%";
            } else if (var1 < var12.m_40490042()) {
                if (var8.bitrateKbps == 0.0F) {
                    var10 = Formatting.RED + "Down!";
                }
            } else {
                var10 = Formatting.OBFUSCATED + "1234" + Formatting.RESET + " kbps";
            }
        } else if (var8.bitrateKbps == 0.0F) {
            var10 = Formatting.RED + "Down!";
        } else {
            var10 = Formatting.OBFUSCATED + "1234" + Formatting.RESET + " kbps";
        }

        var2 -= 15;
        if (this.isEntrySelected(var1)) {
            var11 = Formatting.BLUE + "(Preferred)";
        } else if (var8.defaultServer) {
            var11 = Formatting.GREEN + "(Default)";
        }

        this.f_22810170.drawString(StreamIngestScreen.m_62607597(this.f_22810170), var8.serverName, var2 + 2, var3 + 5, 16777215);
        this.f_22810170
            .drawString(
                StreamIngestScreen.m_30482939(this.f_22810170),
                var9,
                var2 + 2,
                var3 + StreamIngestScreen.m_78999399(this.f_22810170).fontHeight + 5 + 3,
                3158064
            );
        this.f_22810170
            .drawString(
                StreamIngestScreen.m_12987548(this.f_22810170),
                var10,
                this.getScrollbarPosition() - 5 - StreamIngestScreen.m_83674692(this.f_22810170).getWidth(var10),
                var3 + 5,
                8421504
            );
        if (var11 != null) {
            this.f_22810170
                .drawString(
                    StreamIngestScreen.m_83014088(this.f_22810170),
                    var11,
                    this.getScrollbarPosition() - 5 - StreamIngestScreen.m_63481272(this.f_22810170).getWidth(var11),
                    var3 + 5 + 3 + StreamIngestScreen.m_59316800(this.f_22810170).fontHeight,
                    8421504
                );
        }
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 15;
    }
}

