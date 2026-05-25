package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Tiro {

    // --- ATRIBUTOS ---
    private Image imagem;
    private int largura, altura, x, y;
    private boolean isVisible;
    private static final int LARGURA = 938; // Limite X na tela
    private static int VELOCIDADE = 2;

    // --- SETUP E INICIALIZAÇÃO ---
    public Tiro(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        load();
    }

    public void load() {
        ImageIcon referencia = new ImageIcon("res\\TiroSimples.png");
        this.imagem = referencia.getImage();
        this.largura = imagem.getHeight(null);
        this.altura = imagem.getWidth(null);
    }

    // --- MOTOR LÓGICO E FÍSICO ---
    // Atualiza a posição com base no vetor de velocidade injetado pela Fase.
    public void update() {
        this.x += VELOCIDADE;
        if (this.x > LARGURA) this.isVisible = false;
    }

    // --- ENCAPSULAMENTO ---
    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getY() { return y; }
    public int getX() { return x; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { this.isVisible = visible; }
    public Image getImagem() { return imagem; }
    public static int getVELOCIDADE() { return VELOCIDADE; }
    public static void setVELOCIDADE(int VELOCIDADE) { Tiro.VELOCIDADE = VELOCIDADE; }
}