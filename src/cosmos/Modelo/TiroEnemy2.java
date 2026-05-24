package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class TiroEnemy2 {
    private Image imagem;
    private int largura, altura, x, y;
    private boolean isVisible;
    private static final int VELOCIDADE = 5; // Mais rápido que o inimigo

    public TiroEnemy2(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;

        // Tenha certeza de ter uma imagem para o tiro inimigo na pasta res
        ImageIcon referencia = new ImageIcon("res\\TiroInimigo.png");
        imagem = referencia.getImage();
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    public void update() {
        this.x -= VELOCIDADE; // Dispara para a esquerda
        if (this.x < 0) {
            this.isVisible = false;
        }
    }

    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { this.isVisible = visible; }
    public Image getImagem() { return imagem; }
}