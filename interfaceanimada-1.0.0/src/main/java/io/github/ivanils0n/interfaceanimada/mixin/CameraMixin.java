package io.github.ivanils0n.interfaceanimada.mixin;

import io.github.ivanils0n.interfaceanimada.Cena;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
abstract class CameraMixin {
	@Shadow private boolean detached;
	@Shadow private float xRot;
	@Shadow private float yRot;

	@Shadow public abstract Vec3 position();
	@Shadow protected abstract void setPosition(double x, double y, double z);
	@Shadow protected abstract void setRotation(float yRot, float xRot);

	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void interfaceanimada$cena(float partialTicks, CallbackInfo ci) {
		float[] c = Cena.camera(position(), yRot, xRot);
		if (c == null) return;
		setPosition(c[0], c[1], c[2]);
		setRotation(c[3], c[4]);
		detached = true; // desenha o próprio jogador
	}

	@Shadow public abstract float getFov();
	@Shadow public abstract org.joml.Vector3fc forwardVector();
	@Shadow public abstract org.joml.Vector3fc upVector();
	@Shadow public abstract org.joml.Vector3fc leftVector();

	// Guarda a câmera do quadro para o painel 3D (desenho e mouse).
	@Inject(method = "update", at = @At("TAIL"))
	private void interfaceanimada$guardar(net.minecraft.client.DeltaTracker deltaTracker, CallbackInfo ci) {
		io.github.ivanils0n.interfaceanimada.Painel.camera(forwardVector(), upVector(), leftVector(), getFov());
	}

	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void interfaceanimada$zoom(float partialTicks, CallbackInfoReturnable<Float> cir) {
		cir.setReturnValue(Cena.fov(cir.getReturnValueF()));
	}
}
