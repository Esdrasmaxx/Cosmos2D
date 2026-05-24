package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Missil {
    private Image imagem;
    private int x, y;
    private int largura, altura;
    private boolean isVisible;
    private static final int VELOCIDADE = 4; // Velocidade do disparo
    private static final int DANO = 3;       // Multiplicador de dano da arma pesada

    public Missil(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;

        // Carrega a imagem do míssil (a mesma do HUD)
        ImageIcon referencia = new ImageIcon("res\\missil.gif");
        this.imagem = referencia.getImage();

        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    public void update() {
        this.x += VELOCIDADE; // Dispara para a direita

        // Se sair da tela (X > 1024), o Garbage Collector descarta da RAM
        if (this.x > 1024) {
            this.isVisible = false;
        }
    }

    // Getters e Setters
    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { isVisible = visible; }
    public Image getImagem() { return imagem; }
    public int getDano() { return DANO; }
}