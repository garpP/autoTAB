package com.cryocybern.autotab.ui;

import com.cryocybern.autotab.dao.LeadDAO;
import com.cryocybern.autotab.dao.ProjetoDAO;
import com.cryocybern.autotab.model.Lead;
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
 * Aba de Leads / Prospecção
 */
public class LeadsTab extends BaseTab {

    final LeadDAO leadDAO = new LeadDAO();
    private final ProjetoDAO projetoDAO = new ProjetoDAO();
    private final com.cryocybern.autotab.dao.HistoricoInteracaoDAO historicoDAO =
            new com.cryocybern.autotab.dao.HistoricoInteracaoDAO();

    private TableView<Lead> table;
    private ObservableList<Lead> leadsData = FXCollections.observableArrayList();
    private FilteredList<Lead> filteredData;

    // Filtros
    private TextField searchField;
    private ComboBox<String> statusFilter;
    private ComboBox<String> nicheFilter;
    private ComboBox<String> cidadeFilter;

    // Formulário
    private Dialog<Lead> leadDialog;

    public LeadsTab(MainWindow mainWindow) {
        super(mainWindow, "Leads", "👥");
    }

    @Override
    protected void initializeUI() {
        // Lista filtrada precisa existir antes da barra de filtros (binding do total)
        filteredData = new FilteredList<>(leadsData, p -> true);

        // Topo: busca e filtros
        HBox topBar = createTopBar();

        // Tabela
        table = createTable();
        table.setItems(filteredData);

        // Barra inferior: botões
        HBox bottomBar = createBottomBar();

        // Layout
        VBox center = new VBox(10, topBar, table, bottomBar);
        VBox.setVgrow(table, Priority.ALWAYS);
        content.setCenter(center);
    }

