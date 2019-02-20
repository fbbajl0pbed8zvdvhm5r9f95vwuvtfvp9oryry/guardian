package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.resourcepack.AppliedResourcePackListWidget;
import net.minecraft.client.gui.screen.resourcepack.AvailableResourcePackListWidget;
import net.minecraft.client.gui.screen.resourcepack.ResourcePackEntry;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.pack.UnopenedResourcePack;
import net.minecraft.resource.pack.repository.PackRepository;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class ResourcePacksScreen extends Screen {
    private final Screen parent;
    private AvailableResourcePackListWidget f_43461157;
    private AppliedResourcePackListWidget appliedPacksWidget;
    private boolean changed;

    public ResourcePacksScreen(Screen screen) {
        this.parent = screen;
    }

    @Override
    protected void init() {
        this.addButton(new ButtonWidget(this.width / 2 - 154, this.height - 48, 150, 20, I18n.translate("resourcePack.openFolder")) {
            @Override
            public void click(double d, double e) {
                Utils.getOS().openFile(ResourcePacksScreen.this.minecraft.m_48041393());
            }
        });
        this.addButton(new ButtonWidget(this.width / 2 + 4, this.height - 48, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                if (ResourcePacksScreen.this.changed) {
                    List<UnopenedResourcePack> list = Lists.newArrayList();

                    for (ResourcePackEntry resourcePackEntry : ResourcePacksScreen.this.appliedPacksWidget.getChildren()) {
                        list.add(resourcePackEntry.m_56391725());
                    }

                    Collections.reverse(list);
                    ResourcePacksScreen.this.minecraft.getPackRepository().select(list);
                    ResourcePacksScreen.this.minecraft.options.resourcePacks.clear();
                    ResourcePacksScreen.this.minecraft.options.incompatibleResourcePacks.clear();

                    for (UnopenedResourcePack unopenedResourcePack : list) {
                        if (!unopenedResourcePack.isFixed()) {
                            ResourcePacksScreen.this.minecraft.options.resourcePacks.add(unopenedResourcePack.getId());
                            if (!unopenedResourcePack.getCompatibility().isCompatible()) {
                                ResourcePacksScreen.this.minecraft.options.incompatibleResourcePacks.add(unopenedResourcePack.getId());
                            }
                        }
                    }

                    ResourcePacksScreen.this.minecraft.options.save();
                    ResourcePacksScreen.this.minecraft.openScreen(ResourcePacksScreen.this.parent);
                    ResourcePacksScreen.this.minecraft.reloadResources();
                } else {
                    ResourcePacksScreen.this.minecraft.openScreen(ResourcePacksScreen.this.parent);
                }
            }
        });
        AvailableResourcePackListWidget availableResourcePackListWidget = this.f_43461157;
        AppliedResourcePackListWidget appliedResourcePackListWidget = this.appliedPacksWidget;
        this.f_43461157 = new AvailableResourcePackListWidget(this.minecraft, 200, this.height);
        this.f_43461157.setX(this.width / 2 - 4 - 200);
        if (availableResourcePackListWidget != null) {
            this.f_43461157.getChildren().addAll(availableResourcePackListWidget.getChildren());
        }

        this.children.add(this.f_43461157);
        this.appliedPacksWidget = new AppliedResourcePackListWidget(this.minecraft, 200, this.height);
        this.appliedPacksWidget.setX(this.width / 2 + 4);
        if (appliedResourcePackListWidget != null) {
            this.appliedPacksWidget.getChildren().addAll(appliedResourcePackListWidget.getChildren());
        }

        this.children.add(this.appliedPacksWidget);
        if (!this.changed) {
            this.f_43461157.getChildren().clear();
            this.appliedPacksWidget.getChildren().clear();
            PackRepository<UnopenedResourcePack> packRepository = this.minecraft.getPackRepository();
            packRepository.reload();
            List<UnopenedResourcePack> list = Lists.newArrayList(packRepository.getAvailable());
            list.removeAll(packRepository.getSelected());

            for (UnopenedResourcePack unopenedResourcePack : list) {
                this.f_43461157.m_37843945(new ResourcePackEntry(this, unopenedResourcePack));
            }

            for (UnopenedResourcePack unopenedResourcePack2 : Lists.reverse(Lists.newArrayList(packRepository.getSelected()))) {
                this.appliedPacksWidget.m_37843945(new ResourcePackEntry(this, unopenedResourcePack2));
            }
        }
    }

    @Override
    public void mouseMoved(double d, double e) {
        if (this.f_43461157.isMouseInList(d, e)) {
            this.setFocused(this.f_43461157);
        } else if (this.appliedPacksWidget.isMouseInList(d, e)) {
            this.setFocused(this.appliedPacksWidget);
        }
    }

    public void m_50682501(ResourcePackEntry resourcePackEntry) {
        this.f_43461157.getChildren().remove(resourcePackEntry);
        resourcePackEntry.m_01132539(this.appliedPacksWidget);
        this.setChanged();
    }

    public void m_10605340(ResourcePackEntry resourcePackEntry) {
        this.appliedPacksWidget.getChildren().remove(resourcePackEntry);
        this.f_43461157.m_37843945(resourcePackEntry);
        this.setChanged();
    }

    public boolean isApplied(ResourcePackEntry resourcePackEntry) {
        return this.appliedPacksWidget.getChildren().contains(resourcePackEntry);
    }

    @Override
    public void render(int i, int j, float f) {
        this.drawBackgroundTexture(0);
        this.f_43461157.render(i, j, f);
        this.appliedPacksWidget.render(i, j, f);
        this.drawCenteredString(this.textRenderer, I18n.translate("resourcePack.title"), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.translate("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(i, j, f);
    }

    public void setChanged() {
        this.changed = true;
    }
}

