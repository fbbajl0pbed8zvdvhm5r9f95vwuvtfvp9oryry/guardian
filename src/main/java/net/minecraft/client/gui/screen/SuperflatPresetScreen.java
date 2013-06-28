package net.minecraft.client.gui.screen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.class_1321;
import net.minecraft.client.class_1322;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.FlatWorldHelper;
import net.minecraft.world.gen.layer.FlatWorldLayer;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class SuperflatPresetScreen extends Screen {
    private static ItemRenderer field_5076 = new ItemRenderer();
    private static final List PRESETS = new ArrayList();
    private final CustomizeFlatLevelScreen parent;
    private String title;
    private String shareText;
    private String listText;
    private class_1322 field_5082;
    private ButtonWidget selectButton;
    private TextFieldWidget customPresetField;

    public SuperflatPresetScreen(CustomizeFlatLevelScreen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.buttons.clear();
        Keyboard.enableRepeatEvents(true);
        this.title = I18n.method_5933("createWorld.customize.presets.title");
        this.shareText = I18n.method_5933("createWorld.customize.presets.share");
        this.listText = I18n.method_5933("createWorld.customize.presets.list");
        this.customPresetField = new TextFieldWidget(this.textRenderer, 50, 40, this.width - 100, 20);
        this.field_5082 = new class_1322(this);
        this.customPresetField.setMaxLength(1230);
        this.customPresetField.setText(this.parent.getConfigString());
        this.buttons
            .add(
                this.selectButton = new ButtonWidget(
                    0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.method_5933("createWorld.customize.presets.select")
                )
            );
        this.buttons.add(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.method_5933("gui.cancel")));
        this.updateSelectButton();
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        this.customPresetField.mouseClicked(var1, var2, var3);
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (!this.customPresetField.keyPressed(var1, var2)) {
            super.keyPressed(var1, var2);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0 && this.isEntrySelected()) {
            this.parent.setConfigHelper(this.customPresetField.getText());
            this.client.setScreen(this.parent);
        } else if (var1.id == 1) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.field_5082.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
        this.drawWithShadow(this.textRenderer, this.shareText, 50, 30, 10526880);
        this.drawWithShadow(this.textRenderer, this.listText, 50, 70, 10526880);
        this.customPresetField.render();
        super.render(var1, var2, var3);
    }

    @Override
    public void tick() {
        this.customPresetField.tick();
        super.tick();
    }

    public void updateSelectButton() {
        boolean var1 = this.isEntrySelected();
        this.selectButton.active = var1;
    }

    private boolean isEntrySelected() {
        return this.field_5082.field_5088 > -1 && this.field_5082.field_5088 < PRESETS.size() || this.customPresetField.getText().length() > 1;
    }

    private static void method_4250(String var0, int var1, Biome var2, FlatWorldLayer... var3) {
        method_4249(var0, var1, var2, null, var3);
    }

    private static void method_4249(String var0, int var1, Biome var2, List var3, FlatWorldLayer... var4) {
        FlatWorldHelper var5 = new FlatWorldHelper();

        for (int var6 = var4.length - 1; var6 >= 0; var6--) {
            var5.getLayers().add(var4[var6]);
        }

        var5.setBiomeId(var2.id);
        var5.updateLayerLevel();
        if (var3 != null) {
            for (String var7 : var3) {
                var5.getStructures().put(var7, new HashMap());
            }
        }

        PRESETS.add(new class_1321(var1, var0, var5.toString()));
    }

    static {
        method_4249(
            "Classic Flat",
            Block.GRASS_BLOCK.id,
            Biome.PLAINS,
            Arrays.asList("village"),
            new FlatWorldLayer(1, Block.GRASS_BLOCK.id),
            new FlatWorldLayer(2, Block.DIRT.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        method_4249(
            "Tunnelers' Dream",
            Block.STONE_BLOCK.id,
            Biome.EXTREME_HILLS,
            Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
            new FlatWorldLayer(1, Block.GRASS_BLOCK.id),
            new FlatWorldLayer(5, Block.DIRT.id),
            new FlatWorldLayer(230, Block.STONE_BLOCK.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        method_4249(
            "Water World",
            Block.FLOWING_WATER.id,
            Biome.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(90, Block.WATER.id),
            new FlatWorldLayer(5, Block.SAND_BLOCK.id),
            new FlatWorldLayer(5, Block.DIRT.id),
            new FlatWorldLayer(5, Block.STONE_BLOCK.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        method_4249(
            "Overworld",
            Block.TALLGRASS.id,
            Biome.PLAINS,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
            new FlatWorldLayer(1, Block.GRASS_BLOCK.id),
            new FlatWorldLayer(3, Block.DIRT.id),
            new FlatWorldLayer(59, Block.STONE_BLOCK.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        method_4249(
            "Snowy Kingdom",
            Block.SNOW_LAYER.id,
            Biome.ICE_PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Block.SNOW_LAYER.id),
            new FlatWorldLayer(1, Block.GRASS_BLOCK.id),
            new FlatWorldLayer(3, Block.DIRT.id),
            new FlatWorldLayer(59, Block.STONE_BLOCK.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        method_4249(
            "Bottomless Pit",
            Item.FEATHER.id,
            Biome.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Block.GRASS_BLOCK.id),
            new FlatWorldLayer(3, Block.DIRT.id),
            new FlatWorldLayer(2, Block.STONE_BRICKS.id)
        );
        method_4249(
            "Desert",
            Block.SAND_BLOCK.id,
            Biome.DESERT,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
            new FlatWorldLayer(8, Block.SAND_BLOCK.id),
            new FlatWorldLayer(52, Block.SANDSTONE.id),
            new FlatWorldLayer(3, Block.STONE_BLOCK.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
        method_4250(
            "Redstone Ready",
            Item.REDSTONE.id,
            Biome.DESERT,
            new FlatWorldLayer(52, Block.SANDSTONE.id),
            new FlatWorldLayer(3, Block.STONE_BLOCK.id),
            new FlatWorldLayer(1, Block.BEDROCK.id)
        );
    }
}

