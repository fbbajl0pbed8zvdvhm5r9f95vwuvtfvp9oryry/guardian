package net.minecraft.unmapped;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagCollection;

public class C_9856223 {
    private static TagCollection<EntityType<?>> f_3620348 = new TagCollection<>(identifier -> Optional.empty(), "", false, "");
    private static int f_5041318;
    public static final Tag<EntityType<?>> f_8256137 = m_9467812("skeletons");
    public static final Tag<EntityType<?>> f_8069084 = m_9467812("raiders");

    public static void m_1710197(TagCollection<EntityType<?>> tagCollection) {
        f_3620348 = tagCollection;
        f_5041318++;
    }

    public static TagCollection<EntityType<?>> m_4289498() {
        return f_3620348;
    }

    private static Tag<EntityType<?>> m_9467812(String string) {
        return new C_9856223.C_0122730(new Identifier(string));
    }

    public static class C_0122730 extends Tag<EntityType<?>> {
        private int f_3203568 = -1;
        private Tag<EntityType<?>> f_8139696;

        public C_0122730(Identifier identifier) {
            super(identifier);
        }

        public boolean contains(EntityType<?> entityType) {
            if (this.f_3203568 != C_9856223.f_5041318) {
                this.f_8139696 = C_9856223.f_3620348.getOrEmpty(this.getId());
                this.f_3203568 = C_9856223.f_5041318;
            }

            return this.f_8139696.contains(entityType);
        }

        @Override
        public Collection<EntityType<?>> values() {
            if (this.f_3203568 != C_9856223.f_5041318) {
                this.f_8139696 = C_9856223.f_3620348.getOrEmpty(this.getId());
                this.f_3203568 = C_9856223.f_5041318;
            }

            return this.f_8139696.values();
        }

        @Override
        public Collection<Tag.Entry<EntityType<?>>> entries() {
            if (this.f_3203568 != C_9856223.f_5041318) {
                this.f_8139696 = C_9856223.f_3620348.getOrEmpty(this.getId());
                this.f_3203568 = C_9856223.f_5041318;
            }

            return this.f_8139696.entries();
        }
    }
}

