package org.heartix.skyblockaddon.core.model;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.NamespacedKey;
import org.heartix.skyblockapi.api.island.NamespacedValueView;
import org.jetbrains.annotations.NotNull;

public final class RuntimeNamespacedValueView implements NamespacedValueView {

    private final Map<NamespacedKey, Object> values;

    public RuntimeNamespacedValueView() {
        this.values = new ConcurrentHashMap<>();
    }

    public Map<NamespacedKey, Object> backing() {
        return this.values;
    }

    @Override
    public @NotNull Set<NamespacedKey> keys() {
        return Set.copyOf(this.values.keySet());
    }

    @Override
    public boolean has(final @NotNull NamespacedKey key) {
        return this.values.containsKey(key);
    }

    @Override
    public @NotNull Optional<String> getString(final @NotNull NamespacedKey key) {
        final Object value = this.values.get(key);
        return value instanceof String stringValue ? Optional.of(stringValue) : Optional.empty();
    }

    @Override
    public @NotNull OptionalInt getInt(final @NotNull NamespacedKey key) {
        final Object value = this.values.get(key);
        return value instanceof Integer integerValue ? OptionalInt.of(integerValue) : OptionalInt.empty();
    }

    @Override
    public @NotNull OptionalLong getLong(final @NotNull NamespacedKey key) {
        final Object value = this.values.get(key);
        return value instanceof Long longValue ? OptionalLong.of(longValue) : OptionalLong.empty();
    }

    @Override
    public @NotNull OptionalDouble getDouble(final @NotNull NamespacedKey key) {
        final Object value = this.values.get(key);
        return value instanceof Double doubleValue ? OptionalDouble.of(doubleValue) : OptionalDouble.empty();
    }

    @Override
    public @NotNull Optional<Boolean> getBoolean(final @NotNull NamespacedKey key) {
        final Object value = this.values.get(key);
        return value instanceof Boolean booleanValue ? Optional.of(booleanValue) : Optional.empty();
    }
}
