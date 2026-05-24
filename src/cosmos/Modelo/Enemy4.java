package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Enemy4 {
    private Image imagem;
    private Image imgNormal, imgHitMed, imgHit;
    private int largura, altura, x, y;
    private boolean isVisible;
    private int hp;

    // IA de Movimentação
    private int limiteSuperior, limiteInferior;
    private int velocidadeY = 2;
    private static final int VELOCIDADE_CENARIO = 1; // Acompanha o "scroll" da tela

    // IA de Combate
    private ArrayList<TiroEnemy2> tiros;
    private long tempoUltimoTiro;

    public Enemy4(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        this.hp = 3;

        // Define o espaço vertical restrito (patrulha)
        this.limiteSuperior = y - 100;
        this.limiteInferior = y + 100;

        this.tiros = new ArrayList<TiroEnemy2>();
        this.tempoUltimoTiro = System.currentTimeMillis();

        load();
    }

    public void load() {
        ImageIcon refNormal = new ImageIcon("res\\enemy4.png");
        imgNormal = refNormal.getImage();

        ImageIcon refHitMed = new ImageIcon("res\\enemy4Hitmed.png");
        imgHitMed = refHitMed.getImage();

        ImageIcon refHit = new ImageIcon("res\\enemy4Hit.png");
        imgHit = refHit.getImage();

        this.imagem = imgNormal;
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    public void update() {
        if (this.isVisible) {
            // 1. ANCORAGEM NO CENÁRIO: Desloca para a esquerda na velocidade do fundo
            this.x -= VELOCIDADE_CENARIO;

            // Se o cenário avança e ele sai da tela pela esquerda, limpamos da RAM
            if (this.x + this.largura < 0) {
                this.isVisible = false;
            }

            // 2. OSCILAÇÃO VERTICAL ESTREITA (Sobe e Desce)
            this.y += velocidadeY;
            if (this.y <= limiteSuperior || this.y >= limiteInferior) {
                velocidadeY *= -1;
            }

            // 3. GATILHO DE TEMPO (1 disparo por segundo)
            long tempoAtual = System.currentTimeMillis();
            if (tempoAtual - tempoUltimoTiro >= 1000) {
                this.tiros.add(new TiroEnemy2(x, y + (altura / 2)));
                this.tempoUltimoTiro = tempoAtual;
            }
        }

        // FÍSICA INDEPENDENTE DOS TIROS (Continuam existindo mesmo se a nave for destruída)
        for (int i = tiros.size() - 1; i >= 0; i--) {
            TiroEnemy2 t = tiros.get(i);
            if (t.isVisible()) t.update();
            else tiros.remove(i);
        }
    }

    public void sofrerDano(int dano) {
        this.hp -= dano;
        if (this.hp == 2) {
            this.imagem = imgHitMed;
        } else if (this.hp == 1) {
            this.imagem = imgHit;
        } else if (this.hp <= 0) {
            this.isVisible = false;
        }
    }

    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { this.isVisible = visible; }
    public Image getImagem() { return imagem; }
    public ArrayList<TiroEnemy2> getTiros() { return tiros; }
}