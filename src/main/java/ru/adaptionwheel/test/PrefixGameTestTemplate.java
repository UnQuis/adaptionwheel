package ru.adaptionwheel.test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Legacy annotation kept so the test classes need no changes; names are never prefixed. */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface PrefixGameTestTemplate {
    boolean value();
}
