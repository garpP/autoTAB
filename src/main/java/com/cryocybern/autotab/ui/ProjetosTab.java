package com.cryocybern.autotab.ui;

import com.cryocybern.autotab.dao.ProjetoDAO;
import com.cryocybern.autotab.model.Lead;
import com.cryocybern.autotab.model.Projeto;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Callback;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Aba de Projetos / Vendas
 */
public class ProjetosTab extends BaseTab {

    private final ProjetoDAO projetoDAO = new ProjetoDAO();

    private TableView<Projeto> table;
    private ObservableList<Projeto> projetosData = FXCollections.observableArrayList();
    private FilteredList<Projeto> filteredData;

    private TextField searchField;
    private ComboBox<String> statusFilter;
    private ComboBox<String> pacoteFilter;

    public ProjetosTab(MainWindow mainWindow) {
        super(mainWindow, "Projetos", "📦");
    }

    @Override
    protected void initializeUI() {
        filteredData = new FilteredList<>(projetosData, p -> true);
        HBox topBar = createTopBar();
        table = createTable();
        table.setItems(filteredData);
        HBox bottomBar = createBottomBar();

        VBox center = new VBox(10, topBar, table, bottomBar);
        VBox.setVgrow(table, Priority.ALWAYS);
        content.setCenter(center);
    }

