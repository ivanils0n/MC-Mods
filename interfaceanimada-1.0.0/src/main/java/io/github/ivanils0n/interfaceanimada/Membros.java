package io.github.ivanils0n.interfaceanimada;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Durante a cena: braços e pernas em duas metades (com cotovelo e joelho), com a pele, mangas/calças e as armaduras
 * (que dobram junto, com cor, acabamento e brilho de encantamento); e, na bigorna, um martelo no estilo Mjölnir.
 */
final class Membros extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final BlockDisplayContext CONTEXTO = BlockDisplayContext.create();
	private static final String[] NOMES = {"bd", "be", "pd", "pe"};
	/** Pele: [largo, fino][dentro, fora] com os 4 membros como filhos. */
	private final ModelPart[][] pele = new ModelPart[2][2];
	private final Articulada bracosArmadura, pernasArmadura, pernasCalca;
	private final EquipmentLayerRenderer equipamento;
	private final BlockModelResolver resolver;
	private final Block[] blocosMartelo = {Blocks.STRIPPED_DARK_OAK_LOG, Blocks.DARK_OAK_LOG, Blocks.IRON_BLOCK, Blocks.CHISELED_STONE_BRICKS, Blocks.NETHERITE_BLOCK, Blocks.SPRUCE_LOG};
	private final BlockModelRenderState[] martelo = new BlockModelRenderState[blocosMartelo.length];

	Membros(RenderLayerParent<AvatarRenderState, PlayerModel> pai, BlockModelResolver resolver, EquipmentLayerRenderer equipamento) {
		super(pai);
		this.resolver = resolver;
		this.equipamento = equipamento;
		for (int f = 0; f < 2; f++) {
			float wb = f == 1 ? 3 : 4, xd = f == 1 ? -2 : -3;
			for (int c = 0; c < 2; c++) {
				float def = c * 0.25F;
				MeshDefinition malha = new MeshDefinition();
				PartDefinition r = malha.getRoot();
				Metades.criar(r, "bd", 40, c == 0 ? 16 : 32, xd, wb, -2, def, false);
				Metades.criar(r, "be", c == 0 ? 32 : 48, 48, -1, wb, -2, def, false);
				Metades.criar(r, "pd", 0, c == 0 ? 16 : 32, -2, 4, 0, def, false);
				Metades.criar(r, "pe", c == 0 ? 16 : 0, 48, -2, 4, 0, def, false);
				pele[f][c] = LayerDefinition.create(malha, 64, 64).bakeRoot();
			}
		}
		bracosArmadura = new Articulada(armadura(1.0F, true), true);
		pernasArmadura = new Articulada(armadura(1.0F, false), false);
		pernasCalca = new Articulada(armadura(0.5F, false), false);
	}

	/** Braços ou pernas de armadura (textura 64x32, lado esquerdo espelhado, como o vanilla). */
	private static ModelPart armadura(float def, boolean bracos) {
		MeshDefinition malha = new MeshDefinition();
		PartDefinition r = malha.getRoot();
		if (bracos) {
			Metades.criar(r, "bd", 40, 16, -3, 4, -2, def, false);
			Metades.criar(r, "be", 40, 16, -1, 4, -2, def, true);
		} else {
			Metades.criar(r, "pd", 0, 16, -2, 4, 0, def, false);
			Metades.criar(r, "pe", 0, 16, -2, 4, 0, def, true);
		}
		return LayerDefinition.create(malha, 64, 32).bakeRoot();
	}

	/** Modelo de armadura com membros em metades; a pose vem do esqueleto quando o modelo é desenhado. */
	private static final class Articulada extends Model<AvatarRenderState> {
		private final boolean bracos;

		Articulada(ModelPart raiz, boolean bracos) {
			super(raiz, RenderTypes::armorCutoutNoCull);
			this.bracos = bracos;
		}

		@Override
		public void setupAnim(AvatarRenderState s) {
			super.setupAnim(s);
			boolean fino = s.skin.model() == PlayerModelType.SLIM;
			for (int i = bracos ? 0 : 2, fim = i + 2; i < fim; i++) Metades.posar(root().getChild(NOMES[i]), i, fino);
		}
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector coletor, int luz, AvatarRenderState s, float yRot, float xRot) {
		if (!Cena.corpoAtivo(s) || s.isInvisible || s.isSpectator) return;
		PlayerModel m = getParentModel();
		boolean fino = s.skin.model() == PlayerModelType.SLIM;
		RenderType tipo = RenderTypes.entityTranslucent(s.skin.body().texturePath());
		int sobre = LivingEntityRenderer.getOverlayCoords(s, 0);
		boolean[] mostraFora = {s.showRightSleeve, s.showLeftSleeve, s.showRightPants, s.showLeftPants};
		pose.pushPose();
		m.root().translateAndRotate(pose);
		for (int c = 0; c < 2; c++) {
			ModelPart raiz = pele[fino ? 1 : 0][c];
			for (int i = 0; i < 4; i++) {
				ModelPart membro = raiz.getChild(NOMES[i]);
				Metades.posar(membro, i, fino);
				if (c == 1 && !mostraFora[i]) continue;
				coletor.submitModelPart(membro, pose, tipo, luz, sobre, null, -1, null, s.outlineColor);
			}
		}
		pose.popPose();

		armadura(pose, coletor, luz, s, s.chestEquipment, EquipmentSlot.CHEST, bracosArmadura, EquipmentClientInfo.LayerType.HUMANOID);
		armadura(pose, coletor, luz, s, s.legsEquipment, EquipmentSlot.LEGS, pernasCalca, EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS);
		armadura(pose, coletor, luz, s, s.feetEquipment, EquipmentSlot.FEET, pernasArmadura, EquipmentClientInfo.LayerType.HUMANOID);

		if (Cena.martelo(s)) {
			pose.pushPose();
			m.root().translateAndRotate(pose);
			m.rightArm.translateAndRotate(pose);
			pose.translate(0, 4 / 16F, 0);
			pose.mulPose(Axis.XP.rotation(Corpo.dobra(Corpo.BD)));
			mjolnir(pose, coletor, luz, s, fino ? -0.03125F : -0.0625F);
			pose.popPose();
		}
	}

	/** Mesma escolha da camada de armadura vanilla (que, na cena, fica sem braços e pernas). */
	private void armadura(PoseStack pose, SubmitNodeCollector coletor, int luz, AvatarRenderState s, ItemStack item, EquipmentSlot slot,
		Articulada modelo, EquipmentClientInfo.LayerType camada) {
		Equippable eq = item.get(DataComponents.EQUIPPABLE);
		if (eq == null || eq.slot() != slot || eq.assetId().isEmpty()) return;
		pose.pushPose();
		getParentModel().root().translateAndRotate(pose);
		equipamento.renderLayers(camada, eq.assetId().get(), modelo, s, item, pose, coletor, luz, s.outlineColor);
		pose.popPose();
	}

	/**
	 * Martelo curto no antebraço (punho em y ~0,3, frente = -Z): cabo de madeira com tiras de couro, pomo de ferro
	 * com alça, cabeça de ferro com faixa entalhada e faces de netherite.
	 */
	private void mjolnir(PoseStack pose, SubmitNodeCollector coletor, int luz, AvatarRenderState s, float cx) {
		// resolvido a cada quadro: continua certo depois de trocar/recarregar os pacotes de recursos
		for (int i = 0; i < blocosMartelo.length; i++) {
			if (martelo[i] == null) martelo[i] = new BlockModelRenderState();
			resolver.update(martelo[i], blocosMartelo[i].defaultBlockState(), CONTEXTO);
		}
		caixa(pose, coletor, luz, s, 0, cx - 0.0375, 0.2625, -0.42, 0.075, 0.075, 0.52);   // cabo
		for (int i = 0; i < 3; i++) caixa(pose, coletor, luz, s, 1, cx - 0.045, 0.255, -0.40 + i * 0.1, 0.09, 0.09, 0.035); // tiras
		caixa(pose, coletor, luz, s, 2, cx - 0.055, 0.245, 0.10, 0.11, 0.11, 0.07);       // pomo
		caixa(pose, coletor, luz, s, 5, cx - 0.012, 0.355, 0.115, 0.024, 0.15, 0.022);    // alça
		caixa(pose, coletor, luz, s, 5, cx - 0.012, 0.355, 0.163, 0.024, 0.15, 0.022);
		caixa(pose, coletor, luz, s, 5, cx - 0.012, 0.49, 0.115, 0.024, 0.022, 0.07);
		caixa(pose, coletor, luz, s, 2, cx - 0.10, 0.10, -0.64, 0.20, 0.40, 0.24);        // cabeça
		caixa(pose, coletor, luz, s, 3, cx - 0.106, 0.255, -0.646, 0.212, 0.09, 0.252);   // faixa entalhada
		caixa(pose, coletor, luz, s, 4, cx - 0.112, 0.075, -0.652, 0.224, 0.045, 0.264);  // faces
		caixa(pose, coletor, luz, s, 4, cx - 0.112, 0.48, -0.652, 0.224, 0.045, 0.264);
	}

	private void caixa(PoseStack pose, SubmitNodeCollector coletor, int luz, AvatarRenderState s, int bloco,
		double x, double y, double z, double w, double h, double d) {
		pose.pushPose();
		pose.translate(x, y, z);
		pose.scale((float) w, (float) h, (float) d);
		martelo[bloco].submit(pose, coletor, luz, OverlayTexture.NO_OVERLAY, s.outlineColor);
		pose.popPose();
	}
}
