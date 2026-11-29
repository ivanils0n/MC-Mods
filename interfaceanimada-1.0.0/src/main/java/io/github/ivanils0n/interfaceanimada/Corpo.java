package io.github.ivanils0n.interfaceanimada;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.player.PlayerModelType;
import org.joml.Matrix3f;
import org.joml.Vector3f;

import java.util.Arrays;

/**
 * Esqueleto da cena: tronco (inclinar, girar, de lado), ombros, cotovelos, quadris, joelhos, quanto o corpo desce e
 * ajustes da cabeça. Cada junta segue o alvo com uma mola amortecida, o que deixa as transições suaves e com peso.
 * O modelo vanilla não tem cotovelo nem joelho: braços e pernas são desenhados em duas metades por {@link Membros}.
 */
final class Corpo {
	// O = ombro, C = cotovelo, Q = quadril, J = joelho; D = direito, E = esquerdo. Ângulos em radianos, DESCE em blocos.
	static final int INCL = 0, GIRO = 1, LADO = 2,
		OD_X = 3, OD_Y = 4, OD_Z = 5, CD = 6, OE_X = 7, OE_Y = 8, OE_Z = 9, CE = 10,
		QD_X = 11, QD_Y = 12, QD_Z = 13, JD = 14, QE_X = 15, QE_Y = 16, QE_Z = 17, JE = 18,
		DESCE = 19, CAB_X = 20, CAB_Z = 21, CAB_Y = 22, N = 23;

	static final float[] atual = new float[N];
	/** Ritmo de cada junta: o tronco é mais pesado e cotovelos/joelhos chegam um pouco depois dos ombros/quadris. */
	private static final float[] RITMO = new float[N];

	static {
		java.util.Arrays.fill(RITMO, 1);
		for (int i : new int[] {INCL, GIRO, LADO, DESCE}) RITMO[i] = 1.35F;
		for (int i : new int[] {CD, CE, JD, JE}) RITMO[i] = 1.2F;
		for (int i : new int[] {CAB_X, CAB_Y, CAB_Z}) RITMO[i] = 1.5F;
	}
	private static final float[] vel = new float[N];

	private Corpo() {}

	static void zerar() {
		Arrays.fill(atual, 0);
		Arrays.fill(vel, 0);
	}

	/** Mola criticamente amortecida (estável com qualquer dt). Tempo menor = mais rápido. */
	static void seguir(float[] alvo, float dt, float tempo) {
		if (dt <= 0) return;
		for (int i = 0; i < N; i++) {
			float w = 2 / (tempo * RITMO[i]), x = w * dt, k = 1 / (1 + x + 0.48F * x * x + 0.235F * x * x * x);
			float dif = atual[i] - alvo[i], tmp = (vel[i] + w * dif) * dt;
			vel[i] = (vel[i] - w * tmp) * k;
			atual[i] = alvo[i] + (dif + tmp) * k;
		}
	}

	/**
	 * Aplica no modelo depois da animação vanilla: tronco gira em volta da cintura (pescoço, cabeça e ombros acompanham)
	 * e braços/pernas vanilla ficam escondidos, mas com a posição do ombro/quadril, para armaduras seguirem por perto.
	 */
	/** Membros: 0 braço direito, 1 braço esquerdo, 2 perna direita, 3 perna esquerda. */
	static final int BD = 0, BE = 1, PD = 2, PE = 3;

	private static final Matrix3f tronco = new Matrix3f();
	private static final Vector3f pescoco = new Vector3f(), tmp = new Vector3f();

	/** Tronco gira em volta da cintura: devolve (em pescoco) onde fica o pescoço, base da cabeça e dos ombros. */
	private static void calcularTronco() {
		tronco.rotationZYX(atual[LADO], atual[GIRO], atual[INCL]);
		tronco.transform(pescoco.set(0, -12, 0)).add(0, 12, 0);
	}

	/** Pivô e giro do ombro/quadril do membro (o braço acompanha o tronco). */
	static void pose(int membro, boolean fino, ModelPart p) {
		calcularTronco();
		switch (membro) {
			case BD, BE -> {
				boolean d = membro == BD;
				tronco.transform(tmp.set(d ? -5 : 5, fino ? 2.5F : 2, 0)).add(pescoco);
				p.x = tmp.x;
				p.y = tmp.y;
				p.z = tmp.z;
				p.xRot = atual[INCL] + atual[d ? OD_X : OE_X];
				p.yRot = atual[GIRO] + atual[d ? OD_Y : OE_Y];
				p.zRot = atual[LADO] + atual[d ? OD_Z : OE_Z];
			}
			default -> {
				boolean d = membro == PD;
				p.x = d ? -1.9F : 1.9F;
				p.y = 12;
				p.z = 0;
				p.xRot = atual[d ? QD_X : QE_X];
				p.yRot = atual[d ? QD_Y : QE_Y];
				p.zRot = atual[d ? QD_Z : QE_Z];
			}
		}
	}

	/** Dobra do cotovelo (antebraço para a frente) ou do joelho (canela para trás). */
	static float dobra(int membro) {
		return switch (membro) {
			case BD -> -atual[CD];
			case BE -> -atual[CE];
			case PD -> atual[JD];
			default -> atual[JE];
		};
	}

	/**
	 * Aplica em qualquer modelo humanoide do jogador (o do corpo e os das armaduras) depois da animação vanilla: tronco,
	 * pescoço e cabeça seguem a cintura; braços e pernas vanilla ficam escondidos (desenhados em metades à parte), mas
	 * na pose do ombro/quadril.
	 */
	static void aplicar(HumanoidModel<?> m, AvatarRenderState s) {
		calcularTronco();
		m.body.x = pescoco.x;
		m.body.y = pescoco.y;
		m.body.z = pescoco.z;
		m.body.xRot = atual[INCL];
		m.body.yRot = atual[GIRO];
		m.body.zRot = atual[LADO];
		m.head.x = pescoco.x;
		m.head.y = pescoco.y;
		m.head.z = pescoco.z;
		m.head.xRot += atual[CAB_X];
		m.head.yRot += atual[CAB_Y];
		m.head.zRot += atual[CAB_Z];
		boolean fino = s.skin.model() == PlayerModelType.SLIM;
		pose(BD, fino, m.rightArm);
		pose(BE, fino, m.leftArm);
		pose(PD, fino, m.rightLeg);
		pose(PE, fino, m.leftLeg);
		m.rightArm.visible = m.leftArm.visible = m.rightLeg.visible = m.leftLeg.visible = false;
	}
}
