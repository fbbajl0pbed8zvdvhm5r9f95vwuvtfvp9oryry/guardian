package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.net.URI;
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
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class ResourcePacksScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Screen parent;
    private List<ResourcePackEntry> availablePacks;
    private List<ResourcePackEntry> appliedPacks;
    private AvailableResourcePackListWidget availablePacksWidget;
    private AppliedResourcePackListWidget appliedPacksWidget;
    private boolean changed = false;

    public ResourcePacksScreen(Screen screen) {
        this.parent = screen;
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(2, this.width / 2 - 154, this.height - 48, I18n.translate("resourcePack.openFolder")));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 + 4, this.height - 48, I18n.translate("gui.done")));
        if (!this.changed) {
            this.availablePacks = Lists.newArrayList();
            this.appliedPacks = Lists.newArrayList();
            ResourcePacks resourcePacks = this.minecraft.getResourcePacks();
            resourcePacks.load();
            List<ResourcePacks.Entry> list = Lists.newArrayList(resourcePacks.getAvailable());
            list.removeAll(resourcePacks.getApplied());

            for (ResourcePacks.Entry entry : list) {
                this.availablePacks.add(new CustomResourcePackEntry(this, entry));
            }

            for (ResourcePacks.Entry entry2 : Lists.reverse(resourcePacks.getApplied())) {
                this.appliedPacks.add(new CustomResourcePackEntry(this, entry2));
            }

            this.appliedPacks.add(new DefaultResourcePackEntry(this));
        }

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

    public boolean isApplied(ResourcePackEntry resourcePackEntry) {
        return this.appliedPacks.contains(resourcePackEntry);
    }

    public List<ResourcePackEntry> getSiblingPacks(ResourcePackEntry resourcePackEntry) {
        return this.isApplied(resourcePackEntry) ? this.appliedPacks : this.availablePacks;
    }

    public List<ResourcePackEntry> getAvailablePacks() {
        return this.availablePacks;
    }

    public List<ResourcePackEntry> getAppliedPacks() {
        return this.appliedPacks;
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 2) {
                File file = this.minecraft.getResourcePacks().getDirectory();
                String string = file.getAbsolutePath();
                if (Utils.getOS() == Utils.OS.MACOS) {
                    try {
                        LOGGER.info(string);
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", string});
                        return;
                    } catch (IOException iOException) {
                        LOGGER.error("Couldn't open file", iOException);
                    }
                } else if (Utils.getOS() == Utils.OS.WINDOWS) {
                    String string2 = String.format("cmd.exe /C start \"Open file\" \"%s\"", string);

                    try {
                        Runtime.getRuntime().exec(string2);
                        return;
                    } catch (IOException iOException2) {
                        LOGGER.error("Couldn't open file", iOException2);
                    }
                }

                boolean bl = false;

                try {
                    Class<?> class_ = Class.forName("java.awt.Desktop");
                    Object object = class_.getMethod("getDesktop").invoke(null);
                    class_.getMethod("browse", URI.class).invoke(object, file.toURI());
                } catch (Throwable throwable) {
                    LOGGER.error("Couldn't open link", throwable);
                    bl = true;
                }

                if (bl) {
                    LOGGER.info("Opening via system class!");
                    Sys.openURL("file://" + string);
                }
            } else if (buttonWidget.id == 1) {
                if (this.changed) {
                    List<ResourcePacks.Entry> list = Lists.newArrayList();

                    for (ResourcePackEntry resourcePackEntry : this.appliedPacks) {
                        if (resourcePackEntry instanceof CustomResourcePackEntry) {
                            list.add(((CustomResourcePackEntry)resourcePackEntry).getPack());
                        }
                    }

                    Collections.reverse(list);
                    this.minecraft.getResourcePacks().apply(list);
                    this.minecraft.options.resourcePacks.clear();
                    this.minecraft.options.incompatibleResourcePacks.clear();

                    for (ResourcePacks.Entry entry : list) {
                        this.minecraft.options.resourcePacks.add(entry.getName());
                        if (entry.getFormat() != 1) {
                            this.minecraft.options.incompatibleResourcePacks.add(entry.getName());
                        }
                    }

                    this.minecraft.options.save();
                    this.minecraft.reloadResources();
                }

                this.minecraft.openScreen(this.parent);
            }
        }
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        this.availablePacksWidget.mouseClicked(i, j, k);
        this.appliedPacksWidget.mouseClicked(i, j, k);
    }

    @Override
    protected void mouseReleased(int i, int j, int k) {
        super.mouseReleased(i, j, k);
    }

    @Override
    public void render(int i, int j, float f) {
        this.drawBackgroundTexture(0);
        this.availablePacksWidget.render(i, j, f);
        this.appliedPacksWidget.render(i, j, f);
        this.drawCenteredString(this.textRenderer, I18n.translate("resourcePack.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.translate("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(i, j, f);
    }

    public void setChanged() {
        this.changed = true;
    }
}

