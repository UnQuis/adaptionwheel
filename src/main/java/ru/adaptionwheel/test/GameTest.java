package ru.adaptionwheel.test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Replacement for the NeoForge annotation removed in 21.9; read by GameTestRegistration. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GameTest {
    String template() default "aw_empty5x5x5";
    String templateNamespace() default "adaptionwheel";
    int timeoutTicks() default 100;
}
