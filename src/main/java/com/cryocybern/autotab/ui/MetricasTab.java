package com.cryocybern.autotab.ui;

import com.cryocybern.autotab.service.MetricsService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aba de Métricas: painel com indicadores automáticos, funil, metas e gráfico dos últimos 6 meses.
 */
public class MetricasTab extends BaseTab {

    private final MetricsService metrics;

    // Cards
    private Label cardReceita, cardDespesa, cardLucro, cardRecorrente, cardPendente;
    private Label cardConversao, cardLeadsSemana, cardPropostasSemana, cardFechamentos;
    private Label cardTarefasPendentes, cardTarefasHoje, cardTarefasVencidas;
    private Label cardTotalLeads, cardTotalProjetos, cardValorProjetos;
    private Label lblAtualizado;

    // Funil
    private VBox funilBox;

    // Metas
    private VBox metasBox;

    // Gráfico
    private BarChart<String, Number> chart;

    public MetricasTab(MainWindow mainWindow) {
        super(mainWindow, "Métricas", "📊");
        this.metrics = mainWindow.getMetrics();
    }

    @Override
    protected void initializeUI() {
        VBox contentBox = new VBox(16);
        contentBox.setPadding(new Insets(16));

        // Cabeçalho
        Label titulo = new Label("📊 Painel de Métricas");
        titulo.getStyleClass().add("dashboard-title");
        lblAtualizado = new Label();
        lblAtualizado.getStyleClass().add("muted-label");
        Button btnAtualizar = new Button("🔄 Atualizar métricas");
        btnAtualizar.setOnAction(e -> {
            try {
                carregarDados();
            } catch (Exception ex) {
                mainWindow.showError("Erro", "Falha ao carregar métricas: " + ex.getMessage());
            }
        });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, titulo, spacer, lblAtualizado, btnAtualizar);
        header.setAlignment(Pos.CENTER_LEFT);

        // Seção financeira
        cardReceita = valueLabel("card-receita");
        cardDespesa = valueLabel("card-despesa");
        cardLucro = valueLabel("card-lucro");
        cardRecorrente = valueLabel("card-recorrente");
        cardPendente = valueLabel("card-pendente");
        HBox financeCards = new HBox(12,
                card("Receita do Mês", cardReceita, ""),
                card("Despesas do Mês", cardDespesa, ""),
                card("Lucro do Mês", cardLucro, ""),
                card("Recorrente / mês", cardRecorrente, ""),
                card("A Receber (Projetos)", cardPendente, ""));
        growCards(financeCards);

        // Seção prospecção
        cardConversao = valueLabel("card-neutral");
        cardLeadsSemana = valueLabel("card-neutral");
        cardPropostasSemana = valueLabel("card-neutral");
        cardFechamentos = valueLabel("card-neutral");
        cardTotalLeads = valueLabel("card-neutral");
        cardTotalProjetos = valueLabel("card-neutral");
        cardValorProjetos = valueLabel("card-neutral");
        HBox prospecCards = new HBox(12,
                card("Taxa de Conversão", cardConversao, ""),
                card("Leads (7 dias)", cardLeadsSemana, ""),
                card("Propostas (7 dias)", cardPropostasSemana, ""),
                card("Fechamentos no Mês", cardFechamentos, ""),
                card("Total de Leads", cardTotalLeads, ""),
                card("Total de Projetos", cardTotalProjetos, ""),
                card("Carteira de Projetos", cardValorProjetos, ""));
        growCards(prospecCards);

        // Seção tarefas
        cardTarefasPendentes = valueLabel("card-neutral");
        cardTarefasHoje = valueLabel("card-neutral");
        cardTarefasVencidas = valueLabel("card-neutral");
        HBox tarefasCards = new HBox(12,
                card("Tarefas Pendentes", cardTarefasPendentes, ""),
                card("Tarefas para Hoje", cardTarefasHoje, ""),
                card("Tarefas Vencidas", cardTarefasVencidas, ""));
        growCards(tarefasCards);

        // Funil + Metas lado a lado
        funilBox = new VBox(8);
        VBox funilPanel = new VBox(8, sectionTitle("🔻 Funil de Vendas"), funilBox);
        funilPanel.getStyleClass().add("panel");
        funilPanel.setPadding(new Insets(14));

        metasBox = new VBox(10);
        VBox metasPanel = new VBox(8, sectionTitle("🎯 Metas"), metasBox);
        metasPanel.getStyleClass().add("panel");
        metasPanel.setPadding(new Insets(14));

        HBox.setHgrow(funilPanel, Priority.ALWAYS);
        HBox.setHgrow(metasPanel, Priority.ALWAYS);
        HBox funilMetas = new HBox(16, funilPanel, metasPanel);

