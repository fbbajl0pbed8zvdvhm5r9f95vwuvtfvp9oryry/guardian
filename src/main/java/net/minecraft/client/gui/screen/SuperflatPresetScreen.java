package net.minecraft.client.gui.screen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.class_1321;
import net.minecraft.client.class_1322;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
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
    public void method_21947() {
        this.field_22537.clear();
        Keyboard.enableRepeatEvents(true);
        this.title = I18n.translate("createWorld.customize.presets.title");
        this.shareText = I18n.translate("createWorld.customize.presets.share");
        this.listText = I18n.translate("createWorld.customize.presets.list");
        this.customPresetField = new TextFieldWidget(this.field_22540, 50, 40, this.field_22535 - 100, 20);
        this.field_5082 = new class_1322(this);
        this.customPresetField.setMaxLength(1230);
        this.customPresetField.setText(this.parent.getConfigString());
        this.field_22537
            .add(
                this.selectButton = new ButtonWidget(
                    0, this.field_22535 / 2 - 155, this.field_22536 - 28, 150, 20, I18n.translate("createWorld.customize.presets.select")
                )
            );
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 + 5, this.field_22536 - 28, 150, 20, I18n.translate("gui.cancel")));
        this.updateSelectButton();
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        this.customPresetField.mouseClicked(var1, var2, var3);
        super.method_21926(var1, var2, var3);
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (!this.customPresetField.keyPressed(var1, var2)) {
            super.method_21924(var1, var2);
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 0 && this.isEntrySelected()) {
            this.parent.setConfigHelper(this.customPresetField.getText());
            this.field_22534.setScreen(this.parent);
        } else if (var1.id == 1) {
            this.field_22534.setScreen(this.parent);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.field_5082.method_21897(var1, var2, var3);
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 8, 16777215);
        this.method_21884(this.field_22540, this.shareText, 50, 30, 10526880);
        this.method_21884(this.field_22540, this.listText, 50, 70, 10526880);
        this.customPresetField.render();
        super.method_21925(var1, var2, var3);
    }

    @Override
    public void method_21936() {
        this.customPresetField.tick();
        super.method_21936();
    }

    public void updateSelectButton() {
        boolean var1 = this.isEntrySelected();
        this.selectButton.field_22511 = var1;
    }

    private boolean isEntrySelected() {
        return this.field_5082.field_5088 > -1 && this.field_5082.field_5088 < PRESETS.size() || this.customPresetField.getText().length() > 1;
    }

    private static void addRedstonePreset(String var0, Item var1, Biome var2, FlatWorldLayer... var3) {
        addPreset(var0, var1, var2, null, var3);
    }

    private static void addPreset(String var0, Item var1, Biome var2, List var3, FlatWorldLayer... var4) {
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
        addPreset(
            "Classic Flat",
            Item.fromBlock(Blocks.GRASS),
            Biome.PLAINS,
            Arrays.asList("village"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(2, Blocks.DIRT),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Tunnelers' Dream",
            Item.fromBlock(Blocks.STONE),
            Biome.EXTREME_HILLS,
            Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(5, Blocks.DIRT),
            new FlatWorldLayer(230, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Water World",
            Item.fromBlock(Blocks.FLOWING_WATER),
            Biome.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(90, Blocks.WATER),
            new FlatWorldLayer(5, Blocks.field_7431),
            new FlatWorldLayer(5, Blocks.DIRT),
            new FlatWorldLayer(5, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Overworld",
            Item.fromBlock(Blocks.TALLGRASS),
            Biome.PLAINS,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(59, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Snowy Kingdom",
            Item.fromBlock(Blocks.SNOW_LAYER),
            Biome.ICE_PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Blocks.SNOW_LAYER),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(59, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addPreset(
            "Bottomless Pit",
            Items.FEATHER,
            Biome.PLAINS,
            Arrays.asList("village", "biome_1"),
            new FlatWorldLayer(1, Blocks.GRASS),
            new FlatWorldLayer(3, Blocks.DIRT),
            new FlatWorldLayer(2, Blocks.COBBLESTONE)
        );
        addPreset(
            "Desert",
            Item.fromBlock(Blocks.field_7431),
            Biome.DESERT,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
            new FlatWorldLayer(8, Blocks.field_7431),
            new FlatWorldLayer(52, Blocks.SANDSTONE),
            new FlatWorldLayer(3, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addRedstonePreset(
            "Redstone Ready",
            Items.REDSTONE,
            Biome.DESERT,
            new FlatWorldLayer(52, Blocks.SANDSTONE),
            new FlatWorldLayer(3, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
    }
}

