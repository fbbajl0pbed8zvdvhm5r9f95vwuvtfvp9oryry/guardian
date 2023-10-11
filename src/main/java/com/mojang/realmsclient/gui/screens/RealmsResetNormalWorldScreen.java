package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.util.LevelType;
import com.mojang.realmsclient.util.WorldGenerationInfo;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.ExperimentsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.ServerPacksSource;

@Environment(EnvType.CLIENT)
public class RealmsResetNormalWorldScreen extends RealmsScreen {
    private static final Component SEED_LABEL = Component.translatable("mco.reset.world.seed");
    public static final Component TITLE = Component.translatable("mco.reset.world.generate");
    private static final int BUTTON_SPACING = 10;
    private static final int CONTENT_WIDTH = 210;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private final Consumer<WorldGenerationInfo> callback;
    private EditBox seedEdit;
    private LevelType levelType;
    private boolean generateStructures;
    private final Set<String> experiments;
    private final Component buttonTitle;

    public RealmsResetNormalWorldScreen(Consumer<WorldGenerationInfo> consumer, Component component) {
        super(TITLE);
        this.levelType = LevelType.DEFAULT;
        this.generateStructures = true;
        this.experiments = new HashSet();
        this.callback = consumer;
        this.buttonTitle = component;
    }

    public void init() {
        this.seedEdit = new EditBox(this.font, 210, 20, Component.translatable("mco.reset.world.seed"));
        this.seedEdit.setMaxLength(32);
        this.setInitialFocus(this.seedEdit);
        this.layout.addToHeader(new StringWidget(this.title, this.font));
        LinearLayout linearLayout = ((LinearLayout)this.layout.addToContents(LinearLayout.vertical())).spacing(10);
        linearLayout.addChild(CommonLayouts.labeledElement(this.font, this.seedEdit, SEED_LABEL));
        linearLayout.addChild(CycleButton.builder(LevelType::getName).withValues((Object[])LevelType.values()).withInitialValue(this.levelType).create(0, 0, 210, 20, Component.translatable("selectWorld.mapType"), (cycleButton, levelType) -> {
            this.levelType = levelType;
        }));
        linearLayout.addChild(CycleButton.onOffBuilder(this.generateStructures).create(0, 0, 210, 20, Component.translatable("selectWorld.mapFeatures"), (cycleButton, boolean_) -> {
            this.generateStructures = boolean_;
        }));
        this.createExperimentsButton(linearLayout);
        LinearLayout linearLayout2 = (LinearLayout)this.layout.addToFooter(LinearLayout.horizontal().spacing(10));
        linearLayout2.addChild(Button.builder(this.buttonTitle, (button) -> {
            this.callback.accept(this.createWorldGenerationInfo());
        }).build());
        linearLayout2.addChild(Button.builder(CommonComponents.GUI_BACK, (button) -> {
            this.onClose();
        }).build());
        this.layout.visitWidgets((guiEventListener) -> {
            AbstractWidget var10000 = (AbstractWidget)this.addRenderableWidget(guiEventListener);
        });
        this.repositionElements();
    }

    private void createExperimentsButton(LinearLayout linearLayout) {
        PackRepository packRepository = ServerPacksSource.createVanillaTrustedRepository();
        packRepository.reload();
        linearLayout.addChild(Button.builder(Component.translatable("selectWorld.experiments"), (button) -> {
            this.minecraft.setScreen(new ExperimentsScreen(this, packRepository, (packRepositoryx) -> {
                this.experiments.clear();
                Iterator var2 = packRepositoryx.getSelectedPacks().iterator();

                while(var2.hasNext()) {
                    Pack pack = (Pack)var2.next();
                    if (pack.getPackSource() == PackSource.FEATURE) {
                        this.experiments.add(pack.getId());
                    }
                }

                this.minecraft.setScreen(this);
            }));
        }).width(210).build());
    }

    private WorldGenerationInfo createWorldGenerationInfo() {
        return new WorldGenerationInfo(this.seedEdit.getValue(), this.levelType, this.generateStructures, this.experiments);
    }

    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    public void onClose() {
        this.callback.accept((Object)null);
    }
}

