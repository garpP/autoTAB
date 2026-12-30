package com.cryocybern.autotab.model;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo de Projeto (lead convertido em venda)
 */
public class Projeto {

    private final IntegerProperty id;
    private final IntegerProperty leadId;
    private final StringProperty pacote;
    private final DoubleProperty valorVenda;
    private final DoubleProperty valorEntrada;
    private final DoubleProperty valorEntrega;
    private final DoubleProperty manutencaoMensal;
    private final ObjectProperty<LocalDate> dataFechamento;
    private final ObjectProperty<LocalDate> dataEntregaPrevista;
    private final ObjectProperty<LocalDate> dataEntregaReal;
    private final BooleanProperty entradaRecebida;
    private final BooleanProperty entregaRecebida;
    private final BooleanProperty depoimentoColetado;
    private final BooleanProperty indicacaoGerada;
    private final StringProperty status;
    private final StringProperty observacoes;
    private final ObjectProperty<LocalDateTime> criadoEm;
    private final ObjectProperty<LocalDateTime> atualizadoEm;

    // Referência ao lead (não persistida no BD, só para UI)
    private Lead lead;

    public Projeto() {
        this.id = new SimpleIntegerProperty(this, "id", 0);
        this.leadId = new SimpleIntegerProperty(this, "leadId", 0);
        this.pacote = new SimpleStringProperty(this, "pacote", "Site Completo");
        this.valorVenda = new SimpleDoubleProperty(this, "valorVenda", 0);
        this.valorEntrada = new SimpleDoubleProperty(this, "valorEntrada", 0);
        this.valorEntrega = new SimpleDoubleProperty(this, "valorEntrega", 0);
        this.manutencaoMensal = new SimpleDoubleProperty(this, "manutencaoMensal", 0);
        this.dataFechamento = new SimpleObjectProperty<>(this, "dataFechamento");
        this.dataEntregaPrevista = new SimpleObjectProperty<>(this, "dataEntregaPrevista");
        this.dataEntregaReal = new SimpleObjectProperty<>(this, "dataEntregaReal");
        this.entradaRecebida = new SimpleBooleanProperty(this, "entradaRecebida", false);
        this.entregaRecebida = new SimpleBooleanProperty(this, "entregaRecebida", false);
        this.depoimentoColetado = new SimpleBooleanProperty(this, "depoimentoColetado", false);
        this.indicacaoGerada = new SimpleBooleanProperty(this, "indicacaoGerada", false);
        this.status = new SimpleStringProperty(this, "status", "Em Andamento");
        this.observacoes = new SimpleStringProperty(this, "observacoes", "");
        this.criadoEm = new SimpleObjectProperty<>(this, "criadoEm");
        this.atualizadoEm = new SimpleObjectProperty<>(this, "atualizadoEm");
    }

    // Properties
    public IntegerProperty idProperty() { return id; }
    public IntegerProperty leadIdProperty() { return leadId; }
    public StringProperty pacoteProperty() { return pacote; }
    public DoubleProperty valorVendaProperty() { return valorVenda; }
    public DoubleProperty valorEntradaProperty() { return valorEntrada; }
    public DoubleProperty valorEntregaProperty() { return valorEntrega; }
    public DoubleProperty manutencaoMensalProperty() { return manutencaoMensal; }
    public ObjectProperty<LocalDate> dataFechamentoProperty() { return dataFechamento; }
    public ObjectProperty<LocalDate> dataEntregaPrevistaProperty() { return dataEntregaPrevista; }
    public ObjectProperty<LocalDate> dataEntregaRealProperty() { return dataEntregaReal; }
    public BooleanProperty entradaRecebidaProperty() { return entradaRecebida; }
    public BooleanProperty entregaRecebidaProperty() { return entregaRecebida; }
    public BooleanProperty depoimentoColetadoProperty() { return depoimentoColetado; }
    public BooleanProperty indicacaoGeradaProperty() { return indicacaoGerada; }
    public StringProperty statusProperty() { return status; }
    public StringProperty observacoesProperty() { return observacoes; }
    public ObjectProperty<LocalDateTime> criadoEmProperty() { return criadoEm; }
    public ObjectProperty<LocalDateTime> atualizadoEmProperty() { return atualizadoEm; }

