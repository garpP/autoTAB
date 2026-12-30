# autoTab — Prospecção & Lucros (CryoCybern)

Planilha/aplicação desktop **local** feita em **Java 21 + JavaFX + SQLite** para controlar
prospecção, leads, projetos, finanças, tarefas e métricas — com cálculos automáticos
(lucro, funil, metas, recorrência, pendências etc.). Todos os dados ficam somente neste PC.

## ✨ Funcionalidades

| Aba | O que faz |
|-----|-----------|
| 👥 **Leads** | Cadastro completo (negócio, nicho, contato, telefone, e-mail, Instagram, endereço, cidade, fonte, 1º contato, follow-up, próximo passo, valor estimado, observações), busca e filtros por status/nicho/cidade, histórico de interações por lead, conversão em projeto e exportação CSV. |
| 📦 **Projetos** | Pacote, valor total/entrada/entrega, manutenção mensal, datas, status, checkboxes de entrada/entrega recebidas, depoimento e indicação, filtros, exportação CSV. |
| 💰 **Financeiro** | Receitas e despesas com filtro de período (mês, 30/90 dias, ano, tudo), cards automáticos de receita, despesa, lucro, a receber e recorrente/mês, vínculo de receita a projeto, exportação CSV. |
| ✅ **Tarefas** | To-do com prioridade, status, vencimento, vínculo com lead/projeto, visões (vencidas, para hoje, próximos 7 dias, sem data), concluir/reabrir e resumo de pendências. |
| 📊 **Métricas** | Painel automático: resumo financeiro, taxa de conversão, leads/propostas/fechamentos, carteira de projetos, funil de vendas, progresso das metas e gráfico de Receita x Lucro dos últimos 6 meses. |
| ⚙️ **Config** | Preços dos pacotes, manutenções, descontos, entrada e metas — usados pelos cálculos do app — além de backup do banco (`.db`), abertura da pasta de dados e exportação de todos os CSV. |

Extras: barra de ferramentas com ações rápidas (**Novo Lead, Novo Projeto, Nova Receita,
Nova Despesa, Nova Tarefa, Atualizar, Backup**) e status bar com data atual e indicador do SQLite local.

## 🚀 Como rodar

Pré-requisitos: **JDK 21** e **Maven 3.9+**.
Neste PC eles foram instalados em `C:\Users\peron\tools\jdk21\jdk-21.0.13.1+2` e
`C:\Users\peron\tools\maven\apache-maven-3.9.9` e adicionados ao PATH do usuário.

### Opção 1 — Atalho `run.bat` (mais fácil)
Dê dois cliques em **`run.bat`** na pasta `autoTab`. Se o JAR ainda não existir, ele compila e abre o app.
Para recompilar após alterar o código, use **`build.bat`**.

### Opção 2 — Maven
```powershell
cd C:\Users\peron\aligner\autoTab
mvn javafx:run
```

### Opção 3 — IDE (F5)
Abra a pasta `autoTab` como projeto Maven na sua IDE, rode a classe
`com.cryocybern.autotab.AutoTabApp` (ou `Launcher`).

### Opção 4 — JAR executável
```powershell
mvn -DskipTests package
java -jar target\autoTab-1.0.0.jar
```

### Opção 5 — App de PC (`.exe` sem console)
A pasta `dist\autoTab\` contém um app image do Windows gerado com `jpackage`:
execute **`dist\autoTab\autoTab.exe`** (pode criar atalho na área de trabalho).

## 🗄️ Dados e backup

- Banco SQLite: **`%USERPROFILE%\autotab_data\autotab.db`** (ex.: `C:\Users\peron\autotab_data\autotab.db`).
- Backup: botão **💾 Backup** na barra superior ou **Config → Fazer Backup Agora** (gera um `.db` consistente via `VACUUM INTO`).
- Exportações CSV são salvas em `%USERPROFILE%`.

## 🧪 Testes

```powershell
mvn test
```

O teste de fumaça (`AutoTabSmokeTest`) valida em uma pasta temporária: criação do banco,
CRUD de leads/projetos/receitas/despesas/tarefas/histórico, métricas, configurações, CSV e backup.

## 🧱 Estrutura

```
autoTab/
├─ pom.xml
├─ run.bat / build.bat
├─ src/main/java/com/cryocybern/autotab/
│  ├─ AutoTabApp.java / Launcher.java
│  ├─ db/DatabaseManager.java
│  ├─ model/ (Lead, Projeto, Receita, Despesa, Tarefa, HistoricoInteracao)
│  ├─ dao/ (LeadDAO, ProjetoDAO, ReceitaDAO, DespesaDAO, TarefaDAO, HistoricoInteracaoDAO)
│  ├─ service/MetricsService.java
│  └─ ui/ (MainWindow, BaseTab, LeadsTab, ProjetosTab, FinanceiroTab, TarefasTab, MetricasTab, ConfigTab)
├─ src/main/resources/styles.css
├─ src/test/java/.../AutoTabSmokeTest.java
└─ dist/autoTab/autoTab.exe   (app image gerado)
```
