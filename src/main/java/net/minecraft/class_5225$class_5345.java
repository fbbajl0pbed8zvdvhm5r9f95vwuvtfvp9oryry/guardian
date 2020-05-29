package net.minecraft;

import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Style;

@Environment(EnvType.CLIENT)
class class_5225$class_5345 implements class_5348 {
    private final String field_25261;
    private final Style field_25262;

    public class_5225$class_5345(String string, Style style) {
        this.field_25261 = string;
        this.field_25262 = style;
    }

    @Override
    public <T> Optional<T> visit(class_5348.Visitor<T> visitor) {
        return visitor.accept(this.field_25261);
    }

    @Override
    public <T> Optional<T> visit(class_5348.StyledVisitor<T> styledVisitor, Style style) {
        return styledVisitor.accept(this.field_25262.withParent(style), this.field_25261);
    }
}