    private HBox createTopBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10));
        bar.getStyleClass().add("filter-bar");

        searchField = new TextField();
        searchField.setPromptText("🔍 Buscar por pacote, lead, observações...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, old, val) -> aplicarFiltros());

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Todos", "Em Andamento", "Aguardando Entrada", "Desenvolvimento",
                "Aguardando Entrega", "Entregue", "Cancelado");
        statusFilter.setValue("Todos");
        statusFilter.setOnAction(e -> aplicarFiltros());

        pacoteFilter = new ComboBox<>();
        pacoteFilter.getItems().add("Todos");
        pacoteFilter.setValue("Todos");
        pacoteFilter.setOnAction(e -> aplicarFiltros());

        Button btnLimpar = new Button("Limpar");
        btnLimpar.setOnAction(e -> limparFiltros());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblTotal = new Label();
        lblTotal.textProperty().bind(
                javafx.beans.binding.Bindings.createStringBinding(() ->
                        "Total: " + filteredData.size(), javafx.beans.binding.Bindings.size(filteredData)));

        bar.getChildren().addAll(
                new Label("Busca:"), searchField,
                new Label("Status:"), statusFilter,
                new Label("Pacote:"), pacoteFilter,
                btnLimpar, spacer, lblTotal
        );
        return bar;
    }

    private TableView<Projeto> createTable() {
        TableView<Projeto> t = new TableView<>();
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.getStyleClass().add("data-table");

        TableColumn<Projeto, Number> colId = new TableColumn<>("#");
        colId.setCellValueFactory(c -> c.getValue().idProperty());
        colId.setPrefWidth(50);

        TableColumn<Projeto, String> colLead = new TableColumn<>("Lead");
        colLead.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getLead() != null ? c.getValue().getLead().getNomeNegocio() : "ID:" + c.getValue().getLeadId()));
        colLead.setPrefWidth(180);

        TableColumn<Projeto, String> colPacote = new TableColumn<>("Pacote");
        colPacote.setCellValueFactory(c -> c.getValue().pacoteProperty());
        colPacote.setCellFactory(statusCellFactory());
        colPacote.setPrefWidth(130);

        TableColumn<Projeto, Number> colValor = new TableColumn<>("Valor Total");
        colValor.setCellValueFactory(c -> c.getValue().valorVendaProperty());
        colValor.setCellFactory(formatCurrency());
        colValor.setPrefWidth(100);

        TableColumn<Projeto, Number> colEntrada = new TableColumn<>("Entrada");
        colEntrada.setCellValueFactory(c -> c.getValue().valorEntradaProperty());
        colEntrada.setCellFactory(formatCurrency());
        colEntrada.setPrefWidth(90);

        TableColumn<Projeto, Number> colEntrega = new TableColumn<>("Entrega");
        colEntrega.setCellValueFactory(c -> c.getValue().valorEntregaProperty());
        colEntrega.setCellFactory(formatCurrency());
        colEntrega.setPrefWidth(90);

        TableColumn<Projeto, Number> colManut = new TableColumn<>("Manut./mês");
        colManut.setCellValueFactory(c -> c.getValue().manutencaoMensalProperty());
        colManut.setCellFactory(formatCurrency());
        colManut.setPrefWidth(90);

        TableColumn<Projeto, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> c.getValue().statusProperty());
        colStatus.setCellFactory(projetoStatusCellFactory());
        colStatus.setPrefWidth(130);

        TableColumn<Projeto, String> colFechamento = new TableColumn<>("Fechamento");
        colFechamento.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDataFechamento() != null ?
                        c.getValue().getDataFechamento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : ""));
        colFechamento.setPrefWidth(100);

        TableColumn<Projeto, String> colEntregaPrev = new TableColumn<>("Entrega Prev.");
        colEntregaPrev.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDataEntregaPrevista() != null ?
                        c.getValue().getDataEntregaPrevista().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : ""));
        colEntregaPrev.setPrefWidth(100);

        TableColumn<Projeto, String> colPagamentos = new TableColumn<>("Pagamentos");
        colPagamentos.setCellValueFactory(c -> new SimpleStringProperty(
                (c.getValue().isEntradaRecebida() ? "✅" : "⏳") + " | " +
                        (c.getValue().isEntregaRecebida() ? "✅" : "⏳")));
        colPagamentos.setPrefWidth(120);

        TableColumn<Projeto, String> colExtras = new TableColumn<>("Extras");
        colExtras.setCellValueFactory(c -> new SimpleStringProperty(
                (c.getValue().isDepoimentoColetado() ? "📝" : "") +
                        (c.getValue().isIndicacaoGerada() ? " 👥" : "")));
        colExtras.setPrefWidth(80);

        t.getColumns().addAll(colId, colLead, colPacote, colValor, colEntrada, colEntrega,
                colManut, colStatus, colFechamento, colEntregaPrev, colPagamentos, colExtras);

        t.setRowFactory(tv -> {
            TableRow<Projeto> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    editarProjeto(row.getItem());
                }
            });
            return row;
        });

        ContextMenu contextMenu = new ContextMenu();
        MenuItem miEditar = new MenuItem("✏️ Editar");
        miEditar.setOnAction(e -> editarProjeto(t.getSelectionModel().getSelectedItem()));
        MenuItem miReceberEntrada = new MenuItem("💰 Marcar Entrada Recebida");
        miReceberEntrada.setOnAction(e -> toggleEntrada(t.getSelectionModel().getSelectedItem()));
        MenuItem miReceberEntrega = new MenuItem("📦 Marcar Entrega Recebida");
        miReceberEntrega.setOnAction(e -> toggleEntrega(t.getSelectionModel().getSelectedItem()));
        MenuItem miDepoimento = new MenuItem("📝 Depoimento Coletado");
        miDepoimento.setOnAction(e -> toggleDepoimento(t.getSelectionModel().getSelectedItem()));
        MenuItem miIndicacao = new MenuItem("👥 Indicação Gerada");
        miIndicacao.setOnAction(e -> toggleIndicacao(t.getSelectionModel().getSelectedItem()));
        MenuItem miExcluir = new MenuItem("🗑️ Excluir");
        miExcluir.setOnAction(e -> excluirProjeto(t.getSelectionModel().getSelectedItem()));
        contextMenu.getItems().addAll(miEditar, new SeparatorMenuItem(),
                miReceberEntrada, miReceberEntrega, miDepoimento, miIndicacao,
                new SeparatorMenuItem(), miExcluir);
        t.setContextMenu(contextMenu);

        return t;
    }

    private Callback<TableColumn<Projeto, String>, TableCell<Projeto, String>> statusCellFactory() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item);
            }
        };
    }

    private Callback<TableColumn<Projeto, Number>, TableCell<Projeto, Number>> formatCurrency() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("");
                else setText(String.format("R$ %,.2f", item.doubleValue()));
            }
        };
    }

    private Callback<TableColumn<Projeto, String>, TableCell<Projeto, String>> projetoStatusCellFactory() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().removeAll("status-andamento", "status-aguardando", "status-desenvolvimento",
                            "status-entregue", "status-cancelado");
                } else {
                    setText(item);
                    getStyleClass().removeAll("status-andamento", "status-aguardando", "status-desenvolvimento",
                            "status-entregue", "status-cancelado");
                    switch (item) {
                        case "Em Andamento" -> getStyleClass().add("status-andamento");
                        case "Aguardando Entrada" -> getStyleClass().add("status-aguardando");
                        case "Desenvolvimento" -> getStyleClass().add("status-desenvolvimento");
                        case "Aguardando Entrega" -> getStyleClass().add("status-aguardando");
                        case "Entregue" -> getStyleClass().add("status-entregue");
                        case "Cancelado" -> getStyleClass().add("status-cancelado");
                    }
                }
            }
        };
    }

    private HBox createBottomBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10));
        bar.getStyleClass().add("button-bar");

        Button btnNovo = new Button("➕ Novo Projeto");
        btnNovo.getStyleClass().add("btn-primary");
        btnNovo.setOnAction(e -> novoProjeto());

        Button btnEditar = new Button("✏️ Editar");
        btnEditar.setOnAction(e -> editarProjeto(table.getSelectionModel().getSelectedItem()));

        Button btnEntrada = new Button("💰 Entrada");
        btnEntrada.setOnAction(e -> toggleEntrada(table.getSelectionModel().getSelectedItem()));

        Button btnEntrega = new Button("📦 Entrega");
        btnEntrega.setOnAction(e -> toggleEntrega(table.getSelectionModel().getSelectedItem()));

        Button btnExportar = new Button("📤 Exportar CSV");
        btnExportar.setOnAction(e -> exportarCSV());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(btnNovo, btnEditar, btnEntrada, btnEntrega, spacer, btnExportar);
        return bar;
    }

    @Override
    public void carregarDados() throws SQLException {
        List<Projeto> projetos = projetoDAO.findAll();
        // Carregar leads para exibir nomes
        for (Projeto p : projetos) {
            if (p.getLeadId() > 0) {
                mainWindow.getLeadsTab().leadDAO.findById(p.getLeadId()).ifPresent(p::setLead);
            }
        }
        Platform.runLater(() -> {
            projetosData.setAll(projetos);
            atualizarFiltrosCombo();
        });
    }

    private void atualizarFiltrosCombo() {
        var pacotes = projetosData.stream()
                .map(Projeto::getPacote)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .toList();
        pacoteFilter.getItems().setAll("Todos");
        pacoteFilter.getItems().addAll(pacotes);
    }

    private void aplicarFiltros() {
        filteredData.setPredicate(p -> {
            String search = searchField.getText().toLowerCase().trim();
            if (!search.isEmpty()) {
                boolean match = (p.getPacote() != null && p.getPacote().toLowerCase().contains(search)) ||
                        (p.getObservacoes() != null && p.getObservacoes().toLowerCase().contains(search)) ||
                        (p.getLead() != null && p.getLead().getNomeNegocio().toLowerCase().contains(search));
                if (!match) return false;
            }
            String status = statusFilter.getValue();
            if (status != null && !status.equals("Todos") && !status.equals(p.getStatus())) return false;
            String pacote = pacoteFilter.getValue();
            if (pacote != null && !pacote.equals("Todos") && !pacote.equals(p.getPacote())) return false;
            return true;
        });
    }

    private void limparFiltros() {
        searchField.clear();
        statusFilter.setValue("Todos");
        pacoteFilter.setValue("Todos");
    }

    public void novoProjeto() {
        Projeto projeto = new Projeto();
        projeto.setDataFechamento(LocalDate.now());
        if (showProjetoDialog(projeto)) {
            try {
                projetoDAO.insert(projeto);
                mainWindow.showInfo("Sucesso", "Projeto criado com ID: " + projeto.getId());
                carregarDados();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao salvar: " + e.getMessage());
            }
        }
    }

    public void novoProjetoDeLead(Lead lead) {
        Projeto projeto = new Projeto();
        projeto.setLeadId(lead.getId());
        projeto.setLead(lead);
        projeto.setDataFechamento(LocalDate.now());
        projeto.setValorVenda(lead.getValorEstimado() > 0 ? lead.getValorEstimado() : 1700);
        projeto.setValorEntrada(projeto.getValorVenda() * 0.5);
        projeto.setValorEntrega(projeto.getValorVenda() * 0.5);
        if (showProjetoDialog(projeto)) {
            try {
                projetoDAO.insert(projeto);
                // Atualizar status do lead
                lead.setStatus("Fechado - Ganho");
                mainWindow.getLeadsTab().leadDAO.update(lead);
                mainWindow.showInfo("Sucesso", "Projeto criado a partir do lead!");
                carregarDados();
                mainWindow.getLeadsTab().carregarDados();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao salvar: " + e.getMessage());
            }
        }
    }

    public void editarProjeto(Projeto projeto) {
        if (projeto == null) {
            mainWindow.showInfo("Aviso", "Selecione um projeto");
            return;
        }
        if (showProjetoDialog(projeto)) {
            try {
                projetoDAO.update(projeto);
                mainWindow.showInfo("Sucesso", "Projeto atualizado");
                carregarDados();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao atualizar: " + e.getMessage());
            }
        }
    }

    private boolean showProjetoDialog(Projeto projeto) {
        Dialog<Projeto> dialog = new Dialog<>();
        dialog.setTitle(projeto.getId() > 0 ? "Editar Projeto" : "Novo Projeto");
        dialog.setHeaderText("Dados do projeto");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setPrefWidth(500);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<String> cbLead = new ComboBox<>();
        try {
            for (Lead l : mainWindow.getLeadsTab().leadDAO.findAll()) {
                cbLead.getItems().add(l.getId() + " - " + l.getNomeNegocio());
            }
        } catch (SQLException ignored) {}
        if (projeto.getLeadId() > 0) {
            String prefixo = projeto.getLeadId() + " - ";
            cbLead.getItems().stream().filter(s -> s.startsWith(prefixo)).findFirst()
                    .ifPresent(cbLead::setValue);
            if (cbLead.getValue() == null) {
                cbLead.getItems().add(projeto.getLeadId() + " - "
                        + (projeto.getLead() != null ? projeto.getLead().getNomeNegocio() : "Lead"));
                cbLead.setValue(cbLead.getItems().get(cbLead.getItems().size() - 1));
            }
        }

        ComboBox<String> cbPacote = new ComboBox<>(FXCollections.observableArrayList(Projeto.PACOTES));
        cbPacote.setValue(projeto.getPacote());

        TextField tfValor = new TextField(String.valueOf(projeto.getValorVenda()));
        TextField tfEntrada = new TextField(String.valueOf(projeto.getValorEntrada()));
        TextField tfEntrega = new TextField(String.valueOf(projeto.getValorEntrega()));
        TextField tfManut = new TextField(String.valueOf(projeto.getManutencaoMensal()));

        DatePicker dpFechamento = new DatePicker(projeto.getDataFechamento());
        DatePicker dpEntregaPrev = new DatePicker(projeto.getDataEntregaPrevista());
        DatePicker dpEntregaReal = new DatePicker(projeto.getDataEntregaReal());

        CheckBox chkEntrada = new CheckBox("Entrada recebida");
        chkEntrada.setSelected(projeto.isEntradaRecebida());
        CheckBox chkEntrega = new CheckBox("Entrega recebida");
        chkEntrega.setSelected(projeto.isEntregaRecebida());
        CheckBox chkDepoimento = new CheckBox("Depoimento coletado");
        chkDepoimento.setSelected(projeto.isDepoimentoColetado());
        CheckBox chkIndicacao = new CheckBox("Indicação gerada");
        chkIndicacao.setSelected(projeto.isIndicacaoGerada());

        ComboBox<String> cbStatus = new ComboBox<>(FXCollections.observableArrayList(Projeto.STATUSES));
        cbStatus.setValue(projeto.getStatus());

        TextArea taObs = new TextArea(projeto.getObservacoes());
        taObs.setPrefRowCount(3);

        int row = 0;
        grid.add(new Label("Lead:"), 0, row); grid.add(cbLead, 1, row++);
        grid.add(new Label("Pacote:*"), 0, row); grid.add(cbPacote, 1, row++);
        grid.add(new Label("Valor Total:*"), 0, row); grid.add(tfValor, 1, row++);
        grid.add(new Label("Entrada (50%):"), 0, row); grid.add(tfEntrada, 1, row++);
        grid.add(new Label("Entrega (50%):"), 0, row); grid.add(tfEntrega, 1, row++);
        grid.add(new Label("Manutenção/mês:"), 0, row); grid.add(tfManut, 1, row++);
        grid.add(new Label("Fechamento:"), 0, row); grid.add(dpFechamento, 1, row++);
        grid.add(new Label("Entrega Prevista:"), 0, row); grid.add(dpEntregaPrev, 1, row++);
        grid.add(new Label("Entrega Real:"), 0, row); grid.add(dpEntregaReal, 1, row++);
        grid.add(new Label(""), 0, row); grid.add(chkEntrada, 1, row++);
        grid.add(new Label(""), 0, row); grid.add(chkEntrega, 1, row++);
        grid.add(new Label(""), 0, row); grid.add(chkDepoimento, 1, row++);
        grid.add(new Label(""), 0, row); grid.add(chkIndicacao, 1, row++);
        grid.add(new Label("Status:*"), 0, row); grid.add(cbStatus, 1, row++);
        grid.add(new Label("Observações:"), 0, row); grid.add(taObs, 1, row);

        dialog.getDialogPane().setContent(grid);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            if (cbPacote.getValue() == null || tfValor.getText().isBlank()) {
                mainWindow.showError("Validação", "Pacote e Valor Total são obrigatórios");
                e.consume();
                return;
            }
            // Parse lead ID
            String leadSel = cbLead.getValue();
            if (leadSel == null || !leadSel.contains(" - ")) {
                mainWindow.showError("Validação", "Selecione um lead (cadastre um lead antes de criar o projeto)");
                e.consume();
                return;
            }
            try { projeto.setLeadId(Integer.parseInt(leadSel.split(" - ")[0])); }
            catch (NumberFormatException ex) {
                mainWindow.showError("Validação", "Lead inválido");
                e.consume();
                return;
            }
            projeto.setPacote(cbPacote.getValue());
            try { projeto.setValorVenda(Double.parseDouble(tfValor.getText())); } catch (Exception ex) { projeto.setValorVenda(0); }
            try { projeto.setValorEntrada(Double.parseDouble(tfEntrada.getText())); } catch (Exception ex) { projeto.setValorEntrada(0); }
            try { projeto.setValorEntrega(Double.parseDouble(tfEntrega.getText())); } catch (Exception ex) { projeto.setValorEntrega(0); }
            try { projeto.setManutencaoMensal(Double.parseDouble(tfManut.getText())); } catch (Exception ex) { projeto.setManutencaoMensal(0); }
            projeto.setDataFechamento(dpFechamento.getValue());
            projeto.setDataEntregaPrevista(dpEntregaPrev.getValue());
            projeto.setDataEntregaReal(dpEntregaReal.getValue());
            projeto.setEntradaRecebida(chkEntrada.isSelected());
            projeto.setEntregaRecebida(chkEntrega.isSelected());
            projeto.setDepoimentoColetado(chkDepoimento.isSelected());
            projeto.setIndicacaoGerada(chkIndicacao.isSelected());
            projeto.setStatus(cbStatus.getValue());
            projeto.setObservacoes(taObs.getText().trim());
        });

        Optional<Projeto> result = dialog.showAndWait();
        return result.isPresent();
    }

    private void toggleEntrada(Projeto p) {
        if (p == null) { mainWindow.showInfo("Aviso", "Selecione um projeto"); return; }
        p.setEntradaRecebida(!p.isEntradaRecebida());
        saveProjeto(p);
    }

    private void toggleEntrega(Projeto p) {
        if (p == null) { mainWindow.showInfo("Aviso", "Selecione um projeto"); return; }
        p.setEntregaRecebida(!p.isEntregaRecebida());
        saveProjeto(p);
    }

    private void toggleDepoimento(Projeto p) {
        if (p == null) { mainWindow.showInfo("Aviso", "Selecione um projeto"); return; }
        p.setDepoimentoColetado(!p.isDepoimentoColetado());
        saveProjeto(p);
    }

    private void toggleIndicacao(Projeto p) {
        if (p == null) { mainWindow.showInfo("Aviso", "Selecione um projeto"); return; }
        p.setIndicacaoGerada(!p.isIndicacaoGerada());
        saveProjeto(p);
    }

    private void saveProjeto(Projeto p) {
        try {
            projetoDAO.update(p);
            carregarDados();
        } catch (SQLException e) {
            mainWindow.showError("Erro", "Falha ao salvar: " + e.getMessage());
        }
    }

    private void excluirProjeto(Projeto p) {
        if (p == null) { mainWindow.showInfo("Aviso", "Selecione um projeto"); return; }
        if (mainWindow.showConfirm("Excluir", "Excluir projeto '" + p.getPacote() + "'?\nEsta ação não pode ser desfeita.")) {
            try {
                projetoDAO.delete(p.getId());
                carregarDados();
                mainWindow.showInfo("Sucesso", "Projeto excluído");
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao excluir: " + e.getMessage());
            }
        }
    }

    private void exportarCSV() {
        try {
            String csv = mainWindow.getMetrics().exportarProjetosCSV();
            java.io.File file = new java.io.File(System.getProperty("user.home"), "projetos_export_" + LocalDate.now() + ".csv");
            java.nio.file.Files.writeString(file.toPath(), csv);
            mainWindow.showInfo("Exportado", "CSV salvo em: " + file.getAbsolutePath());
        } catch (Exception e) {
            mainWindow.showError("Erro", "Falha ao exportar: " + e.getMessage());
        }
    }
}