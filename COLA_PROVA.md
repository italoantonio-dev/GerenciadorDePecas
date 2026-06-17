# COLA — Gerenciador de Peças (POO1)

---

## 1. O QUE O SISTEMA FAZ?

Sistema de oficina mecânica que permite:
- Buscar um **cliente** pelo CNPJ
- Listar as **ordens de serviço** desse cliente
- Aplicar uma **peça do estoque** a uma OS
  - Deduz a quantidade do estoque
  - Soma o custo na OS
  - Registra o item na tabela de junção

---

## 2. ARQUITETURA EM 3 CAMADAS

```
┌──────────────────────────────────────────┐
│  MENU (Apresentação)                     │
│  MenuPrincipal.java                      │
│  • Lê entradas do usuário (Scanner)      │
│  • Chama o BO                            │
└──────────────────┬───────────────────────┘
                   │ chama
┌──────────────────▼───────────────────────┐
│  BO (Regra de Negócio)                   │
│  OficinaBO.java                          │
│  • Valida estoque                        │
│  • Calcula custo                         │
│  • Orquestra DAO                         │
└──────────────────┬───────────────────────┘
                   │ chama
┌──────────────────▼───────────────────────┐
│  DAO (Acesso ao Banco)                   │
│  OficinaDAO.java                         │
│  • SQL com PreparedStatement             │
│  • Não tem regra de negócio              │
└──────────────────┬───────────────────────┘
                   │ usa
┌──────────────────▼───────────────────────┐
│  BANCO DE DADOS MySQL                    │
│  jdbc:mysql://localhost:3306/livraria    │
└──────────────────────────────────────────┘
```

**Regra de ouro:** Menu não fala com DAO diretamente. DAO não valida nada. BO é o cérebro.

---

## 3. MODELS (Entidades / POJOs)

### Cliente
```
id       (int)
nome     (String)
cnpj     (String)
```
Tabela: `cliente`

### OrdemServico
```
id             (int)
placaVeiculo   (String)
status         (String)
custoTotal     (Double)
idCliente      (int)   ← chave estrangeira
```
Tabela: `ordem_servico`

### PecaEstoque
```
id                   (int)
nomePeca             (String)
precoUnitario        (double)
quantidadeDisponivel (int)
```
Tabela: `peca_estoque`

### ItemOrdemServico ← tabela de JUNÇÃO
```
ordemServico          (OrdemServico)  ← objeto inteiro
peca                  (PecaEstoque)   ← objeto inteiro
quantidade            (int)
precoUnitarioAplicado (double)        ← preço no momento da aplicação
```
Tabela: `ordem_servico_peca`

> **Observação POO:** ItemOrdemServico usa **composição** — ele *contém* objetos OrdemServico e PecaEstoque, não apenas IDs.

---

## 4. RELACIONAMENTOS

```
Cliente  1 ──────── N  OrdemServico
                           │
                           │ 1
                           │
                    N  ItemOrdemServico  N ──── 1  PecaEstoque
```

- 1 cliente tem N ordens de serviço
- 1 OS tem N itens (peças aplicadas)
- 1 peça pode estar em N itens

---

## 5. BANCO DE DADOS — TABELAS

```sql
-- Clientes
CREATE TABLE cliente (
  id   INT PRIMARY KEY AUTO_INCREMENT,
  nome VARCHAR(100),
  cnpj VARCHAR(18)
);

-- Ordens de Serviço
CREATE TABLE ordem_servico (
  id            INT PRIMARY KEY AUTO_INCREMENT,
  placa_veiculo VARCHAR(10),
  status        VARCHAR(20),
  custo_total   DECIMAL(10,2),
  id_cliente    INT,
  FOREIGN KEY (id_cliente) REFERENCES cliente(id)
);

-- Estoque de Peças
CREATE TABLE peca_estoque (
  id                   INT PRIMARY KEY AUTO_INCREMENT,
  nome_peca            VARCHAR(100),
  preco_unitario       DECIMAL(10,2),
  quantidade_disponivel INT
);

-- Itens da OS (tabela de junção)
CREATE TABLE ordem_servico_peca (
  id_ordem_servico        INT,
  id_peca                 INT,
  quantidade              INT,
  preco_unitario_aplicado DECIMAL(10,2),
  FOREIGN KEY (id_ordem_servico) REFERENCES ordem_servico(id),
  FOREIGN KEY (id_peca)          REFERENCES peca_estoque(id)
);
```

---

## 6. SQLS DO DAO (decorar!)

| Método | SQL |
|---|---|
| `buscarClientePorCnpj` | `SELECT * FROM cliente WHERE cnpj = ?` |
| `listarOsPorCliente` | `SELECT * FROM ordem_servico WHERE id_cliente = ?` |
| `buscarOsPorId` | `SELECT * FROM ordem_servico WHERE id = ?` |
| `buscarPecaPorId` | `SELECT * FROM peca_estoque WHERE id = ?` |
| `atualizarEstoquePeca` | `UPDATE peca_estoque SET quantidade_disponivel = ? WHERE id = ?` |
| `atualizarCustoOs` | `UPDATE ordem_servico SET custo_total = ? WHERE id = ?` |
| `inserirItemOs` | `INSERT INTO ordem_servico_peca (id_ordem_servico, id_peca, quantidade, preco_unitario_aplicado) VALUES (?, ?, ?, ?)` |

