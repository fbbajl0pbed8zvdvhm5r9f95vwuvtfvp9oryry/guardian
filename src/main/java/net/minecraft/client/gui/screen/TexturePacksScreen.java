package net.minecraft.client.gui.screen;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Minecraft__OS;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.locale.Language;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class TexturePacksScreen extends Screen {
    protected Screen parent;
    private int cooldown = -1;
    private String texturePacksDir = "";
    private TexturePacksScreen__TexturePackList texturePacks;
    private GameOptions options;

    public TexturePacksScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        this.buttons.add(new OptionButtonWidget(5, this.width / 2 - 154, this.height - 48, var1.translate("texturePack.openFolder")));
        this.buttons.add(new OptionButtonWidget(6, this.width / 2 + 4, this.height - 48, var1.translate("gui.done")));
        this.minecraft.texturePacks.reload();
        this.texturePacksDir = new File(Minecraft.getWorkingDirectory(), "texturepacks").getAbsolutePath();
        this.texturePacks = new TexturePacksScreen__TexturePackList(this);
        this.texturePacks.setScrollButtonIds(this.buttons, 7, 8);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 5) {
                if (Minecraft.getOs() == Minecraft__OS.MACOS) {
                    try {
                        this.minecraft.getLogger().info(this.texturePacksDir);
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", this.texturePacksDir});
                        return;
                    } catch (IOException var7) {
                        var7.printStackTrace();
                    }
                } else if (Minecraft.getOs() == Minecraft__OS.WINDOWS) {
                    String var2 = String.format("cmd.exe /C start \"Open file\" \"%s\"", this.texturePacksDir);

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
                    var3.getMethod("browse", URI.class).invoke(var4, new File(Minecraft.getWorkingDirectory(), "texturepacks").toURI());
                } catch (Throwable var5) {
                    var5.printStackTrace();
                    var8 = true;
                }

                if (var8) {
                    this.minecraft.getLogger().info("Opening via system class!");
                    Sys.openURL("file://" + this.texturePacksDir);
                }
            } else if (var1.id == 6) {
                this.minecraft.textureManager.reload();
                this.options.save();
                this.minecraft.openScreen(this.parent);
            } else {
                this.texturePacks.buttonClicked(var1);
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
        this.texturePacks.render(var1, var2, var3);
        if (this.cooldown <= 0) {
            this.minecraft.texturePacks.reload();
            this.cooldown += 20;
        }

        Language var4 = Language.getInstance();
        this.drawCenteredString(this.textRenderer, var4.translate("texturePack.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, var4.translate("texturePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        super.tick();
        this.cooldown--;
    }
}

