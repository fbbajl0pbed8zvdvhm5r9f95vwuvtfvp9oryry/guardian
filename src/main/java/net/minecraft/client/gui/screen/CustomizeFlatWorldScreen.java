package net.minecraft.client.gui.screen;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.world.gen.FlatWorldLayer;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;

@Environment(EnvType.CLIENT)
public class CustomizeFlatWorldScreen extends Screen {
    private final CreateWorldScreen parent;
    private FlatChunkGeneratorSettings generator = FlatChunkGeneratorSettings.ofDefault();
    private String blockText;
    private String heightText;
    private CustomizeFlatWorldScreen.C_78599601 layers;
    private C_01559903 removeLayer;

    public CustomizeFlatWorldScreen(CreateWorldScreen createWorldScreen, NbtCompound nbtCompound) {
        super(new TranslatableText("createWorld.customize.flat.title"));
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
        this.blockText = I18n.translate("createWorld.customize.flat.tile");
        this.heightText = I18n.translate("createWorld.customize.flat.height");
        this.layers = new CustomizeFlatWorldScreen.C_78599601();
        this.children.add(this.layers);
        this.removeLayer = this.addButton(
            new C_01559903(this.width / 2 - 155, this.height - 52, 150, 20, I18n.translate("createWorld.customize.flat.removeLayer"), c_01559903 -> {
                if (this.isActive()) {
                    List<FlatWorldLayer> list = this.generator.getLayers();
                    int i = this.layers.getChildren().indexOf(this.layers.getSelected());
                    int j = list.size() - i - 1;
                    list.remove(j);
                    this.layers.setSelected(list.isEmpty() ? null : this.layers.getChildren().get(Math.min(i, list.size() - 1)));
                    this.generator.processLayers();
                    this.setActive();
                }
            })
        );
        this.addButton(new C_01559903(this.width / 2 + 5, this.height - 52, 150, 20, I18n.translate("createWorld.customize.presets"), c_01559903 -> {
            this.minecraft.openScreen(new PresetsScreen(this));
            this.generator.processLayers();
            this.setActive();
        }));
        this.addButton(new C_01559903(this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("gui.done"), c_01559903 -> {
            this.parent.f_71225390 = this.m_31710303();
            this.minecraft.openScreen(this.parent);
            this.generator.processLayers();
            this.setActive();
        }));
        this.addButton(new C_01559903(this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel"), c_01559903 -> {
            this.minecraft.openScreen(this.parent);
            this.generator.processLayers();
            this.setActive();
        }));
        this.generator.processLayers();
        this.setActive();
    }

    public void setActive() {
        this.removeLayer.active = this.isActive();
        this.layers.m_31935447();
    }

    private boolean isActive() {
        return this.layers.getSelected() != null;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.layers.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 8, 16777215);
        int k = this.width / 2 - 92 - 16;
        this.drawString(this.textRenderer, this.blockText, k, 32, 16777215);
        this.drawString(this.textRenderer, this.heightText, k + 2 + 213 - this.textRenderer.getWidth(this.heightText), 32, 16777215);
        super.render(i, j, f);
    }

    @Environment(EnvType.CLIENT)
    class C_78599601 extends EntryListWidget<CustomizeFlatWorldScreen.C_78599601.C_04772784> {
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
                this.add(new CustomizeFlatWorldScreen.C_78599601.C_04772784());
            }
        }

        public void setSelected(@Nullable CustomizeFlatWorldScreen.C_78599601.C_04772784 c_04772784) {
            super.setSelected(c_04772784);
            if (c_04772784 != null) {
                FlatWorldLayer flatWorldLayer = CustomizeFlatWorldScreen.this.generator
                    .getLayers()
                    .get(CustomizeFlatWorldScreen.this.generator.getLayers().size() - this.getChildren().indexOf(c_04772784) - 1);
                Item item = flatWorldLayer.getBlockState().getBlock().asItem();
                if (item != Items.AIR) {
                    NarratorChatListener.INSTANCE.m_23498058(new TranslatableText("narrator.select", item.getName(new ItemStack(item))).getString());
                }
            }
        }

        @Override
        protected void m_64376010(int i) {
            super.m_64376010(i);
            CustomizeFlatWorldScreen.this.setActive();
        }

        @Override
        protected boolean m_11149223() {
            return CustomizeFlatWorldScreen.this.m_47978329() == this;
        }

        @Override
        protected int m_16236042() {
            return this.width - 70;
        }

        public void m_31935447() {
            int i = this.getChildren().indexOf(this.getSelected());
            this.clear();

            for (int j = 0; j < CustomizeFlatWorldScreen.this.generator.getLayers().size(); j++) {
                this.add(new CustomizeFlatWorldScreen.C_78599601.C_04772784());
            }

            List<CustomizeFlatWorldScreen.C_78599601.C_04772784> list = this.getChildren();
            if (i >= 0 && i < list.size()) {
                this.setSelected(list.get(i));
            }
        }

        @Environment(EnvType.CLIENT)
        class C_04772784 extends EntryListWidget.Entry<CustomizeFlatWorldScreen.C_78599601.C_04772784> {
            private C_04772784() {
            }

            @Override
            public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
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
                this.m_39371798(k, j, itemStack);
                CustomizeFlatWorldScreen.this.textRenderer.draw(string, k + 18 + 5, j + 3, 16777215);
                String string2;
                if (i == 0) {
                    string2 = I18n.translate("createWorld.customize.flat.layer.top", flatWorldLayer.getSize());
                } else if (i == CustomizeFlatWorldScreen.this.generator.getLayers().size() - 1) {
                    string2 = I18n.translate("createWorld.customize.flat.layer.bottom", flatWorldLayer.getSize());
                } else {
                    string2 = I18n.translate("createWorld.customize.flat.layer", flatWorldLayer.getSize());
                }

                CustomizeFlatWorldScreen.this.textRenderer
                    .draw(string2, k + 2 + 213 - CustomizeFlatWorldScreen.this.textRenderer.getWidth(string2), j + 3, 16777215);
            }

            @Override
            public boolean mouseClicked(double d, double e, int i) {
                if (i == 0) {
                    C_78599601.this.setSelected(this);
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
                C_78599601.this.minecraft.getTextureManager().bind(GuiElement.STATS_ICONS_LOCATION);
                float f = 0.0078125F;
                float g = 0.0078125F;
                int m = 18;
                int n = 18;
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder bufferBuilder = tessellator.getBuffer();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
                bufferBuilder.vertex(i + 0, j + 18, C_78599601.this.drawOffset).texture((k + 0) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
                bufferBuilder.vertex(i + 18, j + 18, C_78599601.this.drawOffset).texture((k + 18) * 0.0078125F, (l + 18) * 0.0078125F).nextVertex();
                bufferBuilder.vertex(i + 18, j + 0, C_78599601.this.drawOffset).texture((k + 18) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
                bufferBuilder.vertex(i + 0, j + 0, C_78599601.this.drawOffset).texture((k + 0) * 0.0078125F, (l + 0) * 0.0078125F).nextVertex();
                tessellator.end();
            }
        }
    }
}

