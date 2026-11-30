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

## Manual de uso do sistema — Grafos

### 1. Inicialização

Para executar o sistema, é necessário ter o JDK 26 e o Apache Maven 3.9 ou superior instalados. Na primeira execução, é necessário acesso à internet para baixar as dependências.

Abra o terminal na pasta raiz do projeto e execute:

```bash
mvn clean compile
mvn javafx:run
```

A interface gráfica será aberta com a floresta de exemplo. Cada vértice representa uma árvore, e cada aresta representa uma conexão pela qual o fogo pode se propagar. Os valores apresentados nas arestas indicam as distâncias entre as árvores, em metros.

### 2. Carregamento da floresta

Na seção **Arquivo da floresta**, selecione um arquivo e clique em **Carregar**. Os arquivos disponíveis ficam no diretório:

```text
src/main/java/org/colecoes/incendio
```

Ao adicionar um novo arquivo nessa pasta, clique em **Atualizar lista** para disponibilizá-lo no seletor. O carregamento substitui a floresta atual e inicia uma nova simulação. Se houver erro na leitura, o sistema apresenta uma mensagem e mantém a floresta anterior.

### 3. Configuração do incêndio

Antes de iniciar, configure os seguintes campos:

| Campo | Finalidade |
|---|---|
| Árvore do foco inicial | Define a árvore que começa em chamas. Também pode ser selecionada clicando no vértice do grafo. |
| Distância-limite entre árvores | Separa as duas faixas de probabilidade, em metros. |
| Até o limite, inclusive | Define a probabilidade de transmissão pelas conexões com distância menor ou igual ao limite. |
| Acima do limite | Define a probabilidade de transmissão pelas conexões com distância superior ao limite. |
| Limite de rodadas | Define a quantidade máxima de rodadas da simulação. |
| Semente dos sorteios | Permite repetir o experimento com a mesma floresta, foco e configuração. Quando deixada vazia, uma semente é gerada automaticamente. |
| Disparar com árvores queimadas (%) | Define o percentual de árvores queimadas necessário para acionar a proteção. |

A distância considerada é o peso de cada conexão. Por exemplo, com limite de 100 metros, duas conexões consecutivas de 60 metros utilizam a primeira probabilidade, sem acumular as distâncias desde o foco inicial.

Após alterar os parâmetros ou selecionar outro foco, clique em **Reiniciar / aplicar**. Até esse momento, a execução continua utilizando a configuração anterior.

### 4. Execução da simulação

Utilize os controles disponíveis acima do grafo:

| Controle | Ação |
|---|---|
| Próxima rodada | Executa uma rodada da simulação. |
| Executar automático | Avança as rodadas automaticamente. |
| Pausar automático | Interrompe o avanço automático. |
| Reiniciar / aplicar | Aplica os parâmetros e reinicia estados, histórico e proteção. |
| Organizar grafo | Reorganiza a distribuição dos vértices na tela. |

O controle **Intervalo entre rodadas** ajusta a velocidade da execução automática.

Em cada rodada, as árvores que já estavam em chamas tentam transmitir o fogo às vizinhas preservadas. Ao final, tornam-se queimadas, enquanto as novas árvores atingidas entram em chamas. Essas novas ignições somente podem transmitir o fogo na rodada seguinte.

A simulação termina quando não existem árvores em chamas ou quando o limite de rodadas é atingido. No segundo caso, o sistema informa se ainda existe fogo ativo.

### 5. Visualização dos estados

As cores dos vértices indicam a situação das árvores:

| Cor | Significado |
|---|---|
| Verde | Árvore preservada, ainda sujeita ao incêndio. |
| Laranja | Árvore em chamas, capaz de transmitir o fogo. |
| Cinza | Árvore queimada, que não pode ser incendiada novamente. |
| Azul | Árvore protegida, imune à propagação até reiniciar. |

Os indicadores superiores apresentam a rodada atual e as quantidades de árvores preservadas, em chamas, queimadas e protegidas. As protegidas também fazem parte da contagem de preservadas.

É possível arrastar os vértices para melhorar a visualização. Trocar o foco e reiniciar mantém suas posições. As posições são esquemáticas; as distâncias são indicadas pelos pesos das arestas.

### 6. Acionamento da proteção

Quando o percentual de árvores queimadas atinge ou ultrapassa o valor configurado, o sistema identifica os grupos conectados formados apenas por árvores preservadas. Árvores em chamas ou queimadas não participam desses grupos.

O maior grupo recebe proteção e aparece em azul. Seus integrantes permanecem imunes até o reinício da simulação. O percentual do gatilho considera somente árvores queimadas, excluindo as que ainda estão em chamas.

A execução automática pausa quando a proteção é acionada, permitindo observar o resultado. Para continuar, utilize **Próxima rodada** ou **Executar automático**.

### 7. Consulta dos resultados

As abas abaixo do grafo permitem acompanhar a simulação:

- **Evolução:** gráfico com as quantidades de árvores preservadas, em chamas e queimadas ao longo das rodadas.
- **Histórico:** tabela com as contagens de cada rodada.
- **Área protegida:** informações sobre o acionamento, os grupos identificados e a área selecionada.
- **Matriz e BFS:** matriz de adjacência e níveis de distância em número de conexões a partir do foco.

### 8. Edição da floresta

Na seção **Editar floresta**, utilize **Adicionar árvore…** para cadastrar um novo vértice com identificador único.

Para criar ou atualizar uma conexão, clique em **Conectar árvores…**, escolha as árvores e informe uma distância positiva em metros. Como o grafo é não direcionado, a conexão vale nos dois sentidos.

A edição reinicia a simulação com a configuração já aplicada. As alterações são feitas em memória e não são gravadas automaticamente no arquivo de origem.

### 9. Utilização pelo console

Para acessar as operações do grafo pelo terminal, execute, após compilar:

```bash
java -cp target/classes org.colecoes.apresentacao.Main
```

No menu principal, escolha **5 — Grafo**. Serão apresentadas as seguintes opções:

| Opção | Funcionalidade |
|---|---|
| 1 | Adicionar vértice. |
| 2 | Adicionar ou atualizar aresta. |
| 3 | Listar vértices, conexões e pesos. |
| 4 | Consultar vizinhos de um vértice. |
| 5 | Executar o caminhamento em largura — BFS. |
| 6 | Mostrar grupos conectados. |
| 7 | Mostrar a matriz de adjacência. |
| 8 | Configurar e executar o incêndio florestal. |
| 9 | Carregar uma floresta de arquivo. |
| 10 | Mostrar os estados das árvores. |
| 0 | Sair do menu do grafo. |

Para simular pelo console, carregue uma floresta pela opção **9** ou cadastre vértices e arestas pelas opções **1** e **2**. Depois, selecione a opção **8** e informe os parâmetros solicitados. O submenu da simulação permite avançar uma rodada, consultar os estados, reiniciar ou voltar.
