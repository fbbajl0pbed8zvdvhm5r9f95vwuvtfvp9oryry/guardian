package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class class_5034 extends Screen {
    private static final AtomicInteger field_22978 = new AtomicInteger(0);
    private static final Logger field_22754 = LogManager.getLogger();
    private final Screen field_22755;
    private class_5038 field_22756;
    private List field_22757 = Lists.newArrayList();
    private int field_22758 = -1;

    public class_5034(Screen var1) {
        this.field_22755 = var1;
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22756 = new class_5038(this);
        new class_5035(this, "MCO List Invites #" + field_22978.incrementAndGet()).start();
        this.method_22197();
    }

    private void method_22197() {
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 154, this.field_22536 - 52, 153, 20, I18n.translate("mco.invites.button.accept")));
        this.field_22537.add(new ButtonWidget(2, this.field_22535 / 2 + 6, this.field_22536 - 52, 153, 20, I18n.translate("mco.invites.button.reject")));
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 75, this.field_22536 - 28, 153, 20, I18n.translate("gui.back")));
    }

    @Override
    public void method_21936() {
        super.method_21936();
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.method_22201();
            } else if (var1.id == 0) {
                this.field_22534.setScreen(new class_5029(this.field_22755));
            } else if (var1.id == 2) {
                this.method_22199();
            } else {
                this.field_22756.method_22064(var1);
            }
        }
    }

    private void method_22199() {
        if (this.field_22758 >= 0 && this.field_22758 < this.field_22757.size()) {
            new class_5036(this, "MCO Reject Invite #" + field_22978.incrementAndGet()).start();
        }
    }

    private void method_22201() {
        if (this.field_22758 >= 0 && this.field_22758 < this.field_22757.size()) {
            new class_5037(this, "MCO Accept Invite #" + field_22978.incrementAndGet()).start();
        }
    }

    private void method_22202() {
        int var1 = this.field_22758;
        if (this.field_22757.size() - 1 == this.field_22758) {
            this.field_22758--;
        }

        this.field_22757.remove(var1);
        if (this.field_22757.size() == 0) {
            this.field_22758 = -1;
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.field_22756.method_22059(var1, var2, var3);
        this.method_21881(this.field_22540, I18n.translate("mco.invites.title"), this.field_22535 / 2, 20, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

