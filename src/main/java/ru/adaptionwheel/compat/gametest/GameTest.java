package ru.adaptionwheel.compat.gametest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 1.21.5 removed the annotation-based game-test scan. The annotation is kept so the
 * 1.21.1 test suite still compiles; registration is done by the mod's own scanner.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GameTest {
    String template() default "aw_empty5x5x5";
    String templateNamespace() default "adaptionwheel";
    int timeoutTicks() default 100;
}
