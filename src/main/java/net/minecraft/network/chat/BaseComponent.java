package net.minecraft.network.chat;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.Language;
import net.minecraft.util.FormattedCharSequence;

public abstract class BaseComponent implements MutableComponent {
    /**
     * The later siblings of this component. If this component turns the text bold, that will apply to all the siblings until a later sibling turns the text something else.
     */
    protected final List<Component> siblings = Lists.newArrayList();
    private FormattedCharSequence visualOrderText = FormattedCharSequence.EMPTY;
    @Nullable
    @Environment(EnvType.CLIENT)
    private Language decomposedWith;
    private Style style = Style.EMPTY;

    /**
     * Add the given component to this component's siblings.
     * 
     * Note: If this component turns the text bold, that will apply to all the siblings until a later sibling turns the text something else.
     */
    @Override
    public MutableComponent append(Component sibling) {
        this.siblings.add(sibling);
        return this;
    }

    /**
     * Gets the raw content of this component (but not its sibling components), without any formatting codes. For example, this is the raw text in a {@link TextComponentString}, but it's the translated text for a {@link TextComponentTranslation} and it's the score value for a {@link TextComponentScore}.
     */
    @Override
    public String getContents() {
        return "";
    }

    /**
     * Gets the sibling components of this one.
     */
    @Override
    public List<Component> getSiblings() {
        return this.siblings;
    }

    /**
     * Sets the style for this component and returns the component itself.
     */
    @Override
    public MutableComponent setStyle(Style style) {
        this.style = style;
        return this;
    }

    /**
     * Gets the style of this component. Returns a direct reference" changes to this style will modify the style of this component (IE, there is no need to call {@link #setStyle(Style)} again after modifying it).
     * 
     * If this component's style is currently <code>null</code>, it will be initialized to the default style, and the parent style of all sibling components will be set to that style. (IE, changes to this style will also be reflected in sibling components.)
     * 
     * This method never returns <code>null</code>.
     */
    @Override
    public Style getStyle() {
        return this.style;
    }

    /**
     * Creates a copy of this component, losing any style or siblings.
     */
    public abstract BaseComponent plainCopy();

    /**
     * Creates a copy of this component and also copies the style and siblings. Note that the siblings are copied shallowly, meaning the siblings themselves are not copied.
     */
    @Override
    public final MutableComponent copy() {
        BaseComponent baseComponent = this.plainCopy();
        baseComponent.siblings.addAll(this.siblings);
        baseComponent.setStyle(this.style);
        return baseComponent;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public FormattedCharSequence getVisualOrderText() {
        Language language = Language.getInstance();
        if (this.decomposedWith != language) {
            this.visualOrderText = language.getVisualOrder(this);
            this.decomposedWith = language;
        }

        return this.visualOrderText;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof BaseComponent)) {
            return false;
        }

        BaseComponent baseComponent = (BaseComponent)object;
        return this.siblings.equals(baseComponent.siblings) && Objects.equals(this.getStyle(), baseComponent.getStyle());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getStyle(), this.siblings);
    }

    @Override
    public String toString() {
        return "BaseComponent{style=" + this.style + ", siblings=" + this.siblings + '}';
    }
}

