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
import net.minecraft.client.class_1659;
import net.minecraft.client.gui.screen.resourcepack.AvailableResourcePackListWidget;
import net.minecraft.client.gui.screen.resourcepack.DefaultResourcePackEntryWidget;
import net.minecraft.client.gui.screen.resourcepack.ResourcePackEntryWidget;
import net.minecraft.client.gui.screen.resourcepack.ResourcePackWidget;
import net.minecraft.client.gui.screen.resourcepack.SelectedResourcePackListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.resource.ResourcePackLoader;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.OperatingSystem;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class ResourcePackScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private Screen parent;
    private List availablePackList;
    private List selectedPackList;
    private AvailableResourcePackListWidget availablePacks;
    private SelectedResourcePackListWidget selectedPacks;
    private boolean dirty = false;

    public ResourcePackScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(2, this.width / 2 - 154, this.height - 48, I18n.translate("resourcePack.openFolder")));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 + 4, this.height - 48, I18n.translate("gui.done")));
        this.availablePackList = Lists.newArrayList();
        this.selectedPackList = Lists.newArrayList();
        ResourcePackLoader var1 = this.client.getResourcePackLoader();
        var1.initResourcePacks();
        ArrayList var2 = Lists.newArrayList(var1.getAvailableResourcePacks());
        var2.removeAll(var1.getSelectedResourcePacks());

        for (class_1659 var4 : var2) {
            this.availablePackList.add(new ResourcePackEntryWidget(this, var4));
        }

        for (class_1659 var6 : Lists.reverse(var1.getSelectedResourcePacks())) {
            this.selectedPackList.add(new ResourcePackEntryWidget(this, var6));
        }

        this.selectedPackList.add(new DefaultResourcePackEntryWidget(this));
        this.availablePacks = new AvailableResourcePackListWidget(this.client, 200, this.height, this.availablePackList);
        this.availablePacks.setXPos(this.width / 2 - 4 - 200);
        this.availablePacks.setButtonIds(7, 8);
        this.selectedPacks = new SelectedResourcePackListWidget(this.client, 200, this.height, this.selectedPackList);
        this.selectedPacks.setXPos(this.width / 2 + 4);
        this.selectedPacks.setButtonIds(7, 8);
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.selectedPacks.handleMouse();
        this.availablePacks.handleMouse();
    }

    public boolean isPackSelected(ResourcePackWidget var1) {
        return this.selectedPackList.contains(var1);
    }

    public List getContainingList(ResourcePackWidget var1) {
        return this.isPackSelected(var1) ? this.selectedPackList : this.availablePackList;
    }

    public List getAvailablePacks() {
        return this.availablePackList;
    }

    public List getSelectedPacks() {
        return this.selectedPackList;
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                File var2 = this.client.getResourcePackLoader().getResourcePackDir();
                String var3 = var2.getAbsolutePath();
                if (Util.method_6318() == OperatingSystem.OSX) {
                    try {
                        LOGGER.info(var3);
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", var3});
                        return;
                    } catch (IOException var9) {
                        LOGGER.error("Couldn't open file", var9);
                    }
                } else if (Util.method_6318() == OperatingSystem.WINDOWS) {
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
                if (this.dirty) {
                    ArrayList var10 = Lists.newArrayList();

                    for (ResourcePackWidget var14 : this.selectedPackList) {
                        if (var14 instanceof ResourcePackEntryWidget) {
                            var10.add(((ResourcePackEntryWidget)var14).method_6807());
                        }
                    }

                    Collections.reverse(var10);
                    this.client.getResourcePackLoader().setSelectedResourcePacks(var10);
                    this.client.options.resourcePacks.clear();

                    for (class_1659 var15 : var10) {
                        this.client.options.resourcePacks.add(var15.method_5914());
                    }

                    this.client.options.save();
                    this.client.reloadResources();
                }

                this.client.setScreen(this.parent);
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.availablePacks.mouseClicked(var1, var2, var3);
        this.selectedPacks.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        super.mouseReleased(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderDirtBackground(0);
        this.availablePacks.render(var1, var2, var3);
        this.selectedPacks.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("resourcePack.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.translate("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(var1, var2, var3);
    }

    public void markDirty() {
        this.dirty = true;
    }
}

