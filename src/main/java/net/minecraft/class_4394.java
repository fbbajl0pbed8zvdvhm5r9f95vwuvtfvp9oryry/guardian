package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class class_4394 extends RealmsScreen {
    private final RealmsScreen field_19874;
    private String field_19875;
    private String field_19876;

    public class_4394(class_4355 exception, RealmsScreen realmsScreen) {
        this.field_19874 = realmsScreen;
        this.method_21280(exception);
    }

    public class_4394(String string, RealmsScreen realmsScreen) {
        this.field_19874 = realmsScreen;
        this.method_21282(string);
    }

    public class_4394(String string, String string2, RealmsScreen realmsScreen) {
        this.field_19874 = realmsScreen;
        this.method_21283(string, string2);
    }

    private void method_21280(class_4355 exception) {
        if (exception.field_19606 == -1) {
            this.field_19875 = "An error occurred (" + exception.field_19604 + "):";
            this.field_19876 = exception.field_19605;
        } else {
            this.field_19875 = "Realms (" + exception.field_19606 + "):";
            String string = "mco.errorMessage." + exception.field_19606;
            String string2 = getLocalizedString(string);
            this.field_19876 = string2.equals(string) ? exception.field_19607 : string2;
        }
    }

    private void method_21282(String string) {
        this.field_19875 = "An error occurred: ";
        this.field_19876 = string;
    }

    private void method_21283(String string, String string2) {
        this.field_19875 = string;
        this.field_19876 = string2;
    }

    @Override
    public void init() {
        Realms.narrateNow(this.field_19875 + ": " + this.field_19876);
        this.buttonsAdd(new RealmsButton(10, this.width() / 2 - 100, this.height() - 52, 200, 20, "Ok") {
            @Override
            public void onPress() {
                Realms.setScreen(class_4394.this.field_19874);
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.field_19875, this.width() / 2, 80, 16777215);
        this.drawCenteredString(this.field_19876, this.width() / 2, 100, 16711680);
        super.render(i, j, f);
    }
}

