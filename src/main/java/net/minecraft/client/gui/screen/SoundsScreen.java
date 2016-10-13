package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SoundsScreen extends Screen {
    private final Screen parent;
    private final GameOptions options;
    protected String name = "Options";
    private String off;

    public SoundsScreen(Screen screen, GameOptions gameOptions) {
        this.parent = screen;
        this.options = gameOptions;
    }

    @Override
    public void init() {
        this.name = I18n.translate("options.sounds.title");
        this.off = I18n.translate("options.off");
        int i = 0;
        this.buttons
            .add(
                new SoundsScreen.SoundSliderWidget(
                    SoundCategory.MASTER.ordinal(), this.width / 2 - 155 + i % 2 * 160, this.height / 6 - 12 + 24 * (i >> 1), SoundCategory.MASTER, true
                )
            );
        i += 2;

        for (SoundCategory soundCategory : SoundCategory.values()) {
            if (soundCategory != SoundCategory.MASTER) {
                this.buttons
                    .add(
                        new SoundsScreen.SoundSliderWidget(
                            soundCategory.ordinal(), this.width / 2 - 155 + i % 2 * 160, this.height / 6 - 12 + 24 * (i >> 1), soundCategory, false
                        )
                    );
                i++;
            }
        }

        this.buttons
            .add(
                new OptionButtonWidget(
                    201,
                    this.width / 2 - 75,
                    this.height / 6 - 12 + 24 * (++i >> 1),
                    GameOptions.Option.SHOW_SUBTITLES,
                    this.options.getAsString(GameOptions.Option.SHOW_SUBTITLES)
                )
            );
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, I18n.translate("gui.done")));
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (i == 1) {
            this.minecraft.options.save();
        }

        super.keyPressed(c, i);
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            } else if (buttonWidget.id == 201) {
                this.minecraft.options.set(GameOptions.Option.SHOW_SUBTITLES, 1);
                buttonWidget.message = this.minecraft.options.getAsString(GameOptions.Option.SHOW_SUBTITLES);
                this.minecraft.options.save();
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.name, this.width / 2, 15, 16777215);
        super.render(i, j, f);
    }

    protected String getVolume(SoundCategory soundCategory) {
        float f = this.options.getSoundCategoryVolume(soundCategory);
        return f == 0.0F ? this.off : (int)(f * 100.0F) + "%";
    }

    @Environment(EnvType.CLIENT)
    class SoundSliderWidget extends ButtonWidget {
        private final SoundCategory soundCatergory;
        private final String widgetName;
        public float sliderButtonPos = 1.0F;
        public boolean dragging;

        public SoundSliderWidget(int i, int j, int k, SoundCategory soundCategory, boolean bl) {
            super(i, j, k, bl ? 310 : 150, 20, "");
            this.soundCatergory = soundCategory;
            this.widgetName = I18n.translate("soundCategory." + soundCategory.getName());
            this.message = this.widgetName + ": " + SoundsScreen.this.getVolume(soundCategory);
            this.sliderButtonPos = SoundsScreen.this.options.getSoundCategoryVolume(soundCategory);
        }

        @Override
        protected int getYImage(boolean bl) {
            return 0;
        }

        @Override
        protected void renderBackground(Minecraft minecraft, int i, int j) {
            if (this.visible) {
                if (this.dragging) {
                    this.sliderButtonPos = (float)(i - (this.x + 4)) / (this.width - 8);
                    this.sliderButtonPos = MathHelper.clamp(this.sliderButtonPos, 0.0F, 1.0F);
                    minecraft.options.setSoundCategoryVolume(this.soundCatergory, this.sliderButtonPos);
                    minecraft.options.save();
                    this.message = this.widgetName + ": " + SoundsScreen.this.getVolume(this.soundCatergory);
                }

                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.drawTexture(this.x + (int)(this.sliderButtonPos * (this.width - 8)), this.y, 0, 66, 4, 20);
                this.drawTexture(this.x + (int)(this.sliderButtonPos * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
            }
        }

        @Override
        public boolean mouseClicked(Minecraft minecraft, int i, int j) {
            if (super.mouseClicked(minecraft, i, j)) {
                this.sliderButtonPos = (float)(i - (this.x + 4)) / (this.width - 8);
                this.sliderButtonPos = MathHelper.clamp(this.sliderButtonPos, 0.0F, 1.0F);
                minecraft.options.setSoundCategoryVolume(this.soundCatergory, this.sliderButtonPos);
                minecraft.options.save();
                this.message = this.widgetName + ": " + SoundsScreen.this.getVolume(this.soundCatergory);
                this.dragging = true;
                return true;
            } else {
                return false;
            }
        }

        @Override
        public void playClickSound(SoundManager soundManager) {
        }

        @Override
        public void mouseReleased(int i, int j) {
            if (this.dragging) {
                SoundsScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }

            this.dragging = false;
        }
    }
}

