package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Enemy3 {
    private Image imagem;
    private Image imgNormal, imgHitMed, imgHit;
    private int x, y;
    private int largura, altura;
    private boolean isVisible;

    // O Estado Vital do Inimigo
    private int hp;

    // Variáveis da Inteligência Artificial
    private static final int VELOCIDADE_CRUZEIRO = 1;
    private static final int VELOCIDADE_KAMIKAZE = 4;
    private static final int RAIO_DE_VISAO = 500;

    public Enemy3(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        this.hp = 3;
        load();
    }

    public void load() {
        ImageIcon refNormal = new ImageIcon("res\\enemy3.png");
        imgNormal = refNormal.getImage();

        ImageIcon refHitMed = new ImageIcon("res\\enemy3Hitmed.png");
        imgHitMed = refHitMed.getImage();

        ImageIcon refHit = new ImageIcon("res\\enemy3Hit.png");
        imgHit = refHit.getImage();

        this.imagem = imgNormal;
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    public void update(int playerX, int playerY) {
        int distanciaX = Math.abs(this.x - playerX);

        if (distanciaX < RAIO_DE_VISAO && this.x > playerX) {
            this.x -= VELOCIDADE_KAMIKAZE;
            if (this.y < playerY) {
                this.y += 2;
            } else if (this.y > playerY) {
                this.y -= 2;
            }
        } else {
            this.x -= VELOCIDADE_CRUZEIRO;
        }

        if (this.x < 0) {
            this.isVisible = false;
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
    public void setVisible(boolean visible) { isVisible = visible; }
    public Image getImagem() { return imagem; }
    public int getHp() { return hp; }
}