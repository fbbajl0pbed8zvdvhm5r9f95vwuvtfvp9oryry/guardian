package net.minecraft.client.gui.screen;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.locale.Language;
import net.minecraft.util.Utils;
import net.minecraft.util.Utils__OS;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class ResourcePacksScreen extends Screen {
    protected Screen parent;
    private int cooldown = -1;
    private ResourcePacksScreen__ResourcePackList resourcePacks;
    private GameOptions options;

    public ResourcePacksScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.add(new OptionButtonWidget(5, this.width / 2 - 154, this.height - 48, var1.translate("resourcePack.openFolder")));
        this.buttons.add(new OptionButtonWidget(6, this.width / 2 + 4, this.height - 48, var1.translate("gui.done")));
        this.resourcePacks = new ResourcePacksScreen__ResourcePackList(this, this.minecraft.getResourcePacks());
        this.resourcePacks.setScrollButtonIds(7, 8);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 5) {
                File var2 = ResourcePacksScreen__ResourcePackList.m_33828835(this.resourcePacks).getDirectory();
                String var3 = var2.getAbsolutePath();
                if (Utils.getOS() == Utils__OS.MACOS) {
                    try {
                        this.minecraft.getLogger().info(var3);
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", var3});
                        return;
                    } catch (IOException var9) {
                        var9.printStackTrace();
                    }
                } else if (Utils.getOS() == Utils__OS.WINDOWS) {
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
                    this.minecraft.getLogger().info("Opening via system class!");
                    Sys.openURL("file://" + var3);
                }
            } else if (var1.id == 6) {
                this.minecraft.openScreen(this.parent);
            } else {
                this.resourcePacks.buttonClicked(var1);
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
        this.resourcePacks.render(var1, var2, var3);
        if (this.cooldown <= 0) {
            ResourcePacksScreen__ResourcePackList.m_33828835(this.resourcePacks).load();
            this.cooldown = 20;
        }

        Language var4 = Language.getInstance();
        this.drawCenteredString(this.textRenderer, var4.translate("resourcePack.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, var4.translate("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        super.tick();
        this.cooldown--;
    }
}

