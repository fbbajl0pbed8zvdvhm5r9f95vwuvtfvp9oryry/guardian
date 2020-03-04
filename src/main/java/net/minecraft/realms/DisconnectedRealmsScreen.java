package net.minecraft.realms;

import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class DisconnectedRealmsScreen extends RealmsScreen {
    private final String title;
    private final Component reason;
    private List<String> lines;
    private final Screen parent;
    private int textHeight;

    public DisconnectedRealmsScreen(Screen screen, String string, Component component) {
        this.parent = screen;
        this.title = I18n.get(string);
        this.reason = component;
    }

    public void init() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setConnectedToRealms(false);
        minecraft.getClientPackSource().clearServerPack();
        NarrationHelper.now(this.title + ": " + this.reason.getString());
        this.lines = this.font.split(this.reason.getColoredString(), this.width - 50);
        int var10001 = this.lines.size();
        this.font.getClass();
        this.textHeight = var10001 * 9;
        int var10003 = this.width / 2 - 100;
        int var10004 = this.height / 2 + this.textHeight / 2;
        this.font.getClass();
        this.addButton(new Button(var10003, var10004 + 9, 200, 20, I18n.get("gui.back"), (button) -> {
            Minecraft.getInstance().setScreen(this.parent);
        }));
    }

    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Minecraft.getInstance().setScreen(this.parent);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    public void render(int i, int j, float f) {
        this.renderBackground();
        Font var10001 = this.font;
        String var10002 = this.title;
        int var10003 = this.width / 2;
        int var10004 = this.height / 2 - this.textHeight / 2;
        this.font.getClass();
        this.drawCenteredString(var10001, var10002, var10003, var10004 - 9 * 2, 11184810);
        int k = this.height / 2 - this.textHeight / 2;
        if (this.lines != null) {
            for(Iterator var5 = this.lines.iterator(); var5.hasNext(); k += 9) {
                String string = (String)var5.next();
                this.drawCenteredString(this.font, string, this.width / 2, k, 16777215);
                this.font.getClass();
            }
        }

        super.render(i, j, f);
    }
}

