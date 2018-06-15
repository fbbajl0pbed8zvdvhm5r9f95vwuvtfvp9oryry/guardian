package net.minecraft.client.gui.screen.menu;

import java.net.IDN;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.StringUtils;

@Environment(EnvType.CLIENT)
public class AddServerScreen extends Screen {
    private ButtonWidget f_67403220;
    private final Screen parent;
    private final ServerListEntry server;
    private TextFieldWidget addressField;
    private TextFieldWidget serverNameField;
    private ButtonWidget resourcePackButton;
    private final Predicate<String> addressFilter = new Predicate<String>() {
        public boolean test(@Nullable String string) {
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
    public GuiEventListener getFocused() {
        return this.addressField.isFocused() ? this.addressField : this.serverNameField;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.f_67403220 = this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 18, I18n.translate("addServer.add")) {
            @Override
            public void click(double d, double e) {
                AddServerScreen.this.m_75145233();
            }
        });
        this.addButton(new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 18, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                AddServerScreen.this.parent.confirmResult(false, 0);
            }
        });
        this.resourcePackButton = this.addButton(
            new ButtonWidget(
                2,
                this.width / 2 - 100,
                this.height / 4 + 72,
                I18n.translate("addServer.resourcePack") + ": " + this.server.getResourcePackStatus().getMessage().getFormattedString()
            ) {
                @Override
                public void click(double d, double e) {
                    AddServerScreen.this.server
                        .setResourcePackStatus(
                            ServerListEntry.ResourcePackStatus.values()[(AddServerScreen.this.server.getResourcePackStatus().ordinal() + 1)
                                % ServerListEntry.ResourcePackStatus.values().length]
                        );
                    AddServerScreen.this.resourcePackButton.message = I18n.translate("addServer.resourcePack")
                        + ": "
                        + AddServerScreen.this.server.getResourcePackStatus().getMessage().getFormattedString();
                }
            }
        );
        this.addressField = new TextFieldWidget(1, this.textRenderer, this.width / 2 - 100, 106, 200, 20) {
            @Override
            public void setFocused(boolean bl) {
                super.setFocused(bl);
                if (bl) {
                    AddServerScreen.this.serverNameField.setFocused(false);
                }
            }
        };
        this.addressField.setMaxLength(128);
        this.addressField.setText(this.server.ip);
        this.addressField.setFilter(this.addressFilter);
        this.addressField.setResponder(this::m_61281782);
        this.children.add(this.addressField);
        this.serverNameField = new TextFieldWidget(0, this.textRenderer, this.width / 2 - 100, 66, 200, 20) {
            @Override
            public void setFocused(boolean bl) {
                super.setFocused(bl);
                if (bl) {
                    AddServerScreen.this.addressField.setFocused(false);
                }
            }
        };
        this.serverNameField.setFocused(true);
        this.serverNameField.setText(this.server.name);
        this.serverNameField.setResponder(this::m_61281782);
        this.children.add(this.serverNameField);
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

    private void m_61281782(int i, String string) {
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
    public boolean keyPressed(int i, int j, int k) {
        if (i == 258) {
            if (this.serverNameField.isFocused()) {
                this.addressField.setFocused(true);
            } else {
                this.serverNameField.setFocused(true);
            }

            return true;
        } else {
            if (i != 257 && i != 335) {
                return super.keyPressed(i, j, k);
            }

            this.m_75145233();
            return true;
        }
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

