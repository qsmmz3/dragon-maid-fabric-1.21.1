package com.example.dragonmaid.network;

import com.example.dragonmaid.combat.HumanoidRiderInput;
import com.example.dragonmaid.compat.net.NetworkEvent.Context;
import com.example.dragonmaid.data.DragonForms;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;

/** Client -> server mounted input flags. */
public record HumanoidRiderInputMessage(int flags) {
    public static void encode(HumanoidRiderInputMessage message, FriendlyByteBuf out) {
        out.writeVarInt(message.flags);
    }

    public static HumanoidRiderInputMessage decode(FriendlyByteBuf in) {
        return new HumanoidRiderInputMessage(in.readVarInt());
    }

    public static void handle(HumanoidRiderInputMessage message, Supplier<Context> supplier) {
        Context context = supplier.get();
        context.enqueueWork(() -> {
            if (context.getSender() != null
                && context.getSender().getVehicle() instanceof DragonBaseEntity dragon
                && DragonForms.isHumanoid(dragon)) {
                HumanoidRiderInput.set(dragon, message.flags);
            }
        });
        context.setPacketHandled(true);
    }
}
