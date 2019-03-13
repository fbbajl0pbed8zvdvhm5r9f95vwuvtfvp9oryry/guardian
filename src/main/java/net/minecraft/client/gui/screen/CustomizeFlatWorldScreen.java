package net.minecraft.client.gui.screen;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.FlatWorldLayer;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;

@Environment(EnvType.CLIENT)
public class CustomizeFlatWorldScreen extends Screen {
    private final CreateWorldScreen parent;
    private FlatChunkGeneratorSettings generator = FlatChunkGeneratorSettings.ofDefault();
    private String title;
    private String blockText;
    private String heightText;
    private CustomizeFlatWorldScreen.C_78599601 layers;
    private C_01559903 removeLayer;
    public int addLayer = -1;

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
        this.layers = new CustomizeFlatWorldScreen.C_78599601();
        this.children.add(this.layers);
        this.removeLayer = this.addButton(
            new C_01559903(this.width / 2 - 155, this.height - 52, 150, 20, I18n.translate("createWorld.customize.flat.removeLayer")) {
                @Override
                public void m_83430595() {
                    if (CustomizeFlatWorldScreen.this.isActive()) {
                        List<FlatWorldLayer> list = CustomizeFlatWorldScreen.this.generator.getLayers();
                        int i = list.size() - CustomizeFlatWorldScreen.this.addLayer - 1;
                        list.remove(i);
                        CustomizeFlatWorldScreen.this.addLayer = Math.min(CustomizeFlatWorldScreen.this.addLayer, list.size() - 1);
                        CustomizeFlatWorldScreen.this.generator.processLayers();
                        CustomizeFlatWorldScreen.this.setActive();
                    }
                }
            }
        );
        this.addButton(new C_01559903(this.width / 2 + 5, this.height - 52, 150, 20, I18n.translate("createWorld.customize.presets")) {
            @Override
            public void m_83430595() {
                CustomizeFlatWorldScreen.this.minecraft.openScreen(new PresetsScreen(CustomizeFlatWorldScreen.this));
                CustomizeFlatWorldScreen.this.generator.processLayers();
                CustomizeFlatWorldScreen.this.setActive();
            }
        });
        this.addButton(new C_01559903(this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void m_83430595() {
                CustomizeFlatWorldScreen.this.parent.generatorOptions = CustomizeFlatWorldScreen.this.m_31710303();
                CustomizeFlatWorldScreen.this.minecraft.openScreen(CustomizeFlatWorldScreen.this.parent);
                CustomizeFlatWorldScreen.this.generator.processLayers();
                CustomizeFlatWorldScreen.this.setActive();
            }
        });
        this.addButton(new C_01559903(this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void m_83430595() {
                CustomizeFlatWorldScreen.this.minecraft.openScreen(CustomizeFlatWorldScreen.this.parent);
                CustomizeFlatWorldScreen.this.generator.processLayers();
                CustomizeFlatWorldScreen.this.setActive();
            }
        });
        this.generator.processLayers();
        this.setActive();
    }

    public void setActive() {
        this.removeLayer.active = this.isActive();
        this.layers.m_31935447();
    }

    private boolean isActive() {
        return this.addLayer > -1 && this.addLayer < this.generator.getLayers().size();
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
    class C_04772784 extends EntryListWidget.Entry<CustomizeFlatWorldScreen.C_04772784> {
        private C_04772784() {
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            FlatWorldLayer flatWorldLayer = CustomizeFlatWorldScreen.this.generator
                .getLayers()
                .get(CustomizeFlatWorldScreen.this.generator.getLayers().size() - this.index - 1);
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
            this.m_39371798(this.getX(), this.getY(), itemStack);
            CustomizeFlatWorldScreen.this.textRenderer.draw(string, this.getX() + 18 + 5, this.getY() + 3, 16777215);
            String string2;
            if (this.index == 0) {
                string2 = I18n.translate("createWorld.customize.flat.layer.top", flatWorldLayer.getSize());
            } else if (this.index == CustomizeFlatWorldScreen.this.generator.getLayers().size() - 1) {
                string2 = I18n.translate("createWorld.customize.flat.layer.bottom", flatWorldLayer.getSize());
            } else {
                string2 = I18n.translate("createWorld.customize.flat.layer", flatWorldLayer.getSize());
            }

            CustomizeFlatWorldScreen.this.textRenderer
                .draw(string2, this.getX() + 2 + 213 - CustomizeFlatWorldScreen.this.textRenderer.getWidth(string2), this.getY() + 3, 16777215);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (i == 0) {
                CustomizeFlatWorldScreen.this.addLayer = this.index;
                CustomizeFlatWorldScreen.this.setActive();
                return true;
            } else {
                return false;
            }
        }

        private void m_39371798(int i, int j, ItemStack itemStack) {
            this.m_13536536(i + 1, j + 1);
            GlStateManager.enableRescaleNormal();
            if (!itemStack.isEmpty()) {
                Lighting.turnOnGui();
                CustomizeFlatWorldScreen.this.itemRenderer.renderGuiItemModel(itemStack, i + 2, j + 2);
                Lighting.turnOff();
            }

            GlStateManager.disableRescaleNormal();
        }

        private void m_13536536(int i, int j) {
            this.m_40108074(i, j, 0, 0);
        }

        private void m_40108074(int i, int j, int k, int l) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            CustomizeFlatWorldScreen.this.minecraft.getTextureManager().bind(GuiElement.STATS_ICONS_LOCATION);
            float f = 0.0078125F;
            float g = 0.0078125F;
            int m = 18;
            int n = 18;
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(i + 0, j + 18, CustomizeFlatWorldScreen.this.drawOffset).texture((k + 0) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 18, CustomizeFlatWorldScreen.this.drawOffset).texture((k + 18) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 18, j + 0, CustomizeFlatWorldScreen.this.drawOffset).texture((k + 18) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            bufferBuilder.vertex(i + 0, j + 0, CustomizeFlatWorldScreen.this.drawOffset).texture((k + 0) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
            tessellator.end();
        }
    }

    @Environment(EnvType.CLIENT)
    class C_78599601 extends EntryListWidget<CustomizeFlatWorldScreen.C_04772784> {
        public C_78599601() {
            super(
                CustomizeFlatWorldScreen.this.minecraft,
                CustomizeFlatWorldScreen.this.width,
                CustomizeFlatWorldScreen.this.height,
                43,
                CustomizeFlatWorldScreen.this.height - 60,
                24
            );

            for (int i = 0; i < CustomizeFlatWorldScreen.this.generator.getLayers().size(); i++) {
                this.add(CustomizeFlatWorldScreen.this.new C_04772784());
            }
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return i == CustomizeFlatWorldScreen.this.addLayer;
        }

        @Override
        protected void m_59847856(int i) {
            CustomizeFlatWorldScreen.this.addLayer = MathHelper.clamp(CustomizeFlatWorldScreen.this.addLayer + i, 0, this.size() - 1);
            if (CustomizeFlatWorldScreen.this.addLayer > -1 && CustomizeFlatWorldScreen.this.addLayer < this.size()) {
                this.m_05038732(this.getChildren().get(CustomizeFlatWorldScreen.this.addLayer));
            }

            CustomizeFlatWorldScreen.this.setActive();
        }

        @Override
        protected boolean m_19054968() {
            return CustomizeFlatWorldScreen.this.getFocused() == this;
        }

        @Override
        public boolean m_09071144() {
            return true;
        }

        @Override
        public void changeFocus(boolean bl) {
            if (bl && CustomizeFlatWorldScreen.this.addLayer < 0) {
                CustomizeFlatWorldScreen.this.addLayer = 0;
                CustomizeFlatWorldScreen.this.setActive();
            }
        }

        @Override
        protected int getScrollbarPosition() {
            return this.width - 70;
        }

        public void m_31935447() {
            this.clear();

            for (int i = 0; i < CustomizeFlatWorldScreen.this.generator.getLayers().size(); i++) {
                this.add(CustomizeFlatWorldScreen.this.new C_04772784());
            }
        }
    }
}

