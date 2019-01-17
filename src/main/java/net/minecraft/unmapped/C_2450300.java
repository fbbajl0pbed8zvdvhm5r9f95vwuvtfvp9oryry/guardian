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
public class C_2450300<T extends LivingEntity & C_5665176, M extends Model<T> & C_3704859> extends EntityRenderLayer<T, M> implements ResourceReloadListener {
    private static final Int2ObjectMap<Identifier> f_5768561 = Utils.make(new Int2ObjectOpenHashMap<>(), int2ObjectOpenHashMap -> {
        int2ObjectOpenHashMap.put(1, new Identifier("stone"));
        int2ObjectOpenHashMap.put(2, new Identifier("iron"));
        int2ObjectOpenHashMap.put(3, new Identifier("gold"));
        int2ObjectOpenHashMap.put(4, new Identifier("emerald"));
        int2ObjectOpenHashMap.put(5, new Identifier("diamond"));
    });
    private final Object2ObjectMap<C_7594746, C_0056430.C_7345109> f_3959749 = new Object2ObjectOpenHashMap<>();
    private final Object2ObjectMap<C_2686800, C_0056430.C_7345109> f_0081384 = new Object2ObjectOpenHashMap<>();
    private final ReloadableResourceManager f_2908227;
    private final String f_1480676;

    public C_2450300(EntityRenderLayerParent<T, M> entityRenderLayerParent, ReloadableResourceManager reloadableResourceManager, String string) {
        super(entityRenderLayerParent);
        this.f_2908227 = reloadableResourceManager;
        this.f_1480676 = string;
        reloadableResourceManager.addListener(this);
    }

    public void render(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!livingEntity.isInvisible()) {
            C_8673367 c_8673367 = livingEntity.m_4252004();
            C_7594746 c_7594746 = c_8673367.m_8333445();
            C_2686800 c_2686800 = c_8673367.m_9965113();
            C_0056430.C_7345109 c_7345109 = this.m_7365203(this.f_3959749, "type", Registry.f_0855735, c_7594746);
            C_0056430.C_7345109 c_73451092 = this.m_7365203(this.f_0081384, "profession", Registry.f_6709405, c_2686800);
            M model = this.getModel();
            this.bindTexture(this.m_7148933("type", Registry.f_0855735.getKey(c_7594746)));
            model.m_2385927(
                c_73451092 == C_0056430.C_7345109.f_6566469 || c_73451092 == C_0056430.C_7345109.f_4140663 && c_7345109 != C_0056430.C_7345109.f_9037146
            );
            model.render(livingEntity, f, g, i, j, k, l);
            model.m_2385927(true);
            if (c_2686800 != C_2686800.f_1799754 && !livingEntity.isBaby()) {
                this.bindTexture(this.m_7148933("profession", Registry.f_6709405.getKey(c_2686800)));
                model.render(livingEntity, f, g, i, j, k, l);
                this.bindTexture(this.m_7148933("profession_level", f_5768561.get(MathHelper.clamp(c_8673367.m_2418892(), 1, f_5768561.size()))));
                model.render(livingEntity, f, g, i, j, k, l);
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }

    private Identifier m_7148933(String string, Identifier identifier) {
        return new Identifier(identifier.getNamespace(), "textures/entity/" + this.f_1480676 + "/" + string + "/" + identifier.getPath() + ".png");
    }

    public <K> C_0056430.C_7345109 m_7365203(
        Object2ObjectMap<K, C_0056430.C_7345109> object2ObjectMap, String string, DefaultedIdRegistry<K> defaultedIdRegistry, K object
    ) {
        return object2ObjectMap.computeIfAbsent(object, object2 -> {
            try (Resource resource = this.f_2908227.getResource(this.m_7148933(string, defaultedIdRegistry.getKey(object)))) {
                C_0056430 c_0056430 = resource.getMetadata(C_0056430.f_0863627);
                if (c_0056430 != null) {
                    return c_0056430.m_3303609();
                }
            } catch (IOException var21) {
            }

            return C_0056430.C_7345109.f_6566469;
        });
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.f_0081384.clear();
        this.f_3959749.clear();
    }
}

