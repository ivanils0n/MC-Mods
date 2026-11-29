package io.github.ivanils0n.interfaceanimada.mixin;

import io.github.ivanils0n.interfaceanimada.Cena;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O boneco dentro da tela de inventário não recebe a pose. */
@Mixin(InventoryScreen.class)
abstract class InventoryScreenMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("HEAD"))
	private static void interfaceanimada$inicio(LivingEntity entity, CallbackInfoReturnable<EntityRenderState> cir) {
		Cena.preview = true;
	}

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
	private static void interfaceanimada$fim(LivingEntity entity, CallbackInfoReturnable<EntityRenderState> cir) {
		Cena.preview = false;
	}
}
