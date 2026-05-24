package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Chefao {

    private Image imagem;
    private Image imgNormal;
    private Image imgHit;

    private int x, y;
    private int largura, altura;
    private boolean isVisible;

    private int hitsRecebidos;
    private static final int HITS_MAXIMOS = 100;

    private int direcaoY = 1;
    private int contadorMovimento = 0;

    // Quanto maior, mais lento o movimento vertical
    private static final int DELAY_MOVIMENTO_Y = 5;

    private static final int LARGURA_TELA_PADRAO = 1024;

    // Quanto maior, mais o chefão vai para a direita
    // Pode aumentar para 100, 120, 140 se quiser ainda mais no canto
    private static final int DESLOCAMENTO_DIREITA = 120;

    // Quanto maior, mais ele sobe e desce
    private static final int EXTRA_VERTICAL = 50;

    private ArrayList<TiroChefao> tiros;
    private long tempoUltimoTiro;

    private long tempoHitVisual;
    private boolean mostrandoHit;

    public Chefao(int x, int y) {
        this.isVisible = true;
        this.hitsRecebidos = 0;
        this.tiros = new ArrayList<TiroChefao>();
        this.tempoUltimoTiro = System.currentTimeMillis();

        load();

        this.x = calcularPosicaoX(LARGURA_TELA_PADRAO);
        this.y = -EXTRA_VERTICAL;
    }

    public void load() {
        ImageIcon refNormal = new ImageIcon("res\\Chefao.gif");
        imgNormal = refNormal.getImage();

        ImageIcon refHit = new ImageIcon("res\\ChefaoHit.png");
        imgHit = refHit.getImage();

        imagem = imgNormal;

        largura = refNormal.getIconWidth();
        altura = refNormal.getIconHeight();

        if (largura <= 0) largura = 200;
        if (altura <= 0) altura = 200;
    }

    private int calcularPosicaoX(int larguraTela) {
        if (larguraTela <= 0) {
            larguraTela = LARGURA_TELA_PADRAO;
        }

        return larguraTela - largura + DESLOCAMENTO_DIREITA;
    }

    public void update(int larguraTela, int alturaTela) {
        if (alturaTela <= 0) {
            alturaTela = 728;
        }

        // Mantém o chefão ancorado no canto direito
        this.x = calcularPosicaoX(larguraTela);

        if (isVisible) {
            contadorMovimento++;

            if (contadorMovimento >= DELAY_MOVIMENTO_Y) {
                y += direcaoY;
                contadorMovimento = 0;
            }

            int limiteSuperior = -EXTRA_VERTICAL;
            int limiteInferior = alturaTela - altura + EXTRA_VERTICAL;

            if (limiteInferior < limiteSuperior) {
                limiteInferior = limiteSuperior;
            }

            if (y <= limiteSuperior) {
                y = limiteSuperior;
                direcaoY = 1;
            }

            if (y >= limiteInferior) {
                y = limiteInferior;
                direcaoY = -1;
            }

            long tempoAtual = System.currentTimeMillis();

            if (tempoAtual - tempoUltimoTiro >= 1500) {
                tiros.add(new TiroChefao(x - 20, y + altura / 2));
                tempoUltimoTiro = tempoAtual;
            }

            if (mostrandoHit && tempoAtual - tempoHitVisual >= 120) {
                imagem = imgNormal;
                mostrandoHit = false;
            }
        }

        for (int i = tiros.size() - 1; i >= 0; i--) {
            TiroChefao tiro = tiros.get(i);

            if (tiro.isVisible()) {
                tiro.update();
            } else {
                tiros.remove(i);
            }
        }
    }

    public void update(int alturaTela) {
        update(LARGURA_TELA_PADRAO, alturaTela);
    }

    public void update() {
        update(LARGURA_TELA_PADRAO, 728);
    }

    public void sofrerDano(int dano) {
        if (!isVisible) return;

        hitsRecebidos += dano;

        imagem = imgHit;
        mostrandoHit = true;
        tempoHitVisual = System.currentTimeMillis();

        if (hitsRecebidos >= HITS_MAXIMOS) {
            hitsRecebidos = HITS_MAXIMOS;
            isVisible = false;
        }
    }

    public int getIndiceBarraVida() {
        return Math.min(hitsRecebidos / 20, 5);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, largura, altura);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getLargura() { return largura; }
    public int getAltura() { return altura; }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        this.isVisible = visible;
    }

    public Image getImagem() {
        return imagem;
    }

    public int getHitsRecebidos() {
        return hitsRecebidos;
    }

    public ArrayList<TiroChefao> getTiros() {
        return tiros;
    }
}