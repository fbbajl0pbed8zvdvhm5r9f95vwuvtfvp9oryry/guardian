package net.minecraft.network.chat;

import javax.annotation.Nullable;

public class ChatPreviewCache {
    @Nullable
    private Result result;

    public void set(String string, Component component) {
        this.result = new Result(string, component);
    }

    @Nullable
    public Component pull(String string) {
        Result result = this.result;
        if (result != null && result.matches(string)) {
            this.result = null;
            return result.preview();
        } else {
            return null;
        }
    }

    private static record Result(String query, Component preview) {
        Result(String string, Component component) {
            this.query = string;
            this.preview = component;
        }

        public boolean matches(String string) {
            return this.query.equals(string);
        }

        public String query() {
            return this.query;
        }

        public Component preview() {
            return this.preview;
        }
    }
}

