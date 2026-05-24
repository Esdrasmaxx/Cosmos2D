package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Player {

    private int x, y, dx, dy, altura, largura;
    private Image imagem;
    private ArrayList<Tiro> tiros;
    private ArrayList<Missil> misseisAtivos; // 1. Lista de Mísseis adicionada
    private boolean isVisible;
    public boolean isTurbo;

    private int vidas;
    private int misseis;
    private int turbos;
    private final int MAX_VIDAS = 6;
    private final int MAX_MISSEIS = 10;
    private final int MAX_TURBOS = 3;

    // Máquina de Estados (Tempo)
    private boolean invulneravel;
    private long tempoDano;
    private long tempoTurbo; // 2. Cronômetro do Turbo adicionado

    private Image imgNormal;
    private Image imgHit;
    private Image imgTurbo;

    public Player () {
        this.invulneravel = false;
        this.x = 100;
        this.y = 100;
        this.tiros = new ArrayList<Tiro>();
        this.misseisAtivos = new ArrayList<Missil>();
        this.isVisible = true;
        this.isTurbo = false;
        this.vidas = 3;
        this.misseis = 0;
        this.turbos = 0;
    }

    public void load() {
        ImageIcon referencia = new ImageIcon("res\\spaceship2.png");
        imgNormal = referencia.getImage();
        imagem = imgNormal;

        ImageIcon refHit = new ImageIcon("res\\spaceship2Hit.png");
        imgHit = refHit.getImage();

        ImageIcon refTurbo = new ImageIcon("res\\naveturbo.png");
        imgTurbo = refTurbo.getImage();

        altura = imagem.getHeight(null);
        largura = imagem.getWidth(null);
    }

    // Mantive o nome 'uptade' (com erro de digitação) para não quebrar a sua classe Fase
    public void uptade() {
        x += dx;
        y += dy;

        long tempoAtual = System.currentTimeMillis();

        // Relógio de Invulnerabilidade (3s)
        if (invulneravel) {
            if (tempoAtual - tempoDano >= 3000) {
                invulneravel = false;
                if (!isTurbo) imagem = imgNormal;
            }
        }

        // Relógio do Turbo (3s)
        if (isTurbo) {
            if (tempoAtual - tempoTurbo >= 3000) {
                isTurbo = false;
                if (!invulneravel) imagem = imgNormal;
            }
        }
    }

    public void tiroSimples() {
        this.tiros.add(new Tiro(x + largura, y + (altura / 2)));
    }

    // 3. Método de atirar o míssil consumindo munição
    public void atirarMissil() {
        if (this.misseis > 0) {
            this.misseis--;
            this.misseisAtivos.add(new Missil(x + largura, y + (altura / 2)));
        }
    }

    // 4. Método que liga o turbo consumindo o item
    public void ativarTurbo() {
        if (this.turbos > 0 && !isTurbo) {
            this.turbos--;
            this.isTurbo = true;
            this.tempoTurbo = System.currentTimeMillis();
            this.imagem = imgTurbo;
        }
    }

    public void keyPressed(KeyEvent tecla) {
        int codigo = tecla.getKeyCode();
        if (codigo == KeyEvent.VK_A) {
            if (!isTurbo) tiroSimples();
        }
        if (codigo == KeyEvent.VK_X) { // Tecla X atira o míssil
            atirarMissil();
        }
        if (codigo == KeyEvent.VK_UP) dy = -3;
        if (codigo == KeyEvent.VK_DOWN) dy = 3;
        if (codigo == KeyEvent.VK_LEFT) dx = -3;
        if (codigo == KeyEvent.VK_RIGHT) dx = 3;
        if (codigo == KeyEvent.VK_SPACE) ativarTurbo();
    }

    public void keyRelease(KeyEvent tecla) {
        int codigo = tecla.getKeyCode();
        if (codigo == KeyEvent.VK_UP || codigo == KeyEvent.VK_DOWN) dy = 0;
        if (codigo == KeyEvent.VK_LEFT || codigo == KeyEvent.VK_RIGHT) dx = 0;
    }

    public void sofrerDano() {
        sofrerDano(1);
    }

    public void sofrerDano(int dano) {
        if (!invulneravel) {
            this.vidas -= dano;

            if (this.vidas > 0) {
                this.invulneravel = true;
                this.tempoDano = System.currentTimeMillis();
                this.imagem = imgHit;
            } else {
                this.vidas = 0;
                this.setVisible(false);
            }
        }
    }

    // Coletores de Itens
    public void coletarVida() { if (this.vidas < MAX_VIDAS) this.vidas++; }
    public void coletarMissil() { if (this.misseis < MAX_MISSEIS) this.misseis++; }
    public void coletarTurbo() { if (this.turbos < MAX_TURBOS) this.turbos++; }

    // Getters e Setters
    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }
    public int getX() { return x; }
    public int getY() { return y; }
    public Image getImagem() { return imagem; }
    public boolean isVisible() { return isVisible; }
    public void setVisible(boolean visible) { isVisible = visible; }
    public int getVidas() { return vidas; }
    public int getMisseis() { return misseis; }
    public int getTurbos() { return turbos; }
    public ArrayList<Tiro> getTiros() { return tiros; }
    public ArrayList<Missil> getMisseisAtivos() { return misseisAtivos; }
    public boolean isInvulneravel() { return invulneravel; }
}