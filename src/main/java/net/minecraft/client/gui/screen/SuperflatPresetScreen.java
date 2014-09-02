package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2220;
import net.minecraft.block.Blocks;
import net.minecraft.client.class_1321;
import net.minecraft.client.class_1322;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.FlatWorldHelper;
import net.minecraft.world.gen.layer.FlatWorldLayer;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class SuperflatPresetScreen extends Screen {
    private static final List PRESETS = Lists.newArrayList();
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
        this.title = I18n.translate("createWorld.customize.presets.title");
        this.shareText = I18n.translate("createWorld.customize.presets.share");
        this.listText = I18n.translate("createWorld.customize.presets.list");
        this.customPresetField = new TextFieldWidget(2, this.textRenderer, 50, 40, this.width - 100, 20);
        this.field_5082 = new class_1322(this);
        this.customPresetField.setMaxLength(1230);
        this.customPresetField.setText(this.parent.getConfigString());
        this.buttons
            .add(
                this.selectButton = new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("createWorld.customize.presets.select"))
            );
        this.buttons.add(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")));
        this.updateSelectButton();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.field_5082.handleMouse();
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

    private static void addRedstonePreset(String var0, Item var1, Biome var2, FlatWorldLayer... var3) {
        addOverworldPreset(var0, var1, 0, var2, null, var3);
    }

    private static void addPreset(String var0, Item var1, Biome var2, List var3, FlatWorldLayer... var4) {
        addOverworldPreset(var0, var1, 0, var2, var3, var4);
    }

    private static void addOverworldPreset(String var0, Item var1, int var2, Biome var3, List var4, FlatWorldLayer... var5) {
        FlatWorldHelper var6 = new FlatWorldHelper();

        for (int var7 = var5.length - 1; var7 >= 0; var7--) {
            var6.getLayers().add(var5[var7]);
        }

        var6.setBiomeId(var3.id);
        var6.updateLayerLevel();
        if (var4 != null) {
            for (String var8 : var4) {
                var6.getStructures().put(var8, Maps.newHashMap());
            }
        }

        PRESETS.add(new class_1321(var1, var2, var0, var6.toString()));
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
            Items.WATER_BUCKET,
            Biome.DEEP_OCEAN,
            Arrays.asList("biome_1", "oceanmonument"),
            new FlatWorldLayer(90, Blocks.WATER),
            new FlatWorldLayer(5, Blocks.SAND),
            new FlatWorldLayer(5, Blocks.DIRT),
            new FlatWorldLayer(5, Blocks.STONE),
            new FlatWorldLayer(1, Blocks.BEDROCK)
        );
        addOverworldPreset(
            "Overworld",
            Item.fromBlock(Blocks.TALLGRASS),
            class_2220.GRASS.method_8930(),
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
            Item.fromBlock(Blocks.SAND),
            Biome.DESERT,
            Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
            new FlatWorldLayer(8, Blocks.SAND),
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

