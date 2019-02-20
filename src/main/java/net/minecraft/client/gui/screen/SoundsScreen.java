package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.sound.SoundCategory;
import net.minecraft.unmapped.C_22278918;

@Environment(EnvType.CLIENT)
public class SoundsScreen extends Screen {
    private final Screen parent;
    private final GameOptions options;
    protected String name = "Options";

    public SoundsScreen(Screen screen, GameOptions gameOptions) {
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    protected void init() {
        this.name = I18n.translate("options.sounds.title");
        int i = 0;
        this.addButton(new C_22278918(this.minecraft, this.width / 2 - 155 + i % 2 * 160, this.height / 6 - 12 + 24 * (i >> 1), SoundCategory.MASTER, 310));
        i += 2;

        for (SoundCategory soundCategory : SoundCategory.values()) {
            if (soundCategory != SoundCategory.MASTER) {
                this.addButton(new C_22278918(this.minecraft, this.width / 2 - 155 + i % 2 * 160, this.height / 6 - 12 + 24 * (i >> 1), soundCategory, 150));
                i++;
            }
        }

        this.addButton(
            new OptionButtonWidget(
                this.width / 2 - 75, this.height / 6 - 12 + 24 * (++i >> 1), 150, 20, Option.SHOW_SUBTITLES, Option.SHOW_SUBTITLES.m_71416015(this.options)
            ) {
                @Override
                public void click(double d, double e) {
                    Option.SHOW_SUBTITLES.m_79837481(SoundsScreen.this.minecraft.options);
                    this.setMessage(Option.SHOW_SUBTITLES.m_71416015(SoundsScreen.this.minecraft.options));
                    SoundsScreen.this.minecraft.options.save();
                }
            }
        );
        this.addButton(new ButtonWidget(this.width / 2 - 100, this.height / 6 + 168, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                SoundsScreen.this.minecraft.openScreen(SoundsScreen.this.parent);
            }
        });
    }

    @Override
    public void removed() {
        this.minecraft.options.save();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.name, this.width / 2, 15, 16777215);
        super.render(i, j, f);
    }
}

