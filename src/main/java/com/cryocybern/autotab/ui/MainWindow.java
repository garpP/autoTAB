package com.cryocybern.autotab.ui;

import com.cryocybern.autotab.service.MetricsService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Janela principal do autoTab
 */
public class MainWindow {

    private static final Logger log = LoggerFactory.getLogger(MainWindow.class);

    private final Stage stage;
    private final MetricsService metrics = new MetricsService();
    private TabPane tabPane;
    private Label statusLabel;
    private Label userLabel;

    // Abas
    private LeadsTab leadsTab;
    private ProjetosTab projetosTab;
    private FinanceiroTab financeiroTab;
    private TarefasTab tarefasTab;
    private MetricasTab metricasTab;
    private ConfigTab configTab;

    public MainWindow(Stage stage) {
        this.stage = stage;
        initializeUI();
    }

    private void initializeUI() {
        stage.setTitle("autoTab - Prospecção & Lucros | CryoCybern");
        stage.setMinWidth(1200);
        stage.setMinHeight(750);

        // Layout principal
        BorderPane root = new BorderPane();
        root.setTop(createToolbar());
        root.setCenter(createTabPane());
        root.setBottom(createStatusBar());

        Scene scene = new Scene(root);
        var css = getClass().getResource("/styles.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            log.warn("styles.css não encontrado no classpath");
        }
        stage.setScene(scene);

        // Fechar corretamente
        stage.setOnCloseRequest(e -> onClose());
    }

    private Node createToolbar() {
        ToolBar toolbar = new ToolBar();
        toolbar.getStyleClass().add("main-toolbar");

        // Logo/Título
        Label title = new Label("📊 autoTab");
        title.getStyleClass().add("app-title");

        // Espaçador
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Botões de ação rápida
        Button btnNovoLead = new Button("➕ Novo Lead");
        btnNovoLead.getStyleClass().add("btn-primary");
        btnNovoLead.setOnAction(e -> leadsTab.novoLead());

        Button btnNovoProjeto = new Button("📦 Novo Projeto");
        btnNovoProjeto.setOnAction(e -> projetosTab.novoProjeto());

        Button btnNovaReceita = new Button("💰 Nova Receita");
        btnNovaReceita.setOnAction(e -> financeiroTab.novaReceita());

        Button btnNovaDespesa = new Button("💸 Nova Despesa");
        btnNovaDespesa.setOnAction(e -> financeiroTab.novaDespesa());

        Button btnNovaTarefa = new Button("✅ Nova Tarefa");
        btnNovaTarefa.setOnAction(e -> tarefasTab.novaTarefa());

        Button btnAtualizar = new Button("🔄 Atualizar");
        btnAtualizar.setOnAction(e -> atualizarTudo());

        Button btnBackup = new Button("💾 Backup");
        btnBackup.setOnAction(e -> fazerBackup());

        toolbar.getItems().addAll(title, spacer,
                btnNovoLead, btnNovoProjeto,
                new Separator(),
                btnNovaReceita, btnNovaDespesa,
                new Separator(),
                btnNovaTarefa,
                new Separator(),
                btnAtualizar, btnBackup);

        return toolbar;
    }

