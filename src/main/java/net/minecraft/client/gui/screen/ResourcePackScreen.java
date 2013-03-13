package net.minecraft.client.gui.screen;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.class_618;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.OperatingSystem;
import net.minecraft.util.Language;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class ResourcePackScreen extends Screen {
    protected Screen parent;
    private int field_2249 = -1;
    private String field_2250 = "";
    private class_618 field_2251;
    private GameOptions field_6026;

    public ResourcePackScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.field_6026 = var2;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.add(new OptionButtonWidget(5, this.width / 2 - 154, this.height - 48, var1.translate("texturePack.openFolder")));
        this.buttons.add(new OptionButtonWidget(6, this.width / 2 + 4, this.height - 48, var1.translate("gui.done")));
        this.mc.texturePackManager.method_1687();
        this.field_2250 = new File(Minecraft.getGameFolder(), "texturepacks").getAbsolutePath();
        this.field_2251 = new class_618(this);
        this.field_2251.method_1059(this.buttons, 7, 8);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 5) {
                if (Minecraft.method_2940() == OperatingSystem.MACOS) {
                    try {
                        this.mc.getLogManager().info(this.field_2250);
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", this.field_2250});
                        return;
                    } catch (IOException var7) {
                        var7.printStackTrace();
                    }
                } else if (Minecraft.method_2940() == OperatingSystem.WINDOWS) {
                    String var2 = String.format("cmd.exe /C start \"Open file\" \"%s\"", this.field_2250);

                    try {
                        Runtime.getRuntime().exec(var2);
                        return;
                    } catch (IOException var6) {
                        var6.printStackTrace();
                    }
                }

                boolean var8 = false;

                try {
                    Class var3 = Class.forName("java.awt.Desktop");
                    Object var4 = var3.getMethod("getDesktop").invoke(null);
                    var3.getMethod("browse", URI.class).invoke(var4, new File(Minecraft.getGameFolder(), "texturepacks").toURI());
                } catch (Throwable var5) {
                    var5.printStackTrace();
                    var8 = true;
                }

                if (var8) {
                    this.mc.getLogManager().info("Opening via system class!");
                    Sys.openURL("file://" + this.field_2250);
                }
            } else if (var1.id == 6) {
                this.mc.openScreen(this.parent);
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
            this.mc.texturePackManager.method_1687();
            this.field_2249 += 20;
        }

        Language var4 = Language.getInstance();
        this.drawCenteredString(this.textRenderer, var4.translate("texturePack.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, var4.translate("texturePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        super.tick();
        this.field_2249--;
    }
}

