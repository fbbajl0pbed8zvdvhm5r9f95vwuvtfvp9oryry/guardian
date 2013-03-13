package net.minecraft.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class class_4526 extends Screen {
    protected class_1482 field_22345;
    private int field_22346 = -1;
    private class_4527 field_22347;
    private OptionButtonWidget field_22348;
    private class_4528 field_22349;
    private List field_22350;
    private String field_22351;
    private String field_22352;

    public class_4526(class_1482 var1, List var2, class_4528 var3, String var4, String var5) {
        this.field_22345 = var1;
        this.field_22350 = var2;
        this.field_22349 = var3;
        this.field_22351 = var4;
        this.field_22352 = var5;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.add(this.field_22348 = new OptionButtonWidget(6, this.width / 2 - 75, this.height - 38, var1.translate("gui.done")));
        this.field_22347 = new class_4527(this);
        this.field_22347.method_1059(this.buttons, 7, 8);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            switch (var1.id) {
                case 5:
                    break;
                case 6:
                    this.field_22345.method_21776(this.field_22349, this.field_22351, this.field_22352);
                    this.mc.openScreen(this.field_22345);
                    break;
                default:
                    this.field_22347.buttonClicked(var1);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.field_22347.render(var1, var2, var3);
        if (this.field_22346 <= 0) {
            this.mc.texturePackManager.method_1687();
            this.field_22346 += 20;
        }

        Language var4 = Language.getInstance();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.create.world.location.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, "(" + var4.translate("mco.create.world.location.warning") + ")", this.width / 2, this.height - 56, 8421504);
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        super.tick();
        this.field_22346--;
    }
}

