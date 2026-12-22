package net.neoforged.fml.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.neoforged.api.distmarker.Dist;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EventBusSubscriber {
    String modid() default "";
    Bus bus() default Bus.GAME;
    Dist[] value() default {Dist.CLIENT, Dist.DEDICATED_SERVER};

    enum Bus {
        GAME, MOD
    }
}
