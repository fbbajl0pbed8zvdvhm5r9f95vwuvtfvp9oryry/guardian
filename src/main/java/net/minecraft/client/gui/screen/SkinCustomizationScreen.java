package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.Option;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class SkinCustomizationScreen extends Screen {
    private final Screen parent;
    private String title;

    public SkinCustomizationScreen(Screen screen) {
        this.parent = screen;
    }

    @Override
    protected void init() {
        int i = 0;
        this.title = I18n.translate("options.skinCustomisation.title");

        for (PlayerModelPart playerModelPart : PlayerModelPart.values()) {
            this.addButton(
                new SkinCustomizationScreen.ModelPartButtonWidget(this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1), 150, 20, playerModelPart)
            );
            i++;
        }

        this.addButton(
            new OptionButtonWidget(
                this.width / 2 - 155 + i % 2 * 160,
                this.height / 6 + 24 * (i >> 1),
                150,
                20,
                Option.MAIN_HAND,
                Option.MAIN_HAND.m_98884569(this.minecraft.options)
            ) {
                @Override
                public void click(double d, double e) {
                    Option.MAIN_HAND.m_43844856(SkinCustomizationScreen.this.minecraft.options, 1);
                    SkinCustomizationScreen.this.minecraft.options.save();
                    this.setMessage(Option.MAIN_HAND.m_98884569(SkinCustomizationScreen.this.minecraft.options));
                    SkinCustomizationScreen.this.minecraft.options.syncClientSettings();
                }
            }
        );
        if (++i % 2 == 1) {
            i++;
        }

        this.addButton(new ButtonWidget(this.width / 2 - 100, this.height / 6 + 24 * (i >> 1), I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                SkinCustomizationScreen.this.minecraft.openScreen(SkinCustomizationScreen.this.parent);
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
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(i, j, f);
    }

    private String getButtonLabel(PlayerModelPart playerModelPart) {
        String string;
        if (this.minecraft.options.getPlayerModelParts().contains(playerModelPart)) {
            string = I18n.translate("options.on");
        } else {
            string = I18n.translate("options.off");
        }

        return playerModelPart.getName().getFormattedString() + ": " + string;
    }

    @Environment(EnvType.CLIENT)
    class ModelPartButtonWidget extends ButtonWidget {
        private final PlayerModelPart part;

        private ModelPartButtonWidget(int i, int j, int k, int l, PlayerModelPart playerModelPart) {
            super(i, j, k, l, SkinCustomizationScreen.this.getButtonLabel(playerModelPart));
            this.part = playerModelPart;
        }

        @Override
        public void click(double d, double e) {
            SkinCustomizationScreen.this.minecraft.options.togglePlayerModelPart(this.part);
            this.setMessage(SkinCustomizationScreen.this.getButtonLabel(this.part));
        }
    }
}

