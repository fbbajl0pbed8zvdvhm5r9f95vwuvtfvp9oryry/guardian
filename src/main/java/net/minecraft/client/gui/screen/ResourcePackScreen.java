package net.minecraft.client.gui.screen;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1663;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.OperatingSystem;
import net.minecraft.util.Util;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class ResourcePackScreen extends Screen {
    protected Screen parent;
    private int field_2249 = -1;
    private class_1663 field_2251;
    private GameOptions field_6026;

    public ResourcePackScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.field_6026 = var2;
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(5, this.width / 2 - 154, this.height - 48, I18n.method_5933("resourcePack.openFolder")));
        this.buttons.add(new OptionButtonWidget(6, this.width / 2 + 4, this.height - 48, I18n.method_5933("gui.done")));
        this.field_2251 = new class_1663(this, this.client.getResourcePackLoader());
        this.field_2251.setButtonIds(7, 8);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 5) {
                File var2 = class_1663.method_5931(this.field_2251).getResourcePackDir();
                String var3 = var2.getAbsolutePath();
                if (Util.method_6318() == OperatingSystem.MACOS) {
                    try {
                        this.client.getLogManager().info(var3);
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", var3});
                        return;
                    } catch (IOException var9) {
                        var9.printStackTrace();
                    }
                } else if (Util.method_6318() == OperatingSystem.WINDOWS) {
                    String var4 = String.format("cmd.exe /C start \"Open file\" \"%s\"", var3);

                    try {
                        Runtime.getRuntime().exec(var4);
                        return;
                    } catch (IOException var8) {
                        var8.printStackTrace();
                    }
                }

                boolean var10 = false;

                try {
                    Class var5 = Class.forName("java.awt.Desktop");
                    Object var6 = var5.getMethod("getDesktop").invoke(null);
                    var5.getMethod("browse", URI.class).invoke(var6, var2.toURI());
                } catch (Throwable var7) {
                    var7.printStackTrace();
                    var10 = true;
                }

                if (var10) {
                    this.client.getLogManager().info("Opening via system class!");
                    Sys.openURL("file://" + var3);
                }
            } else if (var1.id == 6) {
                this.client.setScreen(this.parent);
            } else {
                this.field_2251.buttonClicked(var1);
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        super.mouseReleased(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.field_2251.render(var1, var2, var3);
        if (this.field_2249 <= 0) {
            class_1663.method_5931(this.field_2251).initResourcePacks();
            this.field_2249 = 20;
        }

        this.drawCenteredString(this.textRenderer, I18n.method_5933("resourcePack.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.method_5933("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        super.tick();
        this.field_2249--;
    }
}

