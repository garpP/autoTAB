package com.cryocybern.autotab.ui;

import com.cryocybern.autotab.dao.DespesaDAO;
import com.cryocybern.autotab.dao.ProjetoDAO;
import com.cryocybern.autotab.dao.ReceitaDAO;
import com.cryocybern.autotab.model.Despesa;
import com.cryocybern.autotab.model.Projeto;
import com.cryocybern.autotab.model.Receita;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Callback;

import java.io.File;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Aba Financeiro: receitas, despesas, lucro e resumo do período.
 */
public class FinanceiroTab extends BaseTab {

    private final ReceitaDAO receitaDAO = new ReceitaDAO();
    private final DespesaDAO despesaDAO = new DespesaDAO();
    private final ProjetoDAO projetoDAO = new ProjetoDAO();

    private TableView<Receita> receitasTable;
    private TableView<Despesa> despesasTable;
    private final ObservableList<Receita> receitasData = FXCollections.observableArrayList();
    private final ObservableList<Despesa> despesasData = FXCollections.observableArrayList();

    private ComboBox<String> periodoFilter;
    private Label lblReceita;
    private Label lblDespesa;
    private Label lblLucro;
    private Label lblPendente;
    private Label lblRecorrente;
    private Label lblPeriodoInfo;

    public FinanceiroTab(MainWindow mainWindow) {
        super(mainWindow, "Financeiro", "💰");
    }

    @Override
    protected void initializeUI() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        HBox cards = createCards();
        HBox filterBar = createFilterBar();

        receitasTable = createReceitasTable();
        despesasTable = createDespesasTable();

        VBox recBox = new VBox(6, createSectionHeader("📈 Receitas", true, this::novaReceita, this::editarReceitaSelecionada), receitasTable);
        VBox.setVgrow(receitasTable, Priority.ALWAYS);
        VBox despBox = new VBox(6, createSectionHeader("📉 Despesas", false, this::novaDespesa, this::editarDespesaSelecionada), despesasTable);
        VBox.setVgrow(despesasTable, Priority.ALWAYS);

        SplitPane split = new SplitPane(recBox, despBox);
        split.setOrientation(javafx.geometry.Orientation.VERTICAL);
        split.setDividerPositions(0.5);
        VBox.setVgrow(split, Priority.ALWAYS);

