package view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

import model.Cidade;
import model.ListaCidades;
import model.Previsao;
import model.PrevisaoCidade;
import model.MapeadorDeCodigos;
import model.parse.XStreamParser;
import model.service.PrevisaoDoTempo;

public class AppPrevisaoDoTempo extends JFrame {

   
    private static final Color COLOR_BG = new Color(18, 24, 38);      
    private static final Color COLOR_CARD_BG = new Color(30, 41, 59); 
    private static final Color COLOR_TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color COLOR_TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color COLOR_ACCENT = new Color(59, 130, 246); 
    private JTextField txtSearch;
    private JButton btnSearch;
    private JComboBox<Cidade> comboCidades;
    private DefaultComboBoxModel<Cidade> comboModel;

    private JPanel panelContent;
    private JLabel lblLoadingStatus;
    
   
    private GradientCardPanel panelToday;
    private JLabel lblTodayCity;
    private JLabel lblTodayDate;
    private JLabel lblTodayIcon;
    private JLabel lblTodayDesc;
    private JLabel lblTodayTempMax;
    private JLabel lblTodayTempMin;
    private JLabel lblTodayIuvVal;
    private JPanel panelIuvBadge;
    private JLabel lblIuvBadgeText;

 
    private JPanel panelForecastGrid;

