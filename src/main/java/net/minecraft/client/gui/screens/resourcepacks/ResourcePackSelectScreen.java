package net.minecraft.client.gui.screens.resourcepacks;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.resourcepacks.lists.AvailableResourcePackList;
import net.minecraft.client.gui.screens.resourcepacks.lists.ResourcePackList;
import net.minecraft.client.gui.screens.resourcepacks.lists.SelectedResourcePackList;
import net.minecraft.client.resources.UnopenedResourcePack;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.packs.repository.PackRepository;

@Environment(EnvType.CLIENT)
public class ResourcePackSelectScreen extends OptionsSubScreen {
    private AvailableResourcePackList availableResourcePackList;
    private SelectedResourcePackList selectedResourcePackList;
    private boolean changed;

    public ResourcePackSelectScreen(Screen screen, Options options) {
        super(screen, options, new TranslatableComponent("resourcePack.title"));
    }

    protected void init() {
        this.addButton(new Button(this.width / 2 - 154, this.height - 48, 150, 20, new TranslatableComponent("resourcePack.openFolder"), (button) -> {
            Util.getPlatform().openFile(this.minecraft.getResourcePackDirectory());
        }));
        PackRepository<UnopenedResourcePack> packRepository = this.minecraft.getResourcePackRepository();
        this.addButton(new Button(this.width / 2 + 4, this.height - 48, 150, 20, CommonComponents.GUI_DONE, (button) -> {
            if (this.changed) {
                List<String> list = Lists.newArrayList();
                Iterator var4 = this.selectedResourcePackList.children().iterator();

                while(var4.hasNext()) {
                    ResourcePackList.ResourcePackEntry resourcePackEntry = (ResourcePackList.ResourcePackEntry)var4.next();
                    list.add(resourcePackEntry.getResourcePack().getId());
                }

                Collections.reverse(list);
                packRepository.setSelected(list);
                this.options.resourcePacks.clear();
                this.options.incompatibleResourcePacks.clear();
                var4 = packRepository.getSelectedPacks().iterator();

                while(var4.hasNext()) {
                    UnopenedResourcePack unopenedResourcePack = (UnopenedResourcePack)var4.next();
                    if (!unopenedResourcePack.isFixedPosition()) {
                        this.options.resourcePacks.add(unopenedResourcePack.getId());
                        if (!unopenedResourcePack.getCompatibility().isCompatible()) {
                            this.options.incompatibleResourcePacks.add(unopenedResourcePack.getId());
                        }
                    }
                }

                this.options.save();
                this.minecraft.setScreen(this.lastScreen);
                this.minecraft.reloadResourcePacks();
            } else {
                this.minecraft.setScreen(this.lastScreen);
            }

        }));
        AvailableResourcePackList availableResourcePackList = this.availableResourcePackList;
        SelectedResourcePackList selectedResourcePackList = this.selectedResourcePackList;
        this.availableResourcePackList = new AvailableResourcePackList(this.minecraft, 200, this.height);
        this.availableResourcePackList.setLeftPos(this.width / 2 - 4 - 200);
        if (availableResourcePackList != null) {
            this.availableResourcePackList.children().addAll(availableResourcePackList.children());
        }

        this.children.add(this.availableResourcePackList);
        this.selectedResourcePackList = new SelectedResourcePackList(this.minecraft, 200, this.height);
        this.selectedResourcePackList.setLeftPos(this.width / 2 + 4);
        if (selectedResourcePackList != null) {
            selectedResourcePackList.children().forEach((resourcePackEntry) -> {
                this.selectedResourcePackList.children().add(resourcePackEntry);
                resourcePackEntry.updateParentList(this.selectedResourcePackList);
            });
        }

        this.children.add(this.selectedResourcePackList);
        if (!this.changed) {
            this.availableResourcePackList.children().clear();
            this.selectedResourcePackList.children().clear();
            packRepository.reload();
            List<UnopenedResourcePack> list = Lists.newArrayList((Iterable)packRepository.getAvailablePacks());
            list.removeAll(packRepository.getSelectedPacks());
            Iterator var5 = list.iterator();

            UnopenedResourcePack unopenedResourcePack2;
            while(var5.hasNext()) {
                unopenedResourcePack2 = (UnopenedResourcePack)var5.next();
                this.availableResourcePackList.addResourcePackEntry(new ResourcePackList.ResourcePackEntry(this.availableResourcePackList, this, unopenedResourcePack2));
            }

            var5 = Lists.reverse(Lists.newArrayList((Iterable)packRepository.getSelectedPacks())).iterator();

            while(var5.hasNext()) {
                unopenedResourcePack2 = (UnopenedResourcePack)var5.next();
                this.selectedResourcePackList.addResourcePackEntry(new ResourcePackList.ResourcePackEntry(this.selectedResourcePackList, this, unopenedResourcePack2));
            }
        }

    }

    public void select(ResourcePackList.ResourcePackEntry resourcePackEntry) {
        this.availableResourcePackList.children().remove(resourcePackEntry);
        resourcePackEntry.addToList(this.selectedResourcePackList);
        this.setChanged();
    }

    public void deselect(ResourcePackList.ResourcePackEntry resourcePackEntry) {
        this.selectedResourcePackList.children().remove(resourcePackEntry);
        this.availableResourcePackList.addResourcePackEntry(resourcePackEntry);
        this.setChanged();
    }

    public boolean isSelected(ResourcePackList.ResourcePackEntry resourcePackEntry) {
        return this.selectedResourcePackList.children().contains(resourcePackEntry);
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderDirtBackground(0);
        this.availableResourcePackList.render(poseStack, i, j, f);
        this.selectedResourcePackList.render(poseStack, i, j, f);
        this.drawCenteredString(poseStack, this.font, this.title, this.width / 2, 16, 16777215);
        this.drawCenteredString(poseStack, this.font, I18n.get("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
        super.render(poseStack, i, j, f);
    }

    public void setChanged() {
        this.changed = true;
    }
}

