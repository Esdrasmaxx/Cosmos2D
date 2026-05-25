package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Missil {

    // --- ATRIBUTOS ---
    private Image imagem;
    private int x, y, largura, altura;
    private boolean isVisible;
    private static final int VELOCIDADE = 4;
    private static final int DANO = 3;

    // --- SETUP E INICIALIZAÇÃO ---
    public Missil(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        load();
    }

    // Carrega o GIF animado e dimensiona a caixa de colisão.
    public void load() {
        ImageIcon referencia = new ImageIcon("res\\missil.gif");
        this.imagem = referencia.getImage();
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    // --- MOTOR LÓGICO E FÍSICO ---
    // Deslocamento acelerado para a direita com descarte automático de memória.
    public void update() {
        this.x += VELOCIDADE;
        if (this.x > 1024) this.isVisible = false;
    }

    // --- ENCAPSULAMENTO ---
    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { isVisible = visible; }
    public Image getImagem() { return imagem; }
    public int getDano() { return DANO; }
}