package net.minecraft.client.gui.screen;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0818095;

@Environment(EnvType.CLIENT)
public class DirectConnectScreen extends Screen {
    private C_0818095 f_9265488;
    private final ServerListEntry server;
    private TextFieldWidget serverField;
    private final BooleanConsumer f_3175781;

    public DirectConnectScreen(BooleanConsumer booleanConsumer, ServerListEntry serverListEntry) {
        super(new TranslatableText("selectServer.direct"));
        this.server = serverListEntry;
        this.f_3175781 = booleanConsumer;
    }

    @Override
    public void tick() {
        this.serverField.tick();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (this.getFocused() != this.serverField || i != 257 && i != 335) {
            return super.keyPressed(i, j, k);
        }

        this.m_4627039();
        return true;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.f_9265488 = this.addButton(
            new C_0818095(this.width / 2 - 100, this.height / 4 + 96 + 12, 200, 20, I18n.translate("selectServer.select"), c_0818095 -> this.m_4627039())
        );
        this.addButton(
            new C_0818095(this.width / 2 - 100, this.height / 4 + 120 + 12, 200, 20, I18n.translate("gui.cancel"), c_0818095 -> this.f_3175781.accept(false))
        );
        this.serverField = new TextFieldWidget(this.font, this.width / 2 - 100, 116, 200, 20, I18n.translate("addServer.enterIp"));
        this.serverField.setMaxLength(128);
        this.serverField.setFocused(true);
        this.serverField.setText(this.minecraft.options.lastServer);
        this.serverField.setResponder(string -> this.m_8075714());
        this.children.add(this.serverField);
        this.m_6584723(this.serverField);
        this.m_8075714();
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.serverField.getText();
        this.init(minecraft, i, j);
        this.serverField.setText(string);
    }

    private void m_4627039() {
        this.server.ip = this.serverField.getText();
        this.f_3175781.accept(true);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        this.minecraft.options.lastServer = this.serverField.getText();
        this.minecraft.options.save();
    }

    private void m_8075714() {
        this.f_9265488.active = !this.serverField.getText().isEmpty() && this.serverField.getText().split(":").length > 0;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 20, 16777215);
        this.drawString(this.font, I18n.translate("addServer.enterIp"), this.width / 2 - 100, 100, 10526880);
        this.serverField.render(i, j, f);
        super.render(i, j, f);
    }
}

