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
import net.minecraft.unmapped.C_01559903;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class ResourcePacksScreen extends Screen {
    private final Screen parent;
    private AvailableResourcePackListWidget f_43461157;
    private AppliedResourcePackListWidget appliedPacksWidget;
    private boolean changed;

    public ResourcePacksScreen(Screen screen) {
        super(new TranslatableText("resourcePack.title"));
        this.parent = screen;
    }

    @Override
    protected void init() {
        this.addButton(
            new C_01559903(
                this.width / 2 - 154,
                this.height - 48,
                150,
                20,
                I18n.translate("resourcePack.openFolder"),
                c_01559903 -> Utils.getOS().openFile(this.minecraft.m_48041393())
            )
        );
        this.addButton(new C_01559903(this.width / 2 + 4, this.height - 48, 150, 20, I18n.translate("gui.done"), c_01559903 -> {
            if (this.changed) {
                List<UnopenedResourcePack> listx = Lists.newArrayList();

                for (ResourcePackListWidget.C_71600243 c_71600243 : this.appliedPacksWidget.getChildren()) {
                    listx.add(c_71600243.m_79194509());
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
                this.f_43461157.m_37843945(new ResourcePackListWidget.C_71600243(this.f_43461157, this, unopenedResourcePack));
            }

            for (UnopenedResourcePack unopenedResourcePack2 : Lists.reverse(Lists.newArrayList(packRepository.getSelected()))) {
                this.appliedPacksWidget.m_37843945(new ResourcePackListWidget.C_71600243(this.appliedPacksWidget, this, unopenedResourcePack2));
            }
        }
    }

    public void m_50682501(ResourcePackListWidget.C_71600243 c_71600243) {
        this.f_43461157.getChildren().remove(c_71600243);
        c_71600243.m_48182244(this.appliedPacksWidget);
        this.setChanged();
    }

    public void m_10605340(ResourcePackListWidget.C_71600243 c_71600243) {
        this.appliedPacksWidget.getChildren().remove(c_71600243);
        this.f_43461157.m_37843945(c_71600243);
        this.setChanged();
    }

    public boolean isApplied(ResourcePackListWidget.C_71600243 c_71600243) {
        return this.appliedPacksWidget.getChildren().contains(c_71600243);
    }

    @Override
    public void render(int i, int j, float f) {
        this.drawBackgroundTexture(0);
        this.f_43461157.render(i, j, f);
        this.appliedPacksWidget.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 16, 16777215);
        this.drawCenteredString(this.textRenderer, I18n.translate("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(i, j, f);
    }

    public void setChanged() {
        this.changed = true;
    }
}

