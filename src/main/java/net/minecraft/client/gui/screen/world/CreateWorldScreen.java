package net.minecraft.client.gui.screen.world;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.CustomizeFlatLevelScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Language;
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
    private boolean tweakedCheats = false;
    private boolean cheatsEnabled = false;
    private boolean bonusChest = false;
    private boolean hardcore = false;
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
    private int generatorType = 0;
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
        this.levelName = CommonI18n.translate("selectWorld.newWorld");
    }

    @Override
    public void tick() {
        this.levelNameField.tick();
        this.seedField.tick();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, var1.translate("selectWorld.create")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, var1.translate("gui.cancel")));
        this.buttons.add(this.gameModeButton = new ButtonWidget(2, this.width / 2 - 75, 115, 150, 20, var1.translate("selectWorld.gameMode")));
        this.buttons.add(this.moreWorldOptionsButton = new ButtonWidget(3, this.width / 2 - 75, 187, 150, 20, var1.translate("selectWorld.moreWorldOptions")));
        this.buttons.add(this.generateStructuresButton = new ButtonWidget(4, this.width / 2 - 155, 100, 150, 20, var1.translate("selectWorld.mapFeatures")));
        this.generateStructuresButton.visible = false;
        this.buttons.add(this.bonusChestButton = new ButtonWidget(7, this.width / 2 + 5, 151, 150, 20, var1.translate("selectWorld.bonusItems")));
        this.bonusChestButton.visible = false;
        this.buttons.add(this.mapTypeSwitchButton = new ButtonWidget(5, this.width / 2 + 5, 100, 150, 20, var1.translate("selectWorld.mapType")));
        this.mapTypeSwitchButton.visible = false;
        this.buttons.add(this.allowCommandsButton = new ButtonWidget(6, this.width / 2 - 155, 151, 150, 20, var1.translate("selectWorld.allowCommands")));
        this.allowCommandsButton.visible = false;
        this.buttons.add(this.customizeButton = new ButtonWidget(8, this.width / 2 + 5, 120, 150, 20, var1.translate("selectWorld.customizeType")));
        this.customizeButton.visible = false;
        this.levelNameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 60, 200, 20);
        this.levelNameField.setFocused(true);
        this.levelNameField.setText(this.levelName);
        this.seedField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 60, 200, 20);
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

        this.saveDirectoryName = checkDirectoryName(this.mc.getCurrentSave(), this.saveDirectoryName);
    }

    private void updateSettingsLabels() {
        Language var1 = Language.getInstance();
        this.gameModeButton.message = var1.translate("selectWorld.gameMode") + " " + var1.translate("selectWorld.gameMode." + this.gamemodeName);
        this.firstGameModeDescriptionLine = var1.translate("selectWorld.gameMode." + this.gamemodeName + ".line1");
        this.secondGameModeDescriptionLine = var1.translate("selectWorld.gameMode." + this.gamemodeName + ".line2");
        this.generateStructuresButton.message = var1.translate("selectWorld.mapFeatures") + " ";
        if (this.structures) {
            this.generateStructuresButton.message = this.generateStructuresButton.message + var1.translate("options.on");
        } else {
            this.generateStructuresButton.message = this.generateStructuresButton.message + var1.translate("options.off");
        }

        this.bonusChestButton.message = var1.translate("selectWorld.bonusItems") + " ";
        if (this.bonusChest && !this.hardcore) {
            this.bonusChestButton.message = this.bonusChestButton.message + var1.translate("options.on");
        } else {
            this.bonusChestButton.message = this.bonusChestButton.message + var1.translate("options.off");
        }

        this.mapTypeSwitchButton.message = var1.translate("selectWorld.mapType")
            + " "
            + var1.translate(LevelGeneratorType.TYPES[this.generatorType].getTranslationKey());
        this.allowCommandsButton.message = var1.translate("selectWorld.allowCommands") + " ";
        if (this.tweakedCheats && !this.hardcore) {
            this.allowCommandsButton.message = this.allowCommandsButton.message + var1.translate("options.on");
        } else {
            this.allowCommandsButton.message = this.allowCommandsButton.message + var1.translate("options.off");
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
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.mc.openScreen(this.parent);
            } else if (var1.id == 0) {
                this.mc.openScreen(null);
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

                this.mc.method_2935(this.saveDirectoryName, this.levelNameField.getText().trim(), var6);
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
                    this.allowCommandsButton.active = false;
                    this.bonusChestButton.active = false;
                    this.updateSettingsLabels();
                } else if (this.gamemodeName.equals("hardcore")) {
                    if (!this.cheatsEnabled) {
                        this.tweakedCheats = true;
                    }

                    this.hardcore = false;
                    this.gamemodeName = "creative";
                    this.updateSettingsLabels();
                    this.hardcore = false;
                    this.allowCommandsButton.active = true;
                    this.bonusChestButton.active = true;
                } else {
                    if (!this.cheatsEnabled) {
                        this.tweakedCheats = false;
                    }

                    this.gamemodeName = "survival";
                    this.updateSettingsLabels();
                    this.allowCommandsButton.active = true;
                    this.bonusChestButton.active = true;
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
                this.mc.openScreen(new CustomizeFlatLevelScreen(this, this.generatorOptions));
            }
        }
    }

    private void toggleMoreOptions() {
        this.setMoreOptionsOpen(!this.moreOptionsOpen);
    }

    private void setMoreOptionsOpen(boolean var1) {
        this.moreOptionsOpen = var1;
        this.gameModeButton.visible = !this.moreOptionsOpen;
        this.generateStructuresButton.visible = this.moreOptionsOpen;
        this.bonusChestButton.visible = this.moreOptionsOpen;
        this.mapTypeSwitchButton.visible = this.moreOptionsOpen;
        this.allowCommandsButton.visible = this.moreOptionsOpen;
        this.customizeButton.visible = this.moreOptionsOpen && LevelGeneratorType.TYPES[this.generatorType] == LevelGeneratorType.FLAT;
        if (this.moreOptionsOpen) {
            Language var2 = Language.getInstance();
            this.moreWorldOptionsButton.message = var2.translate("gui.done");
        } else {
            Language var3 = Language.getInstance();
            this.moreWorldOptionsButton.message = var3.translate("selectWorld.moreWorldOptions");
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (this.levelNameField.isFocused() && !this.moreOptionsOpen) {
            this.levelNameField.keyPressed(var1, var2);
            this.levelName = this.levelNameField.getText();
        } else if (this.seedField.isFocused() && this.moreOptionsOpen) {
            this.seedField.keyPressed(var1, var2);
            this.seed = this.seedField.getText();
        }

        if (var1 == '\r') {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }

        ((ButtonWidget)this.buttons.get(0)).active = this.levelNameField.getText().length() > 0;
        this.updateSaveFolderName();
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.moreOptionsOpen) {
            this.seedField.mouseClicked(var1, var2, var3);
        } else {
            this.levelNameField.mouseClicked(var1, var2, var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("selectWorld.create"), this.width / 2, 20, 16777215);
        if (this.moreOptionsOpen) {
            this.drawWithShadow(this.textRenderer, var4.translate("selectWorld.enterSeed"), this.width / 2 - 100, 47, 10526880);
            this.drawWithShadow(this.textRenderer, var4.translate("selectWorld.seedInfo"), this.width / 2 - 100, 85, 10526880);
            this.drawWithShadow(this.textRenderer, var4.translate("selectWorld.mapFeatures.info"), this.width / 2 - 150, 122, 10526880);
            this.drawWithShadow(this.textRenderer, var4.translate("selectWorld.allowCommands.info"), this.width / 2 - 150, 172, 10526880);
            this.seedField.render();
        } else {
            this.drawWithShadow(this.textRenderer, var4.translate("selectWorld.enterName"), this.width / 2 - 100, 47, 10526880);
            this.drawWithShadow(
                this.textRenderer, var4.translate("selectWorld.resultFolder") + " " + this.saveDirectoryName, this.width / 2 - 100, 85, 10526880
            );
            this.levelNameField.render();
            this.drawWithShadow(this.textRenderer, this.firstGameModeDescriptionLine, this.width / 2 - 100, 137, 10526880);
            this.drawWithShadow(this.textRenderer, this.secondGameModeDescriptionLine, this.width / 2 - 100, 149, 10526880);
        }

        super.render(var1, var2, var3);
    }

    public void copyWorld(LevelProperties var1) {
        this.levelName = CommonI18n.translate("selectWorld.newWorld.copyOf", var1.getLevelName());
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

