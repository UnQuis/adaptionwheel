package ru.adaptionwheel.compat;

/** A stand-in for a 1.20.5+ DataComponentType, used as a key into NBT-backed stack storage. */
public record ComponentKey<T>(String name) {
    public ComponentKey<T> get() { return this; }
}
