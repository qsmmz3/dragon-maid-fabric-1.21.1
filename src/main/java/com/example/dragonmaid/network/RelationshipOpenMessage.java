package com.example.dragonmaid.network;

import com.example.dragonmaid.compat.net.NetworkEvent.Context;
import com.example.dragonmaid.compat.net.NetworkDirection;
import com.example.dragonmaid.data.DragonForms;
import com.example.dragonmaid.mixin.DragonMenuAccessor;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.screen.handler.DragonScreenHandler;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/** 从 IAF 龙详情界面请求打开关系页。 */
public record RelationshipOpenMessage(int menuId, int entityId, UUID uuid) {
    public static void register() {
        DragonNetwork.CHANNEL.registerMessage(
            22,
            RelationshipOpenMessage.class,
            RelationshipOpenMessage::encode,
            RelationshipOpenMessage::decode,
            RelationshipOpenMessage::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
    }

    static void encode(RelationshipOpenMessage message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.menuId);
        buffer.writeVarInt(message.entityId);
        buffer.writeUUID(message.uuid);
    }

    static RelationshipOpenMessage decode(FriendlyByteBuf buffer) {
        return new RelationshipOpenMessage(buffer.readVarInt(), buffer.readVarInt(), buffer.readUUID());
    }

    static void handle(RelationshipOpenMessage message, Supplier<Context> supplier) {
        Context context = supplier.get();
        context.enqueueWork(() -> message.applyFor(context.getSender()));
        context.setPacketHandled(true);
    }

    public boolean applyFor(ServerPlayer player) {
        if (player != null && player.containerMenu.containerId == this.menuId && player.containerMenu instanceof DragonScreenHandler handler) {
            DragonBaseEntity dragon = ((DragonMenuAccessor)handler).dragonmaid$getDragon();
            return dragon != null
                && DragonForms.canManage(dragon, player)
                && dragon.getId() == this.entityId
                && dragon.getUUID().equals(this.uuid)
                && player.containerMenu.stillValid(player)
                && AccessoryMenuAction.openRelationship(player, dragon);
        }
        return false;
    }
}