**PreparedStatement — por que usar?**
- Evita SQL Injection
- Parâmetros passados com `stmt.setInt(1, valor)`, `stmt.setString(2, valor)` etc.
- O `?` é o placeholder

---

## 7. FLUXO COMPLETO — aplicarPecaNaOrdem

```
Usuário digita: CNPJ → ID da OS → ID da Peça → Quantidade
                  │
          MenuPrincipal.executarFluxoAplicacaoPeca()
                  │
          bo.buscarOrdensDoCliente(cnpj)
                  │── dao.buscarClientePorCnpj(cnpj)  → retorna Cliente
                  │── dao.listarOsPorCliente(id)       → retorna List<OrdemServico>
                  │
          [exibe as OS na tela]
                  │
          bo.aplicarPecaNaOrdem(idOs, idPeca, qtd)
                  │
                  ├── dao.buscarOsPorId(idOs)    → OrdemServico
                  ├── dao.buscarPecaPorId(idPeca) → PecaEstoque
                  │
                  ├── VALIDAÇÃO: peca.getQuantidadeDisponivel() < qtd?
                  │     └── SIM → throw new Exception("Estoque insuficiente")
                  │
                  ├── custoAplicado = precoUnitario * qtd
                  │
                  ├── peca.setQuantidadeDisponivel(disponivel - qtd)
                  ├── dao.atualizarEstoquePeca(peca)
                  │
                  ├── os.setCustoTotal(custoAtual + custoAplicado)
                  ├── dao.atualizarCustoOs(os)
                  │
                  ├── cria ItemOrdemServico com os, peca, qtd, precoUnitario
                  └── dao.inserirItemOs(item)
```

---

## 8. CONEXÃO COM BANCO

```java
// Conexao.java
String URL     = "jdbc:mysql://localhost:3306/livraria";
String USUARIO = "root";
String SENHA   = "admin";

Connection conn = DriverManager.getConnection(URL, USUARIO, SENHA);
```

- Driver JDBC: `com.mysql.cj.jdbc.Driver` (MySQL Connector/J)
- A conexão é criada **uma vez** no `main` e repassada para BO → DAO

---

## 9. MAIN — ponto de entrada

```java
public static void main(String[] args) {
    Connection conn = new Conexao().conectar();   // 1. abre conexão
    OficinaBO oBO = new OficinaBO(conn);           // 2. cria BO (que cria o DAO interno)
    MenuPrincipal menu = new MenuPrincipal(oBO);   // 3. cria menu com o BO
    menu.iniciar();                                // 4. inicia o loop de menu
}
```

---

## 10. CONCEITOS DE POO USADOS

| Conceito | Onde aparece |
|---|---|
| **Encapsulamento** | Todos os atributos `private` com getters/setters |
| **Composição** | `ItemOrdemServico` contém `OrdemServico` e `PecaEstoque` |
| **Injeção de Dependência** | `Conexao` é criada fora e injetada no BO; BO cria o DAO |
| **Separação de responsabilidades** | Cada camada tem uma única função (Menu/BO/DAO) |
| **Lançamento de exceção** | `throw new Exception("Estoque insuficiente")` no BO |
| **Tratamento de exceção** | `try/catch` no Menu para capturar e exibir erros |
| **Try-with-resources** | `try (PreparedStatement stmt = ...)` fecha automaticamente |
| **List / ArrayList** | `List<OrdemServico>` retornada pelo DAO |

---

## 11. RESUMO DOS PACOTES

```
com.poo.prj_prova_poo1_pecas
│
├── Prj_Prova_POO1_Pecas.java   ← main
│
├── models/
│   ├── Cliente.java
│   ├── OrdemServico.java
│   ├── PecaEstoque.java
│   └── ItemOrdemServico.java
│
├── dao/
│   └── OficinaDAO.java          ← só SQL, sem lógica
│
├── bo/
│   └── OficinaBO.java           ← lógica de negócio
│
├── menus/
│   └── MenuPrincipal.java       ← Scanner, input/output
│
└── util/
    └── Conexao.java             ← DriverManager.getConnection
```

---

## 12. PONTOS DE ATENÇÃO NA PROVA

1. **BO valida, DAO não** — se perguntarem "onde verificar estoque?", a resposta é `OficinaBO`.
2. **PreparedStatement evita SQL Injection** — sempre que houver parâmetro dinâmico.
3. **`?` é placeholder** — índice começa em **1**, não em 0.
4. **`try-with-resources`** — fecha `PreparedStatement` automaticamente ao sair do bloco.
5. **ItemOrdemServico guarda o preço do momento** — mesmo que a peça mude de preço depois, o histórico fica preservado em `precoUnitarioAplicado`.
6. **Custo total da OS é acumulado** — `custoTotal = custoAtual + custoNovo`, não substitui.
7. **A conexão é compartilhada** — criada no `main`, passada por injeção até o DAO.
