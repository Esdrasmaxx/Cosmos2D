package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Enemy3 {

    // --- ATRIBUTOS ---
    private Image imagem, imgNormal, imgHitMed, imgHit;
    private int x, y, largura, altura;
    private boolean isVisible;
    private int hp;

    // Configurações Matemáticas da IA de Perseguição
    private static final int VELOCIDADE_CRUZEIRO = 1;
    private static final int VELOCIDADE_KAMIKAZE = 4;
    private static final int RAIO_DE_VISAO = 500;

    // --- SETUP ---
    public Enemy3(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        this.hp = 3;
        load();
    }

    public void load() {
        imgNormal = new ImageIcon("res\\enemy3.png").getImage();
        imgHitMed = new ImageIcon("res\\enemy3Hitmed.png").getImage();
        imgHit = new ImageIcon("res\\enemy3Hit.png").getImage();

        this.imagem = imgNormal;
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    // --- LÓGICA ---
    // Aplica o Teorema de Pitágoras para perseguir as coordenadas da nave jogadora.
    public void update(int playerX, int playerY) {
        int distanciaX = Math.abs(this.x - playerX);

        if (distanciaX < RAIO_DE_VISAO && this.x > playerX) {
            this.x -= VELOCIDADE_KAMIKAZE;
            if (this.y < playerY) this.y += 2;
            else if (this.y > playerY) this.y -= 2;
        } else {
            this.x -= VELOCIDADE_CRUZEIRO;
        }

        if (this.x < 0) this.isVisible = false;
    }

    // Degrada o HP e atualiza a textura do dano.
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
    public void setVisible(boolean visible) { isVisible = visible; }
    public Image getImagem() { return imagem; }
    public int getHp() { return hp; }
}