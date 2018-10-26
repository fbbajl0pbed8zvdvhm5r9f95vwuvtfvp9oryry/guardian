package net.minecraft.client.gui.screen;

import com.mojang.datafixers.Dynamic;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.gen.FlatWorldLayer;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;

@Environment(EnvType.CLIENT)
public class CustomizeFlatWorldScreen extends Screen {
    private final CreateWorldScreen parent;
    private FlatChunkGeneratorSettings generator = FlatChunkGeneratorSettings.ofDefault();
    private String title;
    private String blockText;
    private String heightText;
    private CustomizeFlatWorldScreen.LayerListWidget layers;
    private ButtonWidget addLayer;
    private ButtonWidget editLayer;
    private ButtonWidget removeLayer;

    public CustomizeFlatWorldScreen(CreateWorldScreen createWorldScreen, NbtCompound nbtCompound) {
        this.parent = createWorldScreen;
        this.m_64499120(nbtCompound);
    }

    public String getGeneratorOptions() {
        return this.generator.toString();
    }

    public NbtCompound m_31710303() {
        return (NbtCompound)this.generator.m_48412693(NbtOps.INSTANCE).getValue();
    }

    public void setGeneratorOptions(String string) {
        this.generator = FlatChunkGeneratorSettings.of(string);
    }

    public void m_64499120(NbtCompound nbtCompound) {
        this.generator = FlatChunkGeneratorSettings.m_26458840(new Dynamic<>(NbtOps.INSTANCE, nbtCompound));
    }

