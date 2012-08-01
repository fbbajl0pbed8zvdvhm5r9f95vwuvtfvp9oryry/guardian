package net.minecraft.client.gui.screen.world;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.locale.I18n;
import net.minecraft.locale.Language;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.storage.WorldStorageSource;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class CreateWorldScreen extends Screen {
    private Screen parent;
    private TextFieldWidget displayNameField;
    private TextFieldWidget seedField;
    private String worldSaveName;
    private String gameModeName = "survival";
    private boolean structures = true;
    private boolean allowCommands = false;
    private boolean cheatsEnabled = false;
    private boolean bonusChest = false;
    private boolean hardcore = false;
    private boolean creatingLevel;
    private boolean moreOptionsOpen;
    private ButtonWidget gameMode;
    private ButtonWidget moreWorldOptions;
    private ButtonWidget generateStructures;
    private ButtonWidget bonusChestButton;
    private ButtonWidget mapTypeButton;
    private ButtonWidget allowCommandsButton;
    private String firstGameModeDescriptionLine;
    private String secondGameModeDescriptionLine;
    private String seed;
    private String worldName;
    private int generatorType = 0;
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
        this.worldName = I18n.translate("selectWorld.newWorld");
    }

    @Override
    public void tick() {
        this.displayNameField.tick();
        this.seedField.tick();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 155, this.height - 28, 150, 20, var1.translate("selectWorld.create")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 + 5, this.height - 28, 150, 20, var1.translate("gui.cancel")));
        this.buttons.add(this.gameMode = new ButtonWidget(2, this.width / 2 - 75, 100, 150, 20, var1.translate("selectWorld.gameMode")));
        this.buttons.add(this.moreWorldOptions = new ButtonWidget(3, this.width / 2 - 75, 172, 150, 20, var1.translate("selectWorld.moreWorldOptions")));
        this.buttons.add(this.generateStructures = new ButtonWidget(4, this.width / 2 - 155, 100, 150, 20, var1.translate("selectWorld.mapFeatures")));
        this.generateStructures.visible = false;
        this.buttons.add(this.bonusChestButton = new ButtonWidget(7, this.width / 2 + 5, 136, 150, 20, var1.translate("selectWorld.bonusItems")));
        this.bonusChestButton.visible = false;
        this.buttons.add(this.mapTypeButton = new ButtonWidget(5, this.width / 2 + 5, 100, 150, 20, var1.translate("selectWorld.mapType")));
        this.mapTypeButton.visible = false;
        this.buttons.add(this.allowCommandsButton = new ButtonWidget(6, this.width / 2 - 155, 136, 150, 20, var1.translate("selectWorld.allowCommands")));
        this.allowCommandsButton.visible = false;
        this.displayNameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 60, 200, 20);
        this.displayNameField.setFocused(true);
        this.displayNameField.setText(this.worldName);
        this.seedField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 60, 200, 20);
        this.seedField.setText(this.seed);
        this.getSaveDirectoryName();
        this.updateSettingsLabels();
    }

    private void getSaveDirectoryName() {
        this.worldSaveName = this.displayNameField.getText().trim();

        for (char var4 : SharedConstants.INVALID_FILE_CHARS) {
            this.worldSaveName = this.worldSaveName.replace(var4, '_');
        }

        if (MathHelper.isEmpty(this.worldSaveName)) {
            this.worldSaveName = "World";
        }

        this.worldSaveName = getWorldSaveName(this.minecraft.getWorldStorageSource(), this.worldSaveName);
    }

    private void updateSettingsLabels() {
        Language var1 = Language.getInstance();
        this.gameMode.message = var1.translate("selectWorld.gameMode") + " " + var1.translate("selectWorld.gameMode." + this.gameModeName);
        this.firstGameModeDescriptionLine = var1.translate("selectWorld.gameMode." + this.gameModeName + ".line1");
        this.secondGameModeDescriptionLine = var1.translate("selectWorld.gameMode." + this.gameModeName + ".line2");
        this.generateStructures.message = var1.translate("selectWorld.mapFeatures") + " ";
        if (this.structures) {
            this.generateStructures.message = this.generateStructures.message + var1.translate("options.on");
        } else {
            this.generateStructures.message = this.generateStructures.message + var1.translate("options.off");
        }

        this.bonusChestButton.message = var1.translate("selectWorld.bonusItems") + " ";
        if (this.bonusChest && !this.hardcore) {
            this.bonusChestButton.message = this.bonusChestButton.message + var1.translate("options.on");
        } else {
            this.bonusChestButton.message = this.bonusChestButton.message + var1.translate("options.off");
        }

        this.mapTypeButton.message = var1.translate("selectWorld.mapType")
            + " "
            + var1.translate(WorldGeneratorType.BY_ID[this.generatorType].getTranslationKey());
        this.allowCommandsButton.message = var1.translate("selectWorld.allowCommands") + " ";
        if (this.allowCommands && !this.hardcore) {
            this.allowCommandsButton.message = this.allowCommandsButton.message + var1.translate("options.on");
        } else {
            this.allowCommandsButton.message = this.allowCommandsButton.message + var1.translate("options.off");
        }
    }

    public static String getWorldSaveName(WorldStorageSource var0, String var1) {
        var1 = var1.replaceAll("[\\./\"]", "_");

        for (String var5 : ILLEGAL_FOLDER_NAMES) {
            if (var1.equalsIgnoreCase(var5)) {
                var1 = "_" + var1 + "_";
            }
        }

        while (var0.getData(var1) != null) {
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
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 0) {
                this.minecraft.openScreen(null);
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

                WorldSettings__GameMode var10 = WorldSettings__GameMode.byKey(this.gameModeName);
                WorldSettings var6 = new WorldSettings(var2, var10, this.structures, this.hardcore, WorldGeneratorType.BY_ID[this.generatorType]);
                if (this.bonusChest && !this.hardcore) {
                    var6.enableBonusChest();
                }

                if (this.allowCommands && !this.hardcore) {
                    var6.enableCommands();
                }

                this.minecraft.startGame(this.worldSaveName, this.displayNameField.getText().trim(), var6);
            } else if (var1.id == 3) {
                this.moreOptionsOpen = !this.moreOptionsOpen;
                this.gameMode.visible = !this.moreOptionsOpen;
                this.generateStructures.visible = this.moreOptionsOpen;
                this.bonusChestButton.visible = this.moreOptionsOpen;
                this.mapTypeButton.visible = this.moreOptionsOpen;
                this.allowCommandsButton.visible = this.moreOptionsOpen;
                if (this.moreOptionsOpen) {
                    Language var8 = Language.getInstance();
                    this.moreWorldOptions.message = var8.translate("gui.done");
                } else {
                    Language var9 = Language.getInstance();
                    this.moreWorldOptions.message = var9.translate("selectWorld.moreWorldOptions");
                }
            } else if (var1.id == 2) {
                if (this.gameModeName.equals("survival")) {
                    if (!this.cheatsEnabled) {
                        this.allowCommands = false;
                    }

                    this.hardcore = false;
                    this.gameModeName = "hardcore";
                    this.hardcore = true;
                    this.allowCommandsButton.active = false;
                    this.bonusChestButton.active = false;
                    this.updateSettingsLabels();
                } else if (this.gameModeName.equals("hardcore")) {
                    if (!this.cheatsEnabled) {
                        this.allowCommands = true;
                    }

                    this.hardcore = false;
                    this.gameModeName = "creative";
                    this.updateSettingsLabels();
                    this.hardcore = false;
                    this.allowCommandsButton.active = true;
                    this.bonusChestButton.active = true;
                } else {
                    if (!this.cheatsEnabled) {
                        this.allowCommands = false;
                    }

                    this.gameModeName = "survival";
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
                if (this.generatorType >= WorldGeneratorType.BY_ID.length) {
                    this.generatorType = 0;
                }

                while (WorldGeneratorType.BY_ID[this.generatorType] == null || !WorldGeneratorType.BY_ID[this.generatorType].isVisible()) {
                    this.generatorType++;
                    if (this.generatorType >= WorldGeneratorType.BY_ID.length) {
                        this.generatorType = 0;
                    }
                }

                this.updateSettingsLabels();
            } else if (var1.id == 6) {
                this.cheatsEnabled = true;
                this.allowCommands = !this.allowCommands;
                this.updateSettingsLabels();
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (this.displayNameField.isFocused() && !this.moreOptionsOpen) {
            this.displayNameField.keyPressed(var1, var2);
            this.worldName = this.displayNameField.getText();
        } else if (this.seedField.isFocused() && this.moreOptionsOpen) {
            this.seedField.keyPressed(var1, var2);
            this.seed = this.seedField.getText();
        }

        if (var1 == '\r') {
            this.buttonClicked((ButtonWidget)this.buttons.get(0));
        }

        ((ButtonWidget)this.buttons.get(0)).active = this.displayNameField.getText().length() > 0;
        this.getSaveDirectoryName();
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        if (this.moreOptionsOpen) {
            this.seedField.mouseClicked(var1, var2, var3);
        } else {
            this.displayNameField.mouseClicked(var1, var2, var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("selectWorld.create"), this.width / 2, 20, 16777215);
        if (this.moreOptionsOpen) {
            this.drawString(this.textRenderer, var4.translate("selectWorld.enterSeed"), this.width / 2 - 100, 47, 10526880);
            this.drawString(this.textRenderer, var4.translate("selectWorld.seedInfo"), this.width / 2 - 100, 85, 10526880);
            this.drawString(this.textRenderer, var4.translate("selectWorld.mapFeatures.info"), this.width / 2 - 150, 122, 10526880);
            this.drawString(this.textRenderer, var4.translate("selectWorld.allowCommands.info"), this.width / 2 - 150, 157, 10526880);
            this.seedField.render();
        } else {
            this.drawString(this.textRenderer, var4.translate("selectWorld.enterName"), this.width / 2 - 100, 47, 10526880);
            this.drawString(this.textRenderer, var4.translate("selectWorld.resultFolder") + " " + this.worldSaveName, this.width / 2 - 100, 85, 10526880);
            this.displayNameField.render();
            this.drawString(this.textRenderer, this.firstGameModeDescriptionLine, this.width / 2 - 100, 122, 10526880);
            this.drawString(this.textRenderer, this.secondGameModeDescriptionLine, this.width / 2 - 100, 134, 10526880);
        }

        super.render(var1, var2, var3);
    }
}

