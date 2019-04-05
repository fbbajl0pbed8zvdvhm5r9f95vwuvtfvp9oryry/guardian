package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.resourcepack.AppliedResourcePackListWidget;
import net.minecraft.client.gui.screen.resourcepack.AvailableResourcePackListWidget;
import net.minecraft.client.gui.screen.resourcepack.ResourcePackListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.pack.UnopenedResourcePack;
import net.minecraft.resource.pack.repository.PackRepository;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class ResourcePacksScreen extends Screen {
    private final Screen parent;
    private AvailableResourcePackListWidget f_2152867;
    private AppliedResourcePackListWidget appliedPacksWidget;
    private boolean changed;

    public ResourcePacksScreen(Screen screen) {
        super(new TranslatableText("resourcePack.title"));
        this.parent = screen;
    }

    @Override
    protected void init() {
        this.addButton(
            new C_0818095(
                this.width / 2 - 154,
                this.height - 48,
                150,
                20,
                I18n.translate("resourcePack.openFolder"),
                c_0818095 -> Utils.getOS().openFile(this.minecraft.m_1102940())
            )
        );
        this.addButton(new C_0818095(this.width / 2 + 4, this.height - 48, 150, 20, I18n.translate("gui.done"), c_0818095 -> {
            if (this.changed) {
                List<UnopenedResourcePack> listx = Lists.newArrayList();

                for (ResourcePackListWidget.C_7180889 c_7180889 : this.appliedPacksWidget.children()) {
                    listx.add(c_7180889.m_2675089());
                }

                Collections.reverse(listx);
                this.minecraft.getPackRepository().select(listx);
                this.minecraft.options.resourcePacks.clear();
                this.minecraft.options.incompatibleResourcePacks.clear();

                for (UnopenedResourcePack unopenedResourcePack : listx) {
                    if (!unopenedResourcePack.isFixed()) {
                        this.minecraft.options.resourcePacks.add(unopenedResourcePack.getId());
                        if (!unopenedResourcePack.getCompatibility().isCompatible()) {
                            this.minecraft.options.incompatibleResourcePacks.add(unopenedResourcePack.getId());
                        }
                    }
                }

                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
                this.minecraft.reloadResources();
            } else {
                this.minecraft.openScreen(this.parent);
            }
        }));
        AvailableResourcePackListWidget availableResourcePackListWidget = this.f_2152867;
        AppliedResourcePackListWidget appliedResourcePackListWidget = this.appliedPacksWidget;
        this.f_2152867 = new AvailableResourcePackListWidget(this.minecraft, 200, this.height);
        this.f_2152867.setLeftPos(this.width / 2 - 4 - 200);
        if (availableResourcePackListWidget != null) {
            this.f_2152867.children().addAll(availableResourcePackListWidget.children());
        }

        this.children.add(this.f_2152867);
        this.appliedPacksWidget = new AppliedResourcePackListWidget(this.minecraft, 200, this.height);
        this.appliedPacksWidget.setLeftPos(this.width / 2 + 4);
        if (appliedResourcePackListWidget != null) {
            this.appliedPacksWidget.children().addAll(appliedResourcePackListWidget.children());
        }

        this.children.add(this.appliedPacksWidget);
        if (!this.changed) {
            this.f_2152867.children().clear();
            this.appliedPacksWidget.children().clear();
            PackRepository<UnopenedResourcePack> packRepository = this.minecraft.getPackRepository();
            packRepository.reload();
            List<UnopenedResourcePack> list = Lists.newArrayList(packRepository.getAvailable());
            list.removeAll(packRepository.getSelected());

            for (UnopenedResourcePack unopenedResourcePack : list) {
                this.f_2152867.m_6223216(new ResourcePackListWidget.C_7180889(this.f_2152867, this, unopenedResourcePack));
            }

            for (UnopenedResourcePack unopenedResourcePack2 : Lists.reverse(Lists.newArrayList(packRepository.getSelected()))) {
                this.appliedPacksWidget.m_6223216(new ResourcePackListWidget.C_7180889(this.appliedPacksWidget, this, unopenedResourcePack2));
            }
        }
    }

    public void m_5700512(ResourcePackListWidget.C_7180889 c_7180889) {
        this.f_2152867.children().remove(c_7180889);
        c_7180889.m_5597144(this.appliedPacksWidget);
        this.setChanged();
    }

    public void m_0664469(ResourcePackListWidget.C_7180889 c_7180889) {
        this.appliedPacksWidget.children().remove(c_7180889);
        this.f_2152867.m_6223216(c_7180889);
        this.setChanged();
    }

    public boolean isApplied(ResourcePackListWidget.C_7180889 c_7180889) {
        return this.appliedPacksWidget.children().contains(c_7180889);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderDirtBackground(0);
        this.f_2152867.render(i, j, f);
        this.appliedPacksWidget.render(i, j, f);
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.font, I18n.translate("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(i, j, f);
    }

    public void setChanged() {
        this.changed = true;
    }
}

