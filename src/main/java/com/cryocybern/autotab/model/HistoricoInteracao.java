package com.cryocybern.autotab.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;

/**
 * Modelo de Histórico de Interações com Leads
 */
public class HistoricoInteracao {

    private final IntegerProperty id;
    private final IntegerProperty leadId;
    private final StringProperty tipo;
    private final StringProperty descricao;
    private final StringProperty resultado;
    private final StringProperty proximaAcao;
    private final ObjectProperty<LocalDateTime> dataInteracao;

    public HistoricoInteracao() {
        this.id = new SimpleIntegerProperty(this, "id", 0);
        this.leadId = new SimpleIntegerProperty(this, "leadId", 0);
        this.tipo = new SimpleStringProperty(this, "tipo", "WhatsApp");
        this.descricao = new SimpleStringProperty(this, "descricao", "");
        this.resultado = new SimpleStringProperty(this, "resultado", "");
        this.proximaAcao = new SimpleStringProperty(this, "proximaAcao", "");
        this.dataInteracao = new SimpleObjectProperty<>(this, "dataInteracao", LocalDateTime.now());
    }

    // Properties
    public IntegerProperty idProperty() { return id; }
    public IntegerProperty leadIdProperty() { return leadId; }
    public StringProperty tipoProperty() { return tipo; }
    public StringProperty descricaoProperty() { return descricao; }
    public StringProperty resultadoProperty() { return resultado; }
    public StringProperty proximaAcaoProperty() { return proximaAcao; }
    public ObjectProperty<LocalDateTime> dataInteracaoProperty() { return dataInteracao; }

    // Getters/Setters
    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }

    public int getLeadId() { return leadId.get(); }
    public void setLeadId(int v) { leadId.set(v); }

    public String getTipo() { return tipo.get(); }
    public void setTipo(String v) { tipo.set(v); }

    public String getDescricao() { return descricao.get(); }
    public void setDescricao(String v) { descricao.set(v); }

    public String getResultado() { return resultado.get(); }
    public void setResultado(String v) { resultado.set(v); }

    public String getProximaAcao() { return proximaAcao.get(); }
    public void setProximaAcao(String v) { proximaAcao.set(v); }

    public LocalDateTime getDataInteracao() { return dataInteracao.get(); }
    public void setDataInteracao(LocalDateTime v) { dataInteracao.set(v); }

    // Tipos de interação
    public static final String[] TIPOS = {
        "WhatsApp", "Ligação", "E-mail", "Presencial", "Vídeo Call",
        "Proposta Enviada", "Follow-up", "Reunião", "Outro"
    };

    @Override
    public String toString() {
        return "HistoricoInteracao{" +
                "id=" + getId() +
                ", leadId=" + getLeadId() +
                ", tipo='" + getTipo() + '\'' +
                ", data=" + getDataInteracao() +
                '}';
    }
}