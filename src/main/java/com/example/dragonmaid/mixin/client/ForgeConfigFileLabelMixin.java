package com.example.dragonmaid.mixin.client;

import com.example.dragonmaid.config.GlobalBalanceConfig;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.config.ModConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.2: 给「全局平衡」两个 COMMON 配置文件起可翻译的名字/作用域（世界级配置）。
 */
@Pseudo
@Mixin(targets = {"fuzs.forgeconfigscreens.client.gui.components.ConfigSelectionList$ConfigListEntry"})
public abstract class ForgeConfigFileLabelMixin {
    @Shadow()
    @Final
    private ModConfig config;
    @Shadow()
    @Final
    @Mutable
    private Component nameComponent;
    @Shadow()
    @Final
    @Mutable
    private Component typeComponent;

    @Inject(method = {"<init>"}, at = {@At("RETURN")})
    private void dragonmaid$translatedFile(CallbackInfo ci) {
        if (this.config.getSpec() == GlobalBalanceConfig.GAMEPLAY || this.config.getSpec() == GlobalBalanceConfig.RECALL) {
            this.nameComponent = Component.translatable(
                this.config.getSpec() == GlobalBalanceConfig.GAMEPLAY
                    ? "config.dragonmaid.file.gameplay"
                    : "config.dragonmaid.file.recall"
            );
            this.typeComponent = Component.translatable("config.dragonmaid.scope.global");
        }
    }
}
