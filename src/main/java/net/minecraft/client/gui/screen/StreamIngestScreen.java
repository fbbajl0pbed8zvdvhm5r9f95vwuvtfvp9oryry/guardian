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
    public void method_21947() {
        this.title = I18n.translate("options.stream.ingest.title");
        this.field_7861 = new class_1835(this);
        if (!this.field_22534.getTwitchStreamProvider().isTesting()) {
            this.field_22534.getTwitchStreamProvider().setStreamListener();
        }

        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 155, this.field_22536 - 24 - 6, 150, 20, I18n.translate("gui.done")));
        this.field_22537.add(new ButtonWidget(2, this.field_22535 / 2 + 5, this.field_22536 - 24 - 6, 150, 20, I18n.translate("options.stream.ingest.reset")));
    }

    @Override
    public void method_21933() {
        if (this.field_22534.getTwitchStreamProvider().isTesting()) {
            this.field_22534.getTwitchStreamProvider().getTwitchStream().shutdown();
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.field_22534.setScreen(this.parent);
            } else {
                this.field_22534.options.currentTexturePackName = "";
                this.field_22534.options.save();
            }
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.field_7861.method_21897(var1, var2, var3);
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 20, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

