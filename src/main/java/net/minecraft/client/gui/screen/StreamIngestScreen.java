package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1835;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class StreamIngestScreen extends Screen {
    private final Screen parent;
    private String title;
    private class_1835 field_7861;

    public StreamIngestScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.title = I18n.translate("options.stream.ingest.title");
        this.field_7861 = new class_1835(this, this.client);
        if (!this.client.getTwitchStreamProvider().isTesting()) {
            this.client.getTwitchStreamProvider().setStreamListener();
        }

        this.buttons.add(new ButtonWidget(1, this.width / 2 - 155, this.height - 24 - 6, 150, 20, I18n.translate("gui.done")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 5, this.height - 24 - 6, 150, 20, I18n.translate("options.stream.ingest.reset")));
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.field_7861.handleMouse();
    }

    @Override
    public void removed() {
        if (this.client.getTwitchStreamProvider().isTesting()) {
            this.client.getTwitchStreamProvider().getTwitchStream().shutdown();
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.client.setScreen(this.parent);
            } else {
                this.client.options.currentTexturePackName = "";
                this.client.options.save();
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.field_7861.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }
}

