package ru.adaptionwheel.test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Legacy annotation kept so the test classes need no changes; registration is explicit. */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface GameTestHolder {
    String value();
}
