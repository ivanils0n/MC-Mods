package io.github.ivanils0n.interfaceanimada.mixin;

import io.github.ivanils0n.interfaceanimada.Cena;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
abstract class GameModeMixin {
	// Botões da tela (ex.: encantar) fazem o personagem reagir.
	@Inject(method = "handleInventoryButtonClick", at = @At("HEAD"))
	private void interfaceanimada$botao(int containerId, int buttonId, CallbackInfo ci) {
		Cena.botao();
	}
}
