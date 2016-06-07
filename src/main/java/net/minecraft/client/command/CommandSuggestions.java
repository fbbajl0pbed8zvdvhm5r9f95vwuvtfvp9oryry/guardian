package net.minecraft.client.command;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.network.packet.c2s.play.CommandSuggestionsC2SPacket;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public abstract class CommandSuggestions {
    protected final TextFieldWidget chatField;
    protected final boolean requireLeadingSlash;
    protected boolean replace;
    protected boolean pending;
    protected int current;
    protected List<String> suggestions = Lists.newArrayList();

    public CommandSuggestions(TextFieldWidget textFieldWidget, boolean bl) {
        this.chatField = textFieldWidget;
        this.requireLeadingSlash = bl;
    }

    public void useSuggestion() {
        if (this.replace) {
            this.chatField.eraseCharacters(0);
            this.chatField.eraseCharacters(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false) - this.chatField.getCursor());
            if (this.current >= this.suggestions.size()) {
                this.current = 0;
            }
        } else {
            int i = this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false);
            this.suggestions.clear();
            this.current = 0;
            String string = this.chatField.getText().substring(0, this.chatField.getCursor());
            this.requestSuggestions(string);
            if (this.suggestions.isEmpty()) {
                return;
            }

            this.replace = true;
            this.chatField.eraseCharacters(i - this.chatField.getCursor());
        }

        this.chatField.write(this.suggestions.get(this.current++));
    }

    private void requestSuggestions(String string) {
        if (string.length() >= 1) {
            Minecraft.getInstance().player.networkHandler.sendPacket(new CommandSuggestionsC2SPacket(string, this.getTargetPos(), this.requireLeadingSlash));
            this.pending = true;
        }
    }

    @Nullable
    public abstract BlockPos getTargetPos();

    public void acceptSuggestions(String... strings) {
        if (this.pending) {
            this.replace = false;
            this.suggestions.clear();

            for (String string : strings) {
                if (!string.isEmpty()) {
                    this.suggestions.add(string);
                }
            }

            String string2 = this.chatField.getText().substring(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false));
            String string3 = StringUtils.getCommonPrefix(strings);
            if (!string3.isEmpty() && !string2.equalsIgnoreCase(string3)) {
                this.chatField.eraseCharacters(0);
                this.chatField.eraseCharacters(this.chatField.getWordSkipPosition(-1, this.chatField.getCursor(), false) - this.chatField.getCursor());
                this.chatField.write(string3);
            } else if (!this.suggestions.isEmpty()) {
                this.replace = true;
                this.useSuggestion();
            }
        }
    }

    public void invalidate() {
        this.replace = false;
    }

    public void keyPressed() {
        this.pending = false;
    }
}

