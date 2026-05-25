package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Stars {

    // --- ATRIBUTOS ---
    private Image imagem;
    private Image imgNormal;
    private Image imgStar22;
    private int x, y;
    private boolean isVisible;
    private int velocidade;

    // --- SETUP E INICIALIZAÇÃO ---
    public Stars(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        this.velocidade = 1;
        load();
    }

    public void load() {
        imgNormal = new ImageIcon("res\\Star1.png").getImage();
        imgStar22 = new ImageIcon("res\\star22.png").getImage();
        this.imagem = imgNormal;
    }

    // --- MOTOR LÓGICO E FÍSICO ---
    // Simula a sensação de profundidade espacial reinjetando estrelas no limite da tela.
    public void update() {
        this.x -= velocidade;
        if (this.x < 0) {
            this.x = 1024;
            this.y = (int) (Math.random() * 768);
        }
    }

    // Altera a física e a textura da partícula com base no estado do jogador.
    public void setModoTurbo(boolean isTurbo) {
        if (isTurbo) {
            this.imagem = imgStar22;
            this.velocidade = 15;
        } else {
            this.imagem = imgNormal;
            this.velocidade = 1;
        }
    }

    // --- ENCAPSULAMENTO ---
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public Image getImagem() { return imagem; }
}