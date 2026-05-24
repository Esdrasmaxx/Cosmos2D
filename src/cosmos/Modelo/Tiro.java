package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;

public class Tiro {
    private Image imagem;
    private int largura,altura,x,y;
    private boolean isVisible;
    private static final int LARGURA = 938;
    private static int VELOCIDADE = 2;

    public Tiro (int x, int y)
    {
        this.x = x;
        this.y = y;
        isVisible = true;
        load();
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
    }

    public void load ()
    {
        ImageIcon referencia = new ImageIcon("res\\TiroSimples.png");
        imagem = referencia.getImage();
        this.largura = imagem.getHeight(null);
        this.altura = imagem.getWidth(null);
    }

    public void update (){
        this.x += VELOCIDADE;
            if(this.x > LARGURA){
                isVisible = false;
            }
    }

    public Rectangle getBounds()
    {
        return new Rectangle(x,y,largura,altura);
    }

    public int getY() {
        return y;
    }

    public int getX() {
        return x;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public static int getVELOCIDADE() {
        return VELOCIDADE;
    }

    public Image getImagem() {
        return imagem;
    }

    public static void setVELOCIDADE(int VELOCIDADE) {
        Tiro.VELOCIDADE = VELOCIDADE;
    }
}
