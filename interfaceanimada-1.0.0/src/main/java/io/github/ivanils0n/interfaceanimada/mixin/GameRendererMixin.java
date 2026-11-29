package io.github.ivanils0n.interfaceanimada.mixin;

import io.github.ivanils0n.interfaceanimada.Cena;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	// Sem a mão de primeira pessoa enquanto a câmera está na frente do jogador.
	@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
	private void interfaceanimada$semMao(CallbackInfo ci) {
		if (Cena.ativo() && Cena.cameraMovida()) ci.cancel();
	}
}
