package com.example.dragonmaid.fabric;

import com.example.dragonmaid.combat.HumanoidRiderInput;
import com.example.dragonmaid.data.DragonForms;
import com.example.dragonmaid.network.DragonNetwork;
import com.example.dragonmaid.network.HumanoidRiderInputMessage;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;

/** Samples vanilla keybindings while a player rides a humanoid dragon and sends the flags to the server. */
public final class HumanoidRiderInputClient {
    private static DragonBaseEntity lastVehicle;
    private static int lastFlags;

    private HumanoidRiderInputClient() {
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.options == null || mc.screen != null) {
            return;
        }
        if (!(mc.player.getVehicle() instanceof DragonBaseEntity dragon) || !DragonForms.isHumanoid(dragon)) {
            lastVehicle = null;
            lastFlags = 0;
            return;
        }
        int flags = 0;
        if (mc.options.keyAttack.isDown()) {
            flags |= HumanoidRiderInput.ATTACK;
        }
        if (mc.options.keyUse.isDown()) {
            flags |= HumanoidRiderInput.USE;
        }
        if (mc.options.keyShift.isDown()) {
            flags |= HumanoidRiderInput.SHIFT;
        }
        if (InputConstants.isKeyDown(mc.getWindow().getWindow(), 88)) {
            flags |= HumanoidRiderInput.DESCEND;
        }
        if (dragon != lastVehicle || flags != lastFlags) {
            lastVehicle = dragon;
            lastFlags = flags;
            DragonNetwork.CHANNEL.sendToServer(new HumanoidRiderInputMessage(flags));
        }
    }
}
