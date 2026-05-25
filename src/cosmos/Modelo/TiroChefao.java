package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class TiroChefao {

    // --- ATRIBUTOS ---
    private Image imagem;
    private int x, y, largura, altura;
    private boolean isVisible;
    private static final int VELOCIDADE = 5;

    // --- SETUP E INICIALIZAÇÃO ---
    public TiroChefao(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        load();
    }

    public void load() {
        ImageIcon referencia = new ImageIcon("res\\energy.png");
        this.imagem = referencia.getImage();
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    // --- MOTOR LÓGICO E FÍSICO ---
    // Projétil de raio mais largo, calculando a âncora lateral do sprite.
    public void update() {
        this.x -= VELOCIDADE;
        if (this.x + this.largura < 0) this.isVisible = false;
    }

    // --- ENCAPSULAMENTO ---
    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { this.isVisible = visible; }
    public Image getImagem() { return imagem; }
}