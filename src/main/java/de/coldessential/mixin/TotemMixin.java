package de.coldessential.mixin;

import de.coldessential.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class TotemMixin {
    @Inject(method = "onEntityStatus", at = @At("TAIL"), require = 0)
    private void cold$totem(EntityStatusS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (packet.getStatus() != 35 || client.world == null || !Config.data.enabled) return;
        var entity = packet.getEntity(client.world);
        if (entity instanceof net.minecraft.entity.player.PlayerEntity) {
            de.coldessential.SoundPlay.pop();
        }
    }
}
