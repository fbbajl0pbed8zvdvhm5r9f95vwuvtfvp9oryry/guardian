package net.minecraft.network.chat;

import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;

/**
 * A Component which can have its Style and siblings modified.
 */
public interface MutableComponent extends Component {
    /**
     * Sets the style for this component and returns the component itself.
     */
    MutableComponent setStyle(Style style);

    /**
     * Add the given text to this component's siblings.
     * 
     * Note: If this component turns the text bold, that will apply to all the siblings until a later sibling turns the text something else.
     */
    default MutableComponent append(String string) {
        return this.append(new TextComponent(string));
    }

    /**
     * Add the given component to this component's siblings.
     * 
     * Note: If this component turns the text bold, that will apply to all the siblings until a later sibling turns the text something else.
     */
    MutableComponent append(Component sibling);

    default MutableComponent withStyle(UnaryOperator<Style> modifyFunc) {
        this.setStyle(modifyFunc.apply(this.getStyle()));
        return this;
    }

    default MutableComponent withStyle(Style style) {
        this.setStyle(style.applyTo(this.getStyle()));
        return this;
    }

    default MutableComponent withStyle(ChatFormatting... formats) {
        this.setStyle(this.getStyle().applyFormats(formats));
        return this;
    }

    default MutableComponent withStyle(ChatFormatting format) {
        this.setStyle(this.getStyle().applyFormat(format));
        return this;
    }
}

