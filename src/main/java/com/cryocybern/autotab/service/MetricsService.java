package com.cryocybern.autotab.service;

import com.cryocybern.autotab.dao.*;
import com.cryocybern.autotab.db.DatabaseManager;
import com.cryocybern.autotab.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Serviço de métricas e cálculos automáticos (lucros, funil, metas, etc.)
 */
public class MetricsService {

    private static final Logger log = LoggerFactory.getLogger(MetricsService.class);

    private final LeadDAO leadDAO = new LeadDAO();
    private final ProjetoDAO projetoDAO = new ProjetoDAO();
    private final ReceitaDAO receitaDAO = new ReceitaDAO();
    private final DespesaDAO despesaDAO = new DespesaDAO();
    private final TarefaDAO tarefaDAO = new TarefaDAO();
    private final HistoricoInteracaoDAO historicoDAO = new HistoricoInteracaoDAO();

    // ==================== FUNIL DE VENDAS ====================

    public Map<String, Integer> getFunilVendas() throws SQLException {
        Map<String, Integer> funil = new LinkedHashMap<>();
        Map<String, Integer> counts = leadDAO.countByStatus();

        String[] ordem = {
            "Prospecção", "Contato Iniciado", "Proposta Enviada",
            "Negociação", "Fechado - Ganho", "Fechado - Perdido", "Cliente Ativo"
        };

        for (String s : ordem) {
            funil.put(s, counts.getOrDefault(s, 0));
        }
        return funil;
    }

    public double getTaxaConversao() throws SQLException {
        Map<String, Integer> funil = getFunilVendas();
        int totalTopo = funil.values().stream().mapToInt(Integer::intValue).sum();
        int ganhos = funil.getOrDefault("Fechado - Ganho", 0);
        return totalTopo > 0 ? (ganhos * 100.0 / totalTopo) : 0;
    }

    // ==================== RECEITAS & LUCROS ====================

    public double getReceitaMes(LocalDate mes) throws SQLException {
        YearMonth ym = YearMonth.from(mes);
        return receitaDAO.sumByPeriodo(ym.atDay(1), ym.atEndOfMonth());
    }

    public double getDespesaMes(LocalDate mes) throws SQLException {
        YearMonth ym = YearMonth.from(mes);
        return despesaDAO.sumByPeriodo(ym.atDay(1), ym.atEndOfMonth());
    }

    public double getLucroMes(LocalDate mes) throws SQLException {
        return getReceitaMes(mes) - getDespesaMes(mes);
    }

    public Map<String, Double> getReceitasPorTipoMes(LocalDate mes) throws SQLException {
        YearMonth ym = YearMonth.from(mes);
        return receitaDAO.sumByTipoPeriodo(ym.atDay(1), ym.atEndOfMonth());
    }

    public Map<String, Double> getDespesasPorCategoriaMes(LocalDate mes) throws SQLException {
        YearMonth ym = YearMonth.from(mes);
        return despesaDAO.sumByCategoriaPeriodo(ym.atDay(1), ym.atEndOfMonth());
    }

