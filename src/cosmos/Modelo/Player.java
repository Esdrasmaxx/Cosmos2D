package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Player {

    // --- ATRIBUTOS FÍSICOS (POSIÇÃO E DIMENSÃO) ---
    private int x, y, dx, dy, altura, largura;

    // --- ATRIBUTOS GRÁFICOS (TEXTURAS) ---
    private Image imagem;
    private Image imgNormal;
    private Image imgHit;
    private Image imgTurbo;

    // --- ENTIDADES FILHAS (PROJÉTEIS) ---
    private ArrayList<Tiro> tiros;
    private ArrayList<Missil> misseisAtivos;

    // --- INVENTÁRIO E LIMITES ---
    private int vidas;
    private int misseis;
    private int turbos;
    private final int MAX_VIDAS = 6;
    private final int MAX_MISSEIS = 10;
    private final int MAX_TURBOS = 3;

    // --- MÁQUINA DE ESTADOS E CONTROLE DE TEMPO ---
    private boolean isVisible;
    public boolean isTurbo;
    private boolean invulneravel;
    private long tempoDano;
    private long tempoTurbo;

    // ====================================================================
    // 1. SETUP E INICIALIZAÇÃO
    // ====================================================================

    // Construtor: Inicializa a nave com status originais e listas vazias.
    public Player () {
        this.invulneravel = false;
        this.x = 100;
        this.y = 100;
        this.tiros = new ArrayList<>();
        this.misseisAtivos = new ArrayList<>();
        this.isVisible = true;
        this.isTurbo = false;
        this.vidas = 3;
        this.misseis = 0;
        this.turbos = 0;
    }

    // Carrega os assets gráficos do Player para a RAM e define as caixas de colisão.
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

    // ====================================================================
    // 2. MOTOR FÍSICO (GAME LOOP)
    // ====================================================================

    // Atualiza a física de movimento e cronômetros dos estados temporários.
    public void uptade() {
        x += dx;
        y += dy;

        long tempoAtual = System.currentTimeMillis();

        // Controla o tempo de invulnerabilidade após o dano (3 segundos).
        if (invulneravel) {
            if (tempoAtual - tempoDano >= 3000) {
                invulneravel = false;
                if (!isTurbo) imagem = imgNormal;
            }
        }

        // Controla o tempo de duração da habilidade especial Turbo (3 segundos).
        if (isTurbo) {
            if (tempoAtual - tempoTurbo >= 3000) {
                isTurbo = false;
                if (!invulneravel) imagem = imgNormal;
            }
        }
    }

    // ====================================================================
    // 3. LÓGICA DE COMBATE E DANO
    // ====================================================================

    // Dispara um tiro simples padrão se a nave não estiver no modo Turbo.
    public void tiroSimples() {
        this.tiros.add(new Tiro(x + largura, y + (altura / 2)));
    }

    // Dispara um míssil pesado consumindo uma unidade de munição especial.
    public void atirarMissil() {
        if (this.misseis > 0) {
            this.misseis--;
            this.misseisAtivos.add(new Missil(x + largura, y + (altura / 2)));
        }
    }

    // Aplica a sobrecarga de velocidade/invulnerabilidade consumindo o item.
    public void ativarTurbo() {
        if (this.turbos > 0 && !isTurbo) {
            this.turbos--;
            this.isTurbo = true;
            this.tempoTurbo = System.currentTimeMillis();
            this.imagem = imgTurbo;
        }
    }

    // Processa dano padrão (1 ponto de vida).
    public void sofrerDano() {
        sofrerDano(1);
    }

    // Aplica o cálculo matemático de redução de HP e aciona a Invulnerabilidade.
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

    // ====================================================================
    // 4. SISTEMA DE INVENTÁRIO E COLETA
    // ====================================================================

    public void coletarVida() { if (this.vidas < MAX_VIDAS) this.vidas++; }
    public void coletarMissil() { if (this.misseis < MAX_MISSEIS) this.misseis++; }
    public void coletarTurbo() { if (this.turbos < MAX_TURBOS) this.turbos++; }

    // ====================================================================
    // 5. ENCAPSULAMENTO (GETTERS E SETTERS) E HARDWARE
    // ====================================================================

    // Retorna a Bounding Box exata para cálculos matemáticos de colisão.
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

    // Mapeamento dos botões de ação e direcionais (Pressionar).
    public void keyPressed(KeyEvent tecla) {
        int codigo = tecla.getKeyCode();
        if (codigo == KeyEvent.VK_A) {
            if (!isTurbo) tiroSimples();
        }
        if (codigo == KeyEvent.VK_X) atirarMissil();
        if (codigo == KeyEvent.VK_SPACE) ativarTurbo();
        if (codigo == KeyEvent.VK_UP) dy = -3;
        if (codigo == KeyEvent.VK_DOWN) dy = 3;
        if (codigo == KeyEvent.VK_LEFT) dx = -3;
        if (codigo == KeyEvent.VK_RIGHT) dx = 3;
    }

    // Parada física (Soltar botão direcional).
    public void keyRelease(KeyEvent tecla) {
        int codigo = tecla.getKeyCode();
        if (codigo == KeyEvent.VK_UP || codigo == KeyEvent.VK_DOWN) dy = 0;
        if (codigo == KeyEvent.VK_LEFT || codigo == KeyEvent.VK_RIGHT) dx = 0;
    }
}