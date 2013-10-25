package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class OutOfMemoryScreen extends Screen {
    @Override
    public void method_21947() {
        this.field_22537.clear();
        this.field_22537.add(new OptionButtonWidget(0, this.field_22535 / 2 - 155, this.field_22536 / 4 + 120 + 12, I18n.translate("gui.toMenu")));
        this.field_22537.add(new OptionButtonWidget(1, this.field_22535 / 2 - 155 + 160, this.field_22536 / 4 + 120 + 12, I18n.translate("menu.quit")));
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 0) {
            this.field_22534.setScreen(new TitleScreen());
        } else if (var1.id == 1) {
            this.field_22534.scheduleStop();
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, "Out of memory!", this.field_22535 / 2, this.field_22536 / 4 - 60 + 20, 16777215);
        this.method_21884(this.field_22540, "Minecraft has run out of memory.", this.field_22535 / 2 - 140, this.field_22536 / 4 - 60 + 60 + 0, 10526880);
        this.method_21884(
            this.field_22540, "This could be caused by a bug in the game or by the", this.field_22535 / 2 - 140, this.field_22536 / 4 - 60 + 60 + 18, 10526880
        );
        this.method_21884(
            this.field_22540, "Java Virtual Machine not being allocated enough", this.field_22535 / 2 - 140, this.field_22536 / 4 - 60 + 60 + 27, 10526880
        );
        this.method_21884(this.field_22540, "memory.", this.field_22535 / 2 - 140, this.field_22536 / 4 - 60 + 60 + 36, 10526880);
        this.method_21884(
            this.field_22540,
            "To prevent level corruption, the current game has quit.",
            this.field_22535 / 2 - 140,
            this.field_22536 / 4 - 60 + 60 + 54,
            10526880
        );
        this.method_21884(
            this.field_22540,
            "We've tried to free up enough memory to let you go back to",
            this.field_22535 / 2 - 140,
            this.field_22536 / 4 - 60 + 60 + 63,
            10526880
        );
        this.method_21884(
            this.field_22540,
            "the main menu and back to playing, but this may not have worked.",
            this.field_22535 / 2 - 140,
            this.field_22536 / 4 - 60 + 60 + 72,
            10526880
        );
        this.method_21884(
            this.field_22540,
            "Please restart the game if you see this message again.",
            this.field_22535 / 2 - 140,
            this.field_22536 / 4 - 60 + 60 + 81,
            10526880
        );
        super.method_21925(var1, var2, var3);
    }
}

