package net.minecraft.client.gui.screen;

import io.netty.buffer.Unpooled;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.command.CommandSuggestions;
import net.minecraft.client.command.CommandSuggestionsConsumer;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public abstract class CommandBlockMinecartScreen extends Screen implements CommandSuggestionsConsumer {
    protected TextFieldWidget input;
    protected TextFieldWidget output;
    protected ButtonWidget doneButton;
    protected ButtonWidget cancelButton;
    protected ButtonWidget toggleOutputButton;
    protected CommandSuggestions suggestions;
    protected boolean trackOutput;

    @Override
    public void tick() {
        this.input.tick();
    }

    abstract CommandExecutor getCommandExecutor();

    abstract int getPrevY();

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.doneButton = this.addButton(new ButtonWidget(0, this.width / 2 - 4 - 150, this.height / 4 + 120 + 12, 150, 20, I18n.translate("gui.done")) {
            @Override
            public void click(double d, double e) {
                CommandBlockMinecartScreen.this.updateCommandOutput();
            }
        });
        this.cancelButton = this.addButton(new ButtonWidget(1, this.width / 2 + 4, this.height / 4 + 120 + 12, 150, 20, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                CommandBlockMinecartScreen.this.m_16214988();
            }
        });
        this.toggleOutputButton = this.addButton(new ButtonWidget(4, this.width / 2 + 150 - 20, this.getPrevY(), 20, 20, "O") {
            @Override
            public void click(double d, double e) {
                CommandExecutor commandExecutor = CommandBlockMinecartScreen.this.getCommandExecutor();
                commandExecutor.setTrackOutput(!commandExecutor.trackOutput());
                CommandBlockMinecartScreen.this.updateToggleOutputButton();
            }
        });
        this.input = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 150, 50, 300, 20) {
            @Override
            public void setFocused(boolean bl) {
                super.setFocused(bl);
                if (bl) {
                    CommandBlockMinecartScreen.this.output.setFocused(false);
                }
            }
        };
        this.input.setMaxLength(32500);
        this.children.add(this.input);
        this.output = new TextFieldWidget(3, this.textRenderer, this.width / 2 - 150, this.getPrevY(), 276, 20) {
            @Override
            public void setFocused(boolean bl) {
                super.setFocused(bl);
                if (bl) {
                    CommandBlockMinecartScreen.this.input.setFocused(false);
                }
            }
        };
        this.output.setMaxLength(32500);
        this.output.setEditable(false);
        this.output.setText("-");
        this.children.add(this.output);
        this.suggestions = new CommandSuggestions(this.input, true) {
            @Nullable
            @Override
            public BlockPos getTargetPos() {
                return CommandBlockMinecartScreen.this.getCommandExecutor().getCommandSourceBlockPos();
            }
        };
        this.input.setFocused(true);
        this.setFocused(this.input);
    }

    protected void updateToggleOutputButton() {
        if (this.getCommandExecutor().trackOutput()) {
            this.toggleOutputButton.message = "O";
            if (this.getCommandExecutor().getLastOutput() != null) {
                this.output.setText(this.getCommandExecutor().getLastOutput().getString());
            }
        } else {
            this.toggleOutputButton.message = "X";
            this.output.setText("-");
        }
    }

    @Override
    public void accept(String... strings) {
        this.suggestions.acceptSuggestions(strings);
    }

    protected void updateCommandOutput() {
        CommandExecutor commandExecutor = this.getCommandExecutor();
        PacketByteBuf packetByteBuf = new PacketByteBuf(Unpooled.buffer());
        this.syncSettingsToServer(commandExecutor, packetByteBuf);
        if (!commandExecutor.trackOutput()) {
            commandExecutor.setLastOutput(null);
        }

        this.minecraft.openScreen(null);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    @Override
    public boolean charTyped(char c, int i) {
        this.suggestions.keyPressed();
        this.suggestions.invalidate();
        return super.charTyped(c, i);
    }

    protected abstract void syncSettingsToServer(CommandExecutor commandExecutor, PacketByteBuf packetByteBuf);

    protected void m_16214988() {
        this.getCommandExecutor().setTrackOutput(this.trackOutput);
        this.minecraft.openScreen(null);
    }

    @Override
    public void close() {
        this.m_16214988();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        this.suggestions.keyPressed();
        if (i == 258) {
            this.suggestions.useSuggestion();
            return true;
        }

        this.suggestions.invalidate();
        this.doneButton.active = !this.input.getText().trim().isEmpty();
        if (i != 257 && i != 335) {
            return super.keyPressed(i, j, k);
        }

        this.updateCommandOutput();
        return true;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("advMode.setCommand"), this.width / 2, 20, 16777215);
        this.drawString(this.textRenderer, I18n.translate("advMode.command"), this.width / 2 - 150, 40, 10526880);
        this.input.render(i, j, f);
        int k = 75;
        int l = 0;
        this.drawString(this.textRenderer, I18n.translate("advMode.nearestPlayer"), this.width / 2 - 140, k + l++ * this.textRenderer.fontHeight, 10526880);
        this.drawString(this.textRenderer, I18n.translate("advMode.randomPlayer"), this.width / 2 - 140, k + l++ * this.textRenderer.fontHeight, 10526880);
        this.drawString(this.textRenderer, I18n.translate("advMode.allPlayers"), this.width / 2 - 140, k + l++ * this.textRenderer.fontHeight, 10526880);
        this.drawString(this.textRenderer, I18n.translate("advMode.allEntities"), this.width / 2 - 140, k + l++ * this.textRenderer.fontHeight, 10526880);
        if (!this.output.getText().isEmpty()) {
            k += l * this.textRenderer.fontHeight + 1 + this.getPrevY() - 135;
            this.drawString(this.textRenderer, I18n.translate("advMode.previousOutput"), this.width / 2 - 150, k + 4, 10526880);
            this.output.render(i, j, f);
        }

        super.render(i, j, f);
    }
}

