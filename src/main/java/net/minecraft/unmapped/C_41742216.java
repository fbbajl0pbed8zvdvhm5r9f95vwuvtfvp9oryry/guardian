package net.minecraft.unmapped;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagCollection;

public class C_41742216 {
    private static TagCollection<EntityType<?>> f_75247319 = new TagCollection<>(identifier -> Optional.empty(), "", false, "");
    private static int f_43932429;
    public static final Tag<EntityType<?>> f_16622243 = m_62600693("skeletons");
    public static final Tag<EntityType<?>> f_00535522 = m_62600693("raiders");

    public static void m_87991946(TagCollection<EntityType<?>> tagCollection) {
        f_75247319 = tagCollection;
        f_43932429++;
    }

    public static TagCollection<EntityType<?>> m_19386046() {
        return f_75247319;
    }

    private static Tag<EntityType<?>> m_62600693(String string) {
        return new C_41742216.C_69677000(new Identifier(string));
    }

    public static class C_69677000 extends Tag<EntityType<?>> {
        private int f_72312059 = -1;
        private Tag<EntityType<?>> f_53308090;

        public C_69677000(Identifier identifier) {
            super(identifier);
        }

        public boolean m_48670403(EntityType<?> entityType) {
            if (this.f_72312059 != C_41742216.f_43932429) {
                this.f_53308090 = C_41742216.f_75247319.getOrEmpty(this.getId());
                this.f_72312059 = C_41742216.f_43932429;
            }

            return this.f_53308090.contains(entityType);
        }

        @Override
        public Collection<EntityType<?>> values() {
            if (this.f_72312059 != C_41742216.f_43932429) {
                this.f_53308090 = C_41742216.f_75247319.getOrEmpty(this.getId());
                this.f_72312059 = C_41742216.f_43932429;
            }

            return this.f_53308090.values();
        }

        @Override
        public Collection<Tag.Entry<EntityType<?>>> entries() {
            if (this.f_72312059 != C_41742216.f_43932429) {
                this.f_53308090 = C_41742216.f_75247319.getOrEmpty(this.getId());
                this.f_72312059 = C_41742216.f_43932429;
            }

            return this.f_53308090.entries();
        }
    }
}

