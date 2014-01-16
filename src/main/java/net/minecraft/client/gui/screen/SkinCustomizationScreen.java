package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class SkinCustomizationScreen extends Screen {
    private final Screen parent;
    private String title;

    public SkinCustomizationScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        int var1 = 0;
        this.title = I18n.translate("options.skinCustomisation.title");

        for (PlayerModelPart var5 : PlayerModelPart.values()) {
            this.buttons
                .add(
                    new SkinCustomizationScreen__ModelPartButtonWidget(
                        this, var5.getIndex(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 + 24 * (var1 >> 1), 150, 20, var5, null
                    )
                );
            var1++;
        }

        if (var1 % 2 == 1) {
            var1++;
        }

        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 24 * (var1 >> 1), I18n.translate("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            } else if (var1 instanceof SkinCustomizationScreen__ModelPartButtonWidget) {
                PlayerModelPart var2 = SkinCustomizationScreen__ModelPartButtonWidget.m_95895340((SkinCustomizationScreen__ModelPartButtonWidget)var1);
                this.minecraft.options.togglePlayerModelPart(var2);
                var1.message = this.getButtonLabel(var2);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }

    private String getButtonLabel(PlayerModelPart var1) {
        String var2;
        if (this.minecraft.options.getPlayerModelParts().contains(var1)) {
            var2 = I18n.translate("options.on");
        } else {
            var2 = I18n.translate("options.off");
        }

        return var1.getName().getFormattedString() + ": " + var2;
    }
}

