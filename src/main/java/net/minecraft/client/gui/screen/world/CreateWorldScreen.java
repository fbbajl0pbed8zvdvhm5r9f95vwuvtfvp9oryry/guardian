package net.minecraft.client.gui.screen.world;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.CustomizeFlatLevelScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.LevelStorageAccess;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class CreateWorldScreen extends Screen {
    private Screen parent;
    private TextFieldWidget levelNameField;
    private TextFieldWidget seedField;
    private String saveDirectoryName;
    private String gamemodeName = "survival";
    private boolean structures = true;
    private boolean tweakedCheats;
    private boolean cheatsEnabled;
    private boolean bonusChest;
    private boolean hardcore;
    private boolean creatingLevel;
    private boolean moreOptionsOpen;
    private ButtonWidget gameModeButton;
    private ButtonWidget moreWorldOptionsButton;
    private ButtonWidget generateStructuresButton;
    private ButtonWidget bonusChestButton;
    private ButtonWidget mapTypeSwitchButton;
    private ButtonWidget allowCommandsButton;
    private ButtonWidget customizeButton;
    private String firstGameModeDescriptionLine;
    private String secondGameModeDescriptionLine;
    private String seed;
    private String levelName;
    private int generatorType;
    public String generatorOptions = "";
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

    public CreateWorldScreen(Screen var1) {
        this.parent = var1;
        this.seed = "";
        this.levelName = I18n.translate("selectWorld.newWorld");
    }

    @Override
    public void method_21936() {
        this.levelNameField.tick();
        this.seedField.tick();
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 155, this.field_22536 - 28, 150, 20, I18n.translate("selectWorld.create")));
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 + 5, this.field_22536 - 28, 150, 20, I18n.translate("gui.cancel")));
        this.field_22537.add(this.gameModeButton = new ButtonWidget(2, this.field_22535 / 2 - 75, 115, 150, 20, I18n.translate("selectWorld.gameMode")));
        this.field_22537
            .add(this.moreWorldOptionsButton = new ButtonWidget(3, this.field_22535 / 2 - 75, 187, 150, 20, I18n.translate("selectWorld.moreWorldOptions")));
        this.field_22537
            .add(this.generateStructuresButton = new ButtonWidget(4, this.field_22535 / 2 - 155, 100, 150, 20, I18n.translate("selectWorld.mapFeatures")));
        this.generateStructuresButton.field_22512 = false;
        this.field_22537.add(this.bonusChestButton = new ButtonWidget(7, this.field_22535 / 2 + 5, 151, 150, 20, I18n.translate("selectWorld.bonusItems")));
        this.bonusChestButton.field_22512 = false;
        this.field_22537.add(this.mapTypeSwitchButton = new ButtonWidget(5, this.field_22535 / 2 + 5, 100, 150, 20, I18n.translate("selectWorld.mapType")));
        this.mapTypeSwitchButton.field_22512 = false;
        this.field_22537
            .add(this.allowCommandsButton = new ButtonWidget(6, this.field_22535 / 2 - 155, 151, 150, 20, I18n.translate("selectWorld.allowCommands")));
        this.allowCommandsButton.field_22512 = false;
        this.field_22537.add(this.customizeButton = new ButtonWidget(8, this.field_22535 / 2 + 5, 120, 150, 20, I18n.translate("selectWorld.customizeType")));
        this.customizeButton.field_22512 = false;
        this.levelNameField = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 100, 60, 200, 20);
        this.levelNameField.setFocused(true);
        this.levelNameField.setText(this.levelName);
        this.seedField = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 100, 60, 200, 20);
        this.seedField.setText(this.seed);
        this.setMoreOptionsOpen(this.moreOptionsOpen);
        this.updateSaveFolderName();
        this.updateSettingsLabels();
    }

    private void updateSaveFolderName() {
        this.saveDirectoryName = this.levelNameField.getText().trim();

        for (char var4 : SharedConstants.INVALID_LEVEL_NAME_CHARS) {
            this.saveDirectoryName = this.saveDirectoryName.replace(var4, '_');
        }

        if (MathHelper.isEmpty(this.saveDirectoryName)) {
            this.saveDirectoryName = "World";
        }

        this.saveDirectoryName = checkDirectoryName(this.field_22534.getCurrentSave(), this.saveDirectoryName);
    }

    private void updateSettingsLabels() {
        this.gameModeButton.field_22510 = I18n.translate("selectWorld.gameMode") + " " + I18n.translate("selectWorld.gameMode." + this.gamemodeName);
        this.firstGameModeDescriptionLine = I18n.translate("selectWorld.gameMode." + this.gamemodeName + ".line1");
        this.secondGameModeDescriptionLine = I18n.translate("selectWorld.gameMode." + this.gamemodeName + ".line2");
        this.generateStructuresButton.field_22510 = I18n.translate("selectWorld.mapFeatures") + " ";
        if (this.structures) {
            this.generateStructuresButton.field_22510 = this.generateStructuresButton.field_22510 + I18n.translate("options.on");
        } else {
            this.generateStructuresButton.field_22510 = this.generateStructuresButton.field_22510 + I18n.translate("options.off");
        }

        this.bonusChestButton.field_22510 = I18n.translate("selectWorld.bonusItems") + " ";
        if (this.bonusChest && !this.hardcore) {
            this.bonusChestButton.field_22510 = this.bonusChestButton.field_22510 + I18n.translate("options.on");
        } else {
            this.bonusChestButton.field_22510 = this.bonusChestButton.field_22510 + I18n.translate("options.off");
        }

        this.mapTypeSwitchButton.field_22510 = I18n.translate("selectWorld.mapType")
            + " "
            + I18n.translate(LevelGeneratorType.TYPES[this.generatorType].getTranslationKey());
        this.allowCommandsButton.field_22510 = I18n.translate("selectWorld.allowCommands") + " ";
        if (this.tweakedCheats && !this.hardcore) {
            this.allowCommandsButton.field_22510 = this.allowCommandsButton.field_22510 + I18n.translate("options.on");
        } else {
            this.allowCommandsButton.field_22510 = this.allowCommandsButton.field_22510 + I18n.translate("options.off");
        }
    }

    public static String checkDirectoryName(LevelStorageAccess var0, String var1) {
        var1 = var1.replaceAll("[\\./\"]", "_");

        for (String var5 : ILLEGAL_FOLDER_NAMES) {
            if (var1.equalsIgnoreCase(var5)) {
                var1 = "_" + var1 + "_";
            }
        }

        while (var0.getLevelProperties(var1) != null) {
            var1 = var1 + "-";
        }

        return var1;
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.field_22534.setScreen(this.parent);
            } else if (var1.id == 0) {
                this.field_22534.setScreen(null);
                if (this.creatingLevel) {
                    return;
                }

                this.creatingLevel = true;
                long var2 = new Random().nextLong();
                String var4 = this.seedField.getText();
                if (!MathHelper.isEmpty(var4)) {
                    try {
                        long var5 = Long.parseLong(var4);
                        if (var5 != 0L) {
                            var2 = var5;
                        }
                    } catch (NumberFormatException var7) {
                        var2 = var4.hashCode();
                    }
                }

                GameMode var8 = GameMode.setGameModeWithString(this.gamemodeName);
                LevelInfo var6 = new LevelInfo(var2, var8, this.structures, this.hardcore, LevelGeneratorType.TYPES[this.generatorType]);
                var6.setGeneratorOptions(this.generatorOptions);
                if (this.bonusChest && !this.hardcore) {
                    var6.setBonusChest();
                }

                if (this.tweakedCheats && !this.hardcore) {
                    var6.enableCommands();
                }

                this.field_22534.startIntegratedServer(this.saveDirectoryName, this.levelNameField.getText().trim(), var6);
            } else if (var1.id == 3) {
                this.toggleMoreOptions();
            } else if (var1.id == 2) {
                if (this.gamemodeName.equals("survival")) {
                    if (!this.cheatsEnabled) {
                        this.tweakedCheats = false;
                    }

                    this.hardcore = false;
                    this.gamemodeName = "hardcore";
                    this.hardcore = true;
                    this.allowCommandsButton.field_22511 = false;
                    this.bonusChestButton.field_22511 = false;
                    this.updateSettingsLabels();
                } else if (this.gamemodeName.equals("hardcore")) {
                    if (!this.cheatsEnabled) {
                        this.tweakedCheats = true;
                    }

                    this.hardcore = false;
                    this.gamemodeName = "creative";
                    this.updateSettingsLabels();
                    this.hardcore = false;
                    this.allowCommandsButton.field_22511 = true;
                    this.bonusChestButton.field_22511 = true;
                } else {
                    if (!this.cheatsEnabled) {
                        this.tweakedCheats = false;
                    }

                    this.gamemodeName = "survival";
                    this.updateSettingsLabels();
                    this.allowCommandsButton.field_22511 = true;
                    this.bonusChestButton.field_22511 = true;
                    this.hardcore = false;
                }

                this.updateSettingsLabels();
            } else if (var1.id == 4) {
                this.structures = !this.structures;
                this.updateSettingsLabels();
            } else if (var1.id == 7) {
                this.bonusChest = !this.bonusChest;
                this.updateSettingsLabels();
            } else if (var1.id == 5) {
                this.generatorType++;
                if (this.generatorType >= LevelGeneratorType.TYPES.length) {
                    this.generatorType = 0;
                }

                while (LevelGeneratorType.TYPES[this.generatorType] == null || !LevelGeneratorType.TYPES[this.generatorType].isVisible()) {
                    this.generatorType++;
                    if (this.generatorType >= LevelGeneratorType.TYPES.length) {
                        this.generatorType = 0;
                    }
                }

                this.generatorOptions = "";
                this.updateSettingsLabels();
                this.setMoreOptionsOpen(this.moreOptionsOpen);
            } else if (var1.id == 6) {
                this.cheatsEnabled = true;
                this.tweakedCheats = !this.tweakedCheats;
                this.updateSettingsLabels();
            } else if (var1.id == 8) {
                this.field_22534.setScreen(new CustomizeFlatLevelScreen(this, this.generatorOptions));
            }
        }
    }

    private void toggleMoreOptions() {
        this.setMoreOptionsOpen(!this.moreOptionsOpen);
    }

    private void setMoreOptionsOpen(boolean var1) {
        this.moreOptionsOpen = var1;
        this.gameModeButton.field_22512 = !this.moreOptionsOpen;
        this.generateStructuresButton.field_22512 = this.moreOptionsOpen;
        this.bonusChestButton.field_22512 = this.moreOptionsOpen;
        this.mapTypeSwitchButton.field_22512 = this.moreOptionsOpen;
        this.allowCommandsButton.field_22512 = this.moreOptionsOpen;
        this.customizeButton.field_22512 = this.moreOptionsOpen && LevelGeneratorType.TYPES[this.generatorType] == LevelGeneratorType.FLAT;
        if (this.moreOptionsOpen) {
            this.moreWorldOptionsButton.field_22510 = I18n.translate("gui.done");
        } else {
            this.moreWorldOptionsButton.field_22510 = I18n.translate("selectWorld.moreWorldOptions");
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (this.levelNameField.isFocused() && !this.moreOptionsOpen) {
            this.levelNameField.keyPressed(var1, var2);
            this.levelName = this.levelNameField.getText();
        } else if (this.seedField.isFocused() && this.moreOptionsOpen) {
            this.seedField.keyPressed(var1, var2);
            this.seed = this.seedField.getText();
        }

        if (var2 == 28 || var2 == 156) {
            this.method_21930((ButtonWidget)this.field_22537.get(0));
        }

        ((ButtonWidget)this.field_22537.get(0)).field_22511 = this.levelNameField.getText().length() > 0;
        this.updateSaveFolderName();
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        if (this.moreOptionsOpen) {
            this.seedField.mouseClicked(var1, var2, var3);
        } else {
            this.levelNameField.mouseClicked(var1, var2, var3);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("selectWorld.create"), this.field_22535 / 2, 20, -1);
        if (this.moreOptionsOpen) {
            this.method_21884(this.field_22540, I18n.translate("selectWorld.enterSeed"), this.field_22535 / 2 - 100, 47, -6250336);
            this.method_21884(this.field_22540, I18n.translate("selectWorld.seedInfo"), this.field_22535 / 2 - 100, 85, -6250336);
            this.method_21884(this.field_22540, I18n.translate("selectWorld.mapFeatures.info"), this.field_22535 / 2 - 150, 122, -6250336);
            this.method_21884(this.field_22540, I18n.translate("selectWorld.allowCommands.info"), this.field_22535 / 2 - 150, 172, -6250336);
            this.seedField.render();
            if (LevelGeneratorType.TYPES[this.generatorType].hasInfo()) {
                this.field_22540
                    .drawTrimmed(
                        I18n.translate(LevelGeneratorType.TYPES[this.generatorType].getInfoTranslationKey()),
                        this.mapTypeSwitchButton.x + 2,
                        this.mapTypeSwitchButton.y + 22,
                        this.mapTypeSwitchButton.method_21890(),
                        10526880
                    );
            }
        } else {
            this.method_21884(this.field_22540, I18n.translate("selectWorld.enterName"), this.field_22535 / 2 - 100, 47, -6250336);
            this.method_21884(
                this.field_22540, I18n.translate("selectWorld.resultFolder") + " " + this.saveDirectoryName, this.field_22535 / 2 - 100, 85, -6250336
            );
            this.levelNameField.render();
            this.method_21884(this.field_22540, this.firstGameModeDescriptionLine, this.field_22535 / 2 - 100, 137, -6250336);
            this.method_21884(this.field_22540, this.secondGameModeDescriptionLine, this.field_22535 / 2 - 100, 149, -6250336);
        }

        super.method_21925(var1, var2, var3);
    }

    public void copyWorld(LevelProperties var1) {
        this.levelName = I18n.translate("selectWorld.newWorld.copyOf", var1.getLevelName());
        this.seed = var1.getSeed() + "";
        this.generatorType = var1.getGeneratorType().getId();
        this.generatorOptions = var1.getGeneratorOptions();
        this.structures = var1.hasStructures();
        this.tweakedCheats = var1.areCheatsEnabled();
        if (var1.isHardcore()) {
            this.gamemodeName = "hardcore";
        } else if (var1.getGamemode().canBeDamaged()) {
            this.gamemodeName = "survival";
        } else if (var1.getGamemode().isCreative()) {
            this.gamemodeName = "creative";
        }
    }
}

