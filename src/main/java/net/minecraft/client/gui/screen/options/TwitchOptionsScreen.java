package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.StreamIngestScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
public class TwitchOptionsScreen extends Screen {
    private static final GameOptions__Option[] STREAMING_OPTIONS = new GameOptions__Option[]{
        GameOptions__Option.STREAM_BYTES_PER_PIXEL,
        GameOptions__Option.STREAM_FPS,
        GameOptions__Option.STREAM_KBPS,
        GameOptions__Option.STREAM_SEND_METADATA,
        GameOptions__Option.STREAM_VOLUME_MIC,
        GameOptions__Option.STREAM_VOLUME_SYSTEM,
        GameOptions__Option.STREAM_MIC_TOGGLE_BEHAVIOR,
        GameOptions__Option.STREAM_COMPRESSION
    };
    private static final GameOptions__Option[] CHAT_OPTIONS = new GameOptions__Option[]{
        GameOptions__Option.STREAM_CHAT_ENABLED, GameOptions__Option.STREAM_CHAT_USER_FILTER
    };
    private final Screen parent;
    private final GameOptions options;
    private String title;
    private String chatTitle;
    private int chatTitleY;
    private boolean warning = false;

    public TwitchOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        int var1 = 0;
        this.title = I18n.translate("options.stream.title");
        this.chatTitle = I18n.translate("options.stream.chat.title");

        for (GameOptions__Option var5 : STREAMING_OPTIONS) {
            if (var5.isFloat()) {
                this.buttons.add(new OptionSliderWidget(var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 + 24 * (var1 >> 1), var5));
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 + 24 * (var1 >> 1), var5, this.options.getAsString(var5)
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

        for (GameOptions__Option var11 : CHAT_OPTIONS) {
            if (var11.isFloat()) {
                this.buttons.add(new OptionSliderWidget(var11.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 + 24 * (var1 >> 1), var11));
            } else {
                this.buttons
                    .add(
                        new OptionButtonWidget(
                            var11.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 + 24 * (var1 >> 1), var11, this.options.getAsString(var11)
                        )
                    );
            }

            var1++;
        }

        this.buttons.add(new ButtonWidget(200, this.width / 2 - 155, this.height / 6 + 168, 150, 20, I18n.translate("gui.done")));
        ButtonWidget var8 = new ButtonWidget(201, this.width / 2 + 5, this.height / 6 + 168, 150, 20, I18n.translate("options.stream.ingestSelection"));
        var8.active = this.minecraft.getTwitchStream().isReadyToBroadcast() && this.minecraft.getTwitchStream().getServers().length > 0
            || this.minecraft.getTwitchStream().isIngestTesting();
        this.buttons.add(var8);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                GameOptions__Option var2 = ((OptionButtonWidget)var1).getOption();
                this.options.set(var2, 1);
                var1.message = this.options.getAsString(GameOptions__Option.byId(var1.id));
                if (this.minecraft.getTwitchStream().isBroadcasting()
                    && var2 != GameOptions__Option.STREAM_CHAT_ENABLED
                    && var2 != GameOptions__Option.STREAM_CHAT_USER_FILTER) {
                    this.warning = true;
                }
            } else if (var1 instanceof OptionSliderWidget) {
                if (var1.id == GameOptions__Option.STREAM_VOLUME_MIC.getId()) {
                    this.minecraft.getTwitchStream().updateVolume();
                } else if (var1.id == GameOptions__Option.STREAM_VOLUME_SYSTEM.getId()) {
                    this.minecraft.getTwitchStream().updateVolume();
                } else if (this.minecraft.getTwitchStream().isBroadcasting()) {
                    this.warning = true;
                }
            }

            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 201) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new StreamIngestScreen(this));
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        this.drawCenteredString(this.textRenderer, this.chatTitle, this.width / 2, this.chatTitleY, 16777215);
        if (this.warning) {
            this.drawCenteredString(
                this.textRenderer, Formatting.RED + I18n.translate("options.stream.changes"), this.width / 2, 20 + this.textRenderer.fontHeight, 16777215
            );
        }

        super.render(var1, var2, var3);
    }
}

