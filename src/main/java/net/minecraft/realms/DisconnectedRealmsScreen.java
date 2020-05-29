package net.minecraft.realms;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

@Environment(EnvType.CLIENT)
public class DisconnectedRealmsScreen extends RealmsScreen {
    private final String title;
    private final Component reason;
    @Nullable
    private List<FormattedText> lines;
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
        this.lines = this.font.split(this.reason, this.width - 50);
        int var10001 = this.lines.size();
        this.font.getClass();
        this.textHeight = var10001 * 9;
        int var10003 = this.width / 2 - 100;
        int var10004 = this.height / 2 + this.textHeight / 2;
        this.font.getClass();
        this.addButton(new Button(var10003, var10004 + 9, 200, 20, CommonComponents.GUI_BACK, (button) -> {
            minecraft.setScreen(this.parent);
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

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderBackground(poseStack);
        Font var10002 = this.font;
        String var10003 = this.title;
        int var10004 = this.width / 2;
        int var10005 = this.height / 2 - this.textHeight / 2;
        this.font.getClass();
        this.drawCenteredString(poseStack, var10002, var10003, var10004, var10005 - 9 * 2, 11184810);
        int k = this.height / 2 - this.textHeight / 2;
        if (this.lines != null) {
            for(Iterator var6 = this.lines.iterator(); var6.hasNext(); k += 9) {
                FormattedText formattedText = (FormattedText)var6.next();
                this.drawCenteredString(poseStack, this.font, formattedText, this.width / 2, k, 16777215);
                this.font.getClass();
            }
        }

        super.render(poseStack, i, j, f);
    }
}