    public List<Double> getUltimos6MesesLucro() throws SQLException {
        List<Double> lucros = new ArrayList<>();
        LocalDate hoje = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate mes = hoje.minusMonths(i).withDayOfMonth(1);
            lucros.add(getLucroMes(mes));
        }
        return lucros;
    }

    public List<Double> getUltimos6MesesReceita() throws SQLException {
        List<Double> receitas = new ArrayList<>();
        LocalDate hoje = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate mes = hoje.minusMonths(i).withDayOfMonth(1);
            receitas.add(getReceitaMes(mes));
        }
        return receitas;
    }

    public double getReceitaRecorrenteAtual() throws SQLException {
        // Soma de manutenções mensais de projetos ativos/entregues
        double total = 0;
        for (Projeto p : projetoDAO.findByStatus("Entregue")) {
            total += p.getManutencaoMensal();
        }
        for (Projeto p : projetoDAO.findByStatus("Cliente Ativo")) {
            total += p.getManutencaoMensal();
        }
        return total;
    }

    public double getReceitaPendente() throws SQLException {
        double total = 0;
        for (Projeto p : projetoDAO.findAll()) {
            if (!p.isEntradaRecebida()) total += p.getValorEntrada();
            if (!p.isEntregaRecebida()) total += p.getValorEntrega();
        }
        return total;
    }

    // ==================== MÉTRICAS DE PROSPECÇÃO ====================

    public int getLeadsNovaSemana() throws SQLException {
        LocalDate inicioSemana = LocalDate.now().minusDays(7);
        int count = 0;
        for (Lead l : leadDAO.findAll()) {
            if (l.getCriadoEm() != null && l.getCriadoEm().toLocalDate().isAfter(inicioSemana)) {
                count++;
            }
        }
        return count;
    }

    public int getPropostasEnviadasSemana() throws SQLException {
        LocalDate inicioSemana = LocalDate.now().minusDays(7);
        int count = 0;
        for (Lead l : leadDAO.findByStatus("Proposta Enviada")) {
            if (l.getAtualizadoEm() != null && l.getAtualizadoEm().toLocalDate().isAfter(inicioSemana)) {
                count++;
            }
        }
        return count;
    }

    public int getFechamentosMes() throws SQLException {
        YearMonth ym = YearMonth.now();
        int count = 0;
        for (Lead l : leadDAO.findByStatus("Fechado - Ganho")) {
            if (l.getAtualizadoEm() != null &&
                YearMonth.from(l.getAtualizadoEm()).equals(ym)) {
                count++;
            }
        }
        return count;
    }

    public int getTarefasPendentes() throws SQLException {
        return tarefaDAO.findPendentes().size();
    }

    public int getTarefasVencidas() throws SQLException {
        return tarefaDAO.findVencidas(LocalDate.now()).size();
    }

    public int getTarefasHoje() throws SQLException {
        return tarefaDAO.findParaHoje(LocalDate.now()).size();
    }

    // ==================== METAS ====================

    public MetasStatus getMetasStatus() throws SQLException {
        MetasStatus m = new MetasStatus();
        m.leadsSemana = getLeadsNovaSemana();
        m.propostasSemana = getPropostasEnviadasSemana();
        m.fechamentosMes = getFechamentosMes();
        m.receitaMes = getReceitaMes(LocalDate.now());
        m.lucroMes = getLucroMes(LocalDate.now());
        m.recorrenteAtual = getReceitaRecorrenteAtual();
        m.pendenteReceber = getReceitaPendente();

        // Metas configuráveis (lidas da tabela configuracoes)
        m.metaLeadsSemana = (int) com.cryocybern.autotab.db.DatabaseManager.getConfigDouble("meta_leads_semana", 10);
        m.metaPropostasSemana = (int) com.cryocybern.autotab.db.DatabaseManager.getConfigDouble("meta_propostas_semana", 3);
        m.metaFechamentosMes = (int) com.cryocybern.autotab.db.DatabaseManager.getConfigDouble("meta_fechamentos_mes", 2);
        m.metaReceitaMes = com.cryocybern.autotab.db.DatabaseManager.getConfigDouble("meta_receita_mes", 5000);
        m.metaLucroMes = com.cryocybern.autotab.db.DatabaseManager.getConfigDouble("meta_lucro_mes", 3000);
        m.metaRecorrente = com.cryocybern.autotab.db.DatabaseManager.getConfigDouble("meta_recorrente", 1000);

        return m;
    }

    public static class MetasStatus {
        public int leadsSemana, metaLeadsSemana;
        public int propostasSemana, metaPropostasSemana;
        public int fechamentosMes, metaFechamentosMes;
        public double receitaMes, metaReceitaMes;
        public double lucroMes, metaLucroMes;
        public double recorrenteAtual, metaRecorrente;
        public double pendenteReceber;

        public double pctLeads() { return metaLeadsSemana > 0 ? leadsSemana * 100.0 / metaLeadsSemana : 0; }
        public double pctPropostas() { return metaPropostasSemana > 0 ? propostasSemana * 100.0 / metaPropostasSemana : 0; }
        public double pctFechamentos() { return metaFechamentosMes > 0 ? fechamentosMes * 100.0 / metaFechamentosMes : 0; }
        public double pctReceita() { return metaReceitaMes > 0 ? receitaMes * 100.0 / metaReceitaMes : 0; }
        public double pctLucro() { return metaLucroMes > 0 ? lucroMes * 100.0 / metaLucroMes : 0; }
        public double pctRecorrente() { return metaRecorrente > 0 ? recorrenteAtual * 100.0 / metaRecorrente : 0; }
    }

    // ==================== PROJETOS - CÁLCULOS ====================

    public double getValorTotalProjetos() throws SQLException {
        return projetoDAO.findAll().stream()
                .mapToDouble(Projeto::getValorVenda)
                .sum();
    }

    public double getValorTotalComDesconto(double descontoPct) throws SQLException {
        return projetoDAO.findAll().stream()
                .mapToDouble(p -> p.getValorComDesconto(descontoPct))
                .sum();
    }

    public Map<String, Integer> getProjetosPorPacote() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (Projeto p : projetoDAO.findAll()) {
            map.merge(p.getPacote(), 1, Integer::sum);
        }
        return map;
    }

    public Map<String, Double> getValorPorPacote() throws SQLException {
        Map<String, Double> map = new LinkedHashMap<>();
        for (Projeto p : projetoDAO.findAll()) {
            map.merge(p.getPacote(), p.getValorVenda(), Double::sum);
        }
        return map;
    }

    // ==================== EXPORTAÇÃO DE DADOS ====================

    public String exportarLeadsCSV() throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Status,Nome Negócio,Nicho,Contato,Telefone,Email,Instagram,Endereço,Cidade,Fonte,Primeiro Contato,Último Follow-up,Próximo Passo,Valor Estimado,Observações,Criado Em\n");
        for (Lead l : leadDAO.findAll()) {
            sb.append(escapeCsv(l.getId())).append(',')
              .append(escapeCsv(l.getStatus())).append(',')
              .append(escapeCsv(l.getNomeNegocio())).append(',')
              .append(escapeCsv(l.getNiche())).append(',')
              .append(escapeCsv(l.getContatoNome())).append(',')
              .append(escapeCsv(l.getTelefone())).append(',')
              .append(escapeCsv(l.getEmail())).append(',')
              .append(escapeCsv(l.getInstagram())).append(',')
              .append(escapeCsv(l.getEndereco())).append(',')
              .append(escapeCsv(l.getCidade())).append(',')
              .append(escapeCsv(l.getFonte())).append(',')
              .append(escapeCsv(l.getPrimeiroContato())).append(',')
              .append(escapeCsv(l.getUltimoFollowup())).append(',')
              .append(escapeCsv(l.getProximoPasso())).append(',')
              .append(l.getValorEstimado()).append(',')
              .append(escapeCsv(l.getObservacoes())).append(',')
              .append(escapeCsv(l.getCriadoEm())).append('\n');
        }
        return sb.toString();
    }

    public String exportarProjetosCSV() throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Lead ID,Pacote,Valor Venda,Valor Entrada,Valor Entrega,Manutenção Mensal,Data Fechamento,Data Entrega Prevista,Data Entrega Real,Entrada Recebida,Entrega Recebida,Depoimento,Indicação,Status,Observações\n");
        for (Projeto p : projetoDAO.findAll()) {
            sb.append(p.getId()).append(',')
              .append(p.getLeadId()).append(',')
              .append(escapeCsv(p.getPacote())).append(',')
              .append(p.getValorVenda()).append(',')
              .append(p.getValorEntrada()).append(',')
              .append(p.getValorEntrega()).append(',')
              .append(p.getManutencaoMensal()).append(',')
              .append(escapeCsv(p.getDataFechamento())).append(',')
              .append(escapeCsv(p.getDataEntregaPrevista())).append(',')
              .append(escapeCsv(p.getDataEntregaReal())).append(',')
              .append(p.isEntradaRecebida()).append(',')
              .append(p.isEntregaRecebida()).append(',')
              .append(p.isDepoimentoColetado()).append(',')
              .append(p.isIndicacaoGerada()).append(',')
              .append(escapeCsv(p.getStatus())).append(',')
              .append(escapeCsv(p.getObservacoes())).append('\n');
        }
        return sb.toString();
    }

    public String exportarFinanceiroCSV(LocalDate inicio, LocalDate fim) throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("Tipo,Data,Descrição,Valor,Projeto ID\n");

        for (Receita r : receitaDAO.findByPeriodo(inicio, fim)) {
            sb.append("RECEITA,").append(r.getDataRecebimento()).append(',')
              .append(escapeCsv(r.getDescricao())).append(',')
              .append(r.getValor()).append(',')
              .append(r.getProjetoId()).append('\n');
        }
        for (Despesa d : despesaDAO.findByPeriodo(inicio, fim)) {
            sb.append("DESPESA,").append(d.getDataDespesa()).append(',')
              .append(escapeCsv(d.getDescricao())).append(',')
              .append(-d.getValor()).append(',')
              .append("").append('\n');
        }
        return sb.toString();
    }

    private String escapeCsv(Object obj) {
        if (obj == null) return "";
        String s = obj.toString();
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    // ==================== BACKUP ====================

    public void backupDatabase(java.io.File dest) throws Exception {
        DatabaseManager.backupTo(dest);
    }
}