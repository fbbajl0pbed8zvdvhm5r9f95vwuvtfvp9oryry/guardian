package net.minecraft.client.gui.screens.worldselection;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.util.Mth;
import net.minecraft.world.flag.FeatureFlags;

@Environment(EnvType.CLIENT)
public class ConfirmExperimentalFeaturesScreen extends Screen {
    private static final Component TITLE = Component.translatable("selectWorld.experimental.title");
    private static final Component MESSAGE = Component.translatable("selectWorld.experimental.message");
    private static final Component DETAILS_BUTTON = Component.translatable("selectWorld.experimental.details");
    private static final int MARGIN = 20;
    private final BooleanConsumer callback;
    final Collection<Pack> enabledPacks;
    private MultiLineLabel multilineMessage;

    public ConfirmExperimentalFeaturesScreen(Collection<Pack> collection, BooleanConsumer booleanConsumer) {
        super(TITLE);
        this.multilineMessage = MultiLineLabel.EMPTY;
        this.enabledPacks = collection;
        this.callback = booleanConsumer;
    }

    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), MESSAGE);
    }

    private int messageHeight() {
        int var10000 = this.multilineMessage.getLineCount();
        Objects.requireNonNull(this.font);
        return var10000 * 9;
    }

    private int titleTop() {
        int i = (this.height - this.messageHeight()) / 2;
        int var10000 = i - 20;
        Objects.requireNonNull(this.font);
        return Mth.clamp((int)(var10000 - 9), (int)10, (int)80);
    }

    protected void init() {
        super.init();
        this.multilineMessage = MultiLineLabel.create(this.font, MESSAGE, this.width - 50);
        int i = Mth.clamp(this.titleTop() + 20 + this.messageHeight() + 20, this.height / 6 + 96, this.height - 24);
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_PROCEED, (button) -> {
            this.callback.accept(true);
        }).bounds(this.width / 2 - 50 - 105, i, 100, 20).build());
        this.addRenderableWidget(Button.builder(DETAILS_BUTTON, (button) -> {
            this.minecraft.setScreen(new DetailsScreen());
        }).bounds(this.width / 2 - 50, i, 100, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, (button) -> {
            this.callback.accept(false);
        }).bounds(this.width / 2 - 50 + 105, i, 100, 20).build());
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderBackground(poseStack);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, this.titleTop(), 16777215);
        this.multilineMessage.renderCentered(poseStack, this.width / 2, this.titleTop() + 20);
        super.render(poseStack, i, j, f);
    }

    public void onClose() {
        this.callback.accept(false);
    }

    @Environment(EnvType.CLIENT)
    private class DetailsScreen extends Screen {
        private PackList packList;

        DetailsScreen() {
            super(Component.translatable("selectWorld.experimental.details.title"));
        }

        public void onClose() {
            this.minecraft.setScreen(ConfirmExperimentalFeaturesScreen.this);
        }

        protected void init() {
            super.init();
            this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, (button) -> {
                this.onClose();
            }).bounds(this.width / 2 - 100, this.height / 4 + 120 + 24, 200, 20).build());
            this.packList = new PackList(this.minecraft, ConfirmExperimentalFeaturesScreen.this.enabledPacks);
            this.addWidget(this.packList);
        }

        public void render(PoseStack poseStack, int i, int j, float f) {
            this.renderBackground(poseStack);
            this.packList.render(poseStack, i, j, f);
            drawCenteredString(poseStack, this.font, this.title, this.width / 2, 10, 16777215);
            super.render(poseStack, i, j, f);
        }

        @Environment(EnvType.CLIENT)
        private class PackList extends ObjectSelectionList<PackListEntry> {
            public PackList(Minecraft minecraft, Collection<Pack> collection) {
                int var10002 = DetailsScreen.this.width;
                int var10003 = DetailsScreen.this.height;
                int var10005 = DetailsScreen.this.height - 64;
                Objects.requireNonNull(minecraft.font);
                super(minecraft, var10002, var10003, 32, var10005, (9 + 2) * 3);
                Iterator var4 = collection.iterator();

                while(var4.hasNext()) {
                    Pack pack = (Pack)var4.next();
                    String string = FeatureFlags.printMissingFlags(FeatureFlags.VANILLA_SET, pack.getRequestedFeatures());
                    if (!string.isEmpty()) {
                        Component component = ComponentUtils.mergeStyles(pack.getTitle().copy(), Style.EMPTY.withBold(true));
                        Component component2 = Component.translatable("selectWorld.experimental.details.entry", string);
                        this.addEntry(DetailsScreen.this.new PackListEntry(component, component2, MultiLineLabel.create(DetailsScreen.this.font, component2, this.getRowWidth())));
                    }
                }

            }

            public int getRowWidth() {
                return this.width * 3 / 4;
            }

            public boolean isFocused() {
                return DetailsScreen.this.getFocused() == this;
            }
        }

        @Environment(EnvType.CLIENT)
        private class PackListEntry extends ObjectSelectionList.Entry<PackListEntry> {
            private final Component packId;
            private final Component message;
            private final MultiLineLabel splitMessage;

            PackListEntry(Component component, Component component2, MultiLineLabel multiLineLabel) {
                this.packId = component;
                this.message = component2;
                this.splitMessage = multiLineLabel;
            }

            public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
                GuiComponent.drawString(poseStack, DetailsScreen.this.minecraft.font, this.packId, k, j, 16777215);
                MultiLineLabel var10000 = this.splitMessage;
                int var10003 = j + 12;
                Objects.requireNonNull(DetailsScreen.this.font);
                var10000.renderLeftAligned(poseStack, k, var10003, 9, 16777215);
            }

            public Component getNarration() {
                return Component.translatable("narrator.select", CommonComponents.joinForNarration(this.packId, this.message));
            }
        }
    }
}

