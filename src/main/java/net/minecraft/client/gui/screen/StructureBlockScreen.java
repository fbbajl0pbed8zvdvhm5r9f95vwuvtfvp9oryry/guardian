package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import io.netty.buffer.Unpooled;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.util.math.BlockPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class StructureBlockScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final int[] NAME_FIELD_KEYS = new int[]{203, 205, 14, 211, 199, 207};
    private final StructureBlockEntity structureBlock;
    private BlockMirror initialMirror = BlockMirror.NONE;
    private BlockRotation initialRotation = BlockRotation.NONE;
    private StructureBlockEntity.Mode initialMode = StructureBlockEntity.Mode.DATA;
    private boolean initialIgnoreEntities;
    private boolean initialShowAir;
    private boolean initialShowBoundingBox;
    private TextFieldWidget nameField;
    private TextFieldWidget posXField;
    private TextFieldWidget posYField;
    private TextFieldWidget posZField;
    private TextFieldWidget sizeXField;
    private TextFieldWidget sizeYField;
    private TextFieldWidget sizeZField;
    private TextFieldWidget integrityField;
    private TextFieldWidget seedField;
    private TextFieldWidget dataField;
    private ButtonWidget doneButton;
    private ButtonWidget cancelButton;
    private ButtonWidget saveButton;
    private ButtonWidget loadButton;
    private ButtonWidget rot0Button;
    private ButtonWidget rot90Button;
    private ButtonWidget rot180Button;
    private ButtonWidget rot270Button;
    private ButtonWidget modeButton;
    private ButtonWidget detectSizeButton;
    private ButtonWidget ignoreEntitiesButton;
    private ButtonWidget mirrorButton;
    private ButtonWidget showAirToggle;
    private ButtonWidget boundingBoxToggle;
    private final List<TextFieldWidget> textFields = Lists.newArrayList();
    private final DecimalFormat decimalFormat = new DecimalFormat("0.0###");

    public StructureBlockScreen(StructureBlockEntity structureBlockEntity) {
        this.structureBlock = structureBlockEntity;
        this.decimalFormat.setDecimalFormatSymbols(new DecimalFormatSymbols(Locale.US));
    }

    @Override
    public void tick() {
        this.nameField.tick();
        this.posXField.tick();
        this.posYField.tick();
        this.posZField.tick();
        this.sizeXField.tick();
        this.sizeYField.tick();
        this.sizeZField.tick();
        this.integrityField.tick();
        this.seedField.tick();
        this.dataField.tick();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.doneButton = this.addButton(new ButtonWidget(0, this.width / 2 - 4 - 150, 210, 150, 20, I18n.translate("gui.done")));
        this.cancelButton = this.addButton(new ButtonWidget(1, this.width / 2 + 4, 210, 150, 20, I18n.translate("gui.cancel")));
        this.saveButton = this.addButton(new ButtonWidget(9, this.width / 2 + 4 + 100, 185, 50, 20, I18n.translate("structure_block.button.save")));
        this.loadButton = this.addButton(new ButtonWidget(10, this.width / 2 + 4 + 100, 185, 50, 20, I18n.translate("structure_block.button.load")));
        this.modeButton = this.addButton(new ButtonWidget(18, this.width / 2 - 4 - 150, 185, 50, 20, "MODE"));
        this.detectSizeButton = this.addButton(
            new ButtonWidget(19, this.width / 2 + 4 + 100, 120, 50, 20, I18n.translate("structure_block.button.detect_size"))
        );
        this.ignoreEntitiesButton = this.addButton(new ButtonWidget(20, this.width / 2 + 4 + 100, 160, 50, 20, "ENTITIES"));
        this.mirrorButton = this.addButton(new ButtonWidget(21, this.width / 2 - 20, 185, 40, 20, "MIRROR"));
        this.showAirToggle = this.addButton(new ButtonWidget(22, this.width / 2 + 4 + 100, 80, 50, 20, "SHOWAIR"));
        this.boundingBoxToggle = this.addButton(new ButtonWidget(23, this.width / 2 + 4 + 100, 80, 50, 20, "SHOWBB"));
        this.rot0Button = this.addButton(new ButtonWidget(11, this.width / 2 - 1 - 40 - 1 - 40 - 20, 185, 40, 20, "0"));
        this.rot90Button = this.addButton(new ButtonWidget(12, this.width / 2 - 1 - 40 - 20, 185, 40, 20, "90"));
        this.rot180Button = this.addButton(new ButtonWidget(13, this.width / 2 + 1 + 20, 185, 40, 20, "180"));
        this.rot270Button = this.addButton(new ButtonWidget(14, this.width / 2 + 1 + 40 + 1 + 20, 185, 40, 20, "270"));
        this.nameField = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 152, 40, 300, 20);
        this.nameField.setMaxLength(64);
        this.nameField.setText(this.structureBlock.getName());
        this.textFields.add(this.nameField);
        BlockPos blockPos = this.structureBlock.getStructurePos();
        this.posXField = new TextFieldWidget(3, this.textRenderer, this.width / 2 - 152, 80, 80, 20);
        this.posXField.setMaxLength(15);
        this.posXField.setText(Integer.toString(blockPos.getX()));
        this.textFields.add(this.posXField);
        this.posYField = new TextFieldWidget(4, this.textRenderer, this.width / 2 - 72, 80, 80, 20);
        this.posYField.setMaxLength(15);
        this.posYField.setText(Integer.toString(blockPos.getY()));
        this.textFields.add(this.posYField);
        this.posZField = new TextFieldWidget(5, this.textRenderer, this.width / 2 + 8, 80, 80, 20);
        this.posZField.setMaxLength(15);
        this.posZField.setText(Integer.toString(blockPos.getZ()));
        this.textFields.add(this.posZField);
        BlockPos blockPos2 = this.structureBlock.getSize();
        this.sizeXField = new TextFieldWidget(6, this.textRenderer, this.width / 2 - 152, 120, 80, 20);
        this.sizeXField.setMaxLength(15);
        this.sizeXField.setText(Integer.toString(blockPos2.getX()));
        this.textFields.add(this.sizeXField);
        this.sizeYField = new TextFieldWidget(7, this.textRenderer, this.width / 2 - 72, 120, 80, 20);
        this.sizeYField.setMaxLength(15);
        this.sizeYField.setText(Integer.toString(blockPos2.getY()));
        this.textFields.add(this.sizeYField);
        this.sizeZField = new TextFieldWidget(8, this.textRenderer, this.width / 2 + 8, 120, 80, 20);
        this.sizeZField.setMaxLength(15);
        this.sizeZField.setText(Integer.toString(blockPos2.getZ()));
        this.textFields.add(this.sizeZField);
        this.integrityField = new TextFieldWidget(15, this.textRenderer, this.width / 2 - 152, 120, 80, 20);
        this.integrityField.setMaxLength(15);
        this.integrityField.setText(this.decimalFormat.format(this.structureBlock.getIntegrity()));
        this.textFields.add(this.integrityField);
        this.seedField = new TextFieldWidget(16, this.textRenderer, this.width / 2 - 72, 120, 80, 20);
        this.seedField.setMaxLength(31);
        this.seedField.setText(Long.toString(this.structureBlock.getSeed()));
        this.textFields.add(this.seedField);
        this.dataField = new TextFieldWidget(17, this.textRenderer, this.width / 2 - 152, 120, 240, 20);
        this.dataField.setMaxLength(128);
        this.dataField.setText(this.structureBlock.getStructureMetadata());
        this.textFields.add(this.dataField);
        this.initialMirror = this.structureBlock.getMirror();
        this.cycleMirror();
        this.initialRotation = this.structureBlock.getRotation();
        this.updateRotationButtons();
        this.initialMode = this.structureBlock.getMode();
        this.modeChanged();
        this.initialIgnoreEntities = this.structureBlock.ignoreEntities();
        this.toggleIgnoreEntities();
        this.initialShowAir = this.structureBlock.showAir();
        this.toggleShowAir();
        this.initialShowBoundingBox = this.structureBlock.showBoundingBox();
        this.toggleBoundingBox();
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 1) {
                this.structureBlock.setMirror(this.initialMirror);
                this.structureBlock.setRotation(this.initialRotation);
                this.structureBlock.setMode(this.initialMode);
                this.structureBlock.setIgnoreEntities(this.initialIgnoreEntities);
                this.structureBlock.setShowAir(this.initialShowAir);
                this.structureBlock.setShowBoundingBox(this.initialShowBoundingBox);
                this.minecraft.openScreen(null);
            } else if (buttonWidget.id == 0) {
                if (this.sendStructureBlockInfo(1)) {
                    this.minecraft.openScreen(null);
                }
            } else if (buttonWidget.id == 9) {
                if (this.structureBlock.getMode() == StructureBlockEntity.Mode.SAVE) {
                    this.sendStructureBlockInfo(2);
                    this.minecraft.openScreen(null);
                }
            } else if (buttonWidget.id == 10) {
                if (this.structureBlock.getMode() == StructureBlockEntity.Mode.LOAD) {
                    this.sendStructureBlockInfo(3);
                    this.minecraft.openScreen(null);
                }
            } else if (buttonWidget.id == 11) {
                this.structureBlock.setRotation(BlockRotation.NONE);
                this.updateRotationButtons();
            } else if (buttonWidget.id == 12) {
                this.structureBlock.setRotation(BlockRotation.CLOCKWISE_90);
                this.updateRotationButtons();
            } else if (buttonWidget.id == 13) {
                this.structureBlock.setRotation(BlockRotation.CLOCKWISE_180);
                this.updateRotationButtons();
            } else if (buttonWidget.id == 14) {
                this.structureBlock.setRotation(BlockRotation.COUNTERCLOCKWISE_90);
                this.updateRotationButtons();
            } else if (buttonWidget.id == 18) {
                this.structureBlock.cycleMode();
                this.modeChanged();
            } else if (buttonWidget.id == 19) {
                if (this.structureBlock.getMode() == StructureBlockEntity.Mode.SAVE) {
                    this.sendStructureBlockInfo(4);
                    this.minecraft.openScreen(null);
                }
            } else if (buttonWidget.id == 20) {
                this.structureBlock.setIgnoreEntities(!this.structureBlock.ignoreEntities());
                this.toggleIgnoreEntities();
            } else if (buttonWidget.id == 22) {
                this.structureBlock.setShowAir(!this.structureBlock.showAir());
                this.toggleShowAir();
            } else if (buttonWidget.id == 23) {
                this.structureBlock.setShowBoundingBox(!this.structureBlock.showBoundingBox());
                this.toggleBoundingBox();
            } else if (buttonWidget.id == 21) {
                switch (this.structureBlock.getMirror()) {
                    case NONE:
                        this.structureBlock.setMirror(BlockMirror.LEFT_RIGHT);
                        break;
                    case LEFT_RIGHT:
                        this.structureBlock.setMirror(BlockMirror.FRONT_BACK);
                        break;
                    case FRONT_BACK:
                        this.structureBlock.setMirror(BlockMirror.NONE);
                }

                this.cycleMirror();
            }
        }
    }

    private void toggleIgnoreEntities() {
        boolean bl = !this.structureBlock.ignoreEntities();
        if (bl) {
            this.ignoreEntitiesButton.message = I18n.translate("options.on");
        } else {
            this.ignoreEntitiesButton.message = I18n.translate("options.off");
        }
    }

    private void toggleShowAir() {
        boolean bl = this.structureBlock.showAir();
        if (bl) {
            this.showAirToggle.message = I18n.translate("options.on");
        } else {
            this.showAirToggle.message = I18n.translate("options.off");
        }
    }

    private void toggleBoundingBox() {
        boolean bl = this.structureBlock.showBoundingBox();
        if (bl) {
            this.boundingBoxToggle.message = I18n.translate("options.on");
        } else {
            this.boundingBoxToggle.message = I18n.translate("options.off");
        }
    }

    private void cycleMirror() {
        BlockMirror blockMirror = this.structureBlock.getMirror();
        switch (blockMirror) {
            case NONE:
                this.mirrorButton.message = "|";
                break;
            case LEFT_RIGHT:
                this.mirrorButton.message = "< >";
                break;
            case FRONT_BACK:
                this.mirrorButton.message = "^ v";
        }
    }

    private void updateRotationButtons() {
        this.rot0Button.active = true;
        this.rot90Button.active = true;
        this.rot180Button.active = true;
        this.rot270Button.active = true;
        switch (this.structureBlock.getRotation()) {
            case NONE:
                this.rot0Button.active = false;
                break;
            case CLOCKWISE_180:
                this.rot180Button.active = false;
                break;
            case COUNTERCLOCKWISE_90:
                this.rot270Button.active = false;
                break;
            case CLOCKWISE_90:
                this.rot90Button.active = false;
        }
    }

    private void modeChanged() {
        this.nameField.setFocused(false);
        this.posXField.setFocused(false);
        this.posYField.setFocused(false);
        this.posZField.setFocused(false);
        this.sizeXField.setFocused(false);
        this.sizeYField.setFocused(false);
        this.sizeZField.setFocused(false);
        this.integrityField.setFocused(false);
        this.seedField.setFocused(false);
        this.dataField.setFocused(false);
        this.nameField.setVisible(false);
        this.nameField.setFocused(false);
        this.posXField.setVisible(false);
        this.posYField.setVisible(false);
        this.posZField.setVisible(false);
        this.sizeXField.setVisible(false);
        this.sizeYField.setVisible(false);
        this.sizeZField.setVisible(false);
        this.integrityField.setVisible(false);
        this.seedField.setVisible(false);
        this.dataField.setVisible(false);
        this.saveButton.visible = false;
        this.loadButton.visible = false;
        this.detectSizeButton.visible = false;
        this.ignoreEntitiesButton.visible = false;
        this.mirrorButton.visible = false;
        this.rot0Button.visible = false;
        this.rot90Button.visible = false;
        this.rot180Button.visible = false;
        this.rot270Button.visible = false;
        this.showAirToggle.visible = false;
        this.boundingBoxToggle.visible = false;
        switch (this.structureBlock.getMode()) {
            case SAVE:
                this.nameField.setVisible(true);
                this.nameField.setFocused(true);
                this.posXField.setVisible(true);
                this.posYField.setVisible(true);
                this.posZField.setVisible(true);
                this.sizeXField.setVisible(true);
                this.sizeYField.setVisible(true);
                this.sizeZField.setVisible(true);
                this.saveButton.visible = true;
                this.detectSizeButton.visible = true;
                this.ignoreEntitiesButton.visible = true;
                this.showAirToggle.visible = true;
                break;
            case LOAD:
                this.nameField.setVisible(true);
                this.nameField.setFocused(true);
                this.posXField.setVisible(true);
                this.posYField.setVisible(true);
                this.posZField.setVisible(true);
                this.integrityField.setVisible(true);
                this.seedField.setVisible(true);
                this.loadButton.visible = true;
                this.ignoreEntitiesButton.visible = true;
                this.mirrorButton.visible = true;
                this.rot0Button.visible = true;
                this.rot90Button.visible = true;
                this.rot180Button.visible = true;
                this.rot270Button.visible = true;
                this.boundingBoxToggle.visible = true;
                this.updateRotationButtons();
                break;
            case CORNER:
                this.nameField.setVisible(true);
                this.nameField.setFocused(true);
                break;
            case DATA:
                this.dataField.setVisible(true);
                this.dataField.setFocused(true);
        }

        this.modeButton.message = I18n.translate("structure_block.mode." + this.structureBlock.getMode().serializeToString());
    }

    private boolean sendStructureBlockInfo(int i) {
        try {
            PacketByteBuf packetByteBuf = new PacketByteBuf(Unpooled.buffer());
            this.structureBlock.serialize(packetByteBuf);
            packetByteBuf.writeByte(i);
            packetByteBuf.writeString(this.structureBlock.getMode().toString());
            packetByteBuf.writeString(this.nameField.getText());
            packetByteBuf.writeInt(this.parseCoordinate(this.posXField.getText()));
            packetByteBuf.writeInt(this.parseCoordinate(this.posYField.getText()));
            packetByteBuf.writeInt(this.parseCoordinate(this.posZField.getText()));
            packetByteBuf.writeInt(this.parseCoordinate(this.sizeXField.getText()));
            packetByteBuf.writeInt(this.parseCoordinate(this.sizeYField.getText()));
            packetByteBuf.writeInt(this.parseCoordinate(this.sizeZField.getText()));
            packetByteBuf.writeString(this.structureBlock.getMirror().toString());
            packetByteBuf.writeString(this.structureBlock.getRotation().toString());
            packetByteBuf.writeString(this.dataField.getText());
            packetByteBuf.writeBoolean(this.structureBlock.ignoreEntities());
            packetByteBuf.writeBoolean(this.structureBlock.showAir());
            packetByteBuf.writeBoolean(this.structureBlock.showBoundingBox());
            packetByteBuf.writeFloat(this.parseIntegrity(this.integrityField.getText()));
            packetByteBuf.writeVarLong(this.parseSeed(this.seedField.getText()));
            this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|Struct", packetByteBuf));
            return true;
        } catch (Exception exception) {
            LOGGER.warn("Could not send structure block info", exception);
            return false;
        }
    }

    private long parseSeed(String string) {
        try {
            return Long.valueOf(string);
        } catch (NumberFormatException numberFormatException) {
            return 0L;
        }
    }

    private float parseIntegrity(String string) {
        try {
            return Float.valueOf(string);
        } catch (NumberFormatException numberFormatException) {
            return 1.0F;
        }
    }

    private int parseCoordinate(String string) {
        try {
            return Integer.parseInt(string);
        } catch (NumberFormatException numberFormatException) {
            return 0;
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (this.nameField.isVisible() && shouldHandleNameFieldKeyPressed(c, i)) {
            this.nameField.keyPressed(c, i);
        }

        if (this.posXField.isVisible()) {
            this.posXField.keyPressed(c, i);
        }

        if (this.posYField.isVisible()) {
            this.posYField.keyPressed(c, i);
        }

        if (this.posZField.isVisible()) {
            this.posZField.keyPressed(c, i);
        }

        if (this.sizeXField.isVisible()) {
            this.sizeXField.keyPressed(c, i);
        }

        if (this.sizeYField.isVisible()) {
            this.sizeYField.keyPressed(c, i);
        }

        if (this.sizeZField.isVisible()) {
            this.sizeZField.keyPressed(c, i);
        }

        if (this.integrityField.isVisible()) {
            this.integrityField.keyPressed(c, i);
        }

        if (this.seedField.isVisible()) {
            this.seedField.keyPressed(c, i);
        }

        if (this.dataField.isVisible()) {
            this.dataField.keyPressed(c, i);
        }

        if (i == 15) {
            TextFieldWidget textFieldWidget = null;
            TextFieldWidget textFieldWidget2 = null;

            for (TextFieldWidget textFieldWidget3 : this.textFields) {
                if (textFieldWidget != null && textFieldWidget3.isVisible()) {
                    textFieldWidget2 = textFieldWidget3;
                    break;
                }

                if (textFieldWidget3.isFocused() && textFieldWidget3.isVisible()) {
                    textFieldWidget = textFieldWidget3;
                }
            }

            if (textFieldWidget != null && textFieldWidget2 == null) {
                for (TextFieldWidget textFieldWidget4 : this.textFields) {
                    if (textFieldWidget4.isVisible() && textFieldWidget4 != textFieldWidget) {
                        textFieldWidget2 = textFieldWidget4;
                        break;
                    }
                }
            }

            if (textFieldWidget2 != null && textFieldWidget2 != textFieldWidget) {
                textFieldWidget.setFocused(false);
                textFieldWidget2.setFocused(true);
            }
        }

        if (i == 28 || i == 156) {
            this.buttonClicked(this.doneButton);
        } else if (i == 1) {
            this.buttonClicked(this.cancelButton);
        }
    }

    private static boolean shouldHandleNameFieldKeyPressed(char c, int i) {
        boolean bl = true;

        for (int j : NAME_FIELD_KEYS) {
            if (j == i) {
                return true;
            }
        }

        for (char d : SharedConstants.INVALID_STRUCTURE_FILE_CHARS) {
            if (d == c) {
                bl = false;
                break;
            }
        }

        return bl;
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        if (this.nameField.isVisible()) {
            this.nameField.mouseClicked(i, j, k);
        }

        if (this.posXField.isVisible()) {
            this.posXField.mouseClicked(i, j, k);
        }

        if (this.posYField.isVisible()) {
            this.posYField.mouseClicked(i, j, k);
        }

        if (this.posZField.isVisible()) {
            this.posZField.mouseClicked(i, j, k);
        }

        if (this.sizeXField.isVisible()) {
            this.sizeXField.mouseClicked(i, j, k);
        }

        if (this.sizeYField.isVisible()) {
            this.sizeYField.mouseClicked(i, j, k);
        }

        if (this.sizeZField.isVisible()) {
            this.sizeZField.mouseClicked(i, j, k);
        }

        if (this.integrityField.isVisible()) {
            this.integrityField.mouseClicked(i, j, k);
        }

        if (this.seedField.isVisible()) {
            this.seedField.mouseClicked(i, j, k);
        }

        if (this.dataField.isVisible()) {
            this.dataField.mouseClicked(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        StructureBlockEntity.Mode mode = this.structureBlock.getMode();
        this.drawCenteredString(this.textRenderer, I18n.translate("tile.structureBlock.name"), this.width / 2, 10, 16777215);
        if (mode != StructureBlockEntity.Mode.DATA) {
            this.drawString(this.textRenderer, I18n.translate("structure_block.structure_name"), this.width / 2 - 153, 30, 10526880);
            this.nameField.render();
        }

        if (mode == StructureBlockEntity.Mode.LOAD || mode == StructureBlockEntity.Mode.SAVE) {
            this.drawString(this.textRenderer, I18n.translate("structure_block.position"), this.width / 2 - 153, 70, 10526880);
            this.posXField.render();
            this.posYField.render();
            this.posZField.render();
            String string = I18n.translate("structure_block.include_entities");
            int k = this.textRenderer.getWidth(string);
            this.drawString(this.textRenderer, string, this.width / 2 + 154 - k, 150, 10526880);
        }

        if (mode == StructureBlockEntity.Mode.SAVE) {
            this.drawString(this.textRenderer, I18n.translate("structure_block.size"), this.width / 2 - 153, 110, 10526880);
            this.sizeXField.render();
            this.sizeYField.render();
            this.sizeZField.render();
            String string2 = I18n.translate("structure_block.detect_size");
            int l = this.textRenderer.getWidth(string2);
            this.drawString(this.textRenderer, string2, this.width / 2 + 154 - l, 110, 10526880);
            String string3 = I18n.translate("structure_block.show_air");
            int m = this.textRenderer.getWidth(string3);
            this.drawString(this.textRenderer, string3, this.width / 2 + 154 - m, 70, 10526880);
        }

        if (mode == StructureBlockEntity.Mode.LOAD) {
            this.drawString(this.textRenderer, I18n.translate("structure_block.integrity"), this.width / 2 - 153, 110, 10526880);
            this.integrityField.render();
            this.seedField.render();
            String string4 = I18n.translate("structure_block.show_boundingbox");
            int n = this.textRenderer.getWidth(string4);
            this.drawString(this.textRenderer, string4, this.width / 2 + 154 - n, 70, 10526880);
        }

        if (mode == StructureBlockEntity.Mode.DATA) {
            this.drawString(this.textRenderer, I18n.translate("structure_block.custom_data"), this.width / 2 - 153, 110, 10526880);
            this.dataField.render();
        }

        String string5 = "structure_block.mode_info." + mode.serializeToString();
        this.drawString(this.textRenderer, I18n.translate(string5), this.width / 2 - 153, 174, 10526880);
        super.render(i, j, f);
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }
}

