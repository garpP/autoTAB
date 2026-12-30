package com.cryocybern.autotab.model;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo de Despesa (saída de dinheiro)
 */
public class Despesa {

    private final IntegerProperty id;
    private final StringProperty categoria;
    private final StringProperty descricao;
    private final DoubleProperty valor;
    private final ObjectProperty<LocalDate> dataDespesa;
    private final BooleanProperty recorrente;
    private final StringProperty observacoes;
    private final ObjectProperty<LocalDateTime> criadoEm;

    public Despesa() {
        this.id = new SimpleIntegerProperty(this, "id", 0);
        this.categoria = new SimpleStringProperty(this, "categoria", "Outros");
        this.descricao = new SimpleStringProperty(this, "descricao", "");
        this.valor = new SimpleDoubleProperty(this, "valor", 0);
        this.dataDespesa = new SimpleObjectProperty<>(this, "dataDespesa", LocalDate.now());
        this.recorrente = new SimpleBooleanProperty(this, "recorrente", false);
        this.observacoes = new SimpleStringProperty(this, "observacoes", "");
        this.criadoEm = new SimpleObjectProperty<>(this, "criadoEm");
    }

    // Properties
    public IntegerProperty idProperty() { return id; }
    public StringProperty categoriaProperty() { return categoria; }
    public StringProperty descricaoProperty() { return descricao; }
    public DoubleProperty valorProperty() { return valor; }
    public ObjectProperty<LocalDate> dataDespesaProperty() { return dataDespesa; }
    public BooleanProperty recorrenteProperty() { return recorrente; }
    public StringProperty observacoesProperty() { return observacoes; }
    public ObjectProperty<LocalDateTime> criadoEmProperty() { return criadoEm; }

    // Getters/Setters
    public int getId() { return id.get(); }
    public void setId(int v) { id.set(v); }

    public String getCategoria() { return categoria.get(); }
    public void setCategoria(String v) { categoria.set(v); }

    public String getDescricao() { return descricao.get(); }
    public void setDescricao(String v) { descricao.set(v); }

    public double getValor() { return valor.get(); }
    public void setValor(double v) { valor.set(v); }

    public LocalDate getDataDespesa() { return dataDespesa.get(); }
    public void setDataDespesa(LocalDate v) { dataDespesa.set(v); }

    public boolean isRecorrente() { return recorrente.get(); }
    public void setRecorrente(boolean v) { recorrente.set(v); }

    public String getObservacoes() { return observacoes.get(); }
    public void setObservacoes(String v) { observacoes.set(v); }

    public LocalDateTime getCriadoEm() { return criadoEm.get(); }
    public void setCriadoEm(LocalDateTime v) { criadoEm.set(v); }

    // Categorias
    public static final String[] CATEGORIAS = {
        "Hospedagem/Domínio", "Ferramentas/Software", "Marketing/Anúncios",
        "Transporte/Deslocamento", "Alimentação/Reuniões", "Cursos/Estudos",
        "Equipamento/Hardware", "Contabilidade/Jurídico", "Impostos", "Outros"
    };

    @Override
    public String toString() {
        return "Despesa{" +
                "id=" + getId() +
                ", categoria='" + getCategoria() + '\'' +
                ", valor=" + getValor() +
                ", data=" + getDataDespesa() +
                '}';
    }
}