package net.minecraft.command.argument.packrat;

public interface Cut {
    Cut NOOP = new Cut() {
        @Override
        public void cut() {
        }

        @Override
        public boolean method_68199() {
            return false;
        }
    };

    void cut();

    boolean method_68199();
}