        // Gráfico
        CategoryAxis eixoX = new CategoryAxis();
        NumberAxis eixoY = new NumberAxis();
        eixoY.setLabel("R$");
        chart = new BarChart<>(eixoX, eixoY);
        chart.setTitle("Receita x Lucro — Últimos 6 meses");
        chart.setLegendVisible(true);
        chart.setAnimated(false);
        chart.setPrefHeight(320);
        chart.setCategoryGap(24);
        VBox chartPanel = new VBox(8, chart);
        chartPanel.getStyleClass().add("panel");
        chartPanel.setPadding(new Insets(14));

        contentBox.getChildren().addAll(
                header,
                sectionTitle("💰 Resumo Financeiro (mês atual)"), financeCards,
                sectionTitle("🤝 Prospecção & Vendas"), prospecCards,
                sectionTitle("✅ Tarefas"), tarefasCards,
                funilMetas,
                chartPanel);

        ScrollPane scroll = new ScrollPane(contentBox);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("dashboard-scroll");
        content.setCenter(scroll);
    }

    private Label valueLabel(String styleClass) {
        Label l = new Label("—");
        l.getStyleClass().add("card-value");
        if (styleClass != null && !styleClass.isBlank()) l.getStyleClass().add(styleClass);
        return l;
    }

    private VBox card(String titulo, Label valor, String extraStyle) {
        Label lbl = new Label(titulo);
        lbl.getStyleClass().add("card-title");
        lbl.setWrapText(true);
        VBox card = new VBox(4, lbl, valor);
        card.getStyleClass().add("card");
        if (extraStyle != null && !extraStyle.isBlank()) card.getStyleClass().add(extraStyle);
        card.setPadding(new Insets(12));
        card.setMinWidth(140);
        return card;
    }

    private void growCards(HBox box) {
        for (Node n : box.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
            if (n instanceof Region r) r.setMaxWidth(Double.MAX_VALUE);
        }
    }

    private Label sectionTitle(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section-title");
        return l;
    }

    private String fmtMoney(double v) {
        return String.format("R$ %,.2f", v);
    }

    @Override
    public void carregarDados() throws SQLException {
        // Coleta os dados (fora da FX thread quando chamado pelo MainWindow em background)
        Map<String, Integer> funil = metrics.getFunilVendas();
        double taxaConversao = metrics.getTaxaConversao();

        double receitaMes = metrics.getReceitaMes(LocalDate.now());
        double despesaMes = metrics.getDespesaMes(LocalDate.now());
        double lucroMes = metrics.getLucroMes(LocalDate.now());
        double recorrente = metrics.getReceitaRecorrenteAtual();
        double pendente = metrics.getReceitaPendente();

        int leadsSemana = metrics.getLeadsNovaSemana();
        int propostasSemana = metrics.getPropostasEnviadasSemana();
        int fechamentosMes = metrics.getFechamentosMes();
        int tarefasPendentes = metrics.getTarefasPendentes();
        int tarefasHoje = metrics.getTarefasHoje();
        int tarefasVencidas = metrics.getTarefasVencidas();

        MetricsService.MetasStatus metas = metrics.getMetasStatus();
        double valorProjetos = metrics.getValorTotalProjetos();
        List<Double> receitas6 = metrics.getUltimos6MesesReceita();
        List<Double> lucros6 = metrics.getUltimos6MesesLucro();
        int totalProjetos = contarProjetos();

        int totalLeads = funil.values().stream().mapToInt(Integer::intValue).sum();
        Map<String, Integer> funilCopy = new LinkedHashMap<>(funil);

        Platform.runLater(() -> {
            cardReceita.setText(fmtMoney(receitaMes));
            cardDespesa.setText(fmtMoney(despesaMes));
            cardLucro.setText(fmtMoney(lucroMes));
            cardLucro.getStyleClass().removeAll("value-positive", "value-negative");
            cardLucro.getStyleClass().add(lucroMes >= 0 ? "value-positive" : "value-negative");
            cardRecorrente.setText(fmtMoney(recorrente));
            cardPendente.setText(fmtMoney(pendente));

            cardConversao.setText(String.format("%.1f%%", taxaConversao));
            cardLeadsSemana.setText(String.valueOf(leadsSemana));
            cardPropostasSemana.setText(String.valueOf(propostasSemana));
            cardFechamentos.setText(String.valueOf(fechamentosMes));
            cardTotalLeads.setText(String.valueOf(totalLeads));
            cardTotalProjetos.setText(String.valueOf(totalProjetos));
            cardValorProjetos.setText(fmtMoney(valorProjetos));

            cardTarefasPendentes.setText(String.valueOf(tarefasPendentes));
            cardTarefasHoje.setText(String.valueOf(tarefasHoje));
            cardTarefasVencidas.setText(String.valueOf(tarefasVencidas));
            cardTarefasVencidas.getStyleClass().removeAll("value-positive", "value-negative");
            cardTarefasVencidas.getStyleClass().add(tarefasVencidas > 0 ? "value-negative" : "value-positive");

            atualizarFunil(funilCopy);
            atualizarMetas(metas);
            atualizarGrafico(receitas6, lucros6);
            lblAtualizado.setText("Atualizado em " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    + " às " + java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        });
    }

    private int contarProjetos() {
        try {
            return new com.cryocybern.autotab.dao.ProjetoDAO().findAll().size();
        } catch (SQLException e) {
            return 0;
        }
    }

    private void atualizarFunil(Map<String, Integer> funil) {
        funilBox.getChildren().clear();
        int max = funil.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        if (max <= 0) max = 1;

        for (Map.Entry<String, Integer> e : funil.entrySet()) {
            Label nome = new Label(e.getKey());
            nome.setMinWidth(130);
            nome.setPrefWidth(130);

            ProgressBar bar = new ProgressBar(e.getValue() / (double) max);
            bar.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(bar, Priority.ALWAYS);
            bar.getStyleClass().add("funil-bar");
            if (e.getKey().contains("Ganho") || e.getKey().equals("Cliente Ativo")) {
                bar.getStyleClass().add("funil-bar-ganho");
            } else if (e.getKey().contains("Perdido")) {
                bar.getStyleClass().add("funil-bar-perdido");
            }

            Label qtd = new Label(String.valueOf(e.getValue()));
            qtd.setMinWidth(34);
            qtd.setAlignment(Pos.CENTER_RIGHT);
            qtd.getStyleClass().add("funil-count");

            HBox linha = new HBox(10, nome, bar, qtd);
            linha.setAlignment(Pos.CENTER_LEFT);
            funilBox.getChildren().add(linha);
        }
    }

    private void atualizarMetas(MetricsService.MetasStatus m) {
        metasBox.getChildren().clear();
        metasBox.getChildren().addAll(
                metaRow("Leads novos / semana", m.leadsSemana, m.metaLeadsSemana, m.pctLeads()),
                metaRow("Propostas / semana", m.propostasSemana, m.metaPropostasSemana, m.pctPropostas()),
                metaRow("Fechamentos / mês", m.fechamentosMes, m.metaFechamentosMes, m.pctFechamentos()),
                metaRow("Receita do mês", m.receitaMes, m.metaReceitaMes, m.pctReceita()),
                metaRow("Lucro do mês", m.lucroMes, m.metaLucroMes, m.pctLucro()),
                metaRow("Recorrente / mês", m.recorrenteAtual, m.metaRecorrente, m.pctRecorrente())
        );
        Label dica = new Label("As metas são configuráveis na aba ⚙️ Config.");
        dica.getStyleClass().add("muted-label");
        metasBox.getChildren().add(dica);
    }

    private VBox metaRow(String titulo, double atual, double meta, double pct) {
        boolean dinheiro = titulo.contains("R$") || titulo.contains("Receita") || titulo.contains("Lucro")
                || titulo.contains("Recorrente");
        String txtAtual = dinheiro ? fmtMoney(atual) : String.format("%.0f", atual);
        String txtMeta = dinheiro ? fmtMoney(meta) : String.format("%.0f", meta);
        Label lbl = new Label(titulo + "  —  " + txtAtual + " / " + txtMeta);
        lbl.getStyleClass().add("goal-label");

        ProgressBar bar = new ProgressBar(Math.min(pct / 100.0, 1.0));
        if (pct > 1.0) bar.setProgress(1.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.getStyleClass().add("goal-bar");
        if (pct >= 100) bar.getStyleClass().add("goal-bar-ok");
        else if (pct >= 50) bar.getStyleClass().add("goal-bar-mid");

        Label lblPct = new Label(String.format("%.0f%%", pct));
        lblPct.getStyleClass().add("goal-pct");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(6, lbl, spacer, lblPct);

        return new VBox(3, top, bar);
    }

    private void atualizarGrafico(List<Double> receitas, List<Double> lucros) {
        chart.getData().clear();
        XYChart.Series<String, Number> serieReceita = new XYChart.Series<>();
        serieReceita.setName("Receita");
        XYChart.Series<String, Number> serieLucro = new XYChart.Series<>();
        serieLucro.setName("Lucro");

        YearMonth agora = YearMonth.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM/yy");
        for (int i = 0; i < receitas.size(); i++) {
            YearMonth ym = agora.minusMonths(receitas.size() - 1 - i);
            String label = ym.format(fmt);
            serieReceita.getData().add(new XYChart.Data<>(label, receitas.get(i)));
            serieLucro.getData().add(new XYChart.Data<>(label, lucros.get(i)));
        }
        chart.getData().addAll(serieReceita, serieLucro);
    }
}
