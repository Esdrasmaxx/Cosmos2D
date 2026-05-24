package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Drop {
    private Image imagem;
    private int x, y;
    private int largura, altura;
    private boolean isVisible;
    private int tipo; // 1 = Vida, 2 = Missil, 3 = Turbo
    private static final int VELOCIDADE = 1; // Flutua devagar para a esquerda

    public Drop(int x, int y, int tipo) {
        this.x = x;
        this.y = y;
        this.tipo = tipo;
        this.isVisible = true;
        load();
    }

    public void load() {
        ImageIcon referencia = null;
        switch (this.tipo) {
            case 1:
                referencia = new ImageIcon("res\\Vida.png");
                break;
            case 2:
                referencia = new ImageIcon("res\\Misselico.png");
                break;
            case 3:
                referencia = new ImageIcon("res\\TurboPowerup.png");
                break;
        }
        this.imagem = referencia.getImage();
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    public void update() {
        this.x -= VELOCIDADE;
        if (this.x < 0) {
            this.isVisible = false;
        }
    }

    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { isVisible = visible; }
    public Image getImagem() { return imagem; }
    public int getTipo() { return tipo; }
}