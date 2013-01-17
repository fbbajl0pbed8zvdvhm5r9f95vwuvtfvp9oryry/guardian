package com.fasterxml.jackson.module.jaxb;

import com.fasterxml.jackson.databind.Module$SetupContext;
import com.fasterxml.jackson.databind.module.SimpleModule;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JaxbAnnotationModule extends SimpleModule {
    protected JaxbAnnotationModule$Priority _priority = JaxbAnnotationModule$Priority.PRIMARY;

    public JaxbAnnotationModule() {
        super("jaxb-annotations", ModuleVersion.instance.version());
    }

    public JaxbAnnotationModule setPriority(JaxbAnnotationModule$Priority var1) {
        this._priority = var1;
        return this;
    }

    public JaxbAnnotationModule$Priority getPriority() {
        return this._priority;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void setupModule(Module$SetupContext var1) {
        JaxbAnnotationIntrospector var2 = new JaxbAnnotationIntrospector(var1.getTypeFactory());
        switch (this._priority) {
            case PRIMARY:
                var1.insertAnnotationIntrospector(var2);
                break;
            case SECONDARY:
                var1.appendAnnotationIntrospector(var2);
        }
    }
}

