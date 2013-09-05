package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.SoundCategory;

@Environment(EnvType.CLIENT)
public class SoundsScreen extends Screen {
    private final Screen parent;
    private final GameOptions options;
    protected String name = "Options";
    private String off;

    public SoundsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        int var1 = 0;
        this.name = I18n.translate("options.sounds.title");
        this.off = I18n.translate("options.off");
        this.buttons
            .add(
                new SoundsScreen__SoundSliderWidget(
                    this,
                    SoundCategory.MASTER.getId(),
                    this.width / 2 - 155 + var1 % 2 * 160,
                    this.height / 6 - 12 + 24 * (var1 >> 1),
                    SoundCategory.MASTER,
                    true
                )
            );
        var1 += 2;

        for (SoundCategory var5 : SoundCategory.values()) {
            if (var5 != SoundCategory.MASTER) {
                this.buttons
                    .add(
                        new SoundsScreen__SoundSliderWidget(
                            this, var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), var5, false
                        )
                    );
                var1++;
            }
        }

        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, I18n.translate("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.name, this.width / 2, 15, 16777215);
        super.render(var1, var2, var3);
    }

    protected String getVolume(SoundCategory var1) {
        float var2 = this.options.getSoundCategoryVolume(var1);
        return var2 == 0.0F ? this.off : (int)(var2 * 100.0F) + "%";
    }
}