    public AppPrevisaoDoTempo() {
        super("App de Clima - CPTEC / INPE");
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 680);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout());

   
        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        panelTop.setBackground(COLOR_BG);
        panelTop.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));

        JLabel lblSearch = new JLabel("Cidade:");
        lblSearch.setForeground(COLOR_TEXT_PRIMARY);
        lblSearch.setFont(new Font("SansSerif", Font.BOLD, 14));

        txtSearch = new JTextField(15);
        txtSearch.setBackground(new Color(30, 41, 59));
        txtSearch.setForeground(Color.WHITE);
        txtSearch.setCaretColor(Color.WHITE);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        txtSearch.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtSearch.setText("Machado"); 

        btnSearch = new JButton("Buscar");
        btnSearch.setBackground(COLOR_ACCENT);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);
        btnSearch.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSearch.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));

        comboModel = new DefaultComboBoxModel<>();
        comboCidades = new JComboBox<>(comboModel);
        comboCidades.setBackground(new Color(30, 41, 59));
        comboCidades.setForeground(Color.WHITE);
        comboCidades.setFont(new Font("SansSerif", Font.PLAIN, 13));
        comboCidades.setPreferredSize(new Dimension(220, 30));
        
       
        comboCidades.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Cidade) {
                    Cidade c = (Cidade) value;
                    setText(c.getNome() + " (" + c.getUf() + ")");
                }
                return this;
            }
        });

        panelTop.add(lblSearch);
        panelTop.add(txtSearch);
        panelTop.add(btnSearch);
        panelTop.add(new JLabel("  |  "));
        panelTop.add(comboCidades);

        add(panelTop, BorderLayout.NORTH);

        panelContent = new JPanel();
        panelContent.setBackground(COLOR_BG);
        panelContent.setLayout(new BoxLayout(panelContent, BoxLayout.Y_AXIS));
        panelContent.setBorder(new EmptyBorder(20, 25, 20, 25));

      
        lblLoadingStatus = new JLabel("Inicializando aplicativo...");
        lblLoadingStatus.setForeground(COLOR_TEXT_SECONDARY);
        lblLoadingStatus.setFont(new Font("SansSerif", Font.ITALIC, 14));
        lblLoadingStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
       
        setupTodayPanel();
        
   
        panelContent.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel lblSectionTitle = new JLabel("Previsão para os Próximos Dias");
        lblSectionTitle.setForeground(COLOR_TEXT_PRIMARY);
        lblSectionTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblSectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel panelTitleWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTitleWrapper.setBackground(COLOR_BG);
        panelTitleWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panelTitleWrapper.add(lblSectionTitle);
        panelContent.add(panelTitleWrapper);
        panelContent.add(Box.createRigidArea(new Dimension(0, 10)));

      
        panelForecastGrid = new JPanel(new GridLayout(1, 6, 12, 0));
        panelForecastGrid.setBackground(COLOR_BG);
        
        JScrollPane scrollPane = new JScrollPane(panelContent);
        scrollPane.setBorder(null);
        scrollPane.setBackground(COLOR_BG);
        scrollPane.getViewport().setBackground(COLOR_BG);
        add(scrollPane, BorderLayout.CENTER);

      
        btnSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarCidades(txtSearch.getText().trim());
            }
        });

        txtSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarCidades(txtSearch.getText().trim());
            }
        });

        comboCidades.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Cidade selecionada = (Cidade) comboCidades.getSelectedItem();
                if (selecionada != null) {
                    carregarPrevisao(selecionada);
                }
            }
        });

   
        buscarCidades("Machado");
    }

    private void setupTodayPanel() {
        panelToday = new GradientCardPanel(
            new Color(59, 130, 246), new Color(29, 78, 216)
        );
        panelToday.setLayout(new GridBagLayout());
        panelToday.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        panelToday.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        panelToday.setMinimumSize(new Dimension(300, 230));
        panelToday.setPreferredSize(new Dimension(800, 230));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 5, 5, 5);

 
        JPanel panelLeft = new JPanel();
        panelLeft.setOpaque(false);
        panelLeft.setLayout(new BoxLayout(panelLeft, BoxLayout.Y_AXIS));

        lblTodayCity = new JLabel("Cidade (UF)");
        lblTodayCity.setForeground(Color.WHITE);
        lblTodayCity.setFont(new Font("SansSerif", Font.BOLD, 26));

        lblTodayDate = new JLabel("Carregando data...");
        lblTodayDate.setForeground(new Color(241, 245, 249, 200));
        lblTodayDate.setFont(new Font("SansSerif", Font.PLAIN, 14));

        lblTodayDesc = new JLabel("Condição Climática");
        lblTodayDesc.setForeground(new Color(241, 245, 249));
        lblTodayDesc.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTodayDesc.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));

        panelLeft.add(lblTodayCity);
        panelLeft.add(Box.createRigidArea(new Dimension(0, 2)));
        panelLeft.add(lblTodayDate);
        panelLeft.add(lblTodayDesc);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        gbc.weighty = 1.0;
        panelToday.add(panelLeft, gbc);

        
        lblTodayIcon = new JLabel(new WeatherIconPainter("UNKNOWN", 120));
        lblTodayIcon.setHorizontalAlignment(JLabel.CENTER);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        panelToday.add(lblTodayIcon, gbc);

        JPanel panelRight = new JPanel();
        panelRight.setOpaque(false);
        panelRight.setLayout(new BoxLayout(panelRight, BoxLayout.Y_AXIS));

 
        JPanel panelTemps = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelTemps.setOpaque(false);

        lblTodayTempMax = new JLabel("Máx: --°");
        lblTodayTempMax.setForeground(new Color(254, 202, 202)); // Vermelho claro
        lblTodayTempMax.setFont(new Font("SansSerif", Font.BOLD, 22));

        lblTodayTempMin = new JLabel("Min: --°");
        lblTodayTempMin.setForeground(new Color(191, 219, 254)); // Azul claro
        lblTodayTempMin.setFont(new Font("SansSerif", Font.BOLD, 22));
        
        panelTemps.add(lblTodayTempMin);
        panelTemps.add(lblTodayTempMax);

    
        JPanel panelIuv = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        panelIuv.setOpaque(false);
        
        JLabel lblIuvTitle = new JLabel("Índice UV:");
        lblIuvTitle.setForeground(new Color(241, 245, 249, 200));
        lblIuvTitle.setFont(new Font("SansSerif", Font.PLAIN, 14));

        lblTodayIuvVal = new JLabel("-");
        lblTodayIuvVal.setForeground(Color.WHITE);
        lblTodayIuvVal.setFont(new Font("SansSerif", Font.BOLD, 15));

        panelIuvBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
        };
        panelIuvBadge.setOpaque(false);
        panelIuvBadge.setBackground(new Color(71, 85, 105));
        panelIuvBadge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        
        lblIuvBadgeText = new JLabel("N/A");
        lblIuvBadgeText.setForeground(Color.WHITE);
        lblIuvBadgeText.setFont(new Font("SansSerif", Font.BOLD, 12));
        panelIuvBadge.add(lblIuvBadgeText);

        panelIuv.add(lblIuvTitle);
        panelIuv.add(lblTodayIuvVal);
        panelIuv.add(panelIuvBadge);

        panelRight.add(Box.createVerticalGlue());
        panelRight.add(panelTemps);
        panelRight.add(Box.createRigidArea(new Dimension(0, 8)));
        panelRight.add(panelIuv);
        panelRight.add(Box.createVerticalGlue());

        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0.4;
        panelToday.add(panelRight, gbc);

        panelContent.add(panelToday);
    }

  
    private void buscarCidades(final String nomeCidade) {
        if (nomeCidade.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, digite o nome de uma cidade para pesquisar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        lblLoadingStatus.setText("Buscando cidades para: " + nomeCidade + "...");
        btnSearch.setEnabled(false);

        
        SwingWorker<ListaCidades, Void> worker = new SwingWorker<ListaCidades, Void>() {
            @Override
            protected ListaCidades doInBackground() throws Exception {
                String xml = PrevisaoDoTempo.cidades(nomeCidade);
                XStreamParser<PrevisaoCidade, ListaCidades> parser = new XStreamParser<>();
                return parser.cidades(xml);
            }

            @Override
            protected void done() {
                try {
                    ListaCidades lista = get();
                    comboModel.removeAllElements();
                    
                    if (lista != null && lista.getCidades() != null && !lista.getCidades().isEmpty()) {
                        for (Cidade c : lista.getCidades()) {
                            comboModel.addElement(c);
                        }
                        comboCidades.setEnabled(true);
                     
                        int selectedIndex = 0;
                        for (int i = 0; i < comboModel.getSize(); i++) {
                            Cidade c = comboModel.getElementAt(i);
                            if (c.getNome().equalsIgnoreCase("Machado") && c.getUf().equalsIgnoreCase("MG")) {
                                selectedIndex = i;
                                break;
                            }
                        }
                        comboCidades.setSelectedIndex(selectedIndex);
                    } else {
                        comboCidades.setEnabled(false);
                        lblLoadingStatus.setText("Nenhuma cidade encontrada para: " + nomeCidade);
                        JOptionPane.showMessageDialog(AppPrevisaoDoTempo.this, 
                            "Nenhuma cidade encontrada para '" + nomeCidade + "'. Tente outro nome.", 
                            "Aviso", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    lblLoadingStatus.setText("Erro de conexão ou parse de cidades.");
                    JOptionPane.showMessageDialog(AppPrevisaoDoTempo.this, 
                        "Erro de conexão com a API do CPTEC/INPE: " + ex.getMessage(), 
                        "Erro", JOptionPane.ERROR_MESSAGE);
                } finally {
                    btnSearch.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    
    private void carregarPrevisao(final Cidade cidade) {
        lblLoadingStatus.setText("Carregando previsão para " + cidade.getNome() + " (" + cidade.getUf() + ")...");
        panelForecastGrid.removeAll();
        panelForecastGrid.revalidate();
        panelForecastGrid.repaint();

        SwingWorker<PrevisaoCidade, Void> worker = new SwingWorker<PrevisaoCidade, Void>() {
            @Override
            protected PrevisaoCidade doInBackground() throws Exception {
                String xml = PrevisaoDoTempo.previsoesParaSeteDias(cidade.getId());
                XStreamParser<PrevisaoCidade, ListaCidades> parser = new XStreamParser<>();
                return parser.previsao(xml);
            }

            @Override
            protected void done() {
                try {
                    PrevisaoCidade previsaoCidade = get();
                    if (previsaoCidade != null && previsaoCidade.getPrevisoes() != null && !previsaoCidade.getPrevisoes().isEmpty()) {
                        atualizarInterface(cidade, previsaoCidade);
                        lblLoadingStatus.setText("Dados carregados com sucesso.");
                    } else {
                        lblLoadingStatus.setText("Sem dados de previsão disponíveis para esta cidade.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    lblLoadingStatus.setText("Erro ao obter previsão climática.");
                    JOptionPane.showMessageDialog(AppPrevisaoDoTempo.this, 
                        "Erro ao carregar a previsão de 7 dias: " + ex.getMessage(), 
                        "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

   
    private void atualizarInterface(Cidade cidade, PrevisaoCidade previsaoCidade) {
    
        Previsao hoje = previsaoCidade.getPrevisoes().get(0);
        String tempoSigla = hoje.getTempo();
        //tempoSigla = "cl";
        
        String condicaoDesc = MapeadorDeCodigos.getDescricao(tempoSigla);
        String categoria = MapeadorDeCodigos.getCategoria(tempoSigla);

   
        lblTodayCity.setText(cidade.getNome().toUpperCase() + " - " + cidade.getUf().toUpperCase());
        lblTodayDate.setText("Previsão para hoje, " + formatarData(hoje.getDia(), true));
        lblTodayDesc.setText(condicaoDesc);
        lblTodayTempMax.setText(hoje.getMaxima() + "°C");
        lblTodayTempMin.setText(hoje.getMinima() + "°C");
        lblTodayIuvVal.setText(hoje.getIuv());


        lblTodayIcon.setIcon(new WeatherIconPainter(categoria, 130));

        double iuv = 0;
        try {
            iuv = Double.parseDouble(hoje.getIuv());
        } catch (NumberFormatException nfe) {}
        atualizarIuvBadge(iuv);


        atualizarTodayGradient(categoria);

     
        panelForecastGrid.removeAll();
        

        int numPrevisoes = previsaoCidade.getPrevisoes().size();
        panelForecastGrid.setLayout(new GridLayout(1, numPrevisoes - 1, 12, 0));

        for (int i = 1; i < numPrevisoes; i++) {
            Previsao p = previsaoCidade.getPrevisoes().get(i);
            panelForecastGrid.add(criarCardPrevisaoDia(p));
        }

        panelContent.add(panelForecastGrid);
        panelContent.revalidate();
        panelContent.repaint();
    }

  
    private JPanel criarCardPrevisaoDia(Previsao p) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                
                g2.setColor(new Color(51, 65, 85));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

   
        JLabel lblDate = new JLabel(formatarData(p.getDia(), false));
        lblDate.setForeground(COLOR_TEXT_PRIMARY);
        lblDate.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblDate.setAlignmentX(Component.CENTER_ALIGNMENT);

       
        String categoria = MapeadorDeCodigos.getCategoria(p.getTempo());
        JLabel lblIcon = new JLabel(new WeatherIconPainter(categoria, 55));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblIcon.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

       
        JLabel lblTemp = new JLabel(p.getMinima() + "° / " + p.getMaxima() + "°");
        lblTemp.setForeground(Color.WHITE);
        lblTemp.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTemp.setAlignmentX(Component.CENTER_ALIGNMENT);

    
        String desc = MapeadorDeCodigos.getDescricao(p.getTempo());
        JLabel lblDesc = new JLabel(abreviarDescricao(desc));
        lblDesc.setForeground(COLOR_TEXT_SECONDARY);
        lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblDesc.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setToolTipText(desc); 

        card.add(lblDate);
        card.add(lblIcon);
        card.add(lblTemp);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(lblDesc);

        return card;
    }

    private String formatarData(String dataRaw, boolean completa) {
        try {
            LocalDate date = LocalDate.parse(dataRaw);
            Locale localePtBr = new Locale("pt", "BR");
            
            if (completa) { 
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", localePtBr);
                String formatted = date.format(formatter);
                return formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
            } else {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("eee, dd/MM", localePtBr);
                String formatted = date.format(formatter);
                return formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
            }
        } catch (Exception e) {
            return dataRaw;
        }
    }

    private String abreviarDescricao(String desc) {
        if (desc.length() > 20) {
            return desc.substring(0, 17) + "...";
        }
        return desc;
    }

    private void atualizarIuvBadge(double iuv) {
        Color badgeColor;
        String desc;
        
        if (iuv <= 2.9) {
            badgeColor = new Color(34, 197, 94); 
            desc = "Baixo";
        } else if (iuv <= 5.9) {
            badgeColor = new Color(234, 179, 8); 
            desc = "Moderado";
        } else if (iuv <= 7.9) {
            badgeColor = new Color(249, 115, 22); 
            desc = "Alto";
        } else if (iuv <= 10.9) {
            badgeColor = new Color(239, 68, 68); 
            desc = "Muito Alto";
        } else {
            badgeColor = new Color(168, 85, 247);
            desc = "Extremo";
        }
        
        panelIuvBadge.setBackground(badgeColor);
        lblIuvBadgeText.setText(desc);
    }

    private void atualizarTodayGradient(String categoria) {
        Color c1;
        Color c2;

        switch (categoria) {
            case "SUNNY":
                c1 = new Color(59, 130, 246); 
                c2 = new Color(29, 78, 216); 
                break;
            case "CLOUDY":
                c1 = new Color(71, 85, 105);  
                c2 = new Color(30, 41, 59);
                break;
            case "RAINY":
                c1 = new Color(51, 65, 85);  
                c2 = new Color(15, 23, 42);   
                break;
            case "STORM":
                c1 = new Color(76, 29, 149);  
                c2 = new Color(15, 23, 42);   
                break;
            case "SNOW":
                c1 = new Color(148, 163, 184); 
                c2 = new Color(71, 85, 105); 
                break;
            default:
                c1 = new Color(30, 41, 59);    
                c2 = new Color(15, 23, 42);    
                break;
        }

        panelToday.setGradientColors(c1, c2);
    }


    private static class GradientCardPanel extends JPanel {
        private Color color1;
        private Color color2;

        public GradientCardPanel(Color c1, Color c2) {
            this.color1 = c1;
            this.color2 = c2;
            setOpaque(false);
        }

        public void setGradientColors(Color c1, Color c2) {
            this.color1 = c1;
            this.color2 = c2;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
           
            GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            
            g2.setColor(new Color(255, 255, 255, 40));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

            g2.dispose();
        }
    }
}