    private HBox createTopBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10));
        bar.getStyleClass().add("filter-bar");

        searchField = new TextField();
        searchField.setPromptText("🔍 Buscar por nome, contato, telefone, email...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, old, val) -> aplicarFiltros());

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Todos", "Prospecção", "Contato Iniciado", "Proposta Enviada",
                "Negociação", "Fechado - Ganho", "Fechado - Perdido", "Cliente Ativo");
        statusFilter.setValue("Todos");
        statusFilter.setOnAction(e -> aplicarFiltros());

        nicheFilter = new ComboBox<>();
        nicheFilter.getItems().add("Todos");
        nicheFilter.setValue("Todos");
        nicheFilter.setOnAction(e -> aplicarFiltros());

        cidadeFilter = new ComboBox<>();
        cidadeFilter.getItems().add("Todos");
        cidadeFilter.setValue("Todos");
        cidadeFilter.setOnAction(e -> aplicarFiltros());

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
                new Label("Nicho:"), nicheFilter,
                new Label("Cidade:"), cidadeFilter,
                btnLimpar, spacer, lblTotal
        );
        return bar;
    }

    private TableView<Lead> createTable() {
        TableView<Lead> t = new TableView<>();
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.getStyleClass().add("data-table");

        // Colunas
        TableColumn<Lead, Number> colId = new TableColumn<>("#");
        colId.setCellValueFactory(c -> c.getValue().idProperty());
        colId.setPrefWidth(50);

        TableColumn<Lead, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> c.getValue().statusProperty());
        colStatus.setCellFactory(statusCellFactory());
        colStatus.setPrefWidth(130);

        TableColumn<Lead, String> colNome = new TableColumn<>("Negócio");
        colNome.setCellValueFactory(c -> c.getValue().nomeNegocioProperty());
        colNome.setPrefWidth(180);

        TableColumn<Lead, String> colNiche = new TableColumn<>("Nicho");
        colNiche.setCellValueFactory(c -> c.getValue().nicheProperty());
        colNiche.setPrefWidth(120);

        TableColumn<Lead, String> colContato = new TableColumn<>("Contato");
        colContato.setCellValueFactory(c -> c.getValue().contatoNomeProperty());
        colContato.setPrefWidth(140);

        TableColumn<Lead, String> colTelefone = new TableColumn<>("Telefone");
        colTelefone.setCellValueFactory(c -> c.getValue().telefoneProperty());
        colTelefone.setPrefWidth(130);

        TableColumn<Lead, String> colCidade = new TableColumn<>("Cidade");
        colCidade.setCellValueFactory(c -> c.getValue().cidadeProperty());
        colCidade.setPrefWidth(100);

        TableColumn<Lead, String> colFonte = new TableColumn<>("Fonte");
        colFonte.setCellValueFactory(c -> c.getValue().fonteProperty());
        colFonte.setPrefWidth(100);

        TableColumn<Lead, String> colProxPasso = new TableColumn<>("Próximo Passo");
        colProxPasso.setCellValueFactory(c -> c.getValue().proximoPassoProperty());
        colProxPasso.setPrefWidth(180);

        TableColumn<Lead, Number> colValor = new TableColumn<>("Valor Est.");
        colValor.setCellValueFactory(c -> c.getValue().valorEstimadoProperty());
        colValor.setCellFactory(formatCurrency());
        colValor.setPrefWidth(100);

        TableColumn<Lead, String> colPrimeiro = new TableColumn<>("1º Contato");
        colPrimeiro.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPrimeiroContato() != null ?
                        c.getValue().getPrimeiroContato().format(DateTimeFormatter.ofPattern("dd/MM")) : ""));
        colPrimeiro.setPrefWidth(80);

        TableColumn<Lead, String> colFollowup = new TableColumn<>("Últ. Follow-up");
        colFollowup.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getUltimoFollowup() != null ?
                        c.getValue().getUltimoFollowup().format(DateTimeFormatter.ofPattern("dd/MM")) : ""));
        colFollowup.setPrefWidth(100);

        t.getColumns().addAll(colId, colStatus, colNome, colNiche, colContato, colTelefone,
                colCidade, colFonte, colProxPasso, colValor, colPrimeiro, colFollowup);

        // Double-click para editar
        t.setRowFactory(tv -> {
            TableRow<Lead> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    editarLead(row.getItem());
                }
            });
            return row;
        });

        // Menu de contexto
        ContextMenu contextMenu = new ContextMenu();
        MenuItem miEditar = new MenuItem("✏️ Editar");
        miEditar.setOnAction(e -> editarLead(t.getSelectionModel().getSelectedItem()));
        MenuItem miHistorico = new MenuItem("📝 Histórico");
        miHistorico.setOnAction(e -> verHistorico(t.getSelectionModel().getSelectedItem()));
        MenuItem miConverter = new MenuItem("📦 Converter em Projeto");
        miConverter.setOnAction(e -> converterEmProjeto(t.getSelectionModel().getSelectedItem()));
        MenuItem miExcluir = new MenuItem("🗑️ Excluir");
        miExcluir.setOnAction(e -> excluirLead(t.getSelectionModel().getSelectedItem()));
        contextMenu.getItems().addAll(miEditar, miHistorico, new SeparatorMenuItem(), miConverter, new SeparatorMenuItem(), miExcluir);
        t.setContextMenu(contextMenu);

        return t;
    }

    private Callback<TableColumn<Lead, String>, TableCell<Lead, String>> statusCellFactory() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    getStyleClass().removeAll("status-prospeccao", "status-contato", "status-proposta",
                            "status-negociacao", "status-ganho", "status-perdido", "status-cliente");
                    switch (item) {
                        case "Prospecção" -> getStyleClass().add("status-prospeccao");
                        case "Contato Iniciado" -> getStyleClass().add("status-contato");
                        case "Proposta Enviada" -> getStyleClass().add("status-proposta");
                        case "Negociação" -> getStyleClass().add("status-negociacao");
                        case "Fechado - Ganho" -> getStyleClass().add("status-ganho");
                        case "Fechado - Perdido" -> getStyleClass().add("status-perdido");
                        case "Cliente Ativo" -> getStyleClass().add("status-cliente");
                    }
                }
            }
        };
    }

    private Callback<TableColumn<Lead, Number>, TableCell<Lead, Number>> formatCurrency() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("");
                else setText(String.format("R$ %,.2f", item.doubleValue()));
            }
        };
    }

    private HBox createBottomBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10));
        bar.getStyleClass().add("button-bar");

        Button btnNovo = new Button("➕ Novo Lead");
        btnNovo.getStyleClass().add("btn-primary");
        btnNovo.setOnAction(e -> novoLead());

        Button btnEditar = new Button("✏️ Editar");
        btnEditar.setOnAction(e -> editarLead(table.getSelectionModel().getSelectedItem()));

        Button btnHistorico = new Button("📝 Histórico");
        btnHistorico.setOnAction(e -> verHistorico(table.getSelectionModel().getSelectedItem()));

        Button btnConverter = new Button("📦 Converter");
        btnConverter.setOnAction(e -> converterEmProjeto(table.getSelectionModel().getSelectedItem()));

        Button btnExportar = new Button("📤 Exportar CSV");
        btnExportar.setOnAction(e -> exportarCSV());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(btnNovo, btnEditar, btnHistorico, btnConverter, spacer, btnExportar);
        return bar;
    }

    @Override
    public void carregarDados() throws SQLException {
        List<Lead> leads = leadDAO.findAll();
        Platform.runLater(() -> {
            leadsData.setAll(leads);
            atualizarFiltrosCombo();
        });
    }

    private void atualizarFiltrosCombo() {
        // Nichos únicos
        var nichos = leadsData.stream()
                .map(Lead::getNiche)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .toList();
        nicheFilter.getItems().setAll("Todos");
        nicheFilter.getItems().addAll(nichos);

        // Cidades únicas
        var cidades = leadsData.stream()
                .map(Lead::getCidade)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .toList();
        cidadeFilter.getItems().setAll("Todos");
        cidadeFilter.getItems().addAll(cidades);
    }

    private void aplicarFiltros() {
        filteredData.setPredicate(lead -> {
            String search = searchField.getText().toLowerCase().trim();
            if (!search.isEmpty()) {
                boolean match = (lead.getNomeNegocio() != null && lead.getNomeNegocio().toLowerCase().contains(search)) ||
                        (lead.getContatoNome() != null && lead.getContatoNome().toLowerCase().contains(search)) ||
                        (lead.getTelefone() != null && lead.getTelefone().contains(search)) ||
                        (lead.getEmail() != null && lead.getEmail().toLowerCase().contains(search)) ||
                        (lead.getInstagram() != null && lead.getInstagram().toLowerCase().contains(search)) ||
                        (lead.getObservacoes() != null && lead.getObservacoes().toLowerCase().contains(search));
                if (!match) return false;
            }

            String status = statusFilter.getValue();
            if (status != null && !status.equals("Todos") && !status.equals(lead.getStatus())) return false;

            String niche = nicheFilter.getValue();
            if (niche != null && !niche.equals("Todos") && !niche.equals(lead.getNiche())) return false;

            String cidade = cidadeFilter.getValue();
            if (cidade != null && !cidade.equals("Todos") && !cidade.equals(lead.getCidade())) return false;

            return true;
        });
    }

    private void limparFiltros() {
        searchField.clear();
        statusFilter.setValue("Todos");
        nicheFilter.setValue("Todos");
        cidadeFilter.setValue("Todos");
    }

    public void novoLead() {
        Lead lead = new Lead();
        lead.setPrimeiroContato(LocalDate.now());
        if (showLeadDialog(lead)) {
            try {
                leadDAO.insert(lead);
                mainWindow.showInfo("Sucesso", "Lead criado com ID: " + lead.getId());
                carregarDados();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao salvar lead: " + e.getMessage());
            }
        }
    }

    public void editarLead(Lead lead) {
        if (lead == null) {
            mainWindow.showInfo("Aviso", "Selecione um lead para editar");
            return;
        }
        if (showLeadDialog(lead)) {
            try {
                leadDAO.update(lead);
                mainWindow.showInfo("Sucesso", "Lead atualizado");
                carregarDados();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao atualizar: " + e.getMessage());
            }
        }
    }

    private boolean showLeadDialog(Lead lead) {
        Dialog<Lead> dialog = new Dialog<>();
        dialog.setTitle(lead.getId() > 0 ? "Editar Lead" : "Novo Lead");
        dialog.setHeaderText("Preencha os dados do lead");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setPrefWidth(500);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Campos
        ComboBox<String> cbStatus = new ComboBox<>(FXCollections.observableArrayList(Lead.STATUSES));
        cbStatus.setValue(lead.getStatus());

        TextField tfNome = new TextField(lead.getNomeNegocio());
        TextField tfNiche = new TextField(lead.getNiche());
        TextField tfContato = new TextField(lead.getContatoNome());
        TextField tfTelefone = new TextField(lead.getTelefone());
        TextField tfEmail = new TextField(lead.getEmail());
        TextField tfInsta = new TextField(lead.getInstagram());
        TextField tfEndereco = new TextField(lead.getEndereco());
        TextField tfCidade = new TextField(lead.getCidade());

        ComboBox<String> cbFonte = new ComboBox<>(FXCollections.observableArrayList(Lead.FONTES));
        cbFonte.setValue(lead.getFonte());

        DatePicker dpPrimeiro = new DatePicker(lead.getPrimeiroContato());
        DatePicker dpFollowup = new DatePicker(lead.getUltimoFollowup());
        TextField tfProxPasso = new TextField(lead.getProximoPasso());
        TextField tfValor = new TextField(lead.getValorEstimado() > 0 ? String.valueOf(lead.getValorEstimado()) : "");
        TextArea taObs = new TextArea(lead.getObservacoes());
        taObs.setPrefRowCount(3);

        int row = 0;
        grid.add(new Label("Status:*"), 0, row); grid.add(cbStatus, 1, row++);
        grid.add(new Label("Negócio:*"), 0, row); grid.add(tfNome, 1, row++);
        grid.add(new Label("Nicho:"), 0, row); grid.add(tfNiche, 1, row++);
        grid.add(new Label("Contato:"), 0, row); grid.add(tfContato, 1, row++);
        grid.add(new Label("Telefone:*"), 0, row); grid.add(tfTelefone, 1, row++);
        grid.add(new Label("Email:"), 0, row); grid.add(tfEmail, 1, row++);
        grid.add(new Label("Instagram:"), 0, row); grid.add(tfInsta, 1, row++);
        grid.add(new Label("Endereço:"), 0, row); grid.add(tfEndereco, 1, row++);
        grid.add(new Label("Cidade:"), 0, row); grid.add(tfCidade, 1, row++);
        grid.add(new Label("Fonte:"), 0, row); grid.add(cbFonte, 1, row++);
        grid.add(new Label("1º Contato:"), 0, row); grid.add(dpPrimeiro, 1, row++);
        grid.add(new Label("Últ. Follow-up:"), 0, row); grid.add(dpFollowup, 1, row++);
        grid.add(new Label("Próximo Passo:*"), 0, row); grid.add(tfProxPasso, 1, row++);
        grid.add(new Label("Valor Estimado:"), 0, row); grid.add(tfValor, 1, row++);
        grid.add(new Label("Observações:"), 0, row); grid.add(taObs, 1, row);

        dialog.getDialogPane().setContent(grid);

        // Validação
        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            if (tfNome.getText().isBlank() || tfTelefone.getText().isBlank() || tfProxPasso.getText().isBlank()) {
                mainWindow.showError("Validação", "Campos obrigatórios: Negócio, Telefone, Próximo Passo");
                e.consume();
                return;
            }
            lead.setStatus(cbStatus.getValue());
            lead.setNomeNegocio(tfNome.getText().trim());
            lead.setNiche(tfNiche.getText().trim());
            lead.setContatoNome(tfContato.getText().trim());
            lead.setTelefone(tfTelefone.getText().trim());
            lead.setEmail(tfEmail.getText().trim());
            lead.setInstagram(tfInsta.getText().trim());
            lead.setEndereco(tfEndereco.getText().trim());
            lead.setCidade(tfCidade.getText().trim());
            lead.setFonte(cbFonte.getValue());
            lead.setPrimeiroContato(dpPrimeiro.getValue());
            lead.setUltimoFollowup(dpFollowup.getValue());
            lead.setProximoPasso(tfProxPasso.getText().trim());
            try { lead.setValorEstimado(tfValor.getText().isBlank() ? 0 : Double.parseDouble(tfValor.getText())); }
            catch (NumberFormatException ex) { lead.setValorEstimado(0); }
            lead.setObservacoes(taObs.getText().trim());
        });

        Optional<Lead> result = dialog.showAndWait();
        return result.isPresent();
    }

    private void verHistorico(Lead lead) {
        if (lead == null) {
            mainWindow.showInfo("Aviso", "Selecione um lead");
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Histórico de Interações");
        dialog.setHeaderText("Lead: " + lead.getNomeNegocio());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefSize(820, 600);

        TableView<com.cryocybern.autotab.model.HistoricoInteracao> tv = new TableView<>();
        ObservableList<com.cryocybern.autotab.model.HistoricoInteracao> data = FXCollections.observableArrayList();
        tv.setItems(data);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<com.cryocybern.autotab.model.HistoricoInteracao, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDataInteracao() != null
                        ? c.getValue().getDataInteracao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                        : ""));
        colData.setPrefWidth(120);

        TableColumn<com.cryocybern.autotab.model.HistoricoInteracao, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(c -> c.getValue().tipoProperty());
        colTipo.setPrefWidth(110);

        TableColumn<com.cryocybern.autotab.model.HistoricoInteracao, String> colDesc = new TableColumn<>("Descrição");
        colDesc.setCellValueFactory(c -> c.getValue().descricaoProperty());
        colDesc.setPrefWidth(200);

        TableColumn<com.cryocybern.autotab.model.HistoricoInteracao, String> colRes = new TableColumn<>("Resultado");
        colRes.setCellValueFactory(c -> c.getValue().resultadoProperty());
        colRes.setPrefWidth(150);

        TableColumn<com.cryocybern.autotab.model.HistoricoInteracao, String> colProx = new TableColumn<>("Próxima Ação");
        colProx.setCellValueFactory(c -> c.getValue().proximaAcaoProperty());
        colProx.setPrefWidth(150);

        tv.getColumns().addAll(colData, colTipo, colDesc, colRes, colProx);

        // Formulário nova interação
        ComboBox<String> cbTipo = new ComboBox<>(FXCollections.observableArrayList(
                com.cryocybern.autotab.model.HistoricoInteracao.TIPOS));
        cbTipo.setValue("WhatsApp");
        TextField tfDesc = new TextField();
        tfDesc.setPromptText("O que foi conversado?");
        TextField tfRes = new TextField();
        tfRes.setPromptText("Qual o resultado?");
        TextField tfProx = new TextField();
        tfProx.setPromptText("Próxima ação (atualiza o lead)");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.add(new Label("Tipo:"), 0, 0); form.add(cbTipo, 1, 0);
        form.add(new Label("Descrição:"), 0, 1); form.add(tfDesc, 1, 1);
        form.add(new Label("Resultado:"), 0, 2); form.add(tfRes, 1, 2);
        form.add(new Label("Próxima ação:"), 0, 3); form.add(tfProx, 1, 3);

        Button btnAdd = new Button("➕ Registrar Interação");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> {
            if (tfDesc.getText().isBlank()) {
                mainWindow.showError("Validação", "Informe a descrição da interação");
                return;
            }
            try {
                var h = new com.cryocybern.autotab.model.HistoricoInteracao();
                h.setLeadId(lead.getId());
                h.setTipo(cbTipo.getValue());
                h.setDescricao(tfDesc.getText().trim());
                h.setResultado(tfRes.getText().trim());
                h.setProximaAcao(tfProx.getText().trim());
                h.setDataInteracao(java.time.LocalDateTime.now());
                historicoDAO.insert(h);

                lead.setUltimoFollowup(LocalDate.now());
                if (!tfProx.getText().isBlank()) {
                    lead.setProximoPasso(tfProx.getText().trim());
                }
                if (lead.getStatus().equals("Prospecção")) {
                    lead.setStatus("Contato Iniciado");
                }
                leadDAO.update(lead);

                data.setAll(historicoDAO.findByLeadId(lead.getId()));
                tfDesc.clear(); tfRes.clear(); tfProx.clear();
                carregarDados();
            } catch (SQLException ex) {
                mainWindow.showError("Erro", "Falha ao registrar interação: " + ex.getMessage());
            }
        });

        HBox formBox = new HBox(10, form, btnAdd);
        HBox.setHgrow(form, Priority.ALWAYS);
        formBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        VBox box = new VBox(10, tv, new Separator(), new Label("Nova interação:"), formBox);
        box.setPadding(new Insets(10));
        VBox.setVgrow(tv, Priority.ALWAYS);
        dialog.getDialogPane().setContent(box);

        try {
            data.setAll(historicoDAO.findByLeadId(lead.getId()));
        } catch (SQLException ex) {
            mainWindow.showError("Erro", "Falha ao carregar histórico: " + ex.getMessage());
        }

        dialog.showAndWait();
    }

    private void converterEmProjeto(Lead lead) {
        if (lead == null) {
            mainWindow.showInfo("Aviso", "Selecione um lead");
            return;
        }
        if (!lead.getStatus().equals("Fechado - Ganho") && !lead.getStatus().equals("Cliente Ativo")) {
            if (!mainWindow.showConfirm("Converter", "Este lead não está como 'Fechado - Ganho'. Converter mesmo assim?")) {
                return;
            }
        }
        // Abrir aba de projetos com pré-preenchimento
        mainWindow.getProjetosTab().novoProjetoDeLead(lead);
        mainWindow.getTabPane().getSelectionModel().select(mainWindow.getProjetosTab().getTab());
    }

    private void excluirLead(Lead lead) {
        if (lead == null) {
            mainWindow.showInfo("Aviso", "Selecione um lead");
            return;
        }
        if (mainWindow.showConfirm("Excluir", "Excluir lead '" + lead.getNomeNegocio() + "'?\nEsta ação não pode ser desfeita.")) {
            try {
                leadDAO.delete(lead.getId());
                carregarDados();
                mainWindow.showInfo("Sucesso", "Lead excluído");
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao excluir: " + e.getMessage());
            }
        }
    }

    private void exportarCSV() {
        try {
            String csv = mainWindow.getMetrics().exportarLeadsCSV();
            java.io.File file = new java.io.File(System.getProperty("user.home"), "leads_export_" + LocalDate.now() + ".csv");
            java.nio.file.Files.writeString(file.toPath(), csv);
            mainWindow.showInfo("Exportado", "CSV salvo em: " + file.getAbsolutePath());
        } catch (Exception e) {
            mainWindow.showError("Erro", "Falha ao exportar: " + e.getMessage());
        }
    }
}