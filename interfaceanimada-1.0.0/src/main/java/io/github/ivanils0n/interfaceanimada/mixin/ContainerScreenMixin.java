package io.github.ivanils0n.interfaceanimada.mixin;

import io.github.ivanils0n.interfaceanimada.Cena;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
abstract class ContainerScreenMixin {
	// Começa a cena; a tela vai para o painel 3D (GuiRendererMixin).
	@Inject(method = "init", at = @At("TAIL"))
	private void interfaceanimada$lado(CallbackInfo ci) {
		Screen s = (Screen) (Object) this;
		Cena.abriu(s);
	}

	@Inject(method = "slotClicked", at = @At("HEAD"))
	private void interfaceanimada$clique(Slot slot, int slotId, int buttonNum, ContainerInput input, CallbackInfo ci) {
		Cena.clicou(slot);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void interfaceanimada$pular(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (Cena.tecla((Screen) (Object) this, event)) cir.setReturnValue(true);
	}
}
