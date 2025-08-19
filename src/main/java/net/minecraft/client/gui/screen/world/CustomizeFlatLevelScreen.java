package net.minecraft.client.gui.screen.world;

import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_413$class_4192$class_11770;
import net.minecraft.class_413$class_4192$class_11771;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorConfig;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorLayer;

@Environment(EnvType.CLIENT)
public class CustomizeFlatLevelScreen extends Screen {
    private static final Text TITLE = Text.translatable("createWorld.customize.flat.title");
    static final Identifier SLOT_TEXTURE = Identifier.ofVanilla("container/slot");
    private static final int ICON_SIZE = 18;
    private static final int BUTTON_HEIGHT = 20;
    private static final int ICON_BACKGROUND_OFFSET_X = 1;
    private static final int ICON_BACKGROUND_OFFSET_Y = 1;
    private static final int ICON_OFFSET_X = 2;
    private static final int ICON_OFFSET_Y = 2;
    private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this, 33, 64);
    protected final CreateWorldScreen parent;
    private final Consumer<FlatChunkGeneratorConfig> configConsumer;
    FlatChunkGeneratorConfig config;
    @Nullable
    private CustomizeFlatLevelScreen.SuperflatLayersListWidget layers;
    @Nullable
    private ButtonWidget widgetButtonRemoveLayer;

    public CustomizeFlatLevelScreen(CreateWorldScreen parent, Consumer<FlatChunkGeneratorConfig> configConsumer, FlatChunkGeneratorConfig config) {
        super(TITLE);
        this.parent = parent;
        this.configConsumer = configConsumer;
        this.config = config;
    }

    public FlatChunkGeneratorConfig getConfig() {
        return this.config;
    }

    public void setConfig(FlatChunkGeneratorConfig config) {
        this.config = config;
        if (this.layers != null) {
            this.layers.updateLayers();
            this.updateRemoveLayerButton();
        }
    }

    @Override
    protected void init() {
        this.layout.addHeader(this.title, this.textRenderer);
        this.layers = this.layout.addBody(new CustomizeFlatLevelScreen.SuperflatLayersListWidget());
        DirectionalLayoutWidget directionalLayoutWidget = this.layout.addFooter(DirectionalLayoutWidget.vertical().spacing(4));
        directionalLayoutWidget.getMainPositioner().alignVerticalCenter();
        DirectionalLayoutWidget directionalLayoutWidget2 = directionalLayoutWidget.add(DirectionalLayoutWidget.horizontal().spacing(8));
        DirectionalLayoutWidget directionalLayoutWidget3 = directionalLayoutWidget.add(DirectionalLayoutWidget.horizontal().spacing(8));
        this.widgetButtonRemoveLayer = directionalLayoutWidget2.add(
            ButtonWidget.builder(
                    Text.translatable("createWorld.customize.flat.removeLayer"),
                    button -> {
                        if (this.layers != null
                            && this.layers.getSelectedOrNull() instanceof CustomizeFlatLevelScreen.SuperflatLayersListWidget.SuperflatLayerEntry superflatLayerEntry
                            )
                         {
                            this.layers.method_73411(superflatLayerEntry);
                        }
                    }
                )
                .build()
        );
        directionalLayoutWidget2.add(ButtonWidget.builder(Text.translatable("createWorld.customize.presets"), button -> {
            this.client.setScreen(new PresetsScreen(this));
            this.config.updateLayerBlocks();
            this.updateRemoveLayerButton();
        }).build());
        directionalLayoutWidget3.add(ButtonWidget.builder(ScreenTexts.DONE, button -> {
            this.configConsumer.accept(this.config);
            this.close();
            this.config.updateLayerBlocks();
        }).build());
        directionalLayoutWidget3.add(ButtonWidget.builder(ScreenTexts.CANCEL, button -> {
            this.close();
            this.config.updateLayerBlocks();
        }).build());
        this.config.updateLayerBlocks();
        this.updateRemoveLayerButton();
        this.layout.forEachChild(this::addDrawableChild);
        this.refreshWidgetPositions();
    }

    @Override
    protected void refreshWidgetPositions() {
        if (this.layers != null) {
            this.layers.position(this.width, this.layout);
        }

        this.layout.refreshPositions();
    }

    void updateRemoveLayerButton() {
        if (this.widgetButtonRemoveLayer != null) {
            this.widgetButtonRemoveLayer.active = this.hasLayerSelected();
        }
    }

    private boolean hasLayerSelected() {
        return this.layers != null && this.layers.getSelectedOrNull() instanceof CustomizeFlatLevelScreen.SuperflatLayersListWidget.SuperflatLayerEntry;
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }

    @Environment(EnvType.CLIENT)
    class SuperflatLayersListWidget extends AlwaysSelectedEntryListWidget<class_413$class_4192$class_11770> {
        static final Text LAYER_MATERIAL_TEXT = Text.translatable("createWorld.customize.flat.tile").formatted(Formatting.UNDERLINE);
        static final Text HEIGHT_TEXT = Text.translatable("createWorld.customize.flat.height").formatted(Formatting.UNDERLINE);

        public SuperflatLayersListWidget() {
            super(CustomizeFlatLevelScreen.this.client, CustomizeFlatLevelScreen.this.width, CustomizeFlatLevelScreen.this.height - 103, 43, 24);
            this.method_73410();
        }

        private void method_73410() {
            this.addEntry(new class_413$class_4192$class_11771(CustomizeFlatLevelScreen.this.textRenderer), (int)(9.0 * 1.5));
            List<FlatChunkGeneratorLayer> list = CustomizeFlatLevelScreen.this.config.getLayers().reversed();

            for (int i = 0; i < list.size(); i++) {
                this.addEntry(new CustomizeFlatLevelScreen.SuperflatLayersListWidget.SuperflatLayerEntry(list.get(i), i));
            }
        }

        public void setSelected(@Nullable class_413$class_4192$class_11770 entry) {
            super.setSelected(entry);
            CustomizeFlatLevelScreen.this.updateRemoveLayerButton();
        }

        public void updateLayers() {
            int i = this.children().indexOf(this.getSelectedOrNull());
            this.clearEntries();
            this.method_73410();
            List<class_413$class_4192$class_11770> list = this.children();
            if (i >= 0 && i < list.size()) {
                this.setSelected(list.get(i));
            }
        }

        void method_73411(CustomizeFlatLevelScreen.SuperflatLayersListWidget.SuperflatLayerEntry superflatLayerEntry) {
            List<FlatChunkGeneratorLayer> list = CustomizeFlatLevelScreen.this.config.getLayers();
            int i = this.children().indexOf(superflatLayerEntry);
            this.removeEntry(superflatLayerEntry);
            list.remove(superflatLayerEntry.field_62150);
            this.setSelected(list.isEmpty() ? null : this.children().get(Math.min(i, list.size())));
            CustomizeFlatLevelScreen.this.config.updateLayerBlocks();
            this.updateLayers();
            CustomizeFlatLevelScreen.this.updateRemoveLayerButton();
        }

        @Environment(EnvType.CLIENT)
        class SuperflatLayerEntry extends class_413$class_4192$class_11770 {
            final FlatChunkGeneratorLayer field_62150;
            private final int field_62151;

            public SuperflatLayerEntry(final FlatChunkGeneratorLayer flatChunkGeneratorLayer, final int i) {
                this.field_62150 = flatChunkGeneratorLayer;
                this.field_62151 = i;
            }

            @Override
            public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
                BlockState blockState = this.field_62150.getBlockState();
                ItemStack itemStack = this.createItemStackFor(blockState);
                this.renderIcon(context, this.getContentX(), this.getContentY(), itemStack);
                int i = this.getContentMiddleY() - 9 / 2;
                context.drawTextWithShadow(CustomizeFlatLevelScreen.this.textRenderer, itemStack.getName(), this.getContentX() + 18 + 5, i, Colors.WHITE);
                Text text;
                if (this.field_62151 == 0) {
                    text = Text.translatable("createWorld.customize.flat.layer.top", this.field_62150.getThickness());
                } else if (this.field_62151 == CustomizeFlatLevelScreen.this.config.getLayers().size() - 1) {
                    text = Text.translatable("createWorld.customize.flat.layer.bottom", this.field_62150.getThickness());
                } else {
                    text = Text.translatable("createWorld.customize.flat.layer", this.field_62150.getThickness());
                }

                context.drawTextWithShadow(
                    CustomizeFlatLevelScreen.this.textRenderer,
                    text,
                    this.getContentRightEnd() - CustomizeFlatLevelScreen.this.textRenderer.getWidth(text),
                    i,
                    Colors.WHITE
                );
            }

            private ItemStack createItemStackFor(BlockState state) {
                Item item = state.getBlock().asItem();
                if (item == Items.AIR) {
                    if (state.isOf(Blocks.WATER)) {
                        item = Items.WATER_BUCKET;
                    } else if (state.isOf(Blocks.LAVA)) {
                        item = Items.LAVA_BUCKET;
                    }
                }

                return new ItemStack(item);
            }

            @Override
            public Text getNarration() {
                ItemStack itemStack = this.createItemStackFor(this.field_62150.getBlockState());
                return !itemStack.isEmpty()
                    ? ScreenTexts.joinSentences(
                        Text.translatable("narrator.select", itemStack.getName()),
                        CustomizeFlatLevelScreen.SuperflatLayersListWidget.HEIGHT_TEXT,
                        Text.literal(String.valueOf(this.field_62150.getThickness()))
                    )
                    : ScreenTexts.EMPTY;
            }

            @Override
            public boolean mouseClicked(double mouseX, double mouseY, int button, boolean doubleClick) {
                SuperflatLayersListWidget.this.setSelected(this);
                return super.mouseClicked(mouseX, mouseY, button, doubleClick);
            }

            private void renderIcon(DrawContext context, int x, int y, ItemStack iconItem) {
                this.renderIconBackgroundTexture(context, x + 1, y + 1);
                if (!iconItem.isEmpty()) {
                    context.drawItemWithoutEntity(iconItem, x + 2, y + 2);
                }
            }

            private void renderIconBackgroundTexture(DrawContext context, int x, int y) {
                context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, CustomizeFlatLevelScreen.SLOT_TEXTURE, x, y, 18, 18);
            }
        }
    }
}

