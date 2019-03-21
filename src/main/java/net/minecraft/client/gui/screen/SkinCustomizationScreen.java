package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.Option;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_10331675;

@Environment(EnvType.CLIENT)
public class SkinCustomizationScreen extends Screen {
    private final Screen parent;

    public SkinCustomizationScreen(Screen screen) {
        super(new TranslatableText("options.skinCustomisation.title"));
        this.parent = screen;
    }

    @Override
    protected void init() {
        int i = 0;

        for (PlayerModelPart playerModelPart : PlayerModelPart.values()) {
            this.addButton(
                new C_01559903(
                    this.width / 2 - 155 + i % 2 * 160, this.height / 6 + 24 * (i >> 1), 150, 20, this.getButtonLabel(playerModelPart), c_01559903 -> {
                        this.minecraft.options.togglePlayerModelPart(playerModelPart);
                        c_01559903.setMessage(this.getButtonLabel(playerModelPart));
                    }
                )
            );
            i++;
        }

        this.addButton(
            new C_10331675(
                this.width / 2 - 155 + i % 2 * 160,
                this.height / 6 + 24 * (i >> 1),
                150,
                20,
                Option.MAIN_HAND,
                Option.MAIN_HAND.m_98884569(this.minecraft.options),
                c_01559903 -> {
                    Option.MAIN_HAND.m_43844856(this.minecraft.options, 1);
                    this.minecraft.options.save();
                    c_01559903.setMessage(Option.MAIN_HAND.m_98884569(this.minecraft.options));
                    this.minecraft.options.syncClientSettings();
                }
            )
        );
        if (++i % 2 == 1) {
            i++;
        }

        this.addButton(
            new C_01559903(
                this.width / 2 - 100,
                this.height / 6 + 24 * (i >> 1),
                200,
                20,
                I18n.translate("gui.done"),
                c_01559903 -> this.minecraft.openScreen(this.parent)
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
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 20, 16777215);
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
}

