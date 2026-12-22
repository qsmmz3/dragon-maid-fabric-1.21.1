package net.neoforged.bus.api;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** A tiny reflective event bus that stands in for NeoForge's bus. */
public final class EventBus implements IEventBus {
    private static final Logger LOGGER = LoggerFactory.getLogger("dragonmaid-compat-bus");
    public static final EventBus GAME = new EventBus("game");
    public static final EventBus MOD = new EventBus("mod");

    private final String name;
    private final Map<Class<?>, List<Listener>> listeners = new ConcurrentHashMap<>();
    private final Map<Class<?>, Boolean> registeredClasses = new ConcurrentHashMap<>();

    private EventBus(String name) {
        this.name = name;
    }

    @Override
    public <T> void addListener(Consumer<T> listener) {
        // Consumers do not expose their event type at runtime; mod init calls these directly instead.
    }

    @Override
    public void register(Object target) {
        if (target == null) {
            return;
        }
        Class<?> type = target instanceof Class<?> c ? c : target.getClass();
        if (registeredClasses.putIfAbsent(type, Boolean.TRUE) != null) {
            return;
        }
        for (Method method : allMethods(type)) {
            SubscribeEvent sub = method.getAnnotation(SubscribeEvent.class);
            if (sub == null || method.getParameterCount() != 1) {
                continue;
            }
            method.setAccessible(true);
            Class<?> eventType = method.getParameterTypes()[0];
            boolean isStatic = Modifier.isStatic(method.getModifiers());
            listeners.computeIfAbsent(eventType, k -> new ArrayList<>())
                    .add(new Listener(target, method, isStatic, sub.priority()));
        }
        for (List<Listener> list : listeners.values()) {
            list.sort(Comparator.comparingInt(l -> l.priority.ordinal()));
        }
    }

    public static void registerClass(Class<?> type) {
        GAME.register(type);
        MOD.register(type);
    }

    public boolean post(net.neoforged.bus.api.Event event) {
        for (Class<?> c = event.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            List<Listener> list = listeners.get(c);
            if (list == null) {
                continue;
            }
            for (Listener listener : new ArrayList<>(list)) {
                try {
                    listener.method.invoke(listener.isStatic() ? null : listener.target, event);
                } catch (Throwable t) {
                    Throwable cause = t.getCause() != null ? t.getCause() : t;
                    LOGGER.error("Event listener {} failed for {}", listener.method, event.getClass().getSimpleName(), cause);
                }
            }
        }
        return event.isCanceled();
    }

    private static List<Method> allMethods(Class<?> type) {
        List<Method> result = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.isBridge() || m.isSynthetic()) {
                    continue;
                }
                result.add(m);
            }
        }
        return result;
    }

    private record Listener(Object target, Method method, boolean isStatic, EventPriority priority) {
    }
}
