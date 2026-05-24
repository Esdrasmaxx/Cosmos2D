package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Stars {
    private Image imagem;
    private Image imgNormal;
    private Image imgStar22;
    private int x, y;
    private boolean isVisible;
    private int velocidade;

    public Stars(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        this.velocidade = 1;
        load();
    }

    public void load() {

        ImageIcon refNormal = new ImageIcon("res\\Star1.png");
        imgNormal = refNormal.getImage();


        ImageIcon refStar22 = new ImageIcon("res\\star22.png");
        imgStar22 = refStar22.getImage();


        this.imagem = imgNormal;
    }

    public void update() {

        this.x -= velocidade;

        if (this.x < 0) {
            this.x = 1024;
            this.y = (int) (Math.random() * 768);
        }
    }

    public void setModoTurbo(boolean isTurbo) {
        if (isTurbo) {
            this.imagem = imgStar22;
            this.velocidade = 15;
        } else {
            this.imagem = imgNormal;
            this.velocidade = 1;
        }
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public Image getImagem() { return imagem; }
}