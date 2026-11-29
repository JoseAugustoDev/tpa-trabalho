# Trabalhos de TPA — Listas, Árvores e Grafos

Alunos: Jose Augusto e Letícia Comissário.

Biblioteca com listas encadeadas, árvores binárias, árvores AVL e grafos, com aplicações para contatos e simulação de incêndios florestais.

## Requisitos

- JDK 26, com `JAVA_HOME` e `PATH` configurados para essa versão;
- Apache Maven 3.9 ou superior;
- acesso à internet na primeira compilação para baixar as dependências.

Execute os comandos na raiz do projeto. O Maven obtém as dependências do JavaFX para o sistema operacional utilizado.

## Compilar e executar

Para compilar:

```bash
mvn clean compile
```

Para abrir o programa de listas, árvores e grafos no console:

```bash
java -cp target/classes org.colecoes.apresentacao.Main
```

Para abrir o grafo com a interface gráfica do simulador de incêndios:

```bash
powershell -ExecutionPolicy Bypass -File scripts/executar-interface.ps1
```

## Arquivos de dados

- **Contatos:** coloque `entrada.txt` na raiz do projeto. A primeira linha contém a quantidade de contatos; as demais seguem o formato `nome;telefone`.
- **Florestas:** os exemplos estão em `src/main/java/org/colecoes/incendio` e podem ser selecionados no programa.

Os geradores `GeradorArquivosOrdenados` e `GeradorArquivosBalanceados`, em `persistencia/geradores`, criam os arquivos de contatos para os testes das árvores.

Para executar as medições da AVL após compilar:

```bash
java -cp target/classes org.colecoes.apresentacao.AvaliadorDesempenhoAVL
```

## Organização

As classes ficam em `src/main/java/org/colecoes`:

- `apresentacao`: programa principal, menus e interface gráfica;
- `servico`: regras da simulação;
- `dominio`: entidades e comparadores;
- `persistencia`: leitura e geração de arquivos;
- `biblioteca`: listas, árvores, grafos e algoritmos genéricos.