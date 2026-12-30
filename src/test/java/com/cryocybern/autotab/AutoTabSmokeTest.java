package com.cryocybern.autotab;

import com.cryocybern.autotab.dao.*;
import com.cryocybern.autotab.db.DatabaseManager;
import com.cryocybern.autotab.model.*;
import com.cryocybern.autotab.service.MetricsService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste de fumaça: valida banco local, DAOs, métricas, configurações, backup e CSV
 * usando uma pasta temporária como user.home.
 */
class AutoTabSmokeTest {

    private static String originalHome;
    private static Path tempHome;

    @BeforeAll
    static void setup() throws Exception {
        originalHome = System.getProperty("user.home");
        tempHome = Files.createTempDirectory("autotab_test_home");
        System.setProperty("user.home", tempHome.toString());
        DatabaseManager.initialize();
    }

    @AfterAll
    static void teardown() throws Exception {
        DatabaseManager.shutdown();
        System.setProperty("user.home", originalHome);
        // limpar pasta temporária
        try (var walk = Files.walk(tempHome)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
    }

    @Test
    void fluxoCompleto() throws Exception {
        // ===== LEADS =====
        LeadDAO leadDAO = new LeadDAO();
        Lead lead = new Lead();
        lead.setNomeNegocio("Padaria Teste");
        lead.setNiche("Alimentação");
        lead.setContatoNome("Maria");
        lead.setTelefone("16999990000");
        lead.setEmail("maria@teste.com");
        lead.setCidade("Sales Oliveira");
        lead.setFonte("Instagram");
        lead.setPrimeiroContato(LocalDate.now());
        lead.setProximoPasso("Enviar proposta");
        lead.setValorEstimado(1700);
        int leadId = leadDAO.insert(lead);
        assertTrue(leadId > 0);
        assertEquals(1, leadDAO.findAll().size());
        assertEquals(1, leadDAO.countByStatus().getOrDefault("Prospecção", 0));

        lead.setStatus("Fechado - Ganho");
        lead.setNomeNegocio("Padaria Teste Atualizada");
        lead.setUltimoFollowup(LocalDate.now());
        leadDAO.update(lead);
        Lead leadDb = leadDAO.findById(leadId).orElseThrow();
        assertEquals("Padaria Teste Atualizada", leadDb.getNomeNegocio());
        assertEquals("Fechado - Ganho", leadDb.getStatus());
        assertEquals(LocalDate.now(), leadDb.getUltimoFollowup());

        // ===== HISTÓRICO =====
        HistoricoInteracaoDAO histDAO = new HistoricoInteracaoDAO();
        HistoricoInteracao h = new HistoricoInteracao();
        h.setLeadId(leadId);
        h.setTipo("WhatsApp");
        h.setDescricao("Primeiro contato");
        h.setResultado("Interessado");
        h.setProximaAcao("Ligar amanhã");
        h.setDataInteracao(LocalDateTime.now());
        int hId = histDAO.insert(h);
        assertTrue(hId > 0);
        assertEquals(1, histDAO.findByLeadId(leadId).size());
        assertEquals("WhatsApp", histDAO.findByLeadId(leadId).get(0).getTipo());
        assertNotNull(histDAO.findByLeadId(leadId).get(0).getDataInteracao());

        // ===== PROJETOS =====
        ProjetoDAO projetoDAO = new ProjetoDAO();
        Projeto p = new Projeto();
        p.setLeadId(leadId);
        p.setPacote("Site Completo");
        p.setValorVenda(1700);
        p.setValorEntrada(850);
        p.setValorEntrega(850);
        p.setManutencaoMensal(147);
        p.setDataFechamento(LocalDate.now());
        p.setDataEntregaPrevista(LocalDate.now().plusDays(10));
        p.setDataEntregaReal(LocalDate.now().plusDays(8));
        p.setEntradaRecebida(true);
        p.setEntregaRecebida(false);
        p.setDepoimentoColetado(true);
        p.setIndicacaoGerada(false);
        p.setStatus("Em Andamento");
        int projId = projetoDAO.insert(p);
        assertTrue(projId > 0);
        Projeto pDb = projetoDAO.findById(projId).orElseThrow();
        assertEquals(1700, pDb.getValorVenda(), 0.01);
        assertEquals(LocalDate.now().plusDays(8), pDb.getDataEntregaReal());
        assertTrue(pDb.isEntradaRecebida());
        assertFalse(pDb.isEntregaRecebida());

        MetricsService metrics = new MetricsService();
        assertEquals(850, metrics.getReceitaPendente(), 0.01);

        p.setValorVenda(1800);
        p.setStatus("Entregue");
        p.setEntregaRecebida(true);
        projetoDAO.update(p);
        Projeto pDb2 = projetoDAO.findById(projId).orElseThrow();
        assertEquals(1800, pDb2.getValorVenda(), 0.01);
        assertEquals("Entregue", pDb2.getStatus());
        assertTrue(pDb2.isEntregaRecebida());
        assertEquals(147, metrics.getReceitaRecorrenteAtual(), 0.01);
        assertEquals(0, metrics.getReceitaPendente(), 0.01);

        // ===== RECEITAS =====
        ReceitaDAO receitaDAO = new ReceitaDAO();
        Receita r = new Receita();
        r.setProjetoId(projId);
        r.setTipo("Entrada (50%)");
        r.setDescricao("Entrada Padaria Teste");
        r.setValor(900);
        r.setDataRecebimento(LocalDate.now());
        int rId = receitaDAO.insert(r);
        assertTrue(rId > 0);
        assertEquals(900, metrics.getReceitaMes(LocalDate.now()), 0.01);
        assertEquals(1, receitaDAO.findByProjetoId(projId).size());

        r.setValor(950);
        receitaDAO.update(r);
        assertEquals(950, receitaDAO.findById(rId).orElseThrow().getValor(), 0.01);
        assertEquals(950, receitaDAO.sumByPeriodo(LocalDate.now().withDayOfMonth(1),
                LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth())), 0.01);

        // ===== DESPESAS =====
        DespesaDAO despesaDAO = new DespesaDAO();
        Despesa d = new Despesa();
        d.setCategoria("Ferramentas/Software");
        d.setDescricao("Assinatura mensal");
        d.setValor(150);
        d.setDataDespesa(LocalDate.now());
        d.setRecorrente(true);
        int dId = despesaDAO.insert(d);
        assertTrue(dId > 0);
        assertEquals(150, metrics.getDespesaMes(LocalDate.now()), 0.01);
        assertEquals(800, metrics.getLucroMes(LocalDate.now()), 0.01);
        assertEquals(1, despesaDAO.findRecorrentes().size());

        d.setValor(100);
        despesaDAO.update(d);
        assertEquals(100, despesaDAO.findById(dId).orElseThrow().getValor(), 0.01);
        assertEquals(850, metrics.getLucroMes(LocalDate.now()), 0.01);

        // ===== TAREFAS =====
        TarefaDAO tarefaDAO = new TarefaDAO();
        Tarefa t = new Tarefa();
        t.setProjetoId(projId);
        t.setLeadId(leadId);
        t.setTitulo("Enviar contrato");
        t.setDescricao("Enviar contrato assinado");
        t.setPrioridade("Alta");
        t.setStatus("Pendente");
        t.setDataVencimento(LocalDate.now().minusDays(1));
        int tId = tarefaDAO.insert(t);
        assertTrue(tId > 0);
        assertEquals(1, tarefaDAO.findVencidas(LocalDate.now()).size());
        assertEquals(1, tarefaDAO.findPendentes().size());
        assertEquals(1, metrics.getTarefasVencidas());

        t.setStatus("Concluída");
        t.setDataConclusao(LocalDate.now());
        tarefaDAO.update(t);
        Tarefa tDb = tarefaDAO.findById(tId).orElseThrow();
        assertEquals("Concluída", tDb.getStatus());
        assertEquals(LocalDate.now(), tDb.getDataConclusao());
        assertEquals(0, tarefaDAO.findVencidas(LocalDate.now()).size());
        assertEquals(0, tarefaDAO.findPendentes().size());

        Tarefa hoje = new Tarefa();
        hoje.setTitulo("Tarefa de hoje");
        hoje.setStatus("Pendente");
        hoje.setDataVencimento(LocalDate.now());
        tarefaDAO.insert(hoje);
        assertEquals(1, tarefaDAO.findParaHoje(LocalDate.now()).size());
        assertEquals(1, metrics.getTarefasHoje());

        // ===== FUNIL / MÉTRICAS =====
        var funil = metrics.getFunilVendas();
        assertEquals(1, funil.get("Fechado - Ganho"));
        assertEquals(1, metrics.getFechamentosMes());
        assertTrue(metrics.getTaxaConversao() > 0);

        // ===== CONFIGURAÇÕES =====
        DatabaseManager.setConfig("meta_leads_semana", "7");
        assertEquals("7", DatabaseManager.getConfig("meta_leads_semana"));
        assertEquals(7, metrics.getMetasStatus().metaLeadsSemana);
        assertTrue(DatabaseManager.getAllConfigs().containsKey("meta_receita_mes"));
        assertEquals(150, DatabaseManager.getConfigDouble("valor_inexistente", 150), 0.01);

        // ===== EXPORTAÇÃO CSV =====
        String csvLeads = metrics.exportarLeadsCSV();
        assertTrue(csvLeads.contains("Padaria Teste Atualizada"));
        String csvProjetos = metrics.exportarProjetosCSV();
        assertTrue(csvProjetos.contains("Site Completo"));
        String csvFin = metrics.exportarFinanceiroCSV(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));
        assertTrue(csvFin.contains("RECEITA") && csvFin.contains("DESPESA"));

        // ===== BACKUP =====
        File backup = tempHome.resolve("backup_teste.db").toFile();
        DatabaseManager.backupTo(backup);
        assertTrue(backup.exists());
        assertTrue(backup.length() > 0);
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + backup.getAbsolutePath());
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM leads")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }

        // ===== EXCLUSÃO =====
        histDAO.delete(hId);
        assertEquals(0, histDAO.findByLeadId(leadId).size());
        tarefaDAO.delete(tId);
        despesaDAO.delete(dId);
        receitaDAO.delete(rId);
        projetoDAO.delete(projId);
        leadDAO.delete(leadId);
        assertEquals(0, leadDAO.findAll().size());
    }
}
