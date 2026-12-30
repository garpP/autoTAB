package com.cryocybern.autotab;

/**
 * Launcher alternativo para execução via JAR (fora do módulo JavaFX).
 * Evita o erro "JavaFX runtime components are missing" do launcher da JVM.
 */
public class Launcher {
    public static void main(String[] args) {
        AutoTabApp.main(args);
    }
}
