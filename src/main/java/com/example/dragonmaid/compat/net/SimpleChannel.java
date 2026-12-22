package com.example.dragonmaid.compat.net;

import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class SimpleChannel {
    private static final Map<Integer, Entry> ENTRIES = new HashMap<>();
    private static final Map<Class<?>, Integer> IDS = new HashMap<>();
    private static boolean payloadRegistered;

    public <T> void registerMessage(int id, Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<T, Supplier<NetworkEvent.Context>> handler, Optional<NetworkDirection> direction) {
        registerMessage(id, type, encoder, decoder, handler);
    }

    @SuppressWarnings("unchecked")
    public <T> void registerMessage(int id, Class<T> type, BiConsumer<T, FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<T, Supplier<NetworkEvent.Context>> handler) {
        ENTRIES.put(id, new Entry(id, (BiConsumer<Object, FriendlyByteBuf>) encoder,
                (Function<FriendlyByteBuf, Object>) decoder,
                (BiConsumer<Object, Supplier<NetworkEvent.Context>>) handler));
        IDS.put(type, id);
    }

    public void send(PacketDistributor.Target target, Object message) {
        CompatPayload payload = encode(message);
        if (payload == null) { return; }
        Entity tracked = target.trackedEntity();
        if (tracked != null) {
            Set<ServerPlayer> receivers = new HashSet<>(PlayerLookup.tracking(tracked));
            if (target.trackSelf() && tracked instanceof ServerPlayer self) {
                receivers.add(self);
            }
            for (ServerPlayer player : receivers) {
                ServerPlayNetworking.send(player, payload);
            }
        }
        for (ServerPlayer player : target.players()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public void sendToServer(Object message) {
        CompatPayload payload = encode(message);
        if (payload != null) { ClientPlayNetworking.send(payload); }
    }

    private CompatPayload encode(Object message) {
        Integer id = IDS.get(message.getClass());
        if (id == null) { return null; }
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ENTRIES.get(id).encoder.accept(message, buf);
        byte[] data = new byte[buf.readableBytes()];
        buf.readBytes(data);
        return new CompatPayload(id, data);
    }

    /** Registers the adapter payload on both directions and installs both receivers. */
    public static void init() {
        if (payloadRegistered) { return; }
        payloadRegistered = true;
        PayloadTypeRegistry.playC2S().register(CompatPayload.TYPE, CompatPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CompatPayload.TYPE, CompatPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(CompatPayload.TYPE, (payload, context) ->
                context.server().execute(() -> handle(payload, context.player())));
        ClientPlayNetworking.registerGlobalReceiver(CompatPayload.TYPE, (payload, context) ->
                context.client().execute(() -> handle(payload, null)));
    }

    private static void handle(CompatPayload payload, ServerPlayer sender) {
        Entry entry = ENTRIES.get(payload.id());
        if (entry == null) { return; }
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(payload.data()));
        Object message = entry.decoder.apply(buf);
        NetworkEvent.Context shim = new NetworkEvent.Context(sender);
        entry.handler.accept(message, () -> shim);
    }

    private static final class Entry {
        final int id;
        final BiConsumer<Object, FriendlyByteBuf> encoder;
        final Function<FriendlyByteBuf, Object> decoder;
        final BiConsumer<Object, Supplier<NetworkEvent.Context>> handler;

        Entry(int id, BiConsumer<Object, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, Object> decoder,
                BiConsumer<Object, Supplier<NetworkEvent.Context>> handler) {
            this.id = id;
            this.encoder = encoder;
            this.decoder = decoder;
            this.handler = handler;
        }
    }
}
