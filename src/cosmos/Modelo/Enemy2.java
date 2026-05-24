package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Enemy2 {
    private Image imagem;
    private int largura, altura, x, y;
    private boolean isVisible;
    private static final int VELOCIDADE = 2;
    private ArrayList<TiroEnemy2> tiros;

    private long tempoUltimoTiro;

    public Enemy2(int x, int y) {
        this.x = x;
        this.y = y;
        this.isVisible = true;
        this.tiros = new ArrayList<TiroEnemy2>();
        this.tempoUltimoTiro = System.currentTimeMillis();

        ImageIcon referencia = new ImageIcon("res\\enemy2.png");
        this.imagem = referencia.getImage();
        this.largura = imagem.getWidth(null);
        this.altura = imagem.getHeight(null);
    }

    public void update() {
        if (this.isVisible) {
            this.x -= VELOCIDADE;
            if (this.x < 0) this.isVisible = false;

            // A TRAVA DE SEGURANÇA: Só atira se já estiver dentro do monitor (X <= 1024)
            if (this.x <= 1024) {
                long tempoAtual = System.currentTimeMillis();
                if (tempoAtual - tempoUltimoTiro >= 1000) {
                    this.tiros.add(new TiroEnemy2(x, y + (altura / 2)));
                    this.tempoUltimoTiro = tempoAtual;
                }
            } else {
                // Se a nave ainda está fora da tela, congelamos o relógio do tiro
                // para que ela não atire instataneamente assim que aparecer
                this.tempoUltimoTiro = System.currentTimeMillis();
            }
        }

        // FÍSICA INDEPENDENTE: Atualiza os tiros mesmo se a nave estiver morta
        for (int i = tiros.size() - 1; i >= 0; i--) {
            TiroEnemy2 t = tiros.get(i);
            if (t.isVisible()) t.update();
            else tiros.remove(i);
        }
    }

    public void atirar() {
        this.tiros.add(new TiroEnemy2(x, y + (altura / 2)));
    }

    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { this.isVisible = visible; }
    public Image getImagem() { return imagem; }
    public ArrayList<TiroEnemy2> getTiros() { return tiros; }
}