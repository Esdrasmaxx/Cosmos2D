package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Explosao {
    private Image imagem;
    private int x, y;
    private boolean isVisible;
    private int tempoDeVida; // O nosso "cronômetro" de destruição
    private int larguraVisual;
    private int alturaVisual;

    public Explosao(int x, int y, int larguraInimigo, int alturaInimigo) {
        this.larguraVisual = larguraInimigo + 40;
        this.alturaVisual = alturaInimigo + 40;
        this.x = x - 20;
        this.y = y - 20;
        this.isVisible = true;
        this.tempoDeVida = 0; // Inicia o relógio no zero
        load();
    }

    public void load() {
        // Carrega o GIF animado
        ImageIcon referencia = new ImageIcon("res\\explosion.gif");
        imagem = referencia.getImage();
    }

    public void update() {
        // A cada atualização do jogo (5ms), o tempo de vida aumenta
        this.tempoDeVida++;

        // Se já passaram 50 ciclos (50 * 5ms = 250ms), a explosão acaba
        if (this.tempoDeVida > 50) {
            this.isVisible = false;
        }
    }
    // Getters padrão
    public int getLarguraVisual() { return larguraVisual; }
    public int getAlturaVisual() { return alturaVisual; }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public Image getImagem() { return imagem; }
}