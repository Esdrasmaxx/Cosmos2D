package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Enemy4 {

    // --- ATRIBUTOS ---
    private Image imagem, imgNormal, imgHitMed, imgHit;
    private int largura, altura, x, y;
    private boolean isVisible;
    private int hp;

    private int limiteSuperior, limiteInferior;
    private int velocidadeY = 2;
    private static final int VELOCIDADE_CENARIO = 1;

    private ArrayList<TiroEnemy2> tiros;
    private long tempoUltimoTiro;

    // --- SETUP ---
    public Enemy4(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        this.hp = 3;

        this.limiteSuperior = y - 100;
        this.limiteInferior = y + 100;
        this.tiros = new ArrayList<>();
        this.tempoUltimoTiro = System.currentTimeMillis();

        load();
    }

    public void load() {
        imgNormal = new ImageIcon("res\\enemy4.png").getImage();
        imgHitMed = new ImageIcon("res\\enemy4Hitmed.png").getImage();
        imgHit = new ImageIcon("res\\enemy4Hit.png").getImage();

        this.imagem = imgNormal;
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    // --- LÓGICA ---
    // Movimento de patrulha vertical e deslocamento atrelado ao parallax do cenário.
    public void update() {
        if (this.isVisible) {
            this.x -= VELOCIDADE_CENARIO;
            if (this.x + this.largura < 0) this.isVisible = false;

            this.y += velocidadeY;
            if (this.y <= limiteSuperior || this.y >= limiteInferior) velocidadeY *= -1;

            long tempoAtual = System.currentTimeMillis();
            if (tempoAtual - tempoUltimoTiro >= 1000) {
                this.tiros.add(new TiroEnemy2(x, y + (altura / 2)));
                this.tempoUltimoTiro = tempoAtual;
            }
        }

        for (int i = tiros.size() - 1; i >= 0; i--) {
            TiroEnemy2 t = tiros.get(i);
            if (t.isVisible()) t.update();
            else tiros.remove(i);
        }
    }

    public void sofrerDano(int dano) {
        this.hp -= dano;
        if (this.hp == 2) this.imagem = imgHitMed;
        else if (this.hp == 1) this.imagem = imgHit;
        else if (this.hp <= 0) this.isVisible = false;
    }

    // --- ENCAPSULAMENTO ---
    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { this.isVisible = visible; }
    public Image getImagem() { return imagem; }
    public ArrayList<TiroEnemy2> getTiros() { return tiros; }
}