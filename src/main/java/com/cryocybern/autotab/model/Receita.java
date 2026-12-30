package com.cryocybern.autotab.model;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo de Receita (entrada de dinheiro)
 */
public class Receita {

    private final IntegerProperty id;
    private final IntegerProperty projetoId;
    private final StringProperty tipo;
    private final StringProperty descricao;
    private final DoubleProperty valor;
    private final ObjectProperty<LocalDate> dataRecebimento;
    private final StringProperty observacoes;
    private final ObjectProperty<LocalDateTime> criadoEm;

    public Receita() {
        this.id = new SimpleIntegerProperty(this, "id", 0);
        this.projetoId = new SimpleIntegerProperty(this, "projetoId", 0);
        this.tipo = new SimpleStringProperty(this, "tipo", "Entrada");
        this.descricao = new SimpleStringProperty(this, "descricao", "");
        this.valor = new SimpleDoubleProperty(this, "valor", 0);
        this.dataRecebimento = new SimpleObjectProperty<>(this, "dataRecebimento", LocalDate.now());
        this.observacoes = new SimpleStringProperty(this, "observacoes", "");
        this.criadoEm = new SimpleObjectProperty<>(this, "criadoEm");
    }

    // Properties
    public IntegerProperty idProperty() { return id; }
    public IntegerProperty projetoIdProperty() { return projetoId; }
    public StringProperty tipoProperty() { return tipo; }
    public StringProperty descricaoProperty() { return descricao; }
    public DoubleProperty valorProperty() { return valor; }
    public ObjectProperty<LocalDate> dataRecebimentoProperty() { return dataRecebimento; }
    public StringProperty observacoesProperty() { return observacoes; }
    public ObjectProperty<LocalDateTime> criadoEmProperty() { return criadoEm; }

    // Getters/Setters
    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }

    public int getProjetoId() { return projetoId.get(); }
    public void setProjetoId(int v) { projetoId.set(v); }

    public String getTipo() { return tipo.get(); }
    public void setTipo(String v) { tipo.set(v); }

    public String getDescricao() { return descricao.get(); }
    public void setDescricao(String v) { descricao.set(v); }

    public double getValor() { return valor.get(); }
    public void setValor(double v) { valor.set(v); }

    public LocalDate getDataRecebimento() { return dataRecebimento.get(); }
    public void setDataRecebimento(LocalDate v) { dataRecebimento.set(v); }

    public String getObservacoes() { return observacoes.get(); }
    public void setObservacoes(String v) { observacoes.set(v); }

    public LocalDateTime getCriadoEm() { return criadoEm.get(); }
    public void setCriadoEm(LocalDateTime v) { criadoEm.set(v); }

    // Tipos de receita
    public static final String[] TIPOS = {
        "Entrada (50%)", "Entrega (50%)", "Manutenção Mensal",
        "Add-on / Extra", "Indicação / Comissão", "Outro"
    };

    @Override
    public String toString() {
        return "Receita{" +
                "id=" + getId() +
                ", tipo='" + getTipo() + '\'' +
                ", valor=" + getValor() +
                ", data=" + getDataRecebimento() +
                '}';
    }
}