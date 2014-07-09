package net.minecraft.client.gui.screen;

import java.io.Serializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.twitch.IngestTester;
import net.minecraft.text.Formatting;
import tv.twitch.broadcast.IngestServer;

@Environment(EnvType.CLIENT)
class StreamIngestScreen__IngestList extends ListWidget {
    public StreamIngestScreen__IngestList(StreamIngestScreen var1, Minecraft var2) {
        super(var2, var1.width, var1.height, 32, var1.height - 35, (int)(var2.textRenderer.fontHeight * 3.5));
        this.f_22810170 = var1;
        this.setRenderSelectionHighlight(false);
    }

    @Override
    protected int size() {
        return this.minecraft.getTwitchStream().getServers().length;
    }

    @Override
    protected void entryClicked(int var1, boolean var2, int var3, int var4) {
        this.minecraft.options.streamPreferredServer = this.minecraft.getTwitchStream().getServers()[var1].serverUrl;
        this.minecraft.options.save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return this.minecraft.getTwitchStream().getServers()[var1].serverUrl.equals(this.minecraft.options.streamPreferredServer);
    }

    @Override
    protected void renderBackground() {
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, int var5, int var6) {
        IngestServer var7 = this.minecraft.getTwitchStream().getServers()[var1];
        Serializable var8 = var7.serverUrl.replaceAll("\\{stream_key\\}", "");
        String var9 = (int)var7.bitrateKbps + " kbps";
        String var10 = null;
        IngestTester var11 = this.minecraft.getTwitchStream().getIngestTester();
        if (var11 != null) {
            if (var7 == var11.m_94088754()) {
                var8 = Formatting.GREEN + var8;
                var9 = (int)(var11.m_61103647() * 100.0F) + "%";
            } else if (var1 < var11.m_40490042()) {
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

        this.f_22810170.drawString(StreamIngestScreen.m_62607597(this.f_22810170), var7.serverName, var2 + 2, var3 + 5, 16777215);
        this.f_22810170
            .drawString(
                StreamIngestScreen.m_30482939(this.f_22810170),
                var8,
                var2 + 2,
                var3 + StreamIngestScreen.m_78999399(this.f_22810170).fontHeight + 5 + 3,
                3158064
            );
        this.f_22810170
            .drawString(
                StreamIngestScreen.m_12987548(this.f_22810170),
                var9,
                this.getScrollbarPosition() - 5 - StreamIngestScreen.m_83674692(this.f_22810170).getWidth(var9),
                var3 + 5,
                8421504
            );
        if (var10 != null) {
            this.f_22810170
                .drawString(
                    StreamIngestScreen.m_83014088(this.f_22810170),
                    var10,
                    this.getScrollbarPosition() - 5 - StreamIngestScreen.m_63481272(this.f_22810170).getWidth(var10),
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

