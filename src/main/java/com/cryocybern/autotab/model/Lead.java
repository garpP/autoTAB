package com.cryocybern.autotab.model;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo de Lead / Prospecção
 */
public class Lead {

    private final IntegerProperty id;
    private final StringProperty status;
    private final StringProperty nomeNegocio;
    private final StringProperty niche;
    private final StringProperty contatoNome;
    private final StringProperty telefone;
    private final StringProperty email;
    private final StringProperty instagram;
    private final StringProperty endereco;
    private final StringProperty cidade;
    private final StringProperty fonte;
    private final ObjectProperty<LocalDate> primeiroContato;
    private final ObjectProperty<LocalDate> ultimoFollowup;
    private final StringProperty proximoPasso;
    private final DoubleProperty valorEstimado;
    private final StringProperty observacoes;
    private final ObjectProperty<LocalDateTime> criadoEm;
    private final ObjectProperty<LocalDateTime> atualizadoEm;

    public Lead() {
        this.id = new SimpleIntegerProperty(this, "id", 0);
        this.status = new SimpleStringProperty(this, "status", "Prospecção");
        this.nomeNegocio = new SimpleStringProperty(this, "nomeNegocio", "");
        this.niche = new SimpleStringProperty(this, "niche", "");
        this.contatoNome = new SimpleStringProperty(this, "contatoNome", "");
        this.telefone = new SimpleStringProperty(this, "telefone", "");
        this.email = new SimpleStringProperty(this, "email", "");
        this.instagram = new SimpleStringProperty(this, "instagram", "");
        this.endereco = new SimpleStringProperty(this, "endereco", "");
        this.cidade = new SimpleStringProperty(this, "cidade", "");
        this.fonte = new SimpleStringProperty(this, "fonte", "");
        this.primeiroContato = new SimpleObjectProperty<>(this, "primeiroContato");
        this.ultimoFollowup = new SimpleObjectProperty<>(this, "ultimoFollowup");
        this.proximoPasso = new SimpleStringProperty(this, "proximoPasso", "");
        this.valorEstimado = new SimpleDoubleProperty(this, "valorEstimado", 0);
        this.observacoes = new SimpleStringProperty(this, "observacoes", "");
        this.criadoEm = new SimpleObjectProperty<>(this, "criadoEm");
        this.atualizadoEm = new SimpleObjectProperty<>(this, "atualizadoEm");
    }

    // Getters das propriedades (para binding JavaFX)
    public IntegerProperty idProperty() { return id; }
    public StringProperty statusProperty() { return status; }
    public StringProperty nomeNegocioProperty() { return nomeNegocio; }
    public StringProperty nicheProperty() { return niche; }
    public StringProperty contatoNomeProperty() { return contatoNome; }
    public StringProperty telefoneProperty() { return telefone; }
    public StringProperty emailProperty() { return email; }
    public StringProperty instagramProperty() { return instagram; }
    public StringProperty enderecoProperty() { return endereco; }
    public StringProperty cidadeProperty() { return cidade; }
    public StringProperty fonteProperty() { return fonte; }
    public ObjectProperty<LocalDate> primeiroContatoProperty() { return primeiroContato; }
    public ObjectProperty<LocalDate> ultimoFollowupProperty() { return ultimoFollowup; }
    public StringProperty proximoPassoProperty() { return proximoPasso; }
    public DoubleProperty valorEstimadoProperty() { return valorEstimado; }
    public StringProperty observacoesProperty() { return observacoes; }
    public ObjectProperty<LocalDateTime> criadoEmProperty() { return criadoEm; }
    public ObjectProperty<LocalDateTime> atualizadoEmProperty() { return atualizadoEm; }

    // Getters simples
    public int getId() { return id.get(); }
    public String getStatus() { return status.get(); }
    public String getNomeNegocio() { return nomeNegocio.get(); }
    public String getNiche() { return niche.get(); }
    public String getContatoNome() { return contatoNome.get(); }
    public String getTelefone() { return telefone.get(); }
    public String getEmail() { return email.get(); }
    public String getInstagram() { return instagram.get(); }
    public String getEndereco() { return endereco.get(); }
    public String getCidade() { return cidade.get(); }
    public String getFonte() { return fonte.get(); }
    public LocalDate getPrimeiroContato() { return primeiroContato.get(); }
    public LocalDate getUltimoFollowup() { return ultimoFollowup.get(); }
    public String getProximoPasso() { return proximoPasso.get(); }
    public double getValorEstimado() { return valorEstimado.get(); }
    public String getObservacoes() { return observacoes.get(); }
    public LocalDateTime getCriadoEm() { return criadoEm.get(); }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm.get(); }

    // Setters
    public void setId(int v) { id.set(v); }
    public void setStatus(String v) { status.set(v); }
    public void setNomeNegocio(String v) { nomeNegocio.set(v); }
    public void setNiche(String v) { niche.set(v); }
    public void setContatoNome(String v) { contatoNome.set(v); }
    public void setTelefone(String v) { telefone.set(v); }
    public void setEmail(String v) { email.set(v); }
    public void setInstagram(String v) { instagram.set(v); }
    public void setEndereco(String v) { endereco.set(v); }
    public void setCidade(String v) { cidade.set(v); }
    public void setFonte(String v) { fonte.set(v); }
    public void setPrimeiroContato(LocalDate v) { primeiroContato.set(v); }
    public void setUltimoFollowup(LocalDate v) { ultimoFollowup.set(v); }
    public void setProximoPasso(String v) { proximoPasso.set(v); }
    public void setValorEstimado(double v) { valorEstimado.set(v); }
    public void setObservacoes(String v) { observacoes.set(v); }
    public void setCriadoEm(LocalDateTime v) { criadoEm.set(v); }
    public void setAtualizadoEm(LocalDateTime v) { atualizadoEm.set(v); }

    // Status possíveis
    public static final String[] STATUSES = {
        "Prospecção", "Contato Iniciado", "Proposta Enviada",
        "Negociação", "Fechado - Ganho", "Fechado - Perdido", "Cliente Ativo"
    };

    // Fontes possíveis
    public static final String[] FONTES = {
        "Instagram", "Google Maps", "Indicação", "WhatsApp Business",
        "Networking", "Presencial", "Site Próprio", "Outro"
    };

    @Override
    public String toString() {
        return "Lead{" +
                "id=" + getId() +
                ", nomeNegocio='" + getNomeNegocio() + '\'' +
                ", status='" + getStatus() + '\'' +
                ", valorEstimado=" + getValorEstimado() +
                '}';
    }
}