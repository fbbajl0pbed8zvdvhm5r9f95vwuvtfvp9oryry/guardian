package net.minecraft.client.gui.screen;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class DirectConnectScreen extends Screen {
    private C_01559903 f_57492814;
    private final ServerListEntry server;
    private TextFieldWidget serverField;
    private final BooleanConsumer f_57809994;

    public DirectConnectScreen(BooleanConsumer booleanConsumer, ServerListEntry serverListEntry) {
        super(new TranslatableText("selectServer.direct"));
        this.server = serverListEntry;
        this.f_57809994 = booleanConsumer;
    }

    @Override
    public void tick() {
        this.serverField.tick();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (this.m_47978329() != this.serverField || i != 257 && i != 335) {
            return super.keyPressed(i, j, k);
        }

        this.m_93307596();
        return true;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.f_57492814 = this.addButton(
            new C_01559903(this.width / 2 - 100, this.height / 4 + 96 + 12, 200, 20, I18n.translate("selectServer.select"), c_01559903 -> this.m_93307596())
        );
        this.addButton(
            new C_01559903(this.width / 2 - 100, this.height / 4 + 120 + 12, 200, 20, I18n.translate("gui.cancel"), c_01559903 -> this.f_57809994.accept(false))
        );
        this.serverField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 116, 200, 20, I18n.translate("addServer.enterIp"));
        this.serverField.setMaxLength(128);
        this.serverField.setFocused(true);
        this.serverField.setText(this.minecraft.options.lastServer);
        this.serverField.setResponder(string -> this.m_00619294());
        this.children.add(this.serverField);
        this.m_53778949(this.serverField);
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
        this.f_57809994.accept(true);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        this.minecraft.options.lastServer = this.serverField.getText();
        this.minecraft.options.save();
    }

    private void m_00619294() {
        this.f_57492814.active = !this.serverField.getText().isEmpty() && this.serverField.getText().split(":").length > 0;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 20, 16777215);
        this.drawString(this.textRenderer, I18n.translate("addServer.enterIp"), this.width / 2 - 100, 100, 10526880);
        this.serverField.render(i, j, f);
        super.render(i, j, f);
    }
}

