package net.minecraft.network.chat;

public class TextComponent extends BaseComponent {
    private final String text;

    public TextComponent(String string) {
        this.text = string;
    }

    public String getText() {
        return this.text;
    }

    public String getContents() {
        return this.text;
    }

    public TextComponent copy() {
        return new TextComponent(this.text);
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof TextComponent)) {
            return false;
        } else {
            TextComponent textComponent = (TextComponent)object;
            return this.text.equals(textComponent.getText()) && super.equals(object);
        }
    }

    public String toString() {
        return "TextComponent{text='" + this.text + '\'' + ", siblings=" + this.siblings + ", style=" + this.getStyle() + '}';
    }
}

