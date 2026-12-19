package net.minecraft.client.model.monster.zombie;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;

@Environment(EnvType.CLIENT)
public class BabyFrostbiteModel extends BabyZombieModel<ZombieRenderState> {
	public BabyFrostbiteModel(final ModelPart root) {
		super(root);
	}
}
