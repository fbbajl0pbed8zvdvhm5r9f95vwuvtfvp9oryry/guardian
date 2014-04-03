package net.minecraft.client;

import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5023;
import net.minecraft.class_5047;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5022 extends Screen {
    private static final Logger field_22683 = LogManager.getLogger();
    private final class_5053 field_22684;
    private class_5081 field_22685;
    private List field_22686 = Collections.emptyList();
    private class_5024 field_22687;
    private int field_22688 = -1;
    private ButtonWidget field_22689;
    private boolean field_22690;

    public class_5022(class_5053 var1, class_5081 var2, boolean var3) {
        this.field_22684 = var1;
        this.field_22685 = var2;
        this.field_22690 = var3;
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22687 = new class_5024(this);
        boolean var1 = this.field_22690;
        class_5047.field_22791.submit(new class_5023(this, var1));
        this.method_22084();
    }

    private void method_22084() {
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 + 6, this.field_22536 - 52, 153, 20, I18n.translate("gui.cancel")));
        this.field_22537
            .add(
                this.field_22689 = new ButtonWidget(1, this.field_22535 / 2 - 154, this.field_22536 - 52, 153, 20, I18n.translate("mco.template.button.select"))
            );
    }

    @Override
    public void method_21936() {
        super.method_21936();
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.method_22088();
            } else if (var1.id == 0) {
                this.method_22086();
            } else {
                this.field_22687.method_22064(var1);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.method_22086();
        }
    }

    private void method_22086() {
        this.field_22684.method_22237(null);
        this.field_22534.setScreen(this.field_22684);
    }

    private void method_22088() {
        if (this.field_22688 >= 0 && this.field_22688 < this.field_22686.size()) {
            this.field_22684.method_22237(this.field_22686.get(this.field_22688));
            this.field_22534.setScreen(this.field_22684);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.field_22687.method_22059(var1, var2, var3);
        String var4 = "";
        if (this.field_22690) {
            var4 = I18n.translate("mco.template.title.minigame");
        } else {
            var4 = I18n.translate("mco.template.title");
        }

        this.method_21881(this.field_22540, var4, this.field_22535 / 2, 20, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

