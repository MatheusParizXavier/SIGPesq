package interface_bd;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author mathe
 */
public class Tela_Produções extends javax.swing.JFrame {

    /**
     * Creates new form Tela_Produções
     */
    private static final String PROJETO_INICIAL = "Clique em \"Buscar projetos\"...";
    private static final String PLACEHOLDER_PROJETO = "Selecione um Projeto...";

    public Tela_Produções() {
        initComponents();

        // A tabela producao_cientifica guarda a DATA de publicação (coluna dataPublicacao).
        // Máscara DD/MM/AAAA; PERSIST evita que o texto digitado seja descartado ao perder o foco.
        try {
            txtAnoPubli.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(
                    new javax.swing.text.MaskFormatter("##/##/####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
        txtAnoPubli.setFocusLostBehavior(javax.swing.JFormattedTextField.PERSIST);

        limparAutores();      // remove as linhas vazias de exemplo da tabela
        CbProjeto.removeAllItems();
        CbProjeto.addItem(PROJETO_INICIAL);

        // Trocar de projeto invalida os autores já listados (eram do projeto anterior)
        CbProjeto.addActionListener(e -> limparAutores());
        btBuscarProjetos.addActionListener(e -> buscarProjetos());
        btAdAutor.addActionListener(e -> adicionarParticipantesDoProjeto());
        btSalvarProdução.addActionListener(e -> salvarProducao());
        btListarProducoes.addActionListener(e -> listarProducoes());
    }

    // ------------------------------------------------------------------
    // Projetos
    // ------------------------------------------------------------------

    /** Botão "Buscar projetos": consulta o banco e preenche o combo com "codigoProjeto - titulo". */
    private void buscarProjetos() {
        CbProjeto.removeAllItems();
        CbProjeto.addItem(PLACEHOLDER_PROJETO);

        try (java.sql.Connection con = ConexaoBD.conectar()) {
            if (con == null) return;
            String sql = "SELECT codigoProjeto, titulo FROM PROJETO ORDER BY titulo";
            try (java.sql.PreparedStatement stmt = con.prepareStatement(sql);
                 java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CbProjeto.addItem(rs.getInt("codigoProjeto") + " - " + rs.getString("titulo"));
                }
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Erro ao carregar os projetos:\n" + e.getMessage(), "Erro",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (CbProjeto.getItemCount() == 1) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Nenhum projeto cadastrado ainda. Cadastre um em Projetos.");
        }
    }

    /** Código do projeto selecionado no combo, ou -1 se nenhum foi escolhido. */
    private int codigoProjetoSelecionado() {
        if (CbProjeto.getSelectedIndex() <= 0 || CbProjeto.getSelectedItem() == null) return -1;
        return Integer.parseInt(CbProjeto.getSelectedItem().toString().split(" - ")[0].trim());
    }

    // ------------------------------------------------------------------
    // Autores (equipe do projeto)
    // ------------------------------------------------------------------

    private javax.swing.table.DefaultTableModel modeloAutores() {
        return (javax.swing.table.DefaultTableModel) tbAutores.getModel();
    }

    private void limparAutores() {
        modeloAutores().setRowCount(0);
    }

    private static String somenteDigitos(String s) {
        return s == null ? "" : s.replaceAll("[^0-9]", "");
    }

    private static String formatarCpf(String c) {
        if (c == null || c.length() != 11) return c;
        return c.substring(0, 3) + "." + c.substring(3, 6) + "." + c.substring(6, 9) + "-" + c.substring(9);
    }

    /** Botão "Adicionar participantes": lista na tabela os participantes vinculados ao projeto selecionado. */
    private void adicionarParticipantesDoProjeto() {
        int codigoProjeto = codigoProjetoSelecionado();
        if (codigoProjeto < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Clique em \"Buscar projetos\" e selecione um projeto primeiro.",
                    "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        javax.swing.table.DefaultTableModel modelo = modeloAutores();
        java.util.Set<String> jaListados = new java.util.HashSet<>();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            jaListados.add(somenteDigitos(String.valueOf(modelo.getValueAt(i, 1))));
        }

        String sql = "SELECT DISTINCT pa.cpf, pa.nome "
                   + "FROM UNIAO_PARTICIPANTE u "
                   + "INNER JOIN PARTICIPANTES pa ON pa.cpf = u.cpfParticipante "
                   + "WHERE u.codigoProjeto = ? ORDER BY pa.nome";

        int encontrados = 0, adicionados = 0;
        try (java.sql.Connection con = ConexaoBD.conectar()) {
            if (con == null) return;
            try (java.sql.PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, codigoProjeto);
                try (java.sql.ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        encontrados++;
                        String cpf = rs.getString("cpf");
                        if (jaListados.add(somenteDigitos(cpf))) {
                            modelo.addRow(new Object[]{rs.getString("nome"), formatarCpf(cpf)});
                            adicionados++;
                        }
                    }
                }
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Erro ao carregar a equipe do projeto:\n" + e.getMessage(), "Erro",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (encontrados == 0) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Este projeto ainda não tem participantes vinculados.\n"
                  + "Vincule-os em Projetos > Gerenciar.",
                    "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
        } else if (adicionados == 0) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "A equipe deste projeto já está na lista de autores.");
        }
    }

    // ------------------------------------------------------------------
    // Salvar produção (tabela PRODUCAO_CIENTIFICA)
    // ------------------------------------------------------------------

    private void salvarProducao() {
        String titulo = txtTitulo.getText().trim();
        String dataTexto = txtAnoPubli.getText().trim();
        String tipo = String.valueOf(CbTipo.getSelectedItem());
        int codigoProjeto = codigoProjetoSelecionado();
        javax.swing.table.DefaultTableModel autores = modeloAutores();

        // Validações
        if (titulo.isEmpty()) {
            aviso("Informe o título da produção.");
            return;
        }
        if (titulo.length() > 200) {
            aviso("O título pode ter no máximo 200 caracteres.");
            return;
        }
        java.sql.Date dataPublicacao;
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            dataPublicacao = new java.sql.Date(sdf.parse(dataTexto).getTime());
        } catch (java.text.ParseException e) {
            aviso("Informe a data de publicação no formato DD/MM/AAAA.");
            return;
        }
        if (codigoProjeto < 0) {
            aviso("Clique em \"Buscar projetos\" e selecione o projeto ao qual a produção pertence.");
            return;
        }
        if (autores.getRowCount() == 0) {
            aviso("Adicione os participantes do projeto (botão \"Adicionar participantes\") antes de salvar.");
            return;
        }

        // Validação de autoria: o autor só é aceito se estiver vinculado ao projeto
        // (UNIAO_PARTICIPANTE). O nome gravado vem do banco, não do texto da tabela da tela.
        String sqlMembro = "SELECT pa.nome FROM UNIAO_PARTICIPANTE u "
                         + "INNER JOIN PARTICIPANTES pa ON pa.cpf = u.cpfParticipante "
                         + "WHERE u.codigoProjeto = ? AND u.cpfParticipante = ?";

        String sqlProducao = "INSERT INTO PRODUCAO_CIENTIFICA "
                           + "(codigoProjeto, titulo, tipoProducao, autoria, dataPublicacao) "
                           + "VALUES (?, ?, ?, ?, ?)";

        try (java.sql.Connection con = ConexaoBD.conectar()) {
            if (con == null) return;

            java.util.List<String> nomes = new java.util.ArrayList<>();
            try (java.sql.PreparedStatement ps = con.prepareStatement(sqlMembro)) {
                for (int i = 0; i < autores.getRowCount(); i++) {
                    ps.setInt(1, codigoProjeto);
                    ps.setString(2, somenteDigitos(String.valueOf(autores.getValueAt(i, 1))));
                    try (java.sql.ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new java.sql.SQLException("O participante \"" + autores.getValueAt(i, 0)
                                    + "\" não faz parte do projeto selecionado.");
                        }
                        nomes.add(rs.getString("nome"));
                    }
                }
            }

            try (java.sql.PreparedStatement ps = con.prepareStatement(sqlProducao)) {
                ps.setInt(1, codigoProjeto);
                ps.setString(2, titulo);
                ps.setString(3, tipo);
                ps.setString(4, String.join(", ", nomes)); // coluna "autoria" (texto)
                ps.setDate(5, dataPublicacao);
                ps.executeUpdate();
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Erro ao gravar a produção:\n" + e.getMessage(), "Erro",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        javax.swing.JOptionPane.showMessageDialog(this, "Produção científica cadastrada com sucesso!",
                "Sucesso", javax.swing.JOptionPane.INFORMATION_MESSAGE);

        // Limpa a tela (voltar o combo ao índice 0 também esvazia a lista de autores)
        txtTitulo.setText("");
        txtAnoPubli.setText("");
        CbTipo.setSelectedIndex(0);
        CbProjeto.setSelectedIndex(0);
    }

    // ------------------------------------------------------------------
    // Listagem das produções cadastradas
    // ------------------------------------------------------------------

    /** Botão "Listar produções": abre uma janela com as produções gravadas e seus autores. */
    private void listarProducoes() {
        String sql = "SELECT pc.codigoProducao, pc.titulo, pc.dataPublicacao, pc.tipoProducao, "
                   + "       CONCAT(pr.codigoProjeto, ' - ', pr.titulo) AS projeto, pc.autoria "
                   + "FROM PRODUCAO_CIENTIFICA pc "
                   + "INNER JOIN PROJETO pr ON pr.codigoProjeto = pc.codigoProjeto "
                   + "ORDER BY pc.dataPublicacao DESC, pc.titulo";

        // Tabela somente leitura; a coluna de data é do tipo Date para ordenar corretamente
        javax.swing.table.DefaultTableModel modelo = new javax.swing.table.DefaultTableModel(
                new Object[]{"Código", "Título", "Publicação", "Tipo", "Projeto", "Autores"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) return Integer.class;
                if (column == 2) return java.util.Date.class;
                return String.class;
            }
        };

        try (java.sql.Connection con = ConexaoBD.conectar()) {
            if (con == null) return;
            try (java.sql.PreparedStatement stmt = con.prepareStatement(sql);
                 java.sql.ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getInt("codigoProducao"),
                        rs.getString("titulo"),
                        rs.getDate("dataPublicacao"),
                        rs.getString("tipoProducao"),
                        rs.getString("projeto"),
                        rs.getString("autoria")
                    });
                }
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Erro ao listar as produções:\n" + e.getMessage(), "Erro",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (modelo.getRowCount() == 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Nenhuma produção cadastrada ainda.");
            return;
        }

        javax.swing.JTable tabela = new javax.swing.JTable(modelo);
        tabela.setAutoCreateRowSorter(true); // clique no cabeçalho para ordenar

        // Exibe a data como DD/MM/AAAA
        final java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("dd/MM/yyyy");
        tabela.setDefaultRenderer(java.util.Date.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : fmt.format((java.util.Date) value));
            }
        });

        int[] larguras = {60, 260, 80, 120, 220, 300};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }

        javax.swing.JDialog janela = new javax.swing.JDialog(this,
                "Produções cadastradas (" + modelo.getRowCount() + ")", true);
        janela.add(new javax.swing.JScrollPane(tabela));
        janela.setSize(950, 400);
        janela.setLocationRelativeTo(this);
        janela.setVisible(true);
    }

    private void aviso(String mensagem) {
        javax.swing.JOptionPane.showMessageDialog(this, mensagem, "Aviso",
                javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel2 = new javax.swing.JLabel();
        jPanel30 = new javax.swing.JPanel();
        jLabel64 = new javax.swing.JLabel();
        jLabel65 = new javax.swing.JLabel();
        btProjetos28 = new javax.swing.JButton();
        btParticipantes28 = new javax.swing.JButton();
        btFinanciamentos28 = new javax.swing.JButton();
        btProduções28 = new javax.swing.JButton();
        btRelatorio28 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        CbProjeto = new javax.swing.JComboBox<>();
        btAdAutor = new javax.swing.JButton();
        btBuscarProjetos = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tbAutores = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtTitulo = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtAnoPubli = new javax.swing.JFormattedTextField();
        jLabel5 = new javax.swing.JLabel();
        CbTipo = new javax.swing.JComboBox<>();
        btSalvarProdução = new javax.swing.JButton();
        btListarProducoes = new javax.swing.JButton();

        jPanel4.setBackground(new java.awt.Color(248, 248, 248));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 536, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 267, Short.MAX_VALUE)
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel2.setText("Cadastros de Produções Cientifica");

        jPanel30.setBackground(new java.awt.Color(55, 18, 140));

        jLabel64.setFont(new java.awt.Font("Segoe UI", 0, 30)); // NOI18N
        jLabel64.setForeground(new java.awt.Color(214, 214, 214));
        jLabel64.setText("SIGpesq");

        jLabel65.setForeground(new java.awt.Color(0, 217, 70));
        jLabel65.setText("Painel de Gestão");

        btProjetos28.setBackground(new java.awt.Color(55, 18, 140));
        btProjetos28.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btProjetos28.setForeground(new java.awt.Color(214, 214, 214));
        btProjetos28.setText("Projetos");
        btProjetos28.setBorderPainted(false);
        btProjetos28.setFocusPainted(false);
        btProjetos28.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btProjetos28MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btProjetos28MouseExited(evt);
            }
        });
        btProjetos28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btProjetos28ActionPerformed(evt);
            }
        });

        btParticipantes28.setBackground(new java.awt.Color(55, 18, 140));
        btParticipantes28.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btParticipantes28.setForeground(new java.awt.Color(214, 214, 214));
        btParticipantes28.setText("Participantes");
        btParticipantes28.setBorderPainted(false);
        btParticipantes28.setFocusPainted(false);
        btParticipantes28.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btParticipantes28MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btParticipantes28MouseExited(evt);
            }
        });
        btParticipantes28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btParticipantes28ActionPerformed(evt);
            }
        });

        btFinanciamentos28.setBackground(new java.awt.Color(55, 18, 140));
        btFinanciamentos28.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btFinanciamentos28.setForeground(new java.awt.Color(214, 214, 214));
        btFinanciamentos28.setText("Financiamentos");
        btFinanciamentos28.setBorderPainted(false);
        btFinanciamentos28.setFocusPainted(false);
        btFinanciamentos28.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btFinanciamentos28MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btFinanciamentos28MouseExited(evt);
            }
        });
        btFinanciamentos28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btFinanciamentos28ActionPerformed(evt);
            }
        });

        btProduções28.setBackground(new java.awt.Color(55, 18, 140));
        btProduções28.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btProduções28.setForeground(new java.awt.Color(214, 214, 214));
        btProduções28.setText("Produções");
        btProduções28.setBorderPainted(false);
        btProduções28.setFocusPainted(false);
        btProduções28.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btProduções28MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btProduções28MouseExited(evt);
            }
        });
        btProduções28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btProduções28ActionPerformed(evt);
            }
        });

        btRelatorio28.setBackground(new java.awt.Color(55, 18, 140));
        btRelatorio28.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btRelatorio28.setForeground(new java.awt.Color(214, 214, 214));
        btRelatorio28.setText("Relatorio");
        btRelatorio28.setBorderPainted(false);
        btRelatorio28.setFocusPainted(false);
        btRelatorio28.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btRelatorio28MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btRelatorio28MouseExited(evt);
            }
        });
        btRelatorio28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btRelatorio28ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel30Layout = new javax.swing.GroupLayout(jPanel30);
        jPanel30.setLayout(jPanel30Layout);
        jPanel30Layout.setHorizontalGroup(
            jPanel30Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel30Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabel65)
                .addGap(44, 44, 44))
            .addComponent(btProjetos28, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel30Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel64)
                .addContainerGap(121, Short.MAX_VALUE))
            .addComponent(btParticipantes28, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btFinanciamentos28, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btProduções28, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btRelatorio28, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel30Layout.setVerticalGroup(
            jPanel30Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel30Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel64)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel65)
                .addGap(60, 60, 60)
                .addComponent(btProjetos28)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btParticipantes28)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btFinanciamentos28, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btProduções28, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btRelatorio28, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(308, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(248, 248, 248));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("Autores:");

        jLabel7.setText("Selecione o projeto: *");

        btAdAutor.setText("Adicionar participantes");

        btBuscarProjetos.setText("Buscar projetos");

        tbAutores.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Nome", "CPF"
            }
        ));
        jScrollPane2.setViewportView(tbAutores);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(CbProjeto, javax.swing.GroupLayout.PREFERRED_SIZE, 278, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btBuscarProjetos))
                    .addComponent(btAdAutor)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 509, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(CbProjeto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btBuscarProjetos))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btAdAutor)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(27, Short.MAX_VALUE))
        );

        jPanel5.setBackground(new java.awt.Color(248, 248, 248));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Dados da Produção");

        jLabel3.setText("Titulo: *");

        jLabel4.setText("Data de Publicação: *");

        txtAnoPubli.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.DateFormatter(java.text.DateFormat.getDateInstance(java.text.DateFormat.SHORT))));
        txtAnoPubli.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAnoPubliActionPerformed(evt);
            }
        });

        jLabel5.setText("Tipo: *");

        CbTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Artigo", "Capítulos de livro", "Softwares", "Relatórios" }));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAnoPubli, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(CbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 510, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtAnoPubli, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(CbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        btSalvarProdução.setText("Salvar");

        btListarProducoes.setText("Listar produções");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel30, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jSeparator1)
                                .addGap(9, 9, 9))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addContainerGap(14, Short.MAX_VALUE))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btListarProducoes)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btSalvarProdução)
                        .addGap(33, 33, 33))))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(278, 278, 278)
                    .addComponent(jLabel2)
                    .addContainerGap(193, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btSalvarProdução)
                            .addComponent(btListarProducoes))
                        .addGap(42, 42, 42))
                    .addComponent(jPanel30, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(23, 23, 23)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(604, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btProjetos28MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btProjetos28MouseEntered
        btProjetos28.setBackground(new java.awt.Color(60,28,120));
    }//GEN-LAST:event_btProjetos28MouseEntered

    private void btProjetos28MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btProjetos28MouseExited
        btProjetos28.setBackground(new java.awt.Color(55,18,140));
    }//GEN-LAST:event_btProjetos28MouseExited

    private void btProjetos28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btProjetos28ActionPerformed
        // 1. Cria uma instância da nova tela que você quer abrir
        Tela_Cadastro_Projetos telaProjetos = new Tela_Cadastro_Projetos();

        // 2. Faz a nova tela aparecer na frente do usuário
        telaProjetos.setVisible(true);

        // 3.Fecha a tela atual para não acumular várias janelas abertas
        this.dispose();
    }//GEN-LAST:event_btProjetos28ActionPerformed

    private void btParticipantes28MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btParticipantes28MouseEntered
        btParticipantes28.setBackground(new java.awt.Color(60,28,120));
    }//GEN-LAST:event_btParticipantes28MouseEntered

    private void btParticipantes28MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btParticipantes28MouseExited
        btParticipantes28.setBackground(new java.awt.Color(55,18,140));
    }//GEN-LAST:event_btParticipantes28MouseExited

    private void btParticipantes28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btParticipantes28ActionPerformed
        // 1. Cria uma instância da nova tela que você quer abrir
        Tela_Gerencia_Participante telaParticipante = new Tela_Gerencia_Participante();

        // 2. Faz a nova tela aparecer na frente do usuário
        telaParticipante.setVisible(true);

        // 3.Fecha a tela atual para não acumular várias janelas abertas
        this.dispose();
    }//GEN-LAST:event_btParticipantes28ActionPerformed

    private void btFinanciamentos28MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btFinanciamentos28MouseEntered
        btFinanciamentos28.setBackground(new java.awt.Color(60,28,120));
    }//GEN-LAST:event_btFinanciamentos28MouseEntered

    private void btFinanciamentos28MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btFinanciamentos28MouseExited
        btFinanciamentos28.setBackground(new java.awt.Color(55,18,140));
    }//GEN-LAST:event_btFinanciamentos28MouseExited

    private void btFinanciamentos28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btFinanciamentos28ActionPerformed
        // 1. Cria uma instância da nova tela que você quer abrir
        Tela_Financiamento telaFinanciamento = new Tela_Financiamento();

        // 2. Faz a nova tela aparecer na frente do usuário
        telaFinanciamento.setVisible(true);

        // 3.Fecha a tela atual para não acumular várias janelas abertas
        this.dispose();
    }//GEN-LAST:event_btFinanciamentos28ActionPerformed

    private void btProduções28MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btProduções28MouseEntered
        btProduções28.setBackground(new java.awt.Color(60,28,120));
    }//GEN-LAST:event_btProduções28MouseEntered

    private void btProduções28MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btProduções28MouseExited
        btProduções28.setBackground(new java.awt.Color(55,18,140));
    }//GEN-LAST:event_btProduções28MouseExited

    private void btProduções28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btProduções28ActionPerformed
        // 1. Cria uma instância da nova tela que você quer abrir
        Tela_Produções telaProduções = new Tela_Produções();

        // 2. Faz a nova tela aparecer na frente do usuário
        telaProduções.setVisible(true);

        // 3.Fecha a tela atual para não acumular várias janelas abertas
        this.dispose();
    }//GEN-LAST:event_btProduções28ActionPerformed

    private void btRelatorio28MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btRelatorio28MouseEntered
        btRelatorio28.setBackground(new java.awt.Color(60,28,120));
    }//GEN-LAST:event_btRelatorio28MouseEntered

    private void btRelatorio28MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btRelatorio28MouseExited
        btRelatorio28.setBackground(new java.awt.Color(55,18,140));
    }//GEN-LAST:event_btRelatorio28MouseExited

    private void btRelatorio28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btRelatorio28ActionPerformed
        // 1. Cria uma instância da nova tela que você quer abrir
        Tela_Relatorio telaRelatorio = new Tela_Relatorio();

        // 2. Faz a nova tela aparecer na frente do usuário
        telaRelatorio.setVisible(true);

        // 3.Fecha a tela atual para não acumular várias janelas abertas
        this.dispose();
    }//GEN-LAST:event_btRelatorio28ActionPerformed

    private void txtAnoPubliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAnoPubliActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAnoPubliActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Tela_Produções.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Tela_Produções.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Tela_Produções.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Tela_Produções.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Tela_Produções().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> CbProjeto;
    private javax.swing.JComboBox<String> CbTipo;
    private javax.swing.JButton btAdAutor;
    private javax.swing.JButton btBuscarProjetos;
    private javax.swing.JButton btListarProducoes;
    private javax.swing.JButton btFinanciamentos28;
    private javax.swing.JButton btParticipantes28;
    private javax.swing.JButton btProduções28;
    private javax.swing.JButton btProjetos28;
    private javax.swing.JButton btRelatorio28;
    private javax.swing.JButton btSalvarProdução;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel65;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable tbAutores;
    private javax.swing.JFormattedTextField txtAnoPubli;
    private javax.swing.JTextField txtTitulo;
    // End of variables declaration//GEN-END:variables
}
