package net.neoforged.neoforge.entity;

/** Compatibility view of NeoForge's multipart entity child. */
public interface PartEntity<T> {
    T getParent();
}
