package net.minecraft.client.gui.screens.inventory;

import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.EqualSpacingLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.DoorMenu;

@Environment(EnvType.CLIENT)
public class DoorScreen extends AbstractContainerScreen<DoorMenu> {
    private static final Component TITLE = Component.translatable("gui.door");
    private static final Component LABEL_PREVIOUS = Component.translatable("gui.door.previous");
    private static final Component LABEL_NEXT = Component.translatable("gui.door.next");
    private static final Component LABEL_OPEN = Component.translatable("gui.door.open");
    public static final ResourceLocation BOOK_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/door.png");
    protected static final int BG_WIDTH = 176;
    protected static final int BG_HEIGHT = 247;
    private final Layout layout;

    public DoorScreen(int i, Inventory inventory, List<DoorMenu.Layout> list) {
        super(new DoorMenu(i, inventory, list), inventory, TITLE);
        EqualSpacingLayout equalSpacingLayout = new EqualSpacingLayout(162, 16, EqualSpacingLayout.Orientation.HORIZONTAL);
        if (list.size() > 1) {
            equalSpacingLayout.addChild(Button.builder(LABEL_PREVIOUS, button -> this.clickButton(i, 1)).width(48).build());
        }

        if (!list.isEmpty()) {
            equalSpacingLayout.addChild(Button.builder(LABEL_OPEN, button -> this.clickButton(i, 2)).width(48).build());
        }

        if (list.size() > 1) {
            equalSpacingLayout.addChild(Button.builder(LABEL_NEXT, button -> this.clickButton(i, 0)).width(48).build());
        }

        LinearLayout linearLayout = LinearLayout.vertical();
        linearLayout.addChild(SpacerElement.height(30));
        linearLayout.addChild(new DoorScreen.DisplayWidget());
        linearLayout.addChild(SpacerElement.height(4));
        linearLayout.addChild(equalSpacingLayout);
        linearLayout.visitWidgets(guiEventListener -> {
            AbstractWidget var10000 = this.addRenderableWidget(guiEventListener);
        });
        this.layout = linearLayout;
        this.imageWidth = 176;
        this.imageHeight = 247;
    }

    private void clickButton(int i, int j) {
        this.minecraft.gameMode.handleInventoryButtonClick(i, j);
    }

    @Override
    protected void init() {
        super.init();
        this.repositionElements();
    }

    @Override
    protected void repositionElements() {
        this.layout.arrangeElements();
        this.layout.setX(this.leftPos + 7);
        this.layout.setY(this.topPos);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        super.render(guiGraphics, i, j, f);
        this.renderTooltip(guiGraphics, i, j);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int i, int j) {
        guiGraphics.drawString(this.font, this.menu.getKey().getHoverName(), 30, 12, -1);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float f, int i, int j) {
        guiGraphics.blit(RenderType::guiTextured, BOOK_LOCATION, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Environment(EnvType.CLIENT)
    class DisplayWidget extends AbstractWidget {
        public DisplayWidget() {
            super(0, 0, 162, 108, Component.literal("rather big box with a lot of smaller boxes inside"));
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int i, int j, float f) {
            ScreenRectangle screenRectangle = this.getRectangle();
            DoorMenu.Layout layout = Objects.requireNonNullElse(DoorScreen.this.menu.getOption(), DoorMenu.ERROR);
            List<DoorMenu.FieldType> list = layout.fields();
            int k = list.size();
            int l = layout.width();
            int m = Mth.positiveCeilDiv(k, l);
            int n = 8;
            int o = 8;
            int p = 1;
            int q = screenRectangle.width() - 16;
            int r = q / l;
            int s = screenRectangle.height() - 16;
            int t = s / m;
            int u = Math.max(Math.min(t, r), 4);
            int v = u - 1;
            int w = screenRectangle.left() + (q - u * l) / 2 + 8;
            int x = screenRectangle.top() + (s - u * m) / 2 + 8;
            Component component = null;
            int y = 0;

            for (int z = 0; z < m; z++) {
                for (int ab = 0; ab < l; ab++) {
                    DoorMenu.FieldType fieldType = list.get(y++);
                    if (fieldType.color != null) {
                        int bb = w + ab * u;
                        int cb = x + z * u;
                        int db = bb + v;
                        int eb = cb + v;
                        guiGraphics.fill(bb, cb, db, eb, 0xFF000000 | fieldType.color.getTextureDiffuseColor());
                        if (i >= bb && i < db && j >= cb && j < eb) {
                            component = fieldType.tooltip;
                        }
                    }
                }
            }

            if (component != null) {
                guiGraphics.renderTooltip(DoorScreen.this.font, component, i, j);
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        }
    }
}

