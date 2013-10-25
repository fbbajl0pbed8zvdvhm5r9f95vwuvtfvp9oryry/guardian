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

    public ResourcePackScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void method_21947() {
        this.field_22537.add(new OptionButtonWidget(2, this.field_22535 / 2 - 154, this.field_22536 - 48, I18n.translate("resourcePack.openFolder")));
        this.field_22537.add(new OptionButtonWidget(1, this.field_22535 / 2 + 4, this.field_22536 - 48, I18n.translate("gui.done")));
        this.availablePackList = new ArrayList();
        this.selectedPackList = new ArrayList();
        ResourcePackLoader var1 = this.field_22534.getResourcePackLoader();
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
        this.availablePacks = new AvailableResourcePackListWidget(this.field_22534, 200, this.field_22536, this.availablePackList);
        this.availablePacks.method_21919(this.field_22535 / 2 - 4 - 200);
        this.availablePacks.method_21913(7, 8);
        this.selectedPacks = new SelectedResourcePackListWidget(this.field_22534, 200, this.field_22536, this.selectedPackList);
        this.selectedPacks.method_21919(this.field_22535 / 2 + 4);
        this.selectedPacks.method_21913(7, 8);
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
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 2) {
                File var2 = this.field_22534.getResourcePackLoader().getResourcePackDir();
                String var3 = var2.getAbsolutePath();
                if (Util.method_6318() == OperatingSystem.MACOS) {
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
                ArrayList var10 = Lists.newArrayList();

                for (ResourcePackWidget var14 : this.selectedPackList) {
                    if (var14 instanceof ResourcePackEntryWidget) {
                        var10.add(((ResourcePackEntryWidget)var14).method_6807());
                    }
                }

                Collections.reverse(var10);
                this.field_22534.getResourcePackLoader().setSelectedResourcePacks(var10);
                this.field_22534.options.resourcePacks.clear();

                for (class_1659 var15 : var10) {
                    this.field_22534.options.resourcePacks.add(var15.method_5914());
                }

                this.field_22534.options.save();
                this.field_22534.reloadResources();
                this.field_22534.setScreen(this.parent);
            }
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.availablePacks.mouseClicked(var1, var2, var3);
        this.selectedPacks.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void method_21935(int var1, int var2, int var3) {
        super.method_21935(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21937(0);
        this.availablePacks.method_21897(var1, var2, var3);
        this.selectedPacks.method_21897(var1, var2, var3);
        this.method_21881(this.field_22540, I18n.translate("resourcePack.title"), this.field_22535 / 2, 16, 16777215);
        this.method_21881(this.field_22540, I18n.translate("resourcePack.folderInfo"), this.field_22535 / 2 - 77, this.field_22536 - 26, 8421504);
        super.method_21925(var1, var2, var3);
    }
}

