package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class TiroChefao {

    private Image imagem;
    private int x, y;
    private int largura, altura;
    private boolean isVisible;

    private static final int VELOCIDADE = 5;

    public TiroChefao(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;

        ImageIcon referencia = new ImageIcon("res\\energy.png");
        imagem = referencia.getImage();

        largura = imagem.getWidth(null);
        altura = imagem.getHeight(null);
    }

    public void update() {
        x -= VELOCIDADE;

        if (x + largura < 0) {
            isVisible = false;
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, largura, altura);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { isVisible = visible; }
    public Image getImagem() { return imagem; }
}