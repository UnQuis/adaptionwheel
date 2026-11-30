package ru.adaptionwheel.compat.gametest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Compatibility annotation; 1.21.5 registers game tests through RegisterGameTestsEvent. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface PrefixGameTestTemplate {
    boolean value();
}
