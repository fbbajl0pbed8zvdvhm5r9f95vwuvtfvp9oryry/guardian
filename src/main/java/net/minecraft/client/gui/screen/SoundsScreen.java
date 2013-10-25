package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1816;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.GameOptions;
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
    public void method_21947() {
        int var1 = 0;
        this.name = I18n.translate("options.sounds.title");
        this.off = I18n.translate("options.off");
        this.field_22537
            .add(
                new class_1816(
                    this,
                    SoundCategory.MASTER.getId(),
                    this.field_22535 / 2 - 155 + var1 % 2 * 160,
                    this.field_22536 / 6 - 12 + 24 * (var1 >> 1),
                    SoundCategory.MASTER,
                    true
                )
            );
        var1 += 2;

        for (SoundCategory var5 : SoundCategory.values()) {
            if (var5 != SoundCategory.MASTER) {
                this.field_22537
                    .add(
                        new class_1816(
                            this, var5.getId(), this.field_22535 / 2 - 155 + var1 % 2 * 160, this.field_22536 / 6 - 12 + 24 * (var1 >> 1), var5, false
                        )
                    );
                var1++;
            }
        }

        this.field_22537.add(new ButtonWidget(200, this.field_22535 / 2 - 100, this.field_22536 / 6 + 168, I18n.translate("gui.done")));
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 200) {
                this.field_22534.options.save();
                this.field_22534.setScreen(this.parent);
            }
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.name, this.field_22535 / 2, 15, 16777215);
        super.method_21925(var1, var2, var3);
    }

    protected String getVolume(SoundCategory var1) {
        float var2 = this.options.getSoundVolume(var1);
        return var2 == 0.0F ? this.off : (int)(var2 * 100.0F) + "%";
    }
}

