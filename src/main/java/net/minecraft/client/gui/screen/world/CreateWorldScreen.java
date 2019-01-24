package net.minecraft.client.gui.screen.world;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.JsonOps;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screen.CustomizeFlatWorldScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.unmapped.C_68193274;
import net.minecraft.world.GameMode;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class CreateWorldScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget displayNameField;
    private TextFieldWidget seedField;
    private String worldSaveName;
    private String gameModeName = "survival";
    private String savedGameModeName;
    private boolean structures = true;
    private boolean allowCommands;
    private boolean cheatsEnabled;
    private boolean bonusChest;
    private boolean hardcore;
    private boolean creatingLevel;
    private boolean moreOptionsOpen;
    private ButtonWidget f_20344201;
    private ButtonWidget gameMode;
    private ButtonWidget moreWorldOptions;
    private ButtonWidget generateStructures;
    private ButtonWidget bonusChestButton;
    private ButtonWidget mapTypeButton;
    private ButtonWidget allowCommandsButton;
    private ButtonWidget customizeButton;
    private String firstGameModeDescriptionLine;
    private String secondGameModeDescriptionLine;
    private String seed;
    private String worldName;
    private int generatorType;
    public NbtCompound generatorOptions = new NbtCompound();
    private static final String[] ILLEGAL_FOLDER_NAMES = new String[]{
        "CON",
        "COM",
        "PRN",
        "AUX",
        "CLOCK$",
        "NUL",
        "COM1",
        "COM2",
        "COM3",
        "COM4",
        "COM5",
        "COM6",
        "COM7",
        "COM8",
        "COM9",
        "LPT1",
        "LPT2",
        "LPT3",
        "LPT4",
        "LPT5",
        "LPT6",
        "LPT7",
        "LPT8",
        "LPT9"
    };

    public CreateWorldScreen(Screen screen) {
        this.parent = screen;
        this.seed = "";
        this.worldName = I18n.translate("selectWorld.newWorld");
    }

    @Override
    public void tick() {
        this.displayNameField.tick();
        this.seedField.tick();
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.f_20344201 = this.addButton(new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("selectWorld.create")) {
            @Override
            public void click(double d, double e) {
                CreateWorldScreen.this.m_24676922();
            }
        });
        this.addButton(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                CreateWorldScreen.this.minecraft.openScreen(CreateWorldScreen.this.parent);
            }
        });
        this.gameMode = this.addButton(new ButtonWidget(2, this.width / 2 - 75, 115, 150, 20, I18n.translate("selectWorld.gameMode")) {
            @Override
            public void click(double d, double e) {
                if ("survival".equals(CreateWorldScreen.this.gameModeName)) {
                    if (!CreateWorldScreen.this.cheatsEnabled) {
                        CreateWorldScreen.this.allowCommands = false;
                    }

                    CreateWorldScreen.this.hardcore = false;
                    CreateWorldScreen.this.gameModeName = "hardcore";
                    CreateWorldScreen.this.hardcore = true;
                    CreateWorldScreen.this.allowCommandsButton.active = false;
                    CreateWorldScreen.this.bonusChestButton.active = false;
                    CreateWorldScreen.this.updateSettingsLabels();
                } else if ("hardcore".equals(CreateWorldScreen.this.gameModeName)) {
                    if (!CreateWorldScreen.this.cheatsEnabled) {
                        CreateWorldScreen.this.allowCommands = true;
                    }

                    CreateWorldScreen.this.hardcore = false;
                    CreateWorldScreen.this.gameModeName = "creative";
                    CreateWorldScreen.this.updateSettingsLabels();
                    CreateWorldScreen.this.hardcore = false;
                    CreateWorldScreen.this.allowCommandsButton.active = true;
                    CreateWorldScreen.this.bonusChestButton.active = true;
                } else {
                    if (!CreateWorldScreen.this.cheatsEnabled) {
                        CreateWorldScreen.this.allowCommands = false;
                    }

                    CreateWorldScreen.this.gameModeName = "survival";
                    CreateWorldScreen.this.updateSettingsLabels();
                    CreateWorldScreen.this.allowCommandsButton.active = true;
                    CreateWorldScreen.this.bonusChestButton.active = true;
                    CreateWorldScreen.this.hardcore = false;
                }

                CreateWorldScreen.this.updateSettingsLabels();
            }
        });
        this.moreWorldOptions = this.addButton(new ButtonWidget(3, this.width / 2 - 75, 187, 150, 20, I18n.translate("selectWorld.moreWorldOptions")) {
            @Override
            public void click(double d, double e) {
                CreateWorldScreen.this.toggleMoreOptions();
            }
        });
        this.generateStructures = this.addButton(new ButtonWidget(4, this.width / 2 - 155, 100, 150, 20, I18n.translate("selectWorld.mapFeatures")) {
            @Override
            public void click(double d, double e) {
                CreateWorldScreen.this.structures = !CreateWorldScreen.this.structures;
                CreateWorldScreen.this.updateSettingsLabels();
            }
        });
        this.generateStructures.visible = false;
        this.bonusChestButton = this.addButton(new ButtonWidget(7, this.width / 2 + 5, 151, 150, 20, I18n.translate("selectWorld.bonusItems")) {
            @Override
            public void click(double d, double e) {
                CreateWorldScreen.this.bonusChest = !CreateWorldScreen.this.bonusChest;
                CreateWorldScreen.this.updateSettingsLabels();
            }
        });
        this.bonusChestButton.visible = false;
        this.mapTypeButton = this.addButton(new ButtonWidget(5, this.width / 2 + 5, 100, 150, 20, I18n.translate("selectWorld.mapType")) {
            @Override
            public void click(double d, double e) {
                CreateWorldScreen.this.generatorType++;
                if (CreateWorldScreen.this.generatorType >= WorldGeneratorType.BY_ID.length) {
                    CreateWorldScreen.this.generatorType = 0;
                }

                while (!CreateWorldScreen.this.canShowCurrentWorldGenerator()) {
                    CreateWorldScreen.this.generatorType++;
                    if (CreateWorldScreen.this.generatorType >= WorldGeneratorType.BY_ID.length) {
                        CreateWorldScreen.this.generatorType = 0;
                    }
                }

                CreateWorldScreen.this.generatorOptions = new NbtCompound();
                CreateWorldScreen.this.updateSettingsLabels();
                CreateWorldScreen.this.setScreen(CreateWorldScreen.this.moreOptionsOpen);
            }
        });
        this.mapTypeButton.visible = false;
        this.allowCommandsButton = this.addButton(new ButtonWidget(6, this.width / 2 - 155, 151, 150, 20, I18n.translate("selectWorld.allowCommands")) {
            @Override
            public void click(double d, double e) {
                CreateWorldScreen.this.cheatsEnabled = true;
                CreateWorldScreen.this.allowCommands = !CreateWorldScreen.this.allowCommands;
                CreateWorldScreen.this.updateSettingsLabels();
            }
        });
        this.allowCommandsButton.visible = false;
        this.customizeButton = this.addButton(new ButtonWidget(8, this.width / 2 + 5, 120, 150, 20, I18n.translate("selectWorld.customizeType")) {
            @Override
            public void click(double d, double e) {
                if (WorldGeneratorType.BY_ID[CreateWorldScreen.this.generatorType] == WorldGeneratorType.FLAT) {
                    CreateWorldScreen.this.minecraft.openScreen(new CustomizeFlatWorldScreen(CreateWorldScreen.this, CreateWorldScreen.this.generatorOptions));
                }

                if (WorldGeneratorType.BY_ID[CreateWorldScreen.this.generatorType] == WorldGeneratorType.BUFFET) {
                    CreateWorldScreen.this.minecraft.openScreen(new C_68193274(CreateWorldScreen.this, CreateWorldScreen.this.generatorOptions));
                }
            }
        });
        this.customizeButton.visible = false;
        this.displayNameField = new TextFieldWidget(9, this.textRenderer, this.width / 2 - 100, 60, 200, 20);
        this.displayNameField.setFocused(true);
        this.displayNameField.setText(this.worldName);
        this.seedField = new TextFieldWidget(10, this.textRenderer, this.width / 2 - 100, 60, 200, 20);
        this.seedField.setText(this.seed);
        this.setScreen(this.moreOptionsOpen);
        this.getSaveDirectoryName();
        this.updateSettingsLabels();
    }

    private void getSaveDirectoryName() {
        this.worldSaveName = this.displayNameField.getText().trim();

        for (char c : SharedConstants.INVALID_FILE_CHARS) {
            this.worldSaveName = this.worldSaveName.replace(c, '_');
        }

        if (StringUtils.isEmpty(this.worldSaveName)) {
            this.worldSaveName = "World";
        }

        this.worldSaveName = getWorldSaveName(this.minecraft.getWorldStorageSource(), this.worldSaveName);
    }

    private void updateSettingsLabels() {
        this.gameMode.message = I18n.translate("selectWorld.gameMode") + ": " + I18n.translate("selectWorld.gameMode." + this.gameModeName);
        this.firstGameModeDescriptionLine = I18n.translate("selectWorld.gameMode." + this.gameModeName + ".line1");
        this.secondGameModeDescriptionLine = I18n.translate("selectWorld.gameMode." + this.gameModeName + ".line2");
        this.generateStructures.message = I18n.translate("selectWorld.mapFeatures") + " ";
        if (this.structures) {
            this.generateStructures.message = this.generateStructures.message + I18n.translate("options.on");
        } else {
            this.generateStructures.message = this.generateStructures.message + I18n.translate("options.off");
        }

        this.bonusChestButton.message = I18n.translate("selectWorld.bonusItems") + " ";
        if (this.bonusChest && !this.hardcore) {
            this.bonusChestButton.message = this.bonusChestButton.message + I18n.translate("options.on");
        } else {
            this.bonusChestButton.message = this.bonusChestButton.message + I18n.translate("options.off");
        }

        this.mapTypeButton.message = I18n.translate("selectWorld.mapType")
            + " "
            + I18n.translate(WorldGeneratorType.BY_ID[this.generatorType].getTranslationKey());
        this.allowCommandsButton.message = I18n.translate("selectWorld.allowCommands") + " ";
        if (this.allowCommands && !this.hardcore) {
            this.allowCommandsButton.message = this.allowCommandsButton.message + I18n.translate("options.on");
        } else {
            this.allowCommandsButton.message = this.allowCommandsButton.message + I18n.translate("options.off");
        }
    }

    public static String getWorldSaveName(WorldStorageSource worldStorageSource, String string) {
        string = string.replaceAll("[\\./\"]", "_");

        for (String string2 : ILLEGAL_FOLDER_NAMES) {
            if (string.equalsIgnoreCase(string2)) {
                string = "_" + string + "_";
            }
        }

        while (worldStorageSource.needsConversion(string) != null) {
            string = string + "-";
        }

        return string;
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    private void m_24676922() {
        this.minecraft.openScreen(null);
        if (!this.creatingLevel) {
            this.creatingLevel = true;
            long l = new Random().nextLong();
            String string = this.seedField.getText();
            if (!StringUtils.isEmpty(string)) {
                try {
                    long m = Long.parseLong(string);
                    if (m != 0L) {
                        l = m;
                    }
                } catch (NumberFormatException numberFormatException) {
                    l = string.hashCode();
                }
            }

            WorldSettings worldSettings = new WorldSettings(
                l, GameMode.byKey(this.gameModeName), this.structures, this.hardcore, WorldGeneratorType.BY_ID[this.generatorType]
            );
            worldSettings.setGeneratorOptions(Dynamic.convert(NbtOps.INSTANCE, JsonOps.INSTANCE, this.generatorOptions));
            if (this.bonusChest && !this.hardcore) {
                worldSettings.enableBonusChest();
            }

            if (this.allowCommands && !this.hardcore) {
                worldSettings.enableCommands();
            }

            this.minecraft.startGame(this.worldSaveName, this.displayNameField.getText().trim(), worldSettings);
        }
    }

    private boolean canShowCurrentWorldGenerator() {
        WorldGeneratorType worldGeneratorType = WorldGeneratorType.BY_ID[this.generatorType];
        if (worldGeneratorType == null || !worldGeneratorType.isVisible()) {
            return false;
        } else {
            return worldGeneratorType == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES ? isShiftDown() : true;
        }
    }

    private void toggleMoreOptions() {
        this.setScreen(!this.moreOptionsOpen);
    }

    private void setScreen(boolean bl) {
        this.moreOptionsOpen = bl;
        if (WorldGeneratorType.BY_ID[this.generatorType] == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.gameMode.visible = !this.moreOptionsOpen;
            this.gameMode.active = false;
            if (this.savedGameModeName == null) {
                this.savedGameModeName = this.gameModeName;
            }

            this.gameModeName = "spectator";
            this.generateStructures.visible = false;
            this.bonusChestButton.visible = false;
            this.mapTypeButton.visible = this.moreOptionsOpen;
            this.allowCommandsButton.visible = false;
            this.customizeButton.visible = false;
        } else {
            this.gameMode.visible = !this.moreOptionsOpen;
            this.gameMode.active = true;
            if (this.savedGameModeName != null) {
                this.gameModeName = this.savedGameModeName;
                this.savedGameModeName = null;
            }

            this.generateStructures.visible = this.moreOptionsOpen && WorldGeneratorType.BY_ID[this.generatorType] != WorldGeneratorType.CUSTOMIZED;
            this.bonusChestButton.visible = this.moreOptionsOpen;
            this.mapTypeButton.visible = this.moreOptionsOpen;
            this.allowCommandsButton.visible = this.moreOptionsOpen;
            this.customizeButton.visible = this.moreOptionsOpen && WorldGeneratorType.BY_ID[this.generatorType].isCustomizable();
        }

        this.updateSettingsLabels();
        if (this.moreOptionsOpen) {
            this.moreWorldOptions.message = I18n.translate("gui.done");
        } else {
            this.moreWorldOptions.message = I18n.translate("selectWorld.moreWorldOptions");
        }
    }

    @Override
    public boolean charTyped(char c, int i) {
        if (this.displayNameField.isFocused() && !this.moreOptionsOpen) {
            this.displayNameField.charTyped(c, i);
            this.worldName = this.displayNameField.getText();
            this.f_20344201.active = !this.displayNameField.getText().isEmpty();
            this.getSaveDirectoryName();
            return true;
        } else if (this.seedField.isFocused() && this.moreOptionsOpen) {
            this.seedField.charTyped(c, i);
            this.seed = this.seedField.getText();
            return true;
        } else {
            return super.charTyped(c, i);
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (this.displayNameField.isFocused() && !this.moreOptionsOpen) {
            this.displayNameField.keyPressed(i, j, k);
            this.worldName = this.displayNameField.getText();
            this.f_20344201.active = !this.displayNameField.getText().isEmpty();
            this.getSaveDirectoryName();
        } else if (this.seedField.isFocused() && this.moreOptionsOpen) {
            this.seedField.keyPressed(i, j, k);
            this.seed = this.seedField.getText();
        }

        if (this.f_20344201.active && (i == 257 || i == 335)) {
            this.m_24676922();
        }

        return true;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (super.mouseClicked(d, e, i)) {
            return true;
        } else {
            return this.moreOptionsOpen ? this.seedField.mouseClicked(d, e, i) : this.displayNameField.mouseClicked(d, e, i);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("selectWorld.create"), this.width / 2, 20, -1);
        if (this.moreOptionsOpen) {
            this.drawString(this.textRenderer, I18n.translate("selectWorld.enterSeed"), this.width / 2 - 100, 47, -6250336);
            this.drawString(this.textRenderer, I18n.translate("selectWorld.seedInfo"), this.width / 2 - 100, 85, -6250336);
            if (this.generateStructures.visible) {
                this.drawString(this.textRenderer, I18n.translate("selectWorld.mapFeatures.info"), this.width / 2 - 150, 122, -6250336);
            }

            if (this.allowCommandsButton.visible) {
                this.drawString(this.textRenderer, I18n.translate("selectWorld.allowCommands.info"), this.width / 2 - 150, 172, -6250336);
            }

            this.seedField.render(i, j, f);
            if (WorldGeneratorType.BY_ID[this.generatorType].hasInfo()) {
                this.textRenderer
                    .splitAndDraw(
                        I18n.translate(WorldGeneratorType.BY_ID[this.generatorType].getInfoTranslationKey()),
                        this.mapTypeButton.x + 2,
                        this.mapTypeButton.y + 22,
                        this.mapTypeButton.getWidth(),
                        10526880
                    );
            }
        } else {
            this.drawString(this.textRenderer, I18n.translate("selectWorld.enterName"), this.width / 2 - 100, 47, -6250336);
            this.drawString(this.textRenderer, I18n.translate("selectWorld.resultFolder") + " " + this.worldSaveName, this.width / 2 - 100, 85, -6250336);
            this.displayNameField.render(i, j, f);
            this.drawCenteredString(this.textRenderer, this.firstGameModeDescriptionLine, this.width / 2, 137, -6250336);
            this.drawCenteredString(this.textRenderer, this.secondGameModeDescriptionLine, this.width / 2, 149, -6250336);
        }

        super.render(i, j, f);
    }

    public void copyWorld(WorldData worldData) {
        this.worldName = I18n.translate("selectWorld.newWorld.copyOf", worldData.getName());
        this.seed = worldData.getSeed() + "";
        WorldGeneratorType worldGeneratorType = worldData.getGeneratorType() == WorldGeneratorType.CUSTOMIZED
            ? WorldGeneratorType.DEFAULT
            : worldData.getGeneratorType();
        this.generatorType = worldGeneratorType.getId();
        this.generatorOptions = worldData.getGeneratorOptions();
        this.structures = worldData.allowStructures();
        this.allowCommands = worldData.allowCommands();
        if (worldData.isHardcore()) {
            this.gameModeName = "hardcore";
        } else if (worldData.getDefaultGameMode().isSurvival()) {
            this.gameModeName = "survival";
        } else if (worldData.getDefaultGameMode().isCreative()) {
            this.gameModeName = "creative";
        }
    }
}

