package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class StreamIngestScreen extends Screen {
    private final Screen parent;
    private String title;
    private StreamIngestScreen__IngestList ingest;

    public StreamIngestScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.title = I18n.translate("options.stream.ingest.title");
        this.ingest = new StreamIngestScreen__IngestList(this, this.minecraft);
        if (!this.minecraft.getTwitchStream().isIngestTesting()) {
            this.minecraft.getTwitchStream().startIngestTesting();
        }

        this.buttons.add(new ButtonWidget(1, this.width / 2 - 155, this.height - 24 - 6, 150, 20, I18n.translate("gui.done")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 5, this.height - 24 - 6, 150, 20, I18n.translate("options.stream.ingest.reset")));
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.ingest.handleMouse();
    }

    @Override
    public void removed() {
        if (this.minecraft.getTwitchStream().isIngestTesting()) {
            this.minecraft.getTwitchStream().getIngestTester().m_11771811();
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.minecraft.openScreen(this.parent);
            } else {
                this.minecraft.options.streamPreferredServer = "";
                this.minecraft.options.save();
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.ingest.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }
}

