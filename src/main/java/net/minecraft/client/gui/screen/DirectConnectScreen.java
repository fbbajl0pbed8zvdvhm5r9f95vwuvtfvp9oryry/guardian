package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class DirectConnectScreen extends Screen {
    private ButtonWidget f_57492814;
    private final Screen parent;
    private final ServerListEntry server;
    private TextFieldWidget serverField;

    public DirectConnectScreen(Screen screen, ServerListEntry serverListEntry) {
        this.parent = screen;
        this.server = serverListEntry;
    }

    @Override
    public void tick() {
        this.serverField.tick();
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.f_57492814 = this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, I18n.translate("selectServer.select")) {
            @Override
            public void click(double d, double e) {
                DirectConnectScreen.this.m_93307596();
            }
        });
        this.addButton(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                DirectConnectScreen.this.parent.confirmResult(false, 0);
            }
        });
        this.serverField = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 100, 116, 200, 20);
        this.serverField.setMaxLength(128);
        this.serverField.setFocused(true);
        this.serverField.setText(this.minecraft.options.lastServer);
        this.children.add(this.serverField);
        this.setFocused(this.serverField);
        this.m_00619294();
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.serverField.getText();
        this.init(minecraft, i, j);
        this.serverField.setText(string);
    }

    private void m_93307596() {
        this.server.ip = this.serverField.getText();
        this.parent.confirmResult(true, 0);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        this.minecraft.options.lastServer = this.serverField.getText();
        this.minecraft.options.save();
    }

    @Override
    public boolean charTyped(char c, int i) {
        if (this.serverField.charTyped(c, i)) {
            this.m_00619294();
            return true;
        } else {
            return false;
        }
    }

    private void m_00619294() {
        this.f_57492814.active = !this.serverField.getText().isEmpty() && this.serverField.getText().split(":").length > 0;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i != 257 && i != 335) {
            if (super.keyPressed(i, j, k)) {
                this.m_00619294();
                return true;
            } else {
                return false;
            }
        } else {
            if (this.f_57492814.active) {
                this.m_93307596();
            }

            return true;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("selectServer.direct"), this.width / 2, 20, 16777215);
        this.drawString(this.textRenderer, I18n.translate("addServer.enterIp"), this.width / 2 - 100, 100, 10526880);
        this.serverField.render(i, j, f);
        super.render(i, j, f);
    }
}

