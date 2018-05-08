package net.minecraft.util.datafix.optics;

class IdAdapter<S, T> implements Adapter<S, T, S, T> {
    @Override
    public S from(S object) {
        return object;
    }

    @Override
    public T m_1943482(T object) {
        return object;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof IdAdapter;
    }

    @Override
    public String toString() {
        return "id";
    }
}

