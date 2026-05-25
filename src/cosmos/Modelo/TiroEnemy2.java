package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class TiroEnemy2 {

    // --- ATRIBUTOS ---
    private Image imagem;
    private int largura, altura, x, y;
    private boolean isVisible;
    private static final int VELOCIDADE = 5;

    // --- SETUP E INICIALIZAÇÃO ---
    public TiroEnemy2(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        load();
    }

    public void load() {
        ImageIcon referencia = new ImageIcon("res\\TiroInimigo.png");
        this.imagem = referencia.getImage();
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    // --- MOTOR LÓGICO E FÍSICO ---
    // Deslocamento da direita para a esquerda (vetor negativo no eixo X).
    public void update() {
        this.x -= VELOCIDADE;
        if (this.x < 0) this.isVisible = false;
    }

    // --- ENCAPSULAMENTO ---
    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { this.isVisible = visible; }
    public Image getImagem() { return imagem; }
}