package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Fase extends JPanel implements ActionListener {

    // --- ATRIBUTOS GRÁFICOS (HUD E FUNDO) ---
    private Image fundo;
    private Image fimJogoVenceu;
    private Image hudTemplateVida, hudTemplateMissil, hudTemplateTurbo;
    private Image iconeVidaHUD, iconeMissilHUD, iconeTurboHUD;
    private Image[] barrasVidaChefao;

    // --- ENTIDADES DO JOGO (ATORES E PARTÍCULAS) ---
    private Player player;
    private Chefao chefao;
    private ArrayList<Enemy1> enemy1;
    private ArrayList<Enemy2> enemy2List;
    private ArrayList<Enemy3> enemy3List;
    private ArrayList<Enemy4> enemy4List;
    private ArrayList<Stars> stars;
    private ArrayList<Explosao> explosoes;
    private ArrayList<Drop> drops;

    // --- MÁQUINA DE ESTADOS E CONTROLE DE TEMPO ---
    private Timer timer;
    private boolean emJogo;
    private boolean bossDerrotado;
    private boolean chefaoCriado;
    private long tempoInicioJogo;

    // ====================================================================
    // 1. SETUP E INICIALIZAÇÃO
    // ====================================================================

    public Fase() {
        // Carrega os assets gráficos do HUD e telas estáticas para a RAM.
        iconeVidaHUD = new ImageIcon("res\\Vida.png").getImage();
        hudTemplateVida = new ImageIcon("res\\tampatelco.png").getImage();
        hudTemplateMissil = new ImageIcon("res\\missilTamplate.png").getImage();
        hudTemplateTurbo = new ImageIcon("res\\TurboTamplate.png").getImage();
        iconeMissilHUD = new ImageIcon("res\\Misselico.png").getImage();
        iconeTurboHUD = new ImageIcon("res\\TurboPowerup.png").getImage();
        fimJogoVenceu = new ImageIcon("res\\fimdejogo_win.png").getImage();
        fundo = new ImageIcon("res\\Background.png").getImage();

        carregarBarrasVidaChefao();

        // Inicializa os controladores da Máquina de Estados.
        tempoInicioJogo = System.currentTimeMillis();
        chefaoCriado = false;
        chefao = null;
        bossDerrotado = false;
        emJogo = true;

        // Configura o painel para processamento gráfico fluido e inputs.
        setFocusable(true);
        setDoubleBuffered(true);
        addKeyListener(new TecladoAdapter());

        // Instancia o jogador e as listas de objetos dinâmicos.
        player = new Player();
        player.load();
        drops = new ArrayList<>();
        explosoes = new ArrayList<>();
        inicializaInimigos();
        inicializaStars();

        // Inicia o Game Loop (Timer que aciona o actionPerformed a cada 5ms).
        timer = new Timer(5, this);
        timer.start();
    }

    // Popula o array com as imagens de progressão do HP do boss.
    private void carregarBarrasVidaChefao() {
        barrasVidaChefao = new Image[6];
        barrasVidaChefao[0] = new ImageIcon("res\\VidaBoss.png").getImage();
        barrasVidaChefao[1] = new ImageIcon("res\\VidaBoss1Hit.png").getImage();
        barrasVidaChefao[2] = new ImageIcon("res\\VidaBoss2Hit.png").getImage();
        barrasVidaChefao[3] = new ImageIcon("res\\VidaBoss3Hit.png").getImage();
        barrasVidaChefao[4] = new ImageIcon("res\\VidaBoss4Hit.png").getImage();
        barrasVidaChefao[5] = new ImageIcon("res\\VidaBoss5Hit.png").getImage();
    }

    // Instancia as frotas na RAM e adiciona as naves iniciais do jogo.
    public void inicializaInimigos() {
        enemy1 = new ArrayList<>();
        enemy2List = new ArrayList<>();
        enemy3List = new ArrayList<>();
        enemy4List = new ArrayList<>();

        enemy1.add(new Enemy1(1024, 200));
        enemy1.add(new Enemy1(1150, 500));
        enemy2List.add(new Enemy2(1300, 350));
        enemy3List.add(new Enemy3(1450, 150));
        enemy4List.add(new Enemy4(850, 300));
    }

    // Calcula e injeta as coordenadas das partículas de fundo (Parallax).
    public void inicializaStars() {
        stars = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            stars.add(new Stars((int) (Math.random() * 1024), (int) (Math.random() * 768)));
        }
    }

    // ====================================================================
    // 2. MOTOR DE RENDERIZAÇÃO (GRÁFICOS)
    // ====================================================================

    // Motor de Renderização (Graphics2D): Desenha os pixels frame a frame.
    @Override
    public void paint(Graphics g) {
        Graphics2D graficos = (Graphics2D) g;

        if (emJogo) {
            graficos.drawImage(fundo, 0, 0, null);

            for (Stars n : stars) graficos.drawImage(n.getImagem(), n.getX(), n.getY(), this);
            for (Explosao e : explosoes) graficos.drawImage(e.getImagem(), e.getX(), e.getY(), e.getLarguraVisual(), e.getAlturaVisual(), this);

            graficos.drawImage(player.getImagem(), player.getX(), player.getY(), this);

            for (Tiro m : player.getTiros()) graficos.drawImage(m.getImagem(), m.getX(), m.getY(), this);

            if (player.getMisseisAtivos() != null) {
                for (Missil missil : player.getMisseisAtivos()) graficos.drawImage(missil.getImagem(), missil.getX(), missil.getY(), this);
            }

            for (Enemy1 in : enemy1) graficos.drawImage(in.getImagem(), in.getX(), in.getY(), this);
            for (Enemy3 in3 : enemy3List) graficos.drawImage(in3.getImagem(), in3.getX(), in3.getY(), this);
            for (Drop d : drops) graficos.drawImage(d.getImagem(), d.getX(), d.getY(), this);

            for (Enemy2 in2 : enemy2List) {
                if (in2.isVisible()) graficos.drawImage(in2.getImagem(), in2.getX(), in2.getY(), this);
                for (TiroEnemy2 tiroE : in2.getTiros()) graficos.drawImage(tiroE.getImagem(), tiroE.getX(), tiroE.getY(), this);
            }

            for (Enemy4 in4 : enemy4List) {
                if (in4.isVisible()) graficos.drawImage(in4.getImagem(), in4.getX(), in4.getY(), this);
                for (TiroEnemy2 tiroE : in4.getTiros()) graficos.drawImage(tiroE.getImagem(), tiroE.getX(), tiroE.getY(), this);
            }

            desenharChefao(graficos);

            // Renderização do HUD (Heads-Up Display).
            int alturaTemplate = hudTemplateVida.getHeight(null);
            graficos.drawImage(hudTemplateVida, 10, 10, 230, alturaTemplate, this);
            for (int i = 0; i < player.getVidas(); i++) graficos.drawImage(iconeVidaHUD, 15 + (i * 30), 17, this);

            graficos.drawImage(hudTemplateMissil, 450, 10, this);
            graficos.drawImage(iconeMissilHUD, 455, 20, this);
            graficos.setColor(Color.WHITE);
            graficos.setFont(new Font("Arial", Font.BOLD, 22));
            graficos.drawString(String.valueOf(player.getMisseis()), 500, 52);

            graficos.drawImage(hudTemplateTurbo, 750, 10, this);
            for (int i = 0; i < player.getTurbos(); i++) graficos.drawImage(iconeTurboHUD, 755 + (i * 55), 30, this);

        } else {
            // Interrompe renderização normal e desenha o ecrã de Fim de Jogo esticado.
            if (bossDerrotado) {
                graficos.drawImage(fimJogoVenceu, 0, 0, 1024, 728, null);
            } else {
                ImageIcon fimJogoPerdeu = new ImageIcon("res\\fimdejogo.png");
                graficos.drawImage(fimJogoPerdeu.getImage(), 0, 0, 1024, 728, null);
            }
        }
        graficos.dispose();
    }

    // Renderiza a entidade Boss e atualiza o estado da sua interface visual.
    private void desenharChefao(Graphics2D graficos) {
        if (chefao == null) return;
        if (chefao.isVisible()) {
            graficos.drawImage(chefao.getImagem(), chefao.getX(), chefao.getY(), this);
            int indiceBarra = chefao.getIndiceBarraVida();
            graficos.drawImage(barrasVidaChefao[indiceBarra], 250, 75, 520, 35, this);
            graficos.setColor(Color.WHITE);
            graficos.setFont(new Font("Arial", Font.BOLD, 18));
            graficos.drawString("CHEFÃO: " + chefao.getHitsRecebidos() + "/100", 430, 125);
        }
        for (TiroChefao tiro : chefao.getTiros()) {
            graficos.drawImage(tiro.getImagem(), tiro.getX(), tiro.getY(), this);
        }
    }

    // ====================================================================
    // 3. MOTOR FÍSICO (GAME LOOP)
    // ====================================================================

    // Game Loop Físico: Atualiza a matemática de todos os objetos e aplica Garbage Collector lógico.
    @Override
    public void actionPerformed(ActionEvent e) {
        player.uptade();
        controlarChefao();
        gerenciarOndas();

        // Manipula a velocidade do motor para simular a sensação de Turbo.
        timer.setDelay(player.isTurbo ? 2 : 5);

        for (int i = stars.size() - 1; i >= 0; i--) {
            Stars on = stars.get(i);
            if (on.isVisible()) {
                on.setModoTurbo(player.isTurbo);
                on.update();
            } else stars.remove(i);
        }

        for (int i = enemy1.size() - 1; i >= 0; i--) {
            Enemy1 in = enemy1.get(i);
            if (in.isVisible()) in.update();
            else enemy1.remove(i);
        }

        for (int i = enemy2List.size() - 1; i >= 0; i--) {
            Enemy2 in2 = enemy2List.get(i);
            in2.update();
            if (!in2.isVisible() && in2.getTiros().isEmpty()) enemy2List.remove(i);
        }

        for (int i = enemy3List.size() - 1; i >= 0; i--) {
            Enemy3 in3 = enemy3List.get(i);
            if (in3.isVisible()) in3.update(player.getX(), player.getY());
            else enemy3List.remove(i);
        }

        for (int i = enemy4List.size() - 1; i >= 0; i--) {
            Enemy4 in4 = enemy4List.get(i);
            in4.update();
            if (!in4.isVisible() && in4.getTiros().isEmpty()) enemy4List.remove(i);
        }

        ArrayList<Tiro> tiros = player.getTiros();
        for (int i = tiros.size() - 1; i >= 0; i--) {
            Tiro m = tiros.get(i);
            if (m.isVisible()) {
                m.update();
                m.setVELOCIDADE(player.isTurbo ? -1 : 3);
            } else tiros.remove(i);
        }

        ArrayList<Missil> misseisAtivos = player.getMisseisAtivos();
        if (misseisAtivos != null) {
            for (int i = misseisAtivos.size() - 1; i >= 0; i--) {
                Missil m = misseisAtivos.get(i);
                if (m.isVisible()) m.update();
                else misseisAtivos.remove(i);
            }
        }

        for (int i = explosoes.size() - 1; i >= 0; i--) {
            Explosao ex = explosoes.get(i);
            if (ex.isVisible()) ex.update();
            else explosoes.remove(i);
        }

        for (int i = drops.size() - 1; i >= 0; i--) {
            Drop d = drops.get(i);
            if (d.isVisible()) d.update();
            else drops.remove(i);
        }

        // Trava final de vitória: Paralisa o loop se o chefão atingir HP 0.
        if (chefao != null && !chefao.isVisible() && chefao.getHitsRecebidos() >= 100) {
            bossDerrotado = true;
            emJogo = false;
        }

        checarColisoes();
        repaint(); // Requisita a atualização gráfica (paint).
    }

    // Reseta o estado da memória RAM reconstruindo os objetos do zero.
    private void reiniciarJogo() {
        timer.stop();
        emJogo = true;
        bossDerrotado = false;
        chefaoCriado = false;
        chefao = null;
        tempoInicioJogo = System.currentTimeMillis();

        player = new Player();
        player.load();
        drops = new ArrayList<>();
        explosoes = new ArrayList<>();
        inicializaInimigos();
        inicializaStars();

        timer.start();
        System.out.println("COSMOS REINICIADO COM SUCESSO!");
    }

    // ====================================================================
    // 4. LÓGICA DE JOGO (REGRAS)
    // ====================================================================

    // Motor de RNG para manter a densidade populacional dinâmica até 12 naves.
    private void gerenciarOndas() {
        int totalInimigos = enemy1.size() + enemy2List.size() + enemy3List.size() + enemy4List.size();

        if (totalInimigos < 12) {
            int sorteio = (int) (Math.random() * 100);
            if (sorteio < 50) {
                enemy1.add(new Enemy1(1024 + (int) (Math.random() * 300), (int) (Math.random() * 650 + 30)));
            } else if (sorteio < 75) {
                enemy2List.add(new Enemy2(1024 + (int) (Math.random() * 300), (int) (Math.random() * 650 + 30)));
            } else if (sorteio < 90) {
                enemy3List.add(new Enemy3(1024 + (int) (Math.random() * 300), (int) (Math.random() * 650 + 30)));
            } else {
                if (enemy4List.size() < 2) {
                    enemy4List.add(new Enemy4(750 + (int) (Math.random() * 200), (int) (Math.random() * 500 + 100)));
                }
            }
        }
    }

    // Gerencia o spawn do Chefão baseado no tempo absoluto de partida.
    private void controlarChefao() {
        long tempoAtual = System.currentTimeMillis();
        if (!chefaoCriado && tempoAtual - tempoInicioJogo >= 60000) {
            chefao = new Chefao(0, 0);
            chefaoCriado = true;
            drops.clear(); // Limpa drops antigos da tela
            System.out.println("CHEFÃO APARECEU!");
        }

        if (chefao != null) {
            chefao.update(getWidth(), getHeight());
            if (!chefao.isVisible() && chefao.getTiros().isEmpty()) {
                chefao = null;
            }
        }
    }

    // Encapsulamento matemático do RNG para evitar repetição de código (DRY).
    private void gerarDrop(int x, int y) {
        int sorteio = (int) (Math.random() * 100);
        if (sorteio < 5) drops.add(new Drop(x, y, 1));
        else if (sorteio < 20) drops.add(new Drop(x, y, 2));
        else if (sorteio < 30) drops.add(new Drop(x, y, 3));
    }

    // ====================================================================
    // 5. SISTEMA DE COLISÃO
    // ====================================================================

    // Motor de Colisão AABB (Axis-Aligned Bounding Box) para todas as entidades padrão.
    public void checarColisoes() {
        Rectangle formaNave = player.getBounds();
        ArrayList<Tiro> tiros = player.getTiros();
        ArrayList<Missil> misseisAtivos = player.getMisseisAtivos();

        // --- COLISÕES: ENEMY 1 (Básico) ---
        for (Enemy1 tempEnemy1 : enemy1) {
            Rectangle formaEnemy1 = tempEnemy1.getBounds();

            if (formaNave.intersects(formaEnemy1)) {
                if (player.isTurbo) {
                    tempEnemy1.setVisible(false);
                    explosoes.add(new Explosao(tempEnemy1.getX(), tempEnemy1.getY(), formaEnemy1.width, formaEnemy1.height));
                    gerarDrop(tempEnemy1.getX(), tempEnemy1.getY());
                } else if (!player.isInvulneravel()) {
                    player.sofrerDano();
                    tempEnemy1.setVisible(false);
                    explosoes.add(new Explosao(tempEnemy1.getX(), tempEnemy1.getY(), formaEnemy1.width, formaEnemy1.height));
                    if (player.getVidas() <= 0) emJogo = false;
                }
            }

            for (Tiro tempTiro : tiros) {
                if (tempTiro.getBounds().intersects(formaEnemy1)) {
                    tempEnemy1.setVisible(false);
                    tempTiro.setVisible(false);
                    explosoes.add(new Explosao(tempEnemy1.getX(), tempEnemy1.getY(), formaEnemy1.width, formaEnemy1.height));
                    gerarDrop(tempEnemy1.getX(), tempEnemy1.getY());
                }
            }

            if (misseisAtivos != null) {
                for (Missil tempMissil : misseisAtivos) {
                    if (tempMissil.getBounds().intersects(formaEnemy1)) {
                        tempMissil.setVisible(false);
                        tempEnemy1.setVisible(false);
                        explosoes.add(new Explosao(tempEnemy1.getX(), tempEnemy1.getY(), formaEnemy1.width, formaEnemy1.height));
                        gerarDrop(tempEnemy1.getX(), tempEnemy1.getY());
                    }
                }
            }
        }

        // --- COLISÕES: ENEMY 2 (Atirador) ---
        for (Enemy2 tempEnemy2 : enemy2List) {
            Rectangle formaEnemy2 = tempEnemy2.getBounds();

            if (tempEnemy2.isVisible() && formaNave.intersects(formaEnemy2)) {
                if (player.isTurbo) {
                    tempEnemy2.setVisible(false);
                    explosoes.add(new Explosao(tempEnemy2.getX(), tempEnemy2.getY(), formaEnemy2.width, formaEnemy2.height));
                    gerarDrop(tempEnemy2.getX(), tempEnemy2.getY());
                } else if (!player.isInvulneravel()) {
                    player.sofrerDano();
                    tempEnemy2.setVisible(false);
                    explosoes.add(new Explosao(tempEnemy2.getX(), tempEnemy2.getY(), formaEnemy2.width, formaEnemy2.height));
                    if (player.getVidas() <= 0) emJogo = false;
                }
            }

            for (TiroEnemy2 tempTiroE : tempEnemy2.getTiros()) {
                if (formaNave.intersects(tempTiroE.getBounds())) {
                    tempTiroE.setVisible(false);
                    if (!player.isInvulneravel() && !player.isTurbo) {
                        player.sofrerDano();
                        if (player.getVidas() <= 0) emJogo = false;
                    }
                }
            }

            if (tempEnemy2.isVisible()) {
                for (Tiro tempTiro : tiros) {
                    if (tempTiro.getBounds().intersects(formaEnemy2)) {
                        tempTiro.setVisible(false);
                        tempEnemy2.setVisible(false);
                        explosoes.add(new Explosao(tempEnemy2.getX(), tempEnemy2.getY(), formaEnemy2.width, formaEnemy2.height));
                    }
                }
            }
        }

        // --- COLISÕES: ENEMY 3 (Kamikaze) ---
        for (Enemy3 tempEnemy3 : enemy3List) {
            Rectangle formaEnemy3 = tempEnemy3.getBounds();

            if (formaNave.intersects(formaEnemy3)) {
                if (player.isTurbo) {
                    tempEnemy3.sofrerDano(999);
                    explosoes.add(new Explosao(tempEnemy3.getX(), tempEnemy3.getY(), formaEnemy3.width, formaEnemy3.height));
                    gerarDrop(tempEnemy3.getX(), tempEnemy3.getY());
                } else if (!player.isInvulneravel()) {
                    player.sofrerDano();
                    tempEnemy3.sofrerDano(999);
                    explosoes.add(new Explosao(tempEnemy3.getX(), tempEnemy3.getY(), formaEnemy3.width, formaEnemy3.height));
                    if (player.getVidas() <= 0) emJogo = false;
                }
            }

            for (Tiro tempTiro : tiros) {
                if (tempTiro.getBounds().intersects(formaEnemy3)) {
                    tempTiro.setVisible(false);
                    tempEnemy3.sofrerDano(1);
                    if (!tempEnemy3.isVisible()) {
                        explosoes.add(new Explosao(tempEnemy3.getX(), tempEnemy3.getY(), formaEnemy3.width, formaEnemy3.height));
                        gerarDrop(tempEnemy3.getX(), tempEnemy3.getY());
                    }
                }
            }

            if (misseisAtivos != null) {
                for (Missil tempMissil : misseisAtivos) {
                    if (tempMissil.getBounds().intersects(formaEnemy3)) {
                        tempMissil.setVisible(false);
                        tempEnemy3.sofrerDano(tempMissil.getDano());
                        if (!tempEnemy3.isVisible()) {
                            explosoes.add(new Explosao(tempEnemy3.getX(), tempEnemy3.getY(), formaEnemy3.width, formaEnemy3.height));
                            gerarDrop(tempEnemy3.getX(), tempEnemy3.getY());
                        }
                    }
                }
            }
        }

        // --- COLISÕES: ENEMY 4 (Torreta) ---
        for (Enemy4 tempEnemy4 : enemy4List) {
            Rectangle formaEnemy4 = tempEnemy4.getBounds();

            if (tempEnemy4.isVisible() && formaNave.intersects(formaEnemy4)) {
                if (player.isTurbo) {
                    tempEnemy4.sofrerDano(999);
                    explosoes.add(new Explosao(tempEnemy4.getX(), tempEnemy4.getY(), formaEnemy4.width, formaEnemy4.height));
                    gerarDrop(tempEnemy4.getX(), tempEnemy4.getY());
                } else if (!player.isInvulneravel()) {
                    player.sofrerDano();
                    tempEnemy4.sofrerDano(999);
                    explosoes.add(new Explosao(tempEnemy4.getX(), tempEnemy4.getY(), formaEnemy4.width, formaEnemy4.height));
                    if (player.getVidas() <= 0) emJogo = false;
                }
            }

            if (tempEnemy4.isVisible()) {
                for (Tiro tempTiro : tiros) {
                    if (tempTiro.getBounds().intersects(formaEnemy4)) {
                        tempTiro.setVisible(false);
                        tempEnemy4.sofrerDano(1);
                        if (!tempEnemy4.isVisible()) explosoes.add(new Explosao(tempEnemy4.getX(), tempEnemy4.getY(), formaEnemy4.width, formaEnemy4.height));
                    }
                }
            }

            if (tempEnemy4.isVisible() && misseisAtivos != null) {
                for (Missil tempMissil : misseisAtivos) {
                    if (tempMissil.getBounds().intersects(formaEnemy4)) {
                        tempMissil.setVisible(false);
                        tempEnemy4.sofrerDano(tempMissil.getDano());
                        if (!tempEnemy4.isVisible()) explosoes.add(new Explosao(tempEnemy4.getX(), tempEnemy4.getY(), formaEnemy4.width, formaEnemy4.height));
                    }
                }
            }

            for (TiroEnemy2 tempTiroE : tempEnemy4.getTiros()) {
                if (formaNave.intersects(tempTiroE.getBounds())) {
                    tempTiroE.setVisible(false);
                    if (!player.isInvulneravel() && !player.isTurbo) {
                        player.sofrerDano();
                        if (player.getVidas() <= 0) emJogo = false;
                    }
                }
            }
        }

        // --- SISTEMA DE COLETA (DROPS) ---
        for (Drop tempDrop : drops) {
            if (formaNave.intersects(tempDrop.getBounds())) {
                if (tempDrop.getTipo() == 1) player.coletarVida();
                if (tempDrop.getTipo() == 2) player.coletarMissil();
                if (tempDrop.getTipo() == 3) player.coletarTurbo();
                tempDrop.setVisible(false);
            }
        }

        checarColisaoChefao(formaNave, tiros, misseisAtivos);
    }

    // Calcula interseções matriciais separadas para a entidade de alta complexidade (Boss).
    private void checarColisaoChefao(Rectangle formaNave, ArrayList<Tiro> tiros, ArrayList<Missil> misseisAtivos) {
        if (chefao == null || !chefao.isVisible()) return;

        Rectangle formaChefao = chefao.getBounds();

        if (formaNave.intersects(formaChefao) && !player.isInvulneravel() && !player.isTurbo) {
            player.sofrerDano(2);
            if (player.getVidas() <= 0) emJogo = false;
        }

        for (Tiro tempTiro : tiros) {
            if (tempTiro.isVisible() && tempTiro.getBounds().intersects(formaChefao)) {
                tempTiro.setVisible(false);
                chefao.sofrerDano(1);
                if (!chefao.isVisible()) {
                    explosoes.add(new Explosao(chefao.getX(), chefao.getY(), formaChefao.width, formaChefao.height));
                    return;
                }
            }
        }

        if (misseisAtivos != null) {
            for (Missil tempMissil : misseisAtivos) {
                if (tempMissil.isVisible() && tempMissil.getBounds().intersects(formaChefao)) {
                    tempMissil.setVisible(false);
                    chefao.sofrerDano(5);
                    if (!chefao.isVisible()) {
                        explosoes.add(new Explosao(chefao.getX(), chefao.getY(), formaChefao.width, formaChefao.height));
                        return;
                    }
                }
            }
        }

        for (TiroChefao tiro : chefao.getTiros()) {
            if (tiro.isVisible() && formaNave.intersects(tiro.getBounds())) {
                tiro.setVisible(false);
                if (!player.isInvulneravel() && !player.isTurbo) {
                    player.sofrerDano(2);
                    if (player.getVidas() <= 0) emJogo = false;
                }
            }
        }
    }

    // ====================================================================
    // 6. HARDWARE (INPUTS)
    // ====================================================================

    // Mapeamento assíncrono de hardware (Input do Teclado).
    private class TecladoAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            player.keyPressed(e);

            // Gatilho de depuração (Debug Trigger) para forçar vitória imediata.
            if (e.getKeyCode() == KeyEvent.VK_V) {
                bossDerrotado = true;
                emJogo = false;
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            player.keyRelease(e);
        }
    }
}