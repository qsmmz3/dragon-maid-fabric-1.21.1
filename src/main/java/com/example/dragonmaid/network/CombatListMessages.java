package com.example.dragonmaid.network;

import com.example.dragonmaid.combat.CombatLists;
import com.example.dragonmaid.combat.HumanoidTargetGoal;
import com.example.dragonmaid.compat.DistExecutor;
import com.example.dragonmaid.compat.net.NetworkEvent.Context;
import com.example.dragonmaid.compat.net.PacketDistributor;
import com.example.dragonmaid.data.DragonForms;
import com.example.dragonmaid.menu.AccessoryMenu;
import com.example.dragonmaid.menu.KnowledgeMenu;
import com.example.dragonmaid.menu.RelationshipMenu;
import com.example.dragonmaid.mixin.DragonMenuAccessor;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.screen.handler.DragonScreenHandler;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.api.distmarker.Dist;

public final class CombatListMessages {
    private CombatListMessages() {
    }

    public static void register() {
        DragonNetwork.CHANNEL.registerMessage(
            20,
            Edit.class,
            Edit::encode,
            Edit::decode,
            Edit::handle,
            Optional.of(com.example.dragonmaid.compat.net.NetworkDirection.PLAY_TO_SERVER)
        );
        DragonNetwork.CHANNEL.registerMessage(
            21,
            View.class,
            View::encode,
            View::decode,
            View::handle,
            Optional.of(com.example.dragonmaid.compat.net.NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public enum Action {
        READ,
        RESTRICT,
        UNRESTRICT,
        SET;
    }

    public record Edit(int menuId, UUID uuid, Action action, ResourceLocation id, CombatLists.Rule rule) {
        static void encode(Edit message, FriendlyByteBuf buf) {
            buf.writeVarInt(message.menuId).writeUUID(message.uuid).writeEnum(message.action);
            if (message.action == Action.SET) {
                buf.writeResourceLocation(message.id).writeEnum(message.rule);
            }
        }

        static Edit decode(FriendlyByteBuf buf) {
            int menu = buf.readVarInt();
            UUID uuid = buf.readUUID();
            Action action = buf.readEnum(Action.class);
            return action == Action.SET
                ? new Edit(menu, uuid, action, buf.readResourceLocation(), buf.readEnum(CombatLists.Rule.class))
                : new Edit(menu, uuid, action, null, null);
        }

        public CombatLists applyFor(ServerPlayer player) {
            if (player != null && player.containerMenu.containerId == this.menuId) {
                AbstractContainerMenu menu = player.containerMenu;
                DragonBaseEntity dragon;
                if (menu instanceof DragonScreenHandler handler) {
                    dragon = ((DragonMenuAccessor)handler).dragonmaid$getDragon();
                } else if (menu instanceof KnowledgeMenu knowledge) {
                    dragon = knowledge.dragon();
                } else if (menu instanceof AccessoryMenu equipment) {
                    dragon = equipment.dragon();
                } else if (menu instanceof RelationshipMenu relationship) {
                    dragon = relationship.dragon();
                } else {
                    return null;
                }

                if (dragon == null) {
                    return null;
                }

                if (DragonForms.canManage(dragon, player) && dragon.getUUID().equals(this.uuid) && menu.stillValid(player)) {
                    CombatLists lists = CombatLists.of(dragon);
                    switch (this.action) {
                        case READ:
                            return lists;
                        case RESTRICT:
                        case UNRESTRICT:
                            lists.exclusive(this.action == Action.RESTRICT);
                            break;
                        case SET:
                            if (this.rule != CombatLists.Rule.DEFAULT
                                && (this.id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(this.id)
                                    || !CombatLists.selectable(BuiltInRegistries.ENTITY_TYPE.getOptional(this.id).orElse(null)))) {
                                return null;
                            }

                            lists.set(this.id, this.rule);
                    }

                    LivingEntity target = dragon.getTarget();
                    if (target != null && !HumanoidTargetGoal.isEnemy(dragon, target)) {
                        dragon.setTarget(null);
                        dragon.getNavigation().stop();
                        dragon.setBreathingFire(false);
                    }

                    return lists;
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }

        static void handle(Edit message, Supplier<Context> supplier) {
            Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    CombatLists lists = message.applyFor(player);
                    if (lists == null || message.action == Action.READ) {
                        CompoundTag data = new CompoundTag();
                        if (lists != null) {
                            lists.save(data);
                        }

                        DragonNetwork.CHANNEL.send(
                            PacketDistributor.PLAYER.with(() -> player), new View(message.menuId, message.uuid, lists != null, data)
                        );
                    }
                }
            });
            context.setPacketHandled(true);
        }
    }

    public record View(int menuId, UUID uuid, boolean valid, CompoundTag data) {
        static void encode(View message, FriendlyByteBuf buf) {
            buf.writeVarInt(message.menuId).writeUUID(message.uuid).writeBoolean(message.valid);
            buf.writeNbt(message.data);
        }

        static View decode(FriendlyByteBuf buf) {
            return new View(buf.readVarInt(), buf.readUUID(), buf.readBoolean(), buf.readNbt());
        }

        static void handle(View message, Supplier<Context> supplier) {
            Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.accept(message)));
            context.setPacketHandled(true);
        }

        private static final class Client {
            static void accept(View message) {
                try {
                    Class<?> screen = Class.forName("com.example.dragonmaid.client.CombatSettingsScreen");
                    screen.getMethod("receive", View.class).invoke(null, message);
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
