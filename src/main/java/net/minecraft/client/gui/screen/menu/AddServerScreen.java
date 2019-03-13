package net.minecraft.client.gui.screen.menu;

import java.net.IDN;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.StringUtils;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class AddServerScreen extends Screen {
    private C_01559903 f_67403220;
    private final Screen parent;
    private final ServerListEntry server;
    private TextFieldWidget addressField;
    private TextFieldWidget serverNameField;
    private C_01559903 resourcePackButton;
    private final Predicate<String> addressFilter = string -> {
        if (StringUtils.isStringEmpty(string)) {
            return true;
        }

        String[] strings = string.split(":");
        if (strings.length == 0) {
            return true;
        }

        try {
            String string2 = IDN.toASCII(strings[0]);
            return true;
        } catch (IllegalArgumentException illegalArgumentException) {
            return false;
        }
    };

    public AddServerScreen(Screen screen, ServerListEntry serverListEntry) {
        this.parent = screen;
        this.server = serverListEntry;
    }

    @Override
    public void tick() {
        this.serverNameField.tick();
        this.addressField.tick();
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.serverNameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 66, 200, 20);
        this.serverNameField.setFocused(true);
        this.serverNameField.setText(this.server.name);
        this.serverNameField.setResponder(this::m_61281782);
        this.children.add(this.serverNameField);
        this.addressField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 106, 200, 20);
        this.addressField.setMaxLength(128);
        this.addressField.setText(this.server.ip);
        this.addressField.setFilter(this.addressFilter);
        this.addressField.setResponder(this::m_61281782);
        this.children.add(this.addressField);
        this.resourcePackButton = this.addButton(
            new C_01559903(
                this.width / 2 - 100,
                this.height / 4 + 72,
                I18n.translate("addServer.resourcePack") + ": " + this.server.getResourcePackStatus().getMessage().getFormattedString()
            ) {
                @Override
                public void m_83430595() {
                    AddServerScreen.this.server
                        .setResourcePackStatus(
                            ServerListEntry.ResourcePackStatus.values()[(AddServerScreen.this.server.getResourcePackStatus().ordinal() + 1)
                                % ServerListEntry.ResourcePackStatus.values().length]
                        );
                    AddServerScreen.this.resourcePackButton
                        .setMessage(
                            I18n.translate("addServer.resourcePack")
                                + ": "
                                + AddServerScreen.this.server.getResourcePackStatus().getMessage().getFormattedString()
                        );
                }
            }
        );
        this.f_67403220 = this.addButton(new C_01559903(this.width / 2 - 100, this.height / 4 + 96 + 18, I18n.translate("addServer.add")) {
            @Override
            public void m_83430595() {
                AddServerScreen.this.m_75145233();
            }
        });
        this.addButton(new C_01559903(this.width / 2 - 100, this.height / 4 + 120 + 18, I18n.translate("gui.cancel")) {
            @Override
            public void m_83430595() {
                AddServerScreen.this.parent.confirmResult(false, 0);
            }
        });
        this.close();
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.addressField.getText();
        String string2 = this.serverNameField.getText();
        this.init(minecraft, i, j);
        this.addressField.setText(string);
        this.serverNameField.setText(string2);
    }

    private void m_61281782(String string) {
        this.close();
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    private void m_75145233() {
        this.server.name = this.serverNameField.getText();
        this.server.ip = this.addressField.getText();
        this.parent.confirmResult(true, 0);
    }

    @Override
    public void close() {
        this.f_67403220.active = !this.addressField.getText().isEmpty()
            && this.addressField.getText().split(":").length > 0
            && !this.serverNameField.getText().isEmpty();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("addServer.title"), this.width / 2, 17, 16777215);
        this.drawString(this.textRenderer, I18n.translate("addServer.enterName"), this.width / 2 - 100, 53, 10526880);
        this.drawString(this.textRenderer, I18n.translate("addServer.enterIp"), this.width / 2 - 100, 94, 10526880);
        this.serverNameField.render(i, j, f);
        this.addressField.render(i, j, f);
        super.render(i, j, f);
    }
}