        root.getChildren().addAll(cards, filterBar, split);
        content.setCenter(root);
    }

    private HBox createCards() {
        lblReceita = new Label("R$ 0,00");
        lblDespesa = new Label("R$ 0,00");
        lblLucro = new Label("R$ 0,00");
        lblPendente = new Label("R$ 0,00");
        lblRecorrente = new Label("R$ 0,00");

        HBox box = new HBox(12,
                createCard("Receita do Período", lblReceita, "card-receita"),
                createCard("Despesas do Período", lblDespesa, "card-despesa"),
                createCard("Lucro do Período", lblLucro, "card-lucro"),
                createCard("A Receber (Projetos)", lblPendente, "card-pendente"),
                createCard("Recorrente / mês", lblRecorrente, "card-recorrente"));
        for (javafx.scene.Node n : box.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }
        return box;
    }

    private VBox createCard(String titulo, Label valor, String styleClass) {
        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("card-title");
        valor.getStyleClass().add("card-value");
        VBox card = new VBox(4, lblTitulo, valor);
        card.getStyleClass().addAll("card", styleClass);
        card.setPadding(new Insets(14));
        card.setPrefWidth(200);
        return card;
    }

    private HBox createFilterBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(4, 0, 4, 0));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("filter-bar");

        periodoFilter = new ComboBox<>(FXCollections.observableArrayList(
                "Mês atual", "Últimos 30 dias", "Últimos 90 dias", "Este ano", "Todo período"));
        periodoFilter.setValue("Mês atual");
        periodoFilter.setOnAction(e -> recarregar());

        lblPeriodoInfo = new Label();
        lblPeriodoInfo.getStyleClass().add("muted-label");

        Button btnAtualizar = new Button("🔄 Atualizar");
        btnAtualizar.setOnAction(e -> recarregar());

        Button btnExportar = new Button("📤 Exportar CSV");
        btnExportar.setOnAction(e -> exportarCSV());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(new Label("Período:"), periodoFilter, lblPeriodoInfo, spacer, btnAtualizar, btnExportar);
        return bar;
    }

    private HBox createSectionHeader(String titulo, boolean receita, Runnable novo, Runnable editar) {
        Label lbl = new Label(titulo);
        lbl.getStyleClass().add("section-title");

        Button btnNovo = new Button(receita ? "➕ Nova Receita" : "➕ Nova Despesa");
        btnNovo.getStyleClass().add("btn-primary");
        btnNovo.setOnAction(e -> novo.run());

        Button btnEditar = new Button("✏️ Editar");
        btnEditar.setOnAction(e -> editar.run());

        Button btnExcluir = new Button("🗑️ Excluir");
        btnExcluir.setOnAction(e -> {
            if (receita) excluirReceitaSelecionada();
            else excluirDespesaSelecionada();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, lbl, spacer, btnNovo, btnEditar, btnExcluir);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(4, 0, 0, 0));
        return header;
    }

    private TableView<Receita> createReceitasTable() {
        TableView<Receita> t = new TableView<>();
        t.setItems(receitasData);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.setPlaceholder(new Label("Nenhuma receita no período"));
        t.setMinHeight(120);

        TableColumn<Receita, Number> colId = new TableColumn<>("#");
        colId.setCellValueFactory(c -> c.getValue().idProperty());
        colId.setPrefWidth(45);

        TableColumn<Receita, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(c -> new SimpleStringProperty(formatDate(c.getValue().getDataRecebimento())));
        colData.setPrefWidth(90);

        TableColumn<Receita, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(c -> c.getValue().tipoProperty());
        colTipo.setPrefWidth(130);

        TableColumn<Receita, String> colDesc = new TableColumn<>("Descrição");
        colDesc.setCellValueFactory(c -> c.getValue().descricaoProperty());
        colDesc.setPrefWidth(220);

        TableColumn<Receita, String> colProjeto = new TableColumn<>("Projeto");
        colProjeto.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getProjetoId() > 0 ? "#" + c.getValue().getProjetoId() : "—"));
        colProjeto.setPrefWidth(80);

        TableColumn<Receita, Number> colValor = new TableColumn<>("Valor");
        colValor.setCellValueFactory(c -> c.getValue().valorProperty());
        colValor.setCellFactory(moneyCell());
        colValor.setPrefWidth(110);

        TableColumn<Receita, String> colObs = new TableColumn<>("Observações");
        colObs.setCellValueFactory(c -> c.getValue().observacoesProperty());
        colObs.setPrefWidth(180);

        t.getColumns().addAll(colId, colData, colTipo, colDesc, colProjeto, colValor, colObs);
        t.setRowFactory(tv -> {
            TableRow<Receita> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) editarReceita(row.getItem());
            });
            return row;
        });
        return t;
    }

    private TableView<Despesa> createDespesasTable() {
        TableView<Despesa> t = new TableView<>();
        t.setItems(despesasData);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.setPlaceholder(new Label("Nenhuma despesa no período"));
        t.setMinHeight(120);

        TableColumn<Despesa, Number> colId = new TableColumn<>("#");
        colId.setCellValueFactory(c -> c.getValue().idProperty());
        colId.setPrefWidth(45);

        TableColumn<Despesa, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(c -> new SimpleStringProperty(formatDate(c.getValue().getDataDespesa())));
        colData.setPrefWidth(90);

        TableColumn<Despesa, String> colCat = new TableColumn<>("Categoria");
        colCat.setCellValueFactory(c -> c.getValue().categoriaProperty());
        colCat.setPrefWidth(150);

        TableColumn<Despesa, String> colDesc = new TableColumn<>("Descrição");
        colDesc.setCellValueFactory(c -> c.getValue().descricaoProperty());
        colDesc.setPrefWidth(220);

        TableColumn<Despesa, String> colRec = new TableColumn<>("Recorrente");
        colRec.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isRecorrente() ? "🔁 Sim" : "—"));
        colRec.setPrefWidth(90);

        TableColumn<Despesa, Number> colValor = new TableColumn<>("Valor");
        colValor.setCellValueFactory(c -> c.getValue().valorProperty());
        colValor.setCellFactory(moneyCell());
        colValor.setPrefWidth(110);

        TableColumn<Despesa, String> colObs = new TableColumn<>("Observações");
        colObs.setCellValueFactory(c -> c.getValue().observacoesProperty());
        colObs.setPrefWidth(180);

        t.getColumns().addAll(colId, colData, colCat, colDesc, colRec, colValor, colObs);
        t.setRowFactory(tv -> {
            TableRow<Despesa> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) editarDespesa(row.getItem());
            });
            return row;
        });
        return t;
    }

    private Callback<TableColumn<Receita, Number>, TableCell<Receita, Number>> moneyCellReceita() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : formatMoney(item.doubleValue()));
            }
        };
    }

    private <S> Callback<TableColumn<S, Number>, TableCell<S, Number>> moneyCell() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : formatMoney(item.doubleValue()));
            }
        };
    }

    private String formatMoney(double v) {
        return String.format("R$ %,.2f", v);
    }

    private String formatDate(LocalDate d) {
        return d == null ? "" : d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    // ==================== PERÍODO / CARREGAMENTO ====================

    private record Periodo(LocalDate inicio, LocalDate fim, String label) {}

    private Periodo getPeriodo() {
        LocalDate hoje = LocalDate.now();
        String sel = periodoFilter != null ? periodoFilter.getValue() : "Mês atual";
        if (sel == null) sel = "Mês atual";
        return switch (sel) {
            case "Últimos 30 dias" -> new Periodo(hoje.minusDays(30), hoje, "Últimos 30 dias");
            case "Últimos 90 dias" -> new Periodo(hoje.minusDays(90), hoje, "Últimos 90 dias");
            case "Este ano" -> new Periodo(LocalDate.of(hoje.getYear(), 1, 1), LocalDate.of(hoje.getYear(), 12, 31),
                    "Ano " + hoje.getYear());
            case "Todo período" -> new Periodo(LocalDate.of(2000, 1, 1), LocalDate.of(2100, 12, 31), "Todo o período");
            default -> {
                YearMonth ym = YearMonth.from(hoje);
                yield new Periodo(ym.atDay(1), ym.atEndOfMonth(),
                        String.format("%02d/%d", ym.getMonthValue(), ym.getYear()));
            }
        };
    }

    @Override
    public void carregarDados() throws SQLException {
        recarregar();
    }

    private void recarregar() {
        try {
            Periodo p = getPeriodo();
            List<Receita> receitas = receitaDAO.findByPeriodo(p.inicio(), p.fim());
            List<Despesa> despesas = despesaDAO.findByPeriodo(p.inicio(), p.fim());

            double totalReceita = receitas.stream().mapToDouble(Receita::getValor).sum();
            double totalDespesa = despesas.stream().mapToDouble(Despesa::getValor).sum();
            double lucro = totalReceita - totalDespesa;
            double pendente = mainWindow.getMetrics().getReceitaPendente();
            double recorrente = mainWindow.getMetrics().getReceitaRecorrenteAtual();

            Platform.runLater(() -> {
                receitasData.setAll(receitas);
                despesasData.setAll(despesas);
                lblReceita.setText(formatMoney(totalReceita));
                lblDespesa.setText(formatMoney(totalDespesa));
                lblLucro.setText(formatMoney(lucro));
                lblLucro.getStyleClass().removeAll("value-positive", "value-negative");
                lblLucro.getStyleClass().add(lucro >= 0 ? "value-positive" : "value-negative");
                lblPendente.setText(formatMoney(pendente));
                lblRecorrente.setText(formatMoney(recorrente));
                lblPeriodoInfo.setText(p.label() + "  (" + p.inicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        + " a " + p.fim().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
            });
        } catch (SQLException e) {
            mainWindow.showError("Erro", "Falha ao carregar financeiro: " + e.getMessage());
        }
    }

    // ==================== RECEITAS ====================

    public void novaReceita() {
        Receita r = new Receita();
        r.setDataRecebimento(LocalDate.now());
        if (showReceitaDialog(r)) {
            try {
                receitaDAO.insert(r);
                recarregar();
                mainWindow.setStatus("Receita registrada");
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao salvar receita: " + e.getMessage());
            }
        }
    }

    private void editarReceitaSelecionada() {
        Receita r = receitasTable.getSelectionModel().getSelectedItem();
        if (r == null) { mainWindow.showInfo("Aviso", "Selecione uma receita"); return; }
        editarReceita(r);
    }

    private void editarReceita(Receita r) {
        if (showReceitaDialog(r)) {
            try {
                receitaDAO.update(r);
                recarregar();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao atualizar receita: " + e.getMessage());
            }
        }
    }

    private void excluirReceitaSelecionada() {
        Receita r = receitasTable.getSelectionModel().getSelectedItem();
        if (r == null) { mainWindow.showInfo("Aviso", "Selecione uma receita"); return; }
        if (mainWindow.showConfirm("Excluir", "Excluir receita '" + r.getDescricao() + "'?")) {
            try {
                receitaDAO.delete(r.getId());
                recarregar();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao excluir receita: " + e.getMessage());
            }
        }
    }

    private boolean showReceitaDialog(Receita r) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(r.getId() > 0 ? "Editar Receita" : "Nova Receita");
        dialog.setHeaderText("Dados da receita");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setPrefWidth(480);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<String> cbProjeto = new ComboBox<>();
        cbProjeto.getItems().add("Nenhum");
        try {
            for (Projeto p : projetoDAO.findAll()) {
                cbProjeto.getItems().add(p.getId() + " - " + p.getPacote()
                        + " (" + formatMoney(p.getValorVenda()) + ")");
            }
        } catch (SQLException ignored) {}
        if (r.getProjetoId() > 0) {
            cbProjeto.getItems().stream()
                    .filter(s -> s.startsWith(r.getProjetoId() + " - "))
                    .findFirst()
                    .ifPresent(cbProjeto::setValue);
            if (cbProjeto.getValue() == null) cbProjeto.setValue("Nenhum");
        } else {
            cbProjeto.setValue("Nenhum");
        }

        ComboBox<String> cbTipo = new ComboBox<>(FXCollections.observableArrayList(Receita.TIPOS));
        cbTipo.setValue(r.getTipo() != null ? r.getTipo() : Receita.TIPOS[0]);

        TextField tfDesc = new TextField(r.getDescricao());
        TextField tfValor = new TextField(r.getValor() > 0 ? String.valueOf(r.getValor()) : "");
        DatePicker dpData = new DatePicker(r.getDataRecebimento());
        TextArea taObs = new TextArea(r.getObservacoes());
        taObs.setPrefRowCount(3);

        int row = 0;
        grid.add(new Label("Projeto:"), 0, row); grid.add(cbProjeto, 1, row++);
        grid.add(new Label("Tipo:*"), 0, row); grid.add(cbTipo, 1, row++);
        grid.add(new Label("Descrição:"), 0, row); grid.add(tfDesc, 1, row++);
        grid.add(new Label("Valor (R$):*"), 0, row); grid.add(tfValor, 1, row++);
        grid.add(new Label("Data:*"), 0, row); grid.add(dpData, 1, row++);
        grid.add(new Label("Observações:"), 0, row); grid.add(taObs, 1, row);

        dialog.getDialogPane().setContent(grid);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            Double valor = parseValor(tfValor.getText());
            if (cbTipo.getValue() == null || valor == null || valor <= 0 || dpData.getValue() == null) {
                mainWindow.showError("Validação", "Tipo, Valor (maior que zero) e Data são obrigatórios");
                e.consume();
                return;
            }
            String sel = cbProjeto.getValue();
            int projetoId = 0;
            if (sel != null && sel.contains(" - ")) {
                try { projetoId = Integer.parseInt(sel.split(" - ")[0]); } catch (NumberFormatException ignored) {}
            }
            r.setProjetoId(projetoId);
            r.setTipo(cbTipo.getValue());
            r.setDescricao(tfDesc.getText().trim());
            r.setValor(valor);
            r.setDataRecebimento(dpData.getValue());
            r.setObservacoes(taObs.getText().trim());
        });

        return dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    // ==================== DESPESAS ====================

    public void novaDespesa() {
        Despesa d = new Despesa();
        d.setDataDespesa(LocalDate.now());
        if (showDespesaDialog(d)) {
            try {
                despesaDAO.insert(d);
                recarregar();
                mainWindow.setStatus("Despesa registrada");
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao salvar despesa: " + e.getMessage());
            }
        }
    }

    private void editarDespesaSelecionada() {
        Despesa d = despesasTable.getSelectionModel().getSelectedItem();
        if (d == null) { mainWindow.showInfo("Aviso", "Selecione uma despesa"); return; }
        editarDespesa(d);
    }

    private void editarDespesa(Despesa d) {
        if (showDespesaDialog(d)) {
            try {
                despesaDAO.update(d);
                recarregar();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao atualizar despesa: " + e.getMessage());
            }
        }
    }

    private void excluirDespesaSelecionada() {
        Despesa d = despesasTable.getSelectionModel().getSelectedItem();
        if (d == null) { mainWindow.showInfo("Aviso", "Selecione uma despesa"); return; }
        if (mainWindow.showConfirm("Excluir", "Excluir despesa '" + d.getDescricao() + "'?")) {
            try {
                despesaDAO.delete(d.getId());
                recarregar();
            } catch (SQLException e) {
                mainWindow.showError("Erro", "Falha ao excluir despesa: " + e.getMessage());
            }
        }
    }

    private boolean showDespesaDialog(Despesa d) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(d.getId() > 0 ? "Editar Despesa" : "Nova Despesa");
        dialog.setHeaderText("Dados da despesa");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setPrefWidth(480);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<String> cbCategoria = new ComboBox<>(FXCollections.observableArrayList(Despesa.CATEGORIAS));
        cbCategoria.setValue(d.getCategoria() != null ? d.getCategoria() : Despesa.CATEGORIAS[0]);

        TextField tfDesc = new TextField(d.getDescricao());
        TextField tfValor = new TextField(d.getValor() > 0 ? String.valueOf(d.getValor()) : "");
        DatePicker dpData = new DatePicker(d.getDataDespesa());
        CheckBox chkRecorrente = new CheckBox("Despesa recorrente (mensal)");
        chkRecorrente.setSelected(d.isRecorrente());
        TextArea taObs = new TextArea(d.getObservacoes());
        taObs.setPrefRowCount(3);

        int row = 0;
        grid.add(new Label("Categoria:*"), 0, row); grid.add(cbCategoria, 1, row++);
        grid.add(new Label("Descrição:"), 0, row); grid.add(tfDesc, 1, row++);
        grid.add(new Label("Valor (R$):*"), 0, row); grid.add(tfValor, 1, row++);
        grid.add(new Label("Data:*"), 0, row); grid.add(dpData, 1, row++);
        grid.add(new Label(""), 0, row); grid.add(chkRecorrente, 1, row++);
        grid.add(new Label("Observações:"), 0, row); grid.add(taObs, 1, row);

        dialog.getDialogPane().setContent(grid);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            Double valor = parseValor(tfValor.getText());
            if (cbCategoria.getValue() == null || valor == null || valor <= 0 || dpData.getValue() == null) {
                mainWindow.showError("Validação", "Categoria, Valor (maior que zero) e Data são obrigatórios");
                e.consume();
                return;
            }
            d.setCategoria(cbCategoria.getValue());
            d.setDescricao(tfDesc.getText().trim());
            d.setValor(valor);
            d.setDataDespesa(dpData.getValue());
            d.setRecorrente(chkRecorrente.isSelected());
            d.setObservacoes(taObs.getText().trim());
        });

        return dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    // ==================== UTIL ====================

    private Double parseValor(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return Double.parseDouble(s.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void exportarCSV() {
        try {
            Periodo p = getPeriodo();
            String csv = mainWindow.getMetrics().exportarFinanceiroCSV(p.inicio(), p.fim());
            File file = new File(System.getProperty("user.home"),
                    "financeiro_export_" + LocalDate.now() + ".csv");
            Files.writeString(file.toPath(), csv);
            mainWindow.showInfo("Exportado", "CSV salvo em: " + file.getAbsolutePath());
        } catch (Exception e) {
            mainWindow.showError("Erro", "Falha ao exportar: " + e.getMessage());
        }
    }
}
