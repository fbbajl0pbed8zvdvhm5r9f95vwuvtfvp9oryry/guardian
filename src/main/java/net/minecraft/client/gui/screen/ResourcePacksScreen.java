package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.resourcepack.AppliedResourcePackListWidget;
import net.minecraft.client.gui.screen.resourcepack.AvailableResourcePackListWidget;
import net.minecraft.client.gui.screen.resourcepack.CustomResourcePackEntry;
import net.minecraft.client.gui.screen.resourcepack.DefaultResourcePackEntry;
import net.minecraft.client.gui.screen.resourcepack.ResourcePackEntry;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.pack.ResourcePacks;
import net.minecraft.client.resource.pack.ResourcePacks__Entry;
import net.minecraft.util.Utils;
import net.minecraft.util.Utils__OS;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class ResourcePacksScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private Screen parent;
    private List availablePacks;
    private List appliedPacks;
    private AvailableResourcePackListWidget availablePacksWidget;
    private AppliedResourcePackListWidget appliedPacksWidget;
    private boolean changed = false;

    public ResourcePacksScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(2, this.width / 2 - 154, this.height - 48, I18n.translate("resourcePack.openFolder")));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 + 4, this.height - 48, I18n.translate("gui.done")));
        this.availablePacks = Lists.newArrayList();
        this.appliedPacks = Lists.newArrayList();
        ResourcePacks var1 = this.minecraft.getResourcePacks();
        var1.load();
        ArrayList var2 = Lists.newArrayList(var1.getAvailable());
        var2.removeAll(var1.getApplied());

        for (ResourcePacks__Entry var4 : var2) {
            this.availablePacks.add(new CustomResourcePackEntry(this, var4));
        }

        for (ResourcePacks__Entry var6 : Lists.reverse(var1.getApplied())) {
            this.appliedPacks.add(new CustomResourcePackEntry(this, var6));
        }

        this.appliedPacks.add(new DefaultResourcePackEntry(this));
        this.availablePacksWidget = new AvailableResourcePackListWidget(this.minecraft, 200, this.height, this.availablePacks);
        this.availablePacksWidget.setX(this.width / 2 - 4 - 200);
        this.availablePacksWidget.setScrollButtonIds(7, 8);
        this.appliedPacksWidget = new AppliedResourcePackListWidget(this.minecraft, 200, this.height, this.appliedPacks);
        this.appliedPacksWidget.setX(this.width / 2 + 4);
        this.appliedPacksWidget.setScrollButtonIds(7, 8);
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.appliedPacksWidget.handleMouse();
        this.availablePacksWidget.handleMouse();
    }

    public boolean isApplied(ResourcePackEntry var1) {
        return this.appliedPacks.contains(var1);
    }

    public List getSiblingPacks(ResourcePackEntry var1) {
        return this.isApplied(var1) ? this.appliedPacks : this.availablePacks;
    }

    public List getAvailablePacks() {
        return this.availablePacks;
    }

    public List getAppliedPacks() {
        return this.appliedPacks;
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                File var2 = this.minecraft.getResourcePacks().getDirectory();
                String var3 = var2.getAbsolutePath();
                if (Utils.getOS() == Utils__OS.MACOS) {
                    try {
                        LOGGER.info(var3);
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", var3});
                        return;
                    } catch (IOException var9) {
                        LOGGER.error("Couldn't open file", var9);
                    }
                } else if (Utils.getOS() == Utils__OS.WINDOWS) {
                    String var4 = String.format("cmd.exe /C start \"Open file\" \"%s\"", var3);

                    try {
                        Runtime.getRuntime().exec(var4);
                        return;
                    } catch (IOException var8) {
                        LOGGER.error("Couldn't open file", var8);
                    }
                }

                boolean var13 = false;

                try {
                    Class var5 = Class.forName("java.awt.Desktop");
                    Object var6 = var5.getMethod("getDesktop").invoke(null);
                    var5.getMethod("browse", URI.class).invoke(var6, var2.toURI());
                } catch (Throwable var7) {
                    LOGGER.error("Couldn't open link", var7);
                    var13 = true;
                }

                if (var13) {
                    LOGGER.info("Opening via system class!");
                    Sys.openURL("file://" + var3);
                }
            } else if (var1.id == 1) {
                if (this.changed) {
                    ArrayList var10 = Lists.newArrayList();

                    for (ResourcePackEntry var14 : this.appliedPacks) {
                        if (var14 instanceof CustomResourcePackEntry) {
                            var10.add(((CustomResourcePackEntry)var14).getPack());
                        }
                    }

                    Collections.reverse(var10);
                    this.minecraft.getResourcePacks().apply(var10);
                    this.minecraft.options.resourcePacks.clear();

                    for (ResourcePacks__Entry var15 : var10) {
                        this.minecraft.options.resourcePacks.add(var15.getName());
                    }

                    this.minecraft.options.save();
                    this.minecraft.reloadResources();
                }

                this.minecraft.openScreen(this.parent);
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.availablePacksWidget.mouseClicked(var1, var2, var3);
        this.appliedPacksWidget.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        super.mouseReleased(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.drawBackgroundTexture(0);
        this.availablePacksWidget.render(var1, var2, var3);
        this.appliedPacksWidget.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("resourcePack.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.translate("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(var1, var2, var3);
    }

    public void setChanged() {
        this.changed = true;
    }
}

