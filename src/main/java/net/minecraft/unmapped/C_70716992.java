package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ReloadableResourceManager;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.DefaultedIdRegistry;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class C_70716992<T extends LivingEntity & C_79834421, M extends Model<T> & C_90332747> extends EntityRenderLayer<T, M> implements ResourceReloadListener {
    private static final Int2ObjectMap<Identifier> f_66415540 = Utils.make(new Int2ObjectOpenHashMap<>(), int2ObjectOpenHashMap -> {
        int2ObjectOpenHashMap.put(1, new Identifier("stone"));
        int2ObjectOpenHashMap.put(2, new Identifier("iron"));
        int2ObjectOpenHashMap.put(3, new Identifier("gold"));
        int2ObjectOpenHashMap.put(4, new Identifier("emerald"));
        int2ObjectOpenHashMap.put(5, new Identifier("diamond"));
    });
    private final Object2ObjectMap<C_21963375, C_72793465.C_68748726> f_25772046 = new Object2ObjectOpenHashMap<>();
    private final Object2ObjectMap<C_12106340, C_72793465.C_68748726> f_65444610 = new Object2ObjectOpenHashMap<>();
    private final ReloadableResourceManager f_59556013;
    private final String f_82523592;

    public C_70716992(EntityRenderLayerParent<T, M> entityRenderLayerParent, ReloadableResourceManager reloadableResourceManager, String string) {
        super(entityRenderLayerParent);
        this.f_59556013 = reloadableResourceManager;
        this.f_82523592 = string;
        reloadableResourceManager.addListener(this);
    }

    public void m_48136923(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!livingEntity.isInvisible()) {
            C_56505508 c_56505508 = livingEntity.m_18826860();
            C_21963375 c_21963375 = c_56505508.m_46248067();
            C_12106340 c_12106340 = c_56505508.m_90064816();
            C_72793465.C_68748726 c_68748726 = this.m_65779380(this.f_25772046, "type", Registry.f_64742964, c_21963375);
            C_72793465.C_68748726 c_687487262 = this.m_65779380(this.f_65444610, "profession", Registry.f_54084131, c_12106340);
            M model = this.getModel();
            this.bindTexture(this.m_45490857("type", Registry.f_64742964.getKey(c_21963375)));
            model.m_11393557(
                c_687487262 == C_72793465.C_68748726.NONE || c_687487262 == C_72793465.C_68748726.PARTIAL && c_68748726 != C_72793465.C_68748726.FULL
            );
            model.render(livingEntity, f, g, i, j, k, l);
            model.m_11393557(true);
            if (c_12106340 != C_12106340.NONE && !livingEntity.isBaby()) {
                this.bindTexture(this.m_45490857("profession", Registry.f_54084131.getKey(c_12106340)));
                model.render(livingEntity, f, g, i, j, k, l);
                this.bindTexture(this.m_45490857("profession_level", f_66415540.get(MathHelper.clamp(c_56505508.m_10860073(), 1, f_66415540.size()))));
                model.render(livingEntity, f, g, i, j, k, l);
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }

    private Identifier m_45490857(String string, Identifier identifier) {
        return new Identifier(identifier.getNamespace(), "textures/entity/" + this.f_82523592 + "/" + string + "/" + identifier.getPath() + ".png");
    }

    public <K> C_72793465.C_68748726 m_65779380(
        Object2ObjectMap<K, C_72793465.C_68748726> object2ObjectMap, String string, DefaultedIdRegistry<K> defaultedIdRegistry, K object
    ) {
        return object2ObjectMap.computeIfAbsent(object, object2 -> {
            try (Resource resource = this.f_59556013.getResource(this.m_45490857(string, defaultedIdRegistry.getKey(object)))) {
                C_72793465 c_72793465 = resource.getMetadata(C_72793465.f_06525049);
                if (c_72793465 != null) {
                    return c_72793465.m_32654361();
                }
            } catch (IOException var21) {
            }

            return C_72793465.C_68748726.NONE;
        });
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.f_65444610.clear();
        this.f_25772046.clear();
    }
}

