package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Explosao {

    // --- ATRIBUTOS ---
    private Image imagem;
    private int x, y, larguraVisual, alturaVisual;
    private boolean isVisible;
    private int tempoDeVida;

    // --- SETUP ---
    public Explosao(int x, int y, int larguraInimigo, int alturaInimigo) {
        this.larguraVisual = larguraInimigo + 40;
        this.alturaVisual = alturaInimigo + 40;
        this.x = x - 20;
        this.y = y - 20;
        this.isVisible = true;
        this.tempoDeVida = 0;
        load();
    }

    public void load() {
        ImageIcon referencia = new ImageIcon("res\\explosion.gif");
        imagem = referencia.getImage();
    }

    // --- LÓGICA ---
    // Cronômetro de destruição para processamento de GIF.
    public void update() {
        this.tempoDeVida++;
        if (this.tempoDeVida > 50) this.isVisible = false;
    }

    // --- ENCAPSULAMENTO ---
    public int getLarguraVisual() { return larguraVisual; }
    public int getAlturaVisual() { return alturaVisual; }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public Image getImagem() { return imagem; }
}