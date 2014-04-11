package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class DirectConnectScreen extends Screen {
    private final Screen parent;
    private final ServerInfo info;
    private TextFieldWidget serverField;

    public DirectConnectScreen(Screen var1, ServerInfo var2) {
        this.parent = var1;
        this.info = var2;
    }

    @Override
    public void method_21936() {
        this.serverField.tick();
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, this.field_22536 / 4 + 96 + 12, I18n.translate("selectServer.select")));
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, this.field_22536 / 4 + 120 + 12, I18n.translate("gui.cancel")));
        this.serverField = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 100, 116, 200, 20);
        this.serverField.setMaxLength(128);
        this.serverField.setFocused(true);
        this.serverField.setText(this.field_22534.options.lastServer);
        ((ButtonWidget)this.field_22537.get(0)).field_22511 = this.serverField.getText().length() > 0 && this.serverField.getText().split(":").length > 0;
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
        this.field_22534.options.lastServer = this.serverField.getText();
        this.field_22534.options.save();
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.parent.confirmResult(false, 0);
            } else if (var1.id == 0) {
                this.info.address = this.serverField.getText();
                this.parent.confirmResult(true, 0);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (this.serverField.keyPressed(var1, var2)) {
            ((ButtonWidget)this.field_22537.get(0)).field_22511 = this.serverField.getText().length() > 0 && this.serverField.getText().split(":").length > 0;
        } else if (var2 == 28 || var2 == 156) {
            this.method_21930((ButtonWidget)this.field_22537.get(0));
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.serverField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("selectServer.direct"), this.field_22535 / 2, 20, 16777215);
        this.method_21884(this.field_22540, I18n.translate("addServer.enterIp"), this.field_22535 / 2 - 100, 100, 10526880);
        this.serverField.render();
        super.method_21925(var1, var2, var3);
    }
}

