package com.cryocybern.autotab.model;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo de Tarefa / To-do
 */
public class Tarefa {

    private final IntegerProperty id;
    private final IntegerProperty leadId;
    private final IntegerProperty projetoId;
    private final StringProperty titulo;
    private final StringProperty descricao;
    private final StringProperty prioridade;
    private final StringProperty status;
    private final ObjectProperty<LocalDate> dataVencimento;
    private final ObjectProperty<LocalDate> dataConclusao;
    private final ObjectProperty<LocalDateTime> criadoEm;

    public Tarefa() {
        this.id = new SimpleIntegerProperty(this, "id", 0);
        this.leadId = new SimpleIntegerProperty(this, "leadId", 0);
        this.projetoId = new SimpleIntegerProperty(this, "projetoId", 0);
        this.titulo = new SimpleStringProperty(this, "titulo", "");
        this.descricao = new SimpleStringProperty(this, "descricao", "");
        this.prioridade = new SimpleStringProperty(this, "prioridade", "Média");
        this.status = new SimpleStringProperty(this, "status", "Pendente");
        this.dataVencimento = new SimpleObjectProperty<>(this, "dataVencimento");
        this.dataConclusao = new SimpleObjectProperty<>(this, "dataConclusao");
        this.criadoEm = new SimpleObjectProperty<>(this, "criadoEm");
    }

    // Properties
    public IntegerProperty idProperty() { return id; }
    public IntegerProperty leadIdProperty() { return leadId; }
    public IntegerProperty projetoIdProperty() { return projetoId; }
    public StringProperty tituloProperty() { return titulo; }
    public StringProperty descricaoProperty() { return descricao; }
    public StringProperty prioridadeProperty() { return prioridade; }
    public StringProperty statusProperty() { return status; }
    public ObjectProperty<LocalDate> dataVencimentoProperty() { return dataVencimento; }
    public ObjectProperty<LocalDate> dataConclusaoProperty() { return dataConclusao; }
    public ObjectProperty<LocalDateTime> criadoEmProperty() { return criadoEm; }

    // Getters/Setters
    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }

    public int getLeadId() { return leadId.get(); }
    public void setLeadId(int v) { leadId.set(v); }

    public int getProjetoId() { return projetoId.get(); }
    public void setProjetoId(int v) { projetoId.set(v); }

    public String getTitulo() { return titulo.get(); }
    public void setTitulo(String v) { titulo.set(v); }

    public String getDescricao() { return descricao.get(); }
    public void setDescricao(String v) { descricao.set(v); }

    public String getPrioridade() { return prioridade.get(); }
    public void setPrioridade(String v) { prioridade.set(v); }

    public String getStatus() { return status.get(); }
    public void setStatus(String v) { status.set(v); }

    public LocalDate getDataVencimento() { return dataVencimento.get(); }
    public void setDataVencimento(LocalDate v) { dataVencimento.set(v); }

    public LocalDate getDataConclusao() { return dataConclusao.get(); }
    public void setDataConclusao(LocalDate v) { dataConclusao.set(v); }

    public LocalDateTime getCriadoEm() { return criadoEm.get(); }
    public void setCriadoEm(LocalDateTime v) { criadoEm.set(v); }

    // Prioridades
    public static final String[] PRIORIDADES = { "Alta", "Média", "Baixa" };

    // Status
    public static final String[] STATUSES = { "Pendente", "Em Andamento", "Concluída", "Cancelada" };

    public boolean isVencida() {
        return dataVencimento.get() != null &&
               status.get() != null &&
               !status.get().equals("Concluída") &&
               dataVencimento.get().isBefore(LocalDate.now());
    }

    public boolean isHoje() {
        return dataVencimento.get() != null && dataVencimento.get().equals(LocalDate.now());
    }

    @Override
    public String toString() {
        return "Tarefa{" +
                "id=" + getId() +
                ", titulo='" + getTitulo() + '\'' +
                ", status='" + getStatus() + '\'' +
                ", vencimento=" + getDataVencimento() +
                '}';
    }
}