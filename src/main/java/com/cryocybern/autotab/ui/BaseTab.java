package com.cryocybern.autotab.ui;

import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;

/**
 * Classe base para abas.
 * A UI é construída em {@link #init()} (chamado após o término do construtor da subclasse),
 * para garantir que todos os campos/inicializadores da subclasse já estejam prontos.
 */
public abstract class BaseTab {

    protected final MainWindow mainWindow;
    protected final Tab tab;
    protected final BorderPane content;

    public BaseTab(MainWindow mainWindow, String title, String icon) {
        this.mainWindow = mainWindow;
        this.tab = new Tab(icon + " " + title);
        this.tab.setClosable(false);
        this.content = new BorderPane();
        this.tab.setContent(content);
    }

    public void init() {
        initializeUI();
    }

    protected abstract void initializeUI();

    public abstract void carregarDados() throws Exception;

    public Tab getTab() { return tab; }
    public BorderPane getContent() { return content; }
    public MainWindow getMainWindow() { return mainWindow; }
}
