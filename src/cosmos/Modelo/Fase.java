package cosmos.Modelo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Fase extends JPanel implements ActionListener {
    private ArrayList<Drop> drops;
    private Image iconeVidaHUD;
    private Image hudTemplateVida;
    private Image hudTemplateMissil;
    private Image hudTemplateTurbo;
    private Image iconeMissilHUD;
    private Image iconeTurboHUD;
    private Player player;
    private Image fundo;
    private Timer timer;
    private ArrayList<Enemy1> enemy1;
    private ArrayList<Stars> stars;
    private boolean emJogo;
    private ArrayList<Explosao> explosoes;
    private ArrayList<Enemy3> enemy3List;
    private ArrayList<Enemy2> enemy2List;
    private ArrayList<Enemy4> enemy4List;
    private Chefao chefao;
    private boolean chefaoCriado;
    private long tempoInicioJogo;
    private Image[] barrasVidaChefao;
    private Image fimJogoVenceu;
    private boolean bossDerrotado; // <--- ADICIONE ESTA PARA RASTREAR A VITÓRIA

    public Fase() {
        ImageIcon refIcoVida = new ImageIcon("res\\Vida.png");
        iconeVidaHUD = refIcoVida.getImage();
        ImageIcon refTempVida = new ImageIcon("res\\tampatelco.png");
        hudTemplateVida = refTempVida.getImage();
        ImageIcon refTempMissil = new ImageIcon("res\\missilTamplate.png");
        hudTemplateMissil = refTempMissil.getImage();
        ImageIcon refTempTurbo = new ImageIcon("res\\TurboTamplate.png");
        hudTemplateTurbo = refTempTurbo.getImage();
        ImageIcon refIcoMissil = new ImageIcon("res\\Misselico.png");
        iconeMissilHUD = refIcoMissil.getImage();
        ImageIcon refIcoTurbo = new ImageIcon("res\\TurboPowerup.png");
        iconeTurboHUD = refIcoTurbo.getImage();
        ImageIcon refFimVenceu = new ImageIcon("res\\fimdejogo_win.png");
        fimJogoVenceu = refFimVenceu.getImage();

        carregarBarrasVidaChefao();

        tempoInicioJogo = System.currentTimeMillis();
        chefaoCriado = false;
        chefao = null;

        setFocusable(true);
        setDoubleBuffered(true);

        drops = new ArrayList<Drop>();
        explosoes = new ArrayList<Explosao>();
        player = new Player();
        player.load();
        ImageIcon referencia = new ImageIcon("res\\Background.png");
        fundo = referencia.getImage();
        addKeyListener(new TecladoAdapter());
        inicializaInimigos();
        inicializaStars();
        emJogo = true;
        timer = new Timer(5, this);
        timer.start();
    }

    private void controlarChefao() {
        long tempoAtual = System.currentTimeMillis();

        if (!chefaoCriado && tempoAtual - tempoInicioJogo >= 60000) {
            chefao = new Chefao(0, 0);
            chefaoCriado = true;
            drops.clear();

            System.out.println("CHEFÃO APARECEU!");
        }

        if (chefao != null) {
            chefao.update(getWidth(), getHeight());

            if (!chefao.isVisible() && chefao.getTiros().isEmpty()) {
                chefao = null;
            }
        }
    }

    private void carregarBarrasVidaChefao() {
        barrasVidaChefao = new Image[6];

        barrasVidaChefao[0] = new ImageIcon("res\\VidaBoss.png").getImage();
        barrasVidaChefao[1] = new ImageIcon("res\\VidaBoss1Hit.png").getImage();
        barrasVidaChefao[2] = new ImageIcon("res\\VidaBoss2Hit.png").getImage();
        barrasVidaChefao[3] = new ImageIcon("res\\VidaBoss3Hit.png").getImage();
        barrasVidaChefao[4] = new ImageIcon("res\\VidaBoss4Hit.png").getImage();
        barrasVidaChefao[5] = new ImageIcon("res\\VidaBoss5Hit.png").getImage();
    }

    public void inicializaInimigos() {
        // PASSO 1: Instanciamos todas as listas na RAM para evitar NullPointerException
        enemy1 = new ArrayList<Enemy1>();
        enemy2List = new ArrayList<Enemy2>();
        enemy3List = new ArrayList<Enemy3>();
        enemy4List = new ArrayList<Enemy4>();

        // PASSO 2: Adicionamos apenas 5 naves para a largada do jogo
        // Como o total (5) é menor que 12, o gerenciarOndas() vai completar o resto automaticamente
        enemy1.add(new Enemy1(1024, 200));
        enemy1.add(new Enemy1(1150, 500));

        enemy2List.add(new Enemy2(1300, 350)); // Atirador

        enemy3List.add(new Enemy3(1450, 150)); // Kamikaze

        // Enemy4 (Torreta) nasce direto na sua posição fixa de combate na tela
        enemy4List.add(new Enemy4(850, 300));
    }

    private void gerenciarOndas() {

            // Conta a população atual de TODAS as listas combinadas
            int totalInimigos = enemy1.size() + enemy2List.size() + enemy3List.size() + enemy4List.size();

            // A Válvula Global: O limite máximo absoluto da tela é 12
            if (totalInimigos < 12) {
                // Sorteio para decidir qual nave de reforço vai entrar (Balanceamento)
                int sorteio = (int) (Math.random() * 100);

                if (sorteio < 50) {
                    // 50% de chance: Enemy1 (Básico)
                    int x = 1024 + (int) (Math.random() * 300);
                    int y = (int) (Math.random() * 650 + 30);
                    enemy1.add(new Enemy1(x, y));

                } else if (sorteio < 75) {
                    // 25% de chance: Enemy2 (Atirador)
                    int x = 1024 + (int) (Math.random() * 300);
                    int y = (int) (Math.random() * 650 + 30);
                    enemy2List.add(new Enemy2(x, y));

                } else if (sorteio < 90) {
                    // 15% de chance: Enemy3 (Kamikaze)
                    int x = 1024 + (int) (Math.random() * 300);
                    int y = (int) (Math.random() * 650 + 30);
                    enemy3List.add(new Enemy3(x, y));

                } else {
                    // 10% de chance: Enemy4 (Torreta Estática)
                    // Trava de segurança: Máximo de 2 torretas simultâneas para não bloquear a tela inteira
                    if (enemy4List.size() < 2) {
                        int x = 750 + (int) (Math.random() * 200);
                        int y = (int) (Math.random() * 500 + 100);
                        enemy4List.add(new Enemy4(x, y));
                    }
                }
            }
        }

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

    public void inicializaStars() {
        int coordenadas[] = new int[500];
        stars = new ArrayList<Stars>();
        for (int i = 0; i < coordenadas.length; i++) {
            int x = (int) (Math.random() * 1024 + 0);
            int y = (int) (Math.random() * 768 + 0);
            stars.add(new Stars(x, y));
        }
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D graficos = (Graphics2D) g;
        if (emJogo == true) {
            graficos.drawImage(fundo, 0, 0, null);
            for (int i = 0; i < stars.size(); i++) {
                Stars n = stars.get(i);
                graficos.drawImage(n.getImagem(), n.getX(), n.getY(), this);
            }
            for (int i = 0; i < explosoes.size(); i++) {
                Explosao e = explosoes.get(i);
                graficos.drawImage(e.getImagem(), e.getX(), e.getY(), e.getLarguraVisual(), e.getAlturaVisual(), this);
            }
            graficos.drawImage(player.getImagem(), player.getX(), player.getY(), this);

            ArrayList<Tiro> tiros = player.getTiros();
            for (int i = 0; i < tiros.size(); i++) {
                Tiro m = tiros.get(i);
                graficos.drawImage(m.getImagem(), m.getX(), m.getY(), this);
            }


            // Renderização dos Mísseis Ativos
            ArrayList<Missil> misseis = player.getMisseisAtivos();
            if (misseis != null) {
                for (int i = 0; i < misseis.size(); i++) {
                    Missil missil = misseis.get(i);
                    graficos.drawImage(missil.getImagem(), missil.getX(), missil.getY(), this);
                }
            }

            for (int i = 0; i < enemy1.size(); i++) {
                Enemy1 in = enemy1.get(i);
                graficos.drawImage(in.getImagem(), in.getX(), in.getY(), this);
            }

            for (int i = 0; i < enemy3List.size(); i++) {
                Enemy3 in3 = enemy3List.get(i);
                graficos.drawImage(in3.getImagem(), in3.getX(), in3.getY(), this);
            }

            for (int i = 0; i < drops.size(); i++) {
                Drop d = drops.get(i);
                graficos.drawImage(d.getImagem(), d.getX(), d.getY(), this);
            }

            for (int i = 0; i < enemy2List.size(); i++) {
                Enemy2 in2 = enemy2List.get(i);
                if (in2.isVisible()) {
                    graficos.drawImage(in2.getImagem(), in2.getX(), in2.getY(), this);
                }
                // Renderiza os tiros desse inimigo
                for (TiroEnemy2 tiroE : in2.getTiros()) {
                    graficos.drawImage(tiroE.getImagem(), tiroE.getX(), tiroE.getY(), this);
                }
            }

            for (int i = 0; i < enemy4List.size(); i++) {
                Enemy4 in4 = enemy4List.get(i);
                if (in4.isVisible()) {
                    graficos.drawImage(in4.getImagem(), in4.getX(), in4.getY(), this);
                }
                for (TiroEnemy2 tiroE : in4.getTiros()) {
                    graficos.drawImage(tiroE.getImagem(), tiroE.getX(), tiroE.getY(), this);
                }
            }

            desenharChefao(graficos);

            int alturaTemplate = hudTemplateVida.getHeight(null);
            graficos.drawImage(hudTemplateVida, 10, 10, 230, alturaTemplate, this);
            for (int i = 0; i < player.getVidas(); i++) {
                graficos.drawImage(iconeVidaHUD, 15 + (i * 30), 17, this);
            }
            graficos.drawImage(hudTemplateMissil, 450, 10, this);
            graficos.drawImage(iconeMissilHUD, 455, 20, this);
            graficos.setColor(Color.WHITE);
            graficos.setFont(new Font("Arial", Font.BOLD, 22));
            graficos.drawString(String.valueOf(player.getMisseis()), 500, 52);
            graficos.drawImage(hudTemplateTurbo, 750, 10, this);
            for (int i = 0; i < player.getTurbos(); i++) {
                graficos.drawImage(iconeTurboHUD, 755 + (i * 55), 30, this);
            }
        } else {
            // O JOGO ACABOU: Verifica se foi vitória ou derrota
            if (bossDerrotado) {
                // Estica a imagem de vitória para preencher a tela toda de forma limpa
                graficos.drawImage(fimJogoVenceu, 0, 0, 1024, 728, null);
            } else {
                // Estica a imagem de Game Over para preencher a tela toda de forma limpa
                ImageIcon fimJogoPerdeu = new ImageIcon("res\\fimdejogo.png");
                graficos.drawImage(fimJogoPerdeu.getImage(), 0, 0, 1024, 728, null);
            }
        }
        graficos.dispose();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        player.uptade();
        controlarChefao();
        gerenciarOndas();

        if (player.isTurbo) {
            timer.setDelay(2);
        } else {
            timer.setDelay(5);
        }

        for (int i = 0; i < stars.size(); i++) {
            Stars on = stars.get(i);
            if (on.isVisible()) {
                on.setModoTurbo(player.isTurbo);
                on.update();
            } else {
                stars.remove(i);
            }
        }

        for (int i = enemy1.size() - 1; i >= 0; i--) {
            Enemy1 in = enemy1.get(i);
            if (in.isVisible()) {
                in.update();
            } else {
                enemy1.remove(i);
            }
        }

        for (int i = enemy2List.size() - 1; i >= 0; i--) {
            Enemy2 in2 = enemy2List.get(i);
            in2.update(); // Atualiza a nave e os tiros dela

            // O GARBAGE COLLECTOR INTELIGENTE: Deleta apenas se a nave morreu E não há tiros na tela
            if (!in2.isVisible() && in2.getTiros().isEmpty()) {
                enemy2List.remove(i);
            }
        }

        for (int i = enemy3List.size() - 1; i >= 0; i--) {
            Enemy3 in3 = enemy3List.get(i);
            if (in3.isVisible()) {
                in3.update(player.getX(), player.getY());
            } else {
                enemy3List.remove(i);
            }
        }

        for (int i = enemy4List.size() - 1; i >= 0; i--) {
            Enemy4 in4 = enemy4List.get(i);
            in4.update();
            if (!in4.isVisible() && in4.getTiros().isEmpty()) {
                enemy4List.remove(i);
            }
        }

        ArrayList<Tiro> tiros = player.getTiros();
        for (int i = 0; i < tiros.size(); i++) {
            Tiro m = tiros.get(i);
            if (m.isVisible()) {
                m.update();
                if (player.isTurbo) {
                    tiros.get(i).setVELOCIDADE(-1);
                } else {
                    tiros.get(i).setVELOCIDADE(3);
                }
            } else {
                tiros.remove(i);
            }
        }

        // Atualização dos Mísseis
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

        if (chefao != null && !chefao.isVisible() && chefao.getHitsRecebidos() >= 100) {
            bossDerrotado = true;
            emJogo = false; // Encerra o loop de combate paralisando o motor
        }

        checarColisoes();
        repaint();
    }

    private void checarColisaoChefao(Rectangle formaNave, ArrayList<Tiro> tiros, ArrayList<Missil> misseisAtivos) {
        if (chefao == null) return;

        if (chefao.isVisible()) {
            Rectangle formaChefao = chefao.getBounds();

            if (formaNave.intersects(formaChefao)) {
                if (!player.isInvulneravel() && !player.isTurbo) {
                    player.sofrerDano(2);

                    if (player.getVidas() <= 0) {
                        emJogo = false;
                    }
                }
            }

            for (int i = 0; i < tiros.size(); i++) {
                Tiro tempTiro = tiros.get(i);

                if (tempTiro.isVisible() && tempTiro.getBounds().intersects(formaChefao)) {
                    tempTiro.setVisible(false);
                    chefao.sofrerDano(1);

                    if (!chefao.isVisible()) {
                        explosoes.add(new Explosao(
                                chefao.getX(),
                                chefao.getY(),
                                formaChefao.width,
                                formaChefao.height
                        ));
                        return;
                    }
                }
            }

            if (misseisAtivos != null) {
                for (int i = 0; i < misseisAtivos.size(); i++) {
                    Missil tempMissil = misseisAtivos.get(i);

                    if (tempMissil.isVisible() && tempMissil.getBounds().intersects(formaChefao)) {
                        tempMissil.setVisible(false);
                        chefao.sofrerDano(5);

                        if (!chefao.isVisible()) {
                            explosoes.add(new Explosao(
                                    chefao.getX(),
                                    chefao.getY(),
                                    formaChefao.width,
                                    formaChefao.height
                            ));
                            return;
                        }
                    }
                }
            }
        }

        for (TiroChefao tiro : chefao.getTiros()) {
            if (tiro.isVisible() && formaNave.intersects(tiro.getBounds())) {
                tiro.setVisible(false);

                if (!player.isInvulneravel() && !player.isTurbo) {
                    player.sofrerDano(2);

                    if (player.getVidas() <= 0) {
                        emJogo = false;
                    }
                }
            }
        }
    }

    private void reiniciarJogo() {
        timer.stop(); // Para a engine atual

        // Reseta as variáveis de estado para o valor inicial
        this.emJogo = true;
        this.bossDerrotado = false;
        this.chefaoCriado = false;
        this.chefao = null;
        this.tempoInicioJogo = System.currentTimeMillis();

        // Recria os objetos limpando o lixo da RAM
        player = new Player();
        player.load();

        drops = new ArrayList<Drop>();
        explosoes = new ArrayList<Explosao>();

        inicializaInimigos(); // Recria a frota inicial
        inicializaStars();    // Recria as estrelas

        timer.start(); // Religa o motor gráfico
        System.out.println("COSMOS REINICIADO COM SUCESSO!");
    }

    public void checarColisoes() {
        Rectangle formaNave = player.getBounds();
        Rectangle formaEnemy1;
        Rectangle formaTiro;

        // ===============================================
        // 1. COLISÕES DO ENEMY 1 (BÁSICO)
        // ===============================================
        for (int i = 0; i < enemy1.size(); i++) {
            Enemy1 tempEnemy1 = enemy1.get(i);
            formaEnemy1 = tempEnemy1.getBounds();

            // Nave vs Enemy1
            if (formaNave.intersects(formaEnemy1)) {
                if (player.isTurbo) {
                    tempEnemy1.setVisible(false);
                    explosoes.add(new Explosao(tempEnemy1.getX(), tempEnemy1.getY(), formaEnemy1.width, formaEnemy1.height));
                    int sorteio = (int) (Math.random() * 100);
                    if (sorteio < 5) drops.add(new Drop(tempEnemy1.getX(), tempEnemy1.getY(), 1));
                    else if (sorteio >= 5 && sorteio < 20) drops.add(new Drop(tempEnemy1.getX(), tempEnemy1.getY(), 2));
                    else if (sorteio >= 20 && sorteio < 30) drops.add(new Drop(tempEnemy1.getX(), tempEnemy1.getY(), 3));
                } else {
                    if (!player.isInvulneravel()) {
                        player.sofrerDano();
                        tempEnemy1.setVisible(false);
                        explosoes.add(new Explosao(tempEnemy1.getX(), tempEnemy1.getY(), formaEnemy1.width, formaEnemy1.height));
                        if (player.getVidas() <= 0) emJogo = false;
                    }
                }
            }
        }

        // Tiros Normais vs Enemy1
        ArrayList<Tiro> tiros = player.getTiros();
        for (int i = 0; i < tiros.size(); i++) {
            Tiro tempTiro = tiros.get(i);
            formaTiro = tempTiro.getBounds();

            for (int j = 0; j < enemy1.size(); j++) {
                Enemy1 tempEnemy1 = enemy1.get(j);
                formaEnemy1 = tempEnemy1.getBounds();

                if (formaTiro.intersects(formaEnemy1)) {
                    tempEnemy1.setVisible(false);
                    tempTiro.setVisible(false);
                    explosoes.add(new Explosao(tempEnemy1.getX(), tempEnemy1.getY(), formaEnemy1.width, formaEnemy1.height));

                    int sorteio = (int) (Math.random() * 100);
                    if (sorteio < 5) drops.add(new Drop(tempEnemy1.getX(), tempEnemy1.getY(), 1));
                    else if (sorteio >= 5 && sorteio < 20) drops.add(new Drop(tempEnemy1.getX(), tempEnemy1.getY(), 2));
                    else if (sorteio >= 20 && sorteio < 30) drops.add(new Drop(tempEnemy1.getX(), tempEnemy1.getY(), 3));
                }
            }
        }

        // Mísseis vs Enemy1
        ArrayList<Missil> misseisAtivos = player.getMisseisAtivos();
        if (misseisAtivos != null) {
            for (int k = 0; k < misseisAtivos.size(); k++) {
                Missil tempMissil = misseisAtivos.get(k);
                Rectangle formaMissil = tempMissil.getBounds();

                for (int j = 0; j < enemy1.size(); j++) {
                    Enemy1 tempEnemy1 = enemy1.get(j);
                    formaEnemy1 = tempEnemy1.getBounds();

                    if (formaMissil.intersects(formaEnemy1)) {
                        tempMissil.setVisible(false);
                        tempEnemy1.setVisible(false);
                        explosoes.add(new Explosao(tempEnemy1.getX(), tempEnemy1.getY(), formaEnemy1.width, formaEnemy1.height));

                        int sorteio = (int) (Math.random() * 100);
                        if (sorteio < 5) drops.add(new Drop(tempEnemy1.getX(), tempEnemy1.getY(), 1));
                        else if (sorteio >= 5 && sorteio < 20) drops.add(new Drop(tempEnemy1.getX(), tempEnemy1.getY(), 2));
                        else if (sorteio >= 20 && sorteio < 30) drops.add(new Drop(tempEnemy1.getX(), tempEnemy1.getY(), 3));
                    }
                }
            }
        }

        // ===============================================
// COLISÕES DO ENEMY 2 (ATIRADOR)
// ===============================================
        for (int i = 0; i < enemy2List.size(); i++) {
            Enemy2 tempEnemy2 = enemy2List.get(i);
            Rectangle formaEnemy2 = tempEnemy2.getBounds();

            // 4.1 Player vs Enemy2 (Nave)
            if (tempEnemy2.isVisible() && formaNave.intersects(formaEnemy2)) {
                if (player.isTurbo) {
                    tempEnemy2.setVisible(false);
                    explosoes.add(new Explosao(tempEnemy2.getX(), tempEnemy2.getY(), formaEnemy2.width, formaEnemy2.height));

                    // A MÁGICA DOS DROPS AQUI:
                    int sorteio = (int) (Math.random() * 100);
                    if (sorteio < 5) drops.add(new Drop(tempEnemy2.getX(), tempEnemy2.getY(), 1));
                    else if (sorteio >= 5 && sorteio < 20) drops.add(new Drop(tempEnemy2.getX(), tempEnemy2.getY(), 2));
                    else if (sorteio >= 20 && sorteio < 30) drops.add(new Drop(tempEnemy2.getX(), tempEnemy2.getY(), 3));

                } else if (!player.isInvulneravel()) {
                    player.sofrerDano();
                    tempEnemy2.setVisible(false);
                    explosoes.add(new Explosao(tempEnemy2.getX(), tempEnemy2.getY(), formaEnemy2.width, formaEnemy2.height));
                    if (player.getVidas() <= 0) emJogo = false;
                }
            }

            // 4.2 Player vs Tiros do Enemy2
            ArrayList<TiroEnemy2> tirosInimigos = tempEnemy2.getTiros();
            for (int j = 0; j < tirosInimigos.size(); j++) {
                TiroEnemy2 tempTiroE = tirosInimigos.get(j);
                Rectangle formaTiroE = tempTiroE.getBounds();

                if (formaNave.intersects(formaTiroE)) {
                    tempTiroE.setVisible(false); // O tiro some
                    if (!player.isInvulneravel() && !player.isTurbo) {
                        player.sofrerDano();
                        if (player.getVidas() <= 0) emJogo = false;
                    }
                }
            }

            // 4.3 Tiros do Player vs Enemy2
            if (tempEnemy2.isVisible()) {
                for (int j = 0; j < tiros.size(); j++) {
                    Tiro tempTiro = tiros.get(j);
                    if (tempTiro.getBounds().intersects(formaEnemy2)) {
                        tempTiro.setVisible(false);
                        tempEnemy2.setVisible(false);
                        explosoes.add(new Explosao(tempEnemy2.getX(), tempEnemy2.getY(), formaEnemy2.width, formaEnemy2.height));
                    }
                }
            }
        }

        // ===============================================
        // 2. COLISÕES DO ENEMY 3 (KAMIKAZE COM HP)
        // ===============================================
        for (int i = 0; i < enemy3List.size(); i++) {
            Enemy3 tempEnemy3 = enemy3List.get(i);
            Rectangle formaEnemy3 = tempEnemy3.getBounds();

            // Nave vs Enemy3
            if (formaNave.intersects(formaEnemy3)) {
                if (player.isTurbo) {
                    tempEnemy3.sofrerDano(999);
                    explosoes.add(new Explosao(tempEnemy3.getX(), tempEnemy3.getY(), formaEnemy3.width, formaEnemy3.height));
                    int sorteio = (int) (Math.random() * 100);
                    if (sorteio < 5) drops.add(new Drop(tempEnemy3.getX(), tempEnemy3.getY(), 1));
                    else if (sorteio >= 5 && sorteio < 20) drops.add(new Drop(tempEnemy3.getX(), tempEnemy3.getY(), 2));
                    else if (sorteio >= 20 && sorteio < 30) drops.add(new Drop(tempEnemy3.getX(), tempEnemy3.getY(), 3));
                } else if (!player.isInvulneravel()) {
                    player.sofrerDano();
                    tempEnemy3.sofrerDano(999);
                    explosoes.add(new Explosao(tempEnemy3.getX(), tempEnemy3.getY(), formaEnemy3.width, formaEnemy3.height));
                    if (player.getVidas() <= 0) emJogo = false;
                }
            }

            // Tiros Normais vs Enemy3
            for (int j = 0; j < tiros.size(); j++) {
                Tiro tempTiro = tiros.get(j);
                formaTiro = tempTiro.getBounds();

                if (formaTiro.intersects(formaEnemy3)) {
                    tempTiro.setVisible(false);
                    tempEnemy3.sofrerDano(1);

                    if (!tempEnemy3.isVisible()) {
                        explosoes.add(new Explosao(tempEnemy3.getX(), tempEnemy3.getY(), formaEnemy3.width, formaEnemy3.height));
                        int sorteio = (int) (Math.random() * 100);
                        if (sorteio < 5) drops.add(new Drop(tempEnemy3.getX(), tempEnemy3.getY(), 1));
                        else if (sorteio >= 5 && sorteio < 20) drops.add(new Drop(tempEnemy3.getX(), tempEnemy3.getY(), 2));
                        else if (sorteio >= 20 && sorteio < 30) drops.add(new Drop(tempEnemy3.getX(), tempEnemy3.getY(), 3));
                    }
                }
            }



            // Mísseis vs Enemy3
            if (misseisAtivos != null) {
                for (int k = 0; k < misseisAtivos.size(); k++) {
                    Missil tempMissil = misseisAtivos.get(k);
                    Rectangle formaMissil = tempMissil.getBounds();

                    if (formaMissil.intersects(formaEnemy3)) {
                        tempMissil.setVisible(false);
                        tempEnemy3.sofrerDano(tempMissil.getDano());

                        if (!tempEnemy3.isVisible()) {
                            explosoes.add(new Explosao(tempEnemy3.getX(), tempEnemy3.getY(), formaEnemy3.width, formaEnemy3.height));
                            int sorteio = (int) (Math.random() * 100);
                            if (sorteio < 5) drops.add(new Drop(tempEnemy3.getX(), tempEnemy3.getY(), 1));
                            else if (sorteio >= 5 && sorteio < 20) drops.add(new Drop(tempEnemy3.getX(), tempEnemy3.getY(), 2));
                            else if (sorteio >= 20 && sorteio < 30) drops.add(new Drop(tempEnemy3.getX(), tempEnemy3.getY(), 3));
                        }
                    }
                }
            }
        }

        // ===============================================
        // 3. COLETA DE DROPS PELO JOGADOR
        // ===============================================
        for (int i = 0; i < drops.size(); i++) {
            Drop tempDrop = drops.get(i);
            Rectangle formaDrop = tempDrop.getBounds();

            if (formaNave.intersects(formaDrop)) {
                if (tempDrop.getTipo() == 1) player.coletarVida();
                if (tempDrop.getTipo() == 2) player.coletarMissil();
                if (tempDrop.getTipo() == 3) player.coletarTurbo();
                tempDrop.setVisible(false);
            }
        }
        // ===============================================
        // 5. COLISÕES DO ENEMY 4 (TORRETA COM HP)
        // ===============================================
        for (int i = 0; i < enemy4List.size(); i++) {
            Enemy4 tempEnemy4 = enemy4List.get(i);
            Rectangle formaEnemy4 = tempEnemy4.getBounds();

            // Nave do Player bate no Enemy4
            if (tempEnemy4.isVisible() && formaNave.intersects(formaEnemy4)) {
                if (player.isTurbo) {
                    tempEnemy4.sofrerDano(999);
                    explosoes.add(new Explosao(tempEnemy4.getX(), tempEnemy4.getY(), formaEnemy4.width, formaEnemy4.height));

                    // A MÁGICA DOS DROPS AQUI:
                    int sorteio = (int) (Math.random() * 100);
                    if (sorteio < 5) drops.add(new Drop(tempEnemy4.getX(), tempEnemy4.getY(), 1));
                    else if (sorteio >= 5 && sorteio < 20) drops.add(new Drop(tempEnemy4.getX(), tempEnemy4.getY(), 2));
                    else if (sorteio >= 20 && sorteio < 30) drops.add(new Drop(tempEnemy4.getX(), tempEnemy4.getY(), 3));

                } else if (!player.isInvulneravel()) {
                    player.sofrerDano();
                    tempEnemy4.sofrerDano(999);
                    explosoes.add(new Explosao(tempEnemy4.getX(), tempEnemy4.getY(), formaEnemy4.width, formaEnemy4.height));
                    if (player.getVidas() <= 0) emJogo = false;
                }
            }

            // Tiros do Player acertam o Enemy4
            if (tempEnemy4.isVisible()) {
                for (int j = 0; j < tiros.size(); j++) {
                    Tiro tempTiro = tiros.get(j);
                    if (tempTiro.getBounds().intersects(formaEnemy4)) {
                        tempTiro.setVisible(false);
                        tempEnemy4.sofrerDano(1);
                        if (!tempEnemy4.isVisible()) {
                            explosoes.add(new Explosao(tempEnemy4.getX(), tempEnemy4.getY(), formaEnemy4.width, formaEnemy4.height));
                            // Opcional: Adicione a loteria (RNG) de Drops aqui
                        }
                    }
                }
            }

            // Mísseis do Player acertam o Enemy4
            if (tempEnemy4.isVisible() && misseisAtivos != null) {
                for (int k = 0; k < misseisAtivos.size(); k++) {
                    Missil tempMissil = misseisAtivos.get(k);
                    if (tempMissil.getBounds().intersects(formaEnemy4)) {
                        tempMissil.setVisible(false);
                        tempEnemy4.sofrerDano(tempMissil.getDano());
                        if (!tempEnemy4.isVisible()) {
                            explosoes.add(new Explosao(tempEnemy4.getX(), tempEnemy4.getY(), formaEnemy4.width, formaEnemy4.height));
                        }
                    }
                }
            }

            // Tiros do Enemy4 acertam o Player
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

        checarColisaoChefao(formaNave, tiros, misseisAtivos);

    }

    private class TecladoAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            player.keyPressed(e);

            // --- GATILHO DE DEPURAÇÃO (DEBUG TRIGGER) ---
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