    private TabPane createTabPane() {
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        leadsTab = new LeadsTab(this);
        projetosTab = new ProjetosTab(this);
        financeiroTab = new FinanceiroTab(this);
        tarefasTab = new TarefasTab(this);
        metricasTab = new MetricasTab(this);
        configTab = new ConfigTab(this);

        // Constrói a interface depois que os campos das subclasses foram inicializados
        leadsTab.init();
        projetosTab.init();
        financeiroTab.init();
        tarefasTab.init();
        metricasTab.init();
        configTab.init();

        tabPane.getTabs().addAll(
                leadsTab.getTab(),
                projetosTab.getTab(),
                financeiroTab.getTab(),
                tarefasTab.getTab(),
                metricasTab.getTab(),
                configTab.getTab()
        );

        // Listener para recarregar dados ao trocar de aba
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null) {
                recarregarAba(newTab);
            }
        });

        return tabPane;
    }

    private void recarregarAba(Tab tab) {
        try {
            if (tab == leadsTab.getTab()) leadsTab.carregarDados();
            else if (tab == projetosTab.getTab()) projetosTab.carregarDados();
            else if (tab == financeiroTab.getTab()) financeiroTab.carregarDados();
            else if (tab == tarefasTab.getTab()) tarefasTab.carregarDados();
            else if (tab == metricasTab.getTab()) metricasTab.carregarDados();
            else if (tab == configTab.getTab()) configTab.carregarDados();
        } catch (Exception e) {
            log.error("Erro ao recarregar aba", e);
            showError("Erro ao recarregar", e.getMessage());
        }
    }

    private Node createStatusBar() {
        HBox statusBar = new HBox(10);
        statusBar.getStyleClass().add("status-bar");
        statusBar.setPadding(new Insets(5, 10, 5, 10));

        statusLabel = new Label("Pronto");
        statusLabel.getStyleClass().add("status-text");

        userLabel = new Label("CryoCybern | " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        userLabel.getStyleClass().add("status-text");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Indicador de conexão DB
        Label dbStatus = new Label("🟢 SQLite Local");
        dbStatus.getStyleClass().add("status-text");

        statusBar.getChildren().addAll(statusLabel, spacer, userLabel, dbStatus);
        return statusBar;
    }

    public void setStatus(String msg) {
        Platform.runLater(() -> statusLabel.setText(msg));
    }

    public void showError(String title, String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
        });
    }

    public void showInfo(String title, String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
        });
    }

    public boolean showConfirm(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    public void atualizarTudo() {
        setStatus("Atualizando...");
        Thread t = new Thread(() -> {
            try {
                leadsTab.carregarDados();
                projetosTab.carregarDados();
                financeiroTab.carregarDados();
                tarefasTab.carregarDados();
                metricasTab.carregarDados();
                configTab.carregarDados();
                Platform.runLater(() -> setStatus("Atualizado em "
                        + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
            } catch (Exception e) {
                log.error("Erro ao atualizar", e);
                Platform.runLater(() -> showError("Erro ao atualizar", e.getMessage()));
            }
        }, "autotab-refresh");
        t.setDaemon(true);
        t.start();
    }

    private void fazerBackup() {
        javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
        chooser.setTitle("Salvar backup do banco");
        chooser.setInitialFileName("autotab_backup_" + LocalDate.now() + ".db");
        java.io.File home = new java.io.File(System.getProperty("user.home"));
        if (home.isDirectory()) chooser.setInitialDirectory(home);
        chooser.getExtensionFilters().addAll(
                new javafx.stage.FileChooser.ExtensionFilter("Banco SQLite (*.db)", "*.db"),
                new javafx.stage.FileChooser.ExtensionFilter("Todos os arquivos", "*.*"));
        java.io.File destino = chooser.showSaveDialog(stage);
        if (destino == null) return;
        try {
            metrics.backupDatabase(destino);
            showInfo("Backup", "Backup salvo em:\n" + destino.getAbsolutePath());
        } catch (Exception e) {
            log.error("Erro no backup", e);
            showError("Erro", "Falha ao gerar backup: " + e.getMessage());
        }
    }

    public void onClose() {
        log.info("Fechando janela principal");
    }

    public Stage getStage() { return stage; }
    public TabPane getTabPane() { return tabPane; }
    public MetricsService getMetrics() { return metrics; }
    public LeadsTab getLeadsTab() { return leadsTab; }
    public ProjetosTab getProjetosTab() { return projetosTab; }
    public FinanceiroTab getFinanceiroTab() { return financeiroTab; }
    public TarefasTab getTarefasTab() { return tarefasTab; }
    public MetricasTab getMetricasTab() { return metricasTab; }
    public ConfigTab getConfigTab() { return configTab; }

    public void show() {
        stage.show();
        // Carregar dados iniciais
        atualizarTudo();
    }
}