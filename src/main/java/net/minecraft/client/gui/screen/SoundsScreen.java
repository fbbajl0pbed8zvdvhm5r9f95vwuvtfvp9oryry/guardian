package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_10331675;
import net.minecraft.unmapped.C_22278918;

@Environment(EnvType.CLIENT)
public class SoundsScreen extends Screen {
    private final Screen parent;
    private final GameOptions options;

    public SoundsScreen(Screen screen, GameOptions gameOptions) {
        super(new TranslatableText("options.sounds.title"));
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    protected void init() {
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
            new C_10331675(
                this.width / 2 - 75,
                this.height / 6 - 12 + 24 * (++i >> 1),
                150,
                20,
                Option.SHOW_SUBTITLES,
                Option.SHOW_SUBTITLES.m_71416015(this.options),
                c_01559903 -> {
                    Option.SHOW_SUBTITLES.m_79837481(this.minecraft.options);
                    c_01559903.setMessage(Option.SHOW_SUBTITLES.m_71416015(this.minecraft.options));
                    this.minecraft.options.save();
                }
            )
        );
        this.addButton(
            new C_01559903(
                this.width / 2 - 100, this.height / 6 + 168, 200, 20, I18n.translate("gui.done"), c_01559903 -> this.minecraft.openScreen(this.parent)
            )
        );
    }

    @Override
    public void removed() {
        this.minecraft.options.save();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 15, 16777215);
        super.render(i, j, f);
    }
}