    @Override
    protected void init() {
        this.title = I18n.translate("createWorld.customize.flat.title");
        this.blockText = I18n.translate("createWorld.customize.flat.tile");
        this.heightText = I18n.translate("createWorld.customize.flat.height");
        this.layers = new CustomizeFlatWorldScreen.LayerListWidget();
        this.children.add(this.layers);
        this.addLayer = this.addButton(
            new ButtonWidget(2, this.width / 2 - 154, this.height - 52, 100, 20, I18n.translate("createWorld.customize.flat.addLayer") + " (NYI)") {
                @Override
                public void click(double d, double e) {
                    CustomizeFlatWorldScreen.this.generator.processLayers();
                    CustomizeFlatWorldScreen.this.setActive();
                }
            }
        );
        this.editLayer = this.addButton(
            new ButtonWidget(3, this.width / 2 - 50, this.height - 52, 100, 20, I18n.translate("createWorld.customize.flat.editLayer") + " (NYI)") {
                @Override
                public void click(double d, double e) {
                    CustomizeFlatWorldScreen.this.generator.processLayers();
                    CustomizeFlatWorldScreen.this.setActive();
                }
            }
        );
        this.removeLayer = this.addButton(
            new ButtonWidget(4, this.width / 2 - 155, this.height - 52, 150, 20, I18n.translate("createWorld.customize.flat.removeLayer")) {
                @Override
                public void click(double d, double e) {
                    if (CustomizeFlatWorldScreen.this.isActive()) {
                        List<FlatWorldLayer> list = CustomizeFlatWorldScreen.this.generator.getLayers();
                        int i = list.size() - CustomizeFlatWorldScreen.this.layers.focusedEntry - 1;
                        list.remove(i);
                        CustomizeFlatWorldScreen.this.layers.focusedEntry = Math.min(CustomizeFlatWorldScreen.this.layers.focusedEntry, list.size() - 1);
                        CustomizeFlatWorldScreen.this.generator.processLayers();
                        CustomizeFlatWorldScreen.this.setActive();
                    }
                }
            }
        );
        this.addButton(new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                CustomizeFlatWorldScreen.this.parent.generatorOptions = CustomizeFlatWorldScreen.this.m_31710303();
                CustomizeFlatWorldScreen.this.minecraft.openScreen(CustomizeFlatWorldScreen.this.parent);
                CustomizeFlatWorldScreen.this.generator.processLayers();
                CustomizeFlatWorldScreen.this.setActive();
            }
        });
        this.addButton(new ButtonWidget(5, this.width / 2 + 5, this.height - 52, 150, 20, I18n.translate("createWorld.customize.presets")) {
            @Override
            public void click(double d, double e) {
                CustomizeFlatWorldScreen.this.minecraft.openScreen(new PresetsScreen(CustomizeFlatWorldScreen.this));
                CustomizeFlatWorldScreen.this.generator.processLayers();
                CustomizeFlatWorldScreen.this.setActive();
            }
        });
        this.addButton(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                CustomizeFlatWorldScreen.this.minecraft.openScreen(CustomizeFlatWorldScreen.this.parent);
                CustomizeFlatWorldScreen.this.generator.processLayers();
                CustomizeFlatWorldScreen.this.setActive();
            }
        });
        this.addLayer.visible = false;
        this.editLayer.visible = false;
        this.generator.processLayers();
        this.setActive();
    }

    public void setActive() {
        boolean bl = this.isActive();
        this.removeLayer.active = bl;
        this.editLayer.active = bl;
        this.editLayer.active = false;
        this.addLayer.active = false;
    }

    private boolean isActive() {
        return this.layers.focusedEntry > -1 && this.layers.focusedEntry < this.generator.getLayers().size();
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.layers;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.layers.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        int k = this.width / 2 - 92 - 16;
        this.drawString(this.textRenderer, this.blockText, k, 32, 16777215);
        this.drawString(this.textRenderer, this.heightText, k + 2 + 213 - this.textRenderer.getWidth(this.heightText), 32, 16777215);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    class LayerListWidget extends ListWidget {
        public int focusedEntry = -1;

        public LayerListWidget() {
            super(
                CustomizeFlatWorldScreen.this.minecraft,
                CustomizeFlatWorldScreen.this.width,
                CustomizeFlatWorldScreen.this.height,
                43,
                CustomizeFlatWorldScreen.this.height - 60,
                24
            );
        }

        private void renderIcon(int i, int j, ItemStack itemStack) {
            this.renderIcon(i + 1, j + 1);
            GlStateManager.enableRescaleNormal();
            if (!itemStack.isEmpty()) {
                Lighting.turnOnGui();
                CustomizeFlatWorldScreen.this.itemRenderer.renderGuiItemModel(itemStack, i + 2, j + 2);
                Lighting.turnOff();
            }

            GlStateManager.disableRescaleNormal();
        }

        private void renderIcon(int i, int j) {
            this.renderIcon(i, j, 0, 0);
        }

        private void renderIcon(int i, int j, int k, int l) {
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(STATS_ICONS_LOCATION);
            float f = 0.0078125F;
            float g = 0.0078125F;
            int m = 18;
            int n = 18;
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(i + 0, j + 18, this.drawOffset).texture((k + 0) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 18, this.drawOffset).texture((k + 18) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 0, this.drawOffset).texture((k + 18) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 0, j + 0, this.drawOffset).texture((k + 0) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            tesselator.end();
        }

        @Override
        protected int size() {
            return CustomizeFlatWorldScreen.this.generator.getLayers().size();
        }

        @Override
        protected boolean entryClicked(int i, int j, double d, double e) {
            this.focusedEntry = i;
            CustomizeFlatWorldScreen.this.setActive();
            return true;
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return i == this.focusedEntry;
        }

        @Override
        protected void renderBackground() {
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n, float f) {
            FlatWorldLayer flatWorldLayer = CustomizeFlatWorldScreen.this.generator
                .getLayers()
                .get(CustomizeFlatWorldScreen.this.generator.getLayers().size() - i - 1);
            BlockState blockState = flatWorldLayer.getBlockState();
            Block block = blockState.getBlock();
            Item item = block.asItem();
            if (item == Items.AIR) {
                if (block == Blocks.WATER) {
                    item = Items.WATER_BUCKET;
                } else if (block == Blocks.LAVA) {
                    item = Items.LAVA_BUCKET;
                }
            }

            ItemStack itemStack = new ItemStack(item);
            String string = item.getName(itemStack).getFormattedString();
            this.renderIcon(j, k, itemStack);
            CustomizeFlatWorldScreen.this.textRenderer.draw(string, j + 18 + 5, k + 3, 16777215);
            String string2;
            if (i == 0) {
                string2 = I18n.translate("createWorld.customize.flat.layer.top", flatWorldLayer.getSize());
            } else if (i == CustomizeFlatWorldScreen.this.generator.getLayers().size() - 1) {
                string2 = I18n.translate("createWorld.customize.flat.layer.bottom", flatWorldLayer.getSize());
            } else {
                string2 = I18n.translate("createWorld.customize.flat.layer", flatWorldLayer.getSize());
            }

            CustomizeFlatWorldScreen.this.textRenderer
                .draw(string2, j + 2 + 213 - CustomizeFlatWorldScreen.this.textRenderer.getWidth(string2), k + 3, 16777215);
        }

        @Override
        protected int getScrollbarPosition() {
            return this.width - 70;
        }
    }
}

