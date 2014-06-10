package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Formatting;

@Environment(EnvType.CLIENT)
public class StreamScreen extends Screen {
    private static final GameOption[] field_7863 = new GameOption[]{
        GameOption.STREAM_BYTES_PER_PIXEL,
        GameOption.STREAM_FPS,
        GameOption.STREAM_KBPS,
        GameOption.STREAM_SEND_METADATA,
        GameOption.STREAM_VOLUME_MIC,
        GameOption.STREAM_VOLUME_SYSTEM,
        GameOption.STREAM_MIC_TOGGLE_BEHAVIOR,
        GameOption.STREAM_COMPRESSION
    };
    private static final GameOption[] field_7864 = new GameOption[]{GameOption.STREAM_CHAT_ENABLED, GameOption.STREAM_CHAT_USER_FILTER};
    private final Screen parent;
    private final GameOptions options;
    private String title;
    private String chatTitle;
    private int chatTitleY;
    private boolean modified = false;

    public StreamScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        int var1 = 0;
        this.title = I18n.translate("options.stream.title");
        this.chatTitle = I18n.translate("options.stream.chat.title");

        for (GameOption var5 : field_7863) {
            if (var5.method_879()) {
                this.buttons.add(new OptionSliderWidget(var5.method_882(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 + 24 * (var1 >> 1), var5));
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var5.method_882(),
                            this.width / 2 - 155 + var1 % 2 * 160,
                            this.height / 6 + 24 * (var1 >> 1),
                            var5,
                            this.options.getStringOption(var5)
                        )
                    );
            }

            var1++;
        }

        if (var1 % 2 == 1) {
            var1++;
        }

        this.chatTitleY = this.height / 6 + 24 * (var1 >> 1) + 6;
        var1 += 2;

        for (GameOption var11 : field_7864) {
            if (var11.method_879()) {
                this.buttons.add(new OptionSliderWidget(var11.method_882(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 + 24 * (var1 >> 1), var11));
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var11.method_882(),
                            this.width / 2 - 155 + var1 % 2 * 160,
                            this.height / 6 + 24 * (var1 >> 1),
                            var11,
                            this.options.getStringOption(var11)
                        )
                    );
            }

            var1++;
        }

        this.buttons.add(new ButtonWidget(200, this.width / 2 - 155, this.height / 6 + 168, 150, 20, I18n.translate("gui.done")));
        ButtonWidget var8 = new ButtonWidget(201, this.width / 2 + 5, this.height / 6 + 168, 150, 20, I18n.translate("options.stream.ingestSelection"));
        var8.active = this.client.getTwitchStreamProvider().isReady() && this.client.getTwitchStreamProvider().getIngestServers().length > 0
            || this.client.getTwitchStreamProvider().isTesting();
        this.buttons.add(var8);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                GameOption var2 = ((OptionButtonWidget)var1).method_1088();
                this.options.setOption(var2, 1);
                var1.message = this.options.getStringOption(GameOption.method_880(var1.id));
                if (this.client.getTwitchStreamProvider().isLive() && var2 != GameOption.STREAM_CHAT_ENABLED && var2 != GameOption.STREAM_CHAT_USER_FILTER) {
                    this.modified = true;
                }
            } else if (var1 instanceof OptionSliderWidget) {
                if (var1.id == GameOption.STREAM_VOLUME_MIC.method_882()) {
                    this.client.getTwitchStreamProvider().setStreamVolume();
                } else if (var1.id == GameOption.STREAM_VOLUME_SYSTEM.method_882()) {
                    this.client.getTwitchStreamProvider().setStreamVolume();
                } else if (this.client.getTwitchStreamProvider().isLive()) {
                    this.modified = true;
                }
            }

            if (var1.id == 200) {
                this.client.options.save();
                this.client.setScreen(this.parent);
            } else if (var1.id == 201) {
                this.client.options.save();
                this.client.setScreen(new StreamIngestScreen(this));
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        this.drawCenteredString(this.textRenderer, this.chatTitle, this.width / 2, this.chatTitleY, 16777215);
        if (this.modified) {
            this.drawCenteredString(
                this.textRenderer, Formatting.RED + I18n.translate("options.stream.changes"), this.width / 2, 20 + this.textRenderer.fontHeight, 16777215
            );
        }

        super.render(var1, var2, var3);
    }
}

