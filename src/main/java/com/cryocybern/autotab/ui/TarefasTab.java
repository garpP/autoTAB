package com.cryocybern.autotab.ui;

import com.cryocybern.autotab.dao.LeadDAO;
import com.cryocybern.autotab.dao.ProjetoDAO;
import com.cryocybern.autotab.dao.TarefaDAO;
import com.cryocybern.autotab.model.Lead;
import com.cryocybern.autotab.model.Projeto;
import com.cryocybern.autotab.model.Tarefa;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Callback;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Aba de Tarefas / To-do com prazos, prioridades e vínculo com leads/projetos.
 */
public class TarefasTab extends BaseTab {

    private final TarefaDAO tarefaDAO = new TarefaDAO();
    private final ProjetoDAO projetoDAO = new ProjetoDAO();
    private final LeadDAO leadDAO = new LeadDAO();

    private TableView<Tarefa> table;
    private final ObservableList<Tarefa> tarefasData = FXCollections.observableArrayList();
    private FilteredList<Tarefa> filteredData;

    private TextField searchField;
    private ComboBox<String> statusFilter;
    private ComboBox<String> prioridadeFilter;
    private ComboBox<String> visaoFilter;
    private Label lblResumo;

    public TarefasTab(MainWindow mainWindow) {
        super(mainWindow, "Tarefas", "✅");
    }

    @Override
    protected void initializeUI() {
        HBox topBar = createTopBar();
        table = createTable();
        filteredData = new FilteredList<>(tarefasData, t -> true);
        table.setItems(filteredData);
        HBox bottomBar = createBottomBar();

        VBox center = new VBox(10, topBar, table, bottomBar);
        VBox.setVgrow(table, Priority.ALWAYS);
        center.setPadding(new Insets(10));
        content.setCenter(center);
    }

