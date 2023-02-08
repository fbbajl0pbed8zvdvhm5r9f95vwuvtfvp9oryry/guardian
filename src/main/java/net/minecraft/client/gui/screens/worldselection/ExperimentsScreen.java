package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.Object2BooleanLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;

@Environment(EnvType.CLIENT)
public class ExperimentsScreen extends Screen {
    private static final int MAIN_CONTENT_WIDTH = 310;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private final Screen parent;
    private final PackRepository packRepository;
    private final Consumer<PackRepository> output;
    private final Object2BooleanMap<Pack> packs = new Object2BooleanLinkedOpenHashMap();

    protected ExperimentsScreen(Screen screen, PackRepository packRepository, Consumer<PackRepository> consumer) {
        super(Component.translatable("experiments_screen.title"));
        this.parent = screen;
        this.packRepository = packRepository;
        this.output = consumer;
        Iterator var4 = packRepository.getAvailablePacks().iterator();

        while(var4.hasNext()) {
            Pack pack = (Pack)var4.next();
            if (pack.getPackSource() == PackSource.FEATURE) {
                this.packs.put(pack, packRepository.getSelectedPacks().contains(pack));
            }
        }

    }

    protected void init() {
        this.layout.addToHeader(new StringWidget(Component.translatable("selectWorld.experiments"), this.font));
        GridLayout.RowHelper rowHelper = ((GridLayout)this.layout.addToContents(new GridLayout())).createRowHelper(1);
        rowHelper.addChild((new MultiLineTextWidget(Component.translatable("selectWorld.experiments.info").withStyle(ChatFormatting.RED), this.font)).setMaxWidth(310), rowHelper.newCellSettings().paddingBottom(15));
        SwitchGrid.Builder builder = SwitchGrid.builder(310).withInfoUnderneath(2, true).withRowSpacing(4);
        this.packs.forEach((pack, boolean_) -> {
            builder.addSwitch(getHumanReadableTitle(pack), () -> {
                return this.packs.getBoolean(pack);
            }, (boolean_x) -> {
                this.packs.put(pack, boolean_x);
            }).withInfo(pack.getDescription());
        });
        Objects.requireNonNull(rowHelper);
        builder.build(rowHelper::addChild);
        GridLayout.RowHelper rowHelper2 = ((GridLayout)this.layout.addToFooter((new GridLayout()).columnSpacing(10))).createRowHelper(2);
        rowHelper2.addChild(Button.builder(CommonComponents.GUI_DONE, (button) -> {
            this.onDone();
        }).build());
        rowHelper2.addChild(Button.builder(CommonComponents.GUI_CANCEL, (button) -> {
            this.popScreen();
        }).build());
        this.layout.visitWidgets((guiEventListener) -> {
            AbstractWidget var10000 = (AbstractWidget)this.addRenderableWidget(guiEventListener);
        });
        this.repositionElements();
    }

    private static Component getHumanReadableTitle(Pack pack) {
        String string = "dataPack." + pack.getId() + ".name";
        return (Component)(I18n.exists(string) ? Component.translatable(string) : pack.getTitle());
    }

    public void onClose() {
        this.popScreen();
    }

    private void onDone() {
        List<Pack> list = new ArrayList(this.packRepository.getSelectedPacks());
        List<Pack> list2 = new ArrayList();
        this.packs.forEach((pack, boolean_) -> {
            list.remove(pack);
            if (boolean_) {
                list2.add(pack);
            }

        });
        list.addAll(Lists.reverse(list2));
        this.packRepository.setSelected(list.stream().map(Pack::getId).toList());
        this.output.accept(this.packRepository);
        this.popScreen();
    }

    private void popScreen() {
        this.minecraft.setScreen(this.parent);
    }

    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderBackground(poseStack);
        RenderSystem.setShaderTexture(0, GuiComponent.BACKGROUND_LOCATION);
        RenderSystem.setShaderColor(0.125F, 0.125F, 0.125F, 1.0F);
        int k = true;
        blit(poseStack, 0, this.layout.getHeaderHeight(), 0.0F, 0.0F, this.width, this.height - this.layout.getHeaderHeight() - this.layout.getFooterHeight(), 32, 32);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        super.render(poseStack, i, j, f);
    }
}