    // Getters
    public int getId() { return id.get(); }
    public int getLeadId() { return leadId.get(); }
    public String getPacote() { return pacote.get(); }
    public double getValorVenda() { return valorVenda.get(); }
    public double getValorEntrada() { return valorEntrada.get(); }
    public double getValorEntrega() { return valorEntrega.get(); }
    public double getManutencaoMensal() { return manutencaoMensal.get(); }
    public LocalDate getDataFechamento() { return dataFechamento.get(); }
    public LocalDate getDataEntregaPrevista() { return dataEntregaPrevista.get(); }
    public LocalDate getDataEntregaReal() { return dataEntregaReal.get(); }
    public boolean isEntradaRecebida() { return entradaRecebida.get(); }
    public boolean isEntregaRecebida() { return entregaRecebida.get(); }
    public boolean isDepoimentoColetado() { return depoimentoColetado.get(); }
    public boolean isIndicacaoGerada() { return indicacaoGerada.get(); }
    public String getStatus() { return status.get(); }
    public String getObservacoes() { return observacoes.get(); }
    public LocalDateTime getCriadoEm() { return criadoEm.get(); }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm.get(); }

    // Setters
    public void setId(int v) { id.set(v); }
    public void setLeadId(int v) { leadId.set(v); }
    public void setPacote(String v) { pacote.set(v); }
    public void setValorVenda(double v) { valorVenda.set(v); }
    public void setValorEntrada(double v) { valorEntrada.set(v); }
    public void setValorEntrega(double v) { valorEntrega.set(v); }
    public void setManutencaoMensal(double v) { manutencaoMensal.set(v); }
    public void setDataFechamento(LocalDate v) { dataFechamento.set(v); }
    public void setDataEntregaPrevista(LocalDate v) { dataEntregaPrevista.set(v); }
    public void setDataEntregaReal(LocalDate v) { dataEntregaReal.set(v); }
    public void setEntradaRecebida(boolean v) { entradaRecebida.set(v); }
    public void setEntregaRecebida(boolean v) { entregaRecebida.set(v); }
    public void setDepoimentoColetado(boolean v) { depoimentoColetado.set(v); }
    public void setIndicacaoGerada(boolean v) { indicacaoGerada.set(v); }
    public void setStatus(String v) { status.set(v); }
    public void setObservacoes(String v) { observacoes.set(v); }
    public void setCriadoEm(LocalDateTime v) { criadoEm.set(v); }
    public void setAtualizadoEm(LocalDateTime v) { atualizadoEm.set(v); }

    public Lead getLead() { return lead; }
    public void setLead(Lead lead) { this.lead = lead; }

    // Cálculos automáticos
    public double getTotalRecebido() {
        double total = 0;
        if (entradaRecebida.get()) total += valorEntrada.get();
        if (entregaRecebida.get()) total += valorEntrega.get();
        return total;
    }

    public double getTotalPendente() {
        double total = 0;
        if (!entradaRecebida.get()) total += valorEntrada.get();
        if (!entregaRecebida.get()) total += valorEntrega.get();
        return total;
    }

    public double getValorComDesconto(double descontoPct) {
        return valorVenda.get() * (1 - descontoPct / 100.0);
    }

    // Status possíveis
    public static final String[] STATUSES = {
        "Em Andamento", "Aguardando Entrada", "Desenvolvimento",
        "Aguardando Entrega", "Entregue", "Cancelado"
    };

    // Pacotes padrão
    public static final String[] PACOTES = {
        "Landing Page", "Site Completo", "Site + Automação", "E-commerce Simples"
    };

    @Override
    public String toString() {
        return "Projeto{" +
                "id=" + getId() +
                ", pacote='" + getPacote() + '\'' +
                ", valorVenda=" + getValorVenda() +
                ", status='" + getStatus() + '\'' +
                '}';
    }
}