    private HBox createTopBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(6));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("filter-bar");

        searchField = new TextField();
        searchField.setPromptText("🔍 Buscar por título ou descrição...");
        searchField.setPrefWidth(260);
        searchField.textProperty().addListener((obs, o, v) -> aplicarFiltros());

        statusFilter = new ComboBox<>(FXCollections.observableArrayList(
                "Todos", "Pendente", "Em Andamento", "Concluída", "Cancelada"));
        statusFilter.setValue("Todos");
        statusFilter.setOnAction(e -> aplicarFiltros());

        prioridadeFilter = new ComboBox<>(FXCollections.observableArrayList(
                "Todas", "Alta", "Média", "Baixa"));
        prioridadeFilter.setValue("Todas");
        prioridadeFilter.setOnAction(e -> aplicarFiltros());

        visaoFilter = new ComboBox<>(FXCollections.observableArrayList(
                "Todas", "Vencidas", "Para hoje", "Próximos 7 dias", "Sem data"));
        visaoFilter.setValue("Todas");
        visaoFilter.setOnAction(e -> aplicarFiltros());

        Button btnLimpar = new Button("Limpar");
        btnLimpar.setOnAction(e -> {
            searchField.clear();
            statusFilter.setValue("Todos");
            prioridadeFilter.setValue("Todas");
            visaoFilter.setValue("Todas");
            aplicarFiltros();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblResumo = new Label();
        lblResumo.getStyleClass().add("muted-label");

        bar.getChildren().addAll(
                new Label("Busca:"), searchField,
                new Label("Status:"), statusFilter,
                new Label("Prioridade:"), prioridadeFilter,
                new Label("Visão:"), visaoFilter,
                btnLimpar, spacer, lblResumo);
        return bar;
    }

    private TableView<Tarefa> createTable() {
        TableView<Tarefa> t = new TableView<>();
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.getStyleClass().add("data-table");
        t.setPlaceholder(new Label("Nenhuma tarefa encontrada"));

        TableColumn<Tarefa, Number> colId = new TableColumn<>("#");
        colId.setCellValueFactory(c -> c.getValue().idProperty());
        colId.setPrefWidth(45);

        TableColumn<Tarefa, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(c -> c.getValue().statusProperty());
        colStatus.setCellFactory(tarefaStatusCellFactory());
        colStatus.setPrefWidth(120);

        TableColumn<Tarefa, String> colPrio = new TableColumn<>("Prioridade");
        colPrio.setCellValueFactory(c -> c.getValue().prioridadeProperty());
        colPrio.setCellFactory(prioridadeCellFactory());
        colPrio.setPrefWidth(95);

        TableColumn<Tarefa, String> colTitulo = new TableColumn<>("Título");
        colTitulo.setCellValueFactory(c -> c.getValue().tituloProperty());
        colTitulo.setPrefWidth(240);

        TableColumn<Tarefa, String> colVenc = new TableColumn<>("Vencimento");
        colVenc.setCellValueFactory(c -> {
            Tarefa tarefa = c.getValue();
            if (tarefa.getDataVencimento() == null) return new SimpleStringProperty("—");
            String txt = tarefa.getDataVencimento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            if (tarefa.isVencida()) txt = "⚠ " + txt;
            else if (tarefa.isHoje() && !"Concluída".equals(tarefa.getStatus())) txt = "📍 " + txt;
            return new SimpleStringProperty(txt);
        });
        colVenc.setPrefWidth(110);

        TableColumn<Tarefa, String> colVinculo = new TableColumn<>("Vínculo");
        colVinculo.setCellValueFactory(c -> new SimpleStringProperty(descreverVinculo(c.getValue())));
        colVinculo.setPrefWidth(160);

        TableColumn<Tarefa, String> colDesc = new TableColumn<>("Descrição");
        colDesc.setCellValueFactory(c -> c.getValue().descricaoProperty());
        colDesc.setPrefWidth(220);

        TableColumn<Tarefa, String> colConcl = new TableColumn<>("Concluída em");
        colConcl.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDataConclusao() != null
                        ? c.getValue().getDataConclusao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : ""));
        colConcl.setPrefWidth(100);

        t.getColumns().addAll(colId, colStatus, colPrio, colTitulo, colVenc, colVinculo, colDesc, colConcl);

        t.setRowFactory(tv -> {
            TableRow<Tarefa> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) editarTarefa(row.getItem());
            });
            return row;
        });

        ContextMenu menu = new ContextMenu();
        MenuItem miEditar = new MenuItem("✏️ Editar");
        miEditar.setOnAction(e -> editarTarefa(t.getSelectionModel().getSelectedItem()));
        MenuItem miConcluir = new MenuItem("✅ Concluir / Reabrir");
        miConcluir.setOnAction(e -> alternarConclusao(t.getSelectionModel().getSelectedItem()));
        MenuItem miExcluir = new MenuItem("🗑️ Excluir");
        miExcluir.setOnAction(e -> excluirTarefa(t.getSelectionModel().getSelectedItem()));
        menu.getItems().addAll(miEditar, miConcluir, new SeparatorMenuItem(), miExcluir);
        t.setContextMenu(menu);

        return t;
    }

    private Callback<TableColumn<Tarefa, String>, TableCell<Tarefa, String>> tarefaStatusCellFactory() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("status-tarefa-pendente", "status-tarefa-andamento",
                        "status-tarefa-concluida", "status-tarefa-cancelada");
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    switch (item) {
                        case "Pendente" -> getStyleClass().add("status-tarefa-pendente");
                        case "Em Andamento" -> getStyleClass().add("status-tarefa-andamento");
                        case "Concluída" -> getStyleClass().add("status-tarefa-concluida");
                        case "Cancelada" -> getStyleClass().add("status-tarefa-cancelada");
                    }
                }
            }
        };
    }

    private Callback<TableColumn<Tarefa, String>, TableCell<Tarefa, String>> prioridadeCellFactory() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("prioridade-alta", "prioridade-media", "prioridade-baixa");
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    switch (item) {
                        case "Alta" -> getStyleClass().add("prioridade-alta");
                        case "Média" -> getStyleClass().add("prioridade-media");
                        case "Baixa" -> getStyleClass().add("prioridade-baixa");
                    }
                }
            }
        };
    }

    private String descreverVinculo(Tarefa t) {
        StringBuilder sb = new StringBuilder();
        if (t.getProjetoId() > 0) {
            sb.append("📦 #").append(t.getProjetoId());
        }
        if (t.getLeadId() > 0) {
            if (sb.length() > 0) sb.append("  ");
            sb.append("👤 #").append(t.getLeadId());
        }
        return sb.length() == 0 ? "—" : sb.toString();
    }

    private HBox createBottomBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(6));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("button-bar");

        Button btnNova = new Button("➕ Nova Tarefa");
        btnNova.getStyleClass().add("btn-primary");
        btnNova.setOnAction(e -> novaTarefa());

        Button btnEditar = new Button("✏️ Editar");
        btnEditar.setOnAction(e -> editarTarefa(table.getSelectionModel().getSelectedItem()));

        Button btnConcluir = new Button("✅ Concluir / Reabrir");
        btnConcluir.setOnAction(e -> alternarConclusao(table.getSelectionModel().getSelectedItem()));

        Button btnExcluir = new Button("🗑️ Excluir");
        btnExcluir.setOnAction(e -> excluirTarefa(table.getSelectionModel().getSelectedItem()));

        bar.getChildren().addAll(btnNova, btnEditar, btnConcluir, btnExcluir);
        return bar;
    }

    @Override
    public void carregarDados() throws SQLException {
        List<Tarefa> tarefas = tarefaDAO.findAll();
        Platform.runLater(() -> {
            tarefasData.setAll(tarefas);
            aplicarFiltros();
            atualizarResumo();
        });
    }

    private void atualizarResumo() {
        long pendentes = tarefasData.stream()
                .filter(t -> "Pendente".equals(t.getStatus()) || "Em Andamento".equals(t.getStatus())).count();
        long hoje = tarefasData.stream().filter(Tarefa::isHoje)
                .filter(t -> !"Concluída".equals(t.getStatus())).count();
        long vencidas = tarefasData.stream().filter(Tarefa::isVencida).count();
        lblResumo.setText("Pendentes: " + pendentes + "  |  Hoje: " + hoje + "  |  Vencidas: " + vencidas
                + "  |  Exibindo: " + filteredData.size());
    }

    private void aplicarFiltros() {
        filteredData.setPredicate(t -> {
            String search = searchField.getText() == null ? "" : searchField.getText().toLowerCase().trim();
            if (!search.isEmpty()) {
                boolean match = (t.getTitulo() != null && t.getTitulo().toLowerCase().contains(search))
                        || (t.getDescricao() != null && t.getDescricao().toLowerCase().contains(search));
                if (!match) return false;
            }

            String status = statusFilter.getValue();
            if (status != null && !status.equals("Todos") && !status.equals(t.getStatus())) return false;

            String prio = prioridadeFilter.getValue();
            if (prio != null && !prio.equals("Todas") && !prio.equals(t.getPrioridade())) return false;

            String visao = visaoFilter.getValue();
            if (visao != null && !visao.equals("Todas")) {
                boolean concluida = "Concluída".equals(t.getStatus());
                LocalDate venc = t.getDataVencimento();
                switch (visao) {
                    case "Vencidas" -> { if (!t.isVencida()) return false; }
                    case "Para hoje" -> { if (concluida || venc == null || !venc.equals(LocalDate.now())) return false; }
                    case "Próximos 7 dias" -> {
                        if (concluida || venc == null) return false;
                        LocalDate hoje = LocalDate.now();
                        if (venc.isBefore(hoje) || venc.isAfter(hoje.plusDays(7))) return false;
                    }
                    case "Sem data" -> { if (concluida || venc != null) return false; }
                    default -> {}
                }
            }
            return true;
        });
        atualizarResumo();
    }

    public void novaTarefa() {
        Tarefa tarefa = new Tarefa();
        tarefa.setPrioridade("Média");
        tarefa.setStatus("Pendente");
        if (showTarefaDialog(tarefa)) {
            try {
                tarefaDAO.insert(tarefa);
                carregarDados();
                mainWindow.setStatus("Tarefa criada");
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao salvar tarefa: " + e.getMessage());
            }
        }
    }

    private void editarTarefa(Tarefa tarefa) {
        if (tarefa == null) { mainWindow.showInfo("Aviso", "Selecione uma tarefa"); return; }
        if (showTarefaDialog(tarefa)) {
            try {
                tarefaDAO.update(tarefa);
                carregarDados();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao atualizar tarefa: " + e.getMessage());
            }
        }
    }

    private boolean showTarefaDialog(Tarefa tarefa) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(tarefa.getId() > 0 ? "Editar Tarefa" : "Nova Tarefa");
        dialog.setHeaderText("Dados da tarefa");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setPrefWidth(500);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField tfTitulo = new TextField(tarefa.getTitulo());
        TextArea taDesc = new TextArea(tarefa.getDescricao());
        taDesc.setPrefRowCount(2);

        ComboBox<String> cbPrioridade = new ComboBox<>(FXCollections.observableArrayList(Tarefa.PRIORIDADES));
        cbPrioridade.setValue(tarefa.getPrioridade() != null ? tarefa.getPrioridade() : "Média");

        ComboBox<String> cbStatus = new ComboBox<>(FXCollections.observableArrayList(Tarefa.STATUSES));
        cbStatus.setValue(tarefa.getStatus() != null ? tarefa.getStatus() : "Pendente");

        DatePicker dpVenc = new DatePicker(tarefa.getDataVencimento());

        ComboBox<String> cbProjeto = new ComboBox<>();
        cbProjeto.getItems().add("Nenhum");
        try {
            for (Projeto p : projetoDAO.findAll()) {
                cbProjeto.getItems().add(p.getId() + " - " + p.getPacote());
            }
        } catch (SQLException ignored) {}
        cbProjeto.setValue("Nenhum");
        if (tarefa.getProjetoId() > 0) {
            String prefix = tarefa.getProjetoId() + " - ";
            cbProjeto.getItems().stream().filter(s -> s.startsWith(prefix)).findFirst()
                    .ifPresent(cbProjeto::setValue);
        }

        ComboBox<String> cbLead = new ComboBox<>();
        cbLead.getItems().add("Nenhum");
        try {
            for (Lead l : leadDAO.findAll()) {
                cbLead.getItems().add(l.getId() + " - " + l.getNomeNegocio());
            }
        } catch (SQLException ignored) {}
        cbLead.setValue("Nenhum");
        if (tarefa.getLeadId() > 0) {
            String prefix = tarefa.getLeadId() + " - ";
            cbLead.getItems().stream().filter(s -> s.startsWith(prefix)).findFirst()
                    .ifPresent(cbLead::setValue);
        }

        int row = 0;
        grid.add(new Label("Título:*"), 0, row); grid.add(tfTitulo, 1, row++);
        grid.add(new Label("Descrição:"), 0, row); grid.add(taDesc, 1, row++);
        grid.add(new Label("Prioridade:"), 0, row); grid.add(cbPrioridade, 1, row++);
        grid.add(new Label("Status:"), 0, row); grid.add(cbStatus, 1, row++);
        grid.add(new Label("Vencimento:"), 0, row); grid.add(dpVenc, 1, row++);
        grid.add(new Label("Projeto:"), 0, row); grid.add(cbProjeto, 1, row++);
        grid.add(new Label("Lead:"), 0, row); grid.add(cbLead, 1, row);

        dialog.getDialogPane().setContent(grid);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            if (tfTitulo.getText().isBlank()) {
                mainWindow.showError("Validação", "O título é obrigatório");
                e.consume();
                return;
            }
            tarefa.setTitulo(tfTitulo.getText().trim());
            tarefa.setDescricao(taDesc.getText().trim());
            tarefa.setPrioridade(cbPrioridade.getValue());
            String novoStatus = cbStatus.getValue();
            if ("Concluída".equals(novoStatus) && !"Concluída".equals(tarefa.getStatus())) {
                tarefa.setDataConclusao(LocalDate.now());
            } else if (!"Concluída".equals(novoStatus)) {
                tarefa.setDataConclusao(null);
            }
            tarefa.setStatus(novoStatus);
            tarefa.setDataVencimento(dpVenc.getValue());
            tarefa.setProjetoId(extrairId(cbProjeto.getValue()));
            tarefa.setLeadId(extrairId(cbLead.getValue()));
        });

        return Optional.ofNullable(dialog.showAndWait().orElse(ButtonType.CANCEL))
                .map(bt -> bt == ButtonType.OK).orElse(false);
    }

    private int extrairId(String selecao) {
        if (selecao == null || selecao.equals("Nenhum") || !selecao.contains(" - ")) return 0;
        try {
            return Integer.parseInt(selecao.split(" - ")[0]);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void alternarConclusao(Tarefa tarefa) {
        if (tarefa == null) { mainWindow.showInfo("Aviso", "Selecione uma tarefa"); return; }
        try {
            if ("Concluída".equals(tarefa.getStatus())) {
                tarefa.setStatus("Pendente");
                tarefa.setDataConclusao(null);
            } else {
                tarefa.setStatus("Concluída");
                tarefa.setDataConclusao(LocalDate.now());
            }
            tarefaDAO.update(tarefa);
            carregarDados();
        } catch (SQLException e) {
            mainWindow.showError("Erro", "Falha ao atualizar tarefa: " + e.getMessage());
        }
    }

    private void excluirTarefa(Tarefa tarefa) {
        if (tarefa == null) { mainWindow.showInfo("Aviso", "Selecione uma tarefa"); return; }
        if (mainWindow.showConfirm("Excluir", "Excluir tarefa '" + tarefa.getTitulo() + "'?")) {
            try {
                tarefaDAO.delete(tarefa.getId());
                carregarDados();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao excluir tarefa: " + e.getMessage());
            }
        }
    }
}
