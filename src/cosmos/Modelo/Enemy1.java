package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Enemy1 {

    // --- ATRIBUTOS ---
    private Image imagem;
    private int largura, altura, x, y;
    private boolean isVisible;
    private static int VELOCIDADE = 2;

    // --- SETUP ---
    public Enemy1(int x, int y) {
        this.x = x;
        this.y = y;
        isVisible = true;
        load();
    }

    public void load() {
        ImageIcon referencia = new ImageIcon("res\\enemy1.png");
        imagem = referencia.getImage();
        this.largura = imagem.getHeight(null);
        this.altura = imagem.getWidth(null);
    }

    // --- LÓGICA ---
    // Deslocamento horizontal simples contínuo.
    public void update() {
        this.x -= VELOCIDADE;
        if (this.x < 0) this.isVisible = false;
    }

    // --- ENCAPSULAMENTO ---
    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getY() { return y; }
    public int getX() { return x; }
    public void setVisible(boolean visible) { isVisible = visible; }
    public boolean isVisible() { return isVisible; }
    public static int getVELOCIDADE() { return VELOCIDADE; }
    public Image getImagem() { return imagem; }
}