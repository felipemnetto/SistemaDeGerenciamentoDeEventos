# Sistema de Gestão de Eventos e Ingressos

Trabalho Final de Programação Orientada a Objetos. Sistema local, em Java com interface Vaadin, para cadastrar eventos, vender ingressos em quatro modalidades e consultar ocupação e arrecadação.

- Java 25, Spring Boot 4.1.0, Vaadin 25.2.1, Maven
- Integrantes: _preencher_

## Como executar

Pré-requisitos: JDK 25 e Maven.

1. Abra um terminal na pasta `SistemaDeGerenciamentoDeEventos/` (a que contém o `pom.xml` e a pasta `Dados/`).
2. Rode:
   ```bash
   mvn spring-boot:run
   ```
3. Abra `http://localhost:8080` no navegador.

Os dados iniciais são carregados automaticamente dos arquivos CSV da pasta `Dados/` (`eventos.csv`, `modalidades_evento.csv`, `vendas.csv`, `ingressos.csv`). O caminho `Dados/...` é relativo, então o programa deve ser executado a partir da pasta indicada no passo 1.

## Telas

| Tela | O que faz | Funcionalidades do enunciado |
|---|---|---|
| **Eventos** | Lista de eventos com filtros (situação, período, local), colunas de vagas, ocupação, ingressos vendidos, arrecadação e entrada antecipada, e painel de detalhes do evento selecionado | 1, 6, 7 e consultas gerenciais (8) |
| **Novo evento** | Cadastro de evento, incluindo limite e desconto da modalidade promocional. O id é gerado pelo sistema e mostrado antes de salvar | 2 |
| **Ingressos** | Escolha do evento, da modalidade e dos dados do participante; o ingresso vai para o carrinho | 3 |
| **Carrinho** (botão na barra superior) | Janela com os ingressos escolhidos, total e nome do comprador; finaliza a venda | 3 e 4 |
| **Vendas** | Todas as vendas (ou as de um evento) e, ao selecionar uma venda, os ingressos individuais dela | 5 |

### Consultas gerenciais (todas na tela Eventos)

| Consulta | Onde aparece |
|---|---|
| Eventos futuros ordenados por data | Filtro "Futuros" (a ordenação padrão é por data) |
| Eventos filtrados por período ou local | Campos "De", "Até" e "Local" |
| Quantidade de ingressos vendidos por evento | Coluna "Vendidos" |
| Arrecadação total por evento | Coluna "Arrecadação" |
| Arrecadação agrupada por modalidade | Painel de detalhes (do evento selecionado ou, sem seleção, dos eventos listados) |
| Ranking de eventos por ingressos vendidos | Coluna "Vendidos" (ordenável) |
| Percentual de ocupação | Barra de progresso e percentual na tabela; filtro "Maior ocupação" |
| Modalidade mais vendida em um evento | Painel de detalhes |
| Participantes com direito à entrada antecipada, por evento | Coluna "Entrada antecip." |

## Organização do código

```
src/main/java/sistemaDeGerenciamentoDeEventos/
├── dominio/   regras de negócio em Java puro (nenhuma classe do Vaadin)
└── ui/        interface Vaadin
```

**`dominio/`**
- `Ingresso` (classe abstrata) e suas subclasses `IngressoInteira`, `IngressoMeiaEntrada`, `IngressoVip` e `IngressoPromocional`.
- `Evento`: dados do evento, suas vendas e os cálculos de vagas, ocupação e arrecadação.
- `Venda`: comprador, data e hora, ingressos e valor total; valida a si mesma.
- `GestaoEventos`: classe central (instância única, `getInstance()`). Carrega os CSV no construtor, cadastra eventos, cria ingressos, registra vendas e concentra as consultas.
- `Carrinho`: ingressos escolhidos e ainda não finalizados (instância única).
- `RegraDeNegocioException`: erro lançado quando uma regra é violada; a interface mostra a mensagem ao usuário.

**`ui/`**: `MainView` (barra superior e menu lateral) e uma classe por tela (`EventosView`, `CadastroEventoView`, `IngressosView`, `VendasView`, `CarrinhoView`), mais `Formatos` (formatação de dinheiro e datas). As telas só chamam o domínio; nenhuma regra de negócio fica nelas.

## Decisões de modelagem

- **Herança e polimorfismo.** `Ingresso` define `calcularPreco()`, `permiteEntradaAntecipada()` e `getModalidade()` como abstratos, e cada subclasse responde pelo seu tipo:
  - Inteira: 100% do preço-base.
  - Meia-entrada: 50% do preço-base; exige justificativa.
  - VIP: 150% do preço-base; é o único que permite entrada antecipada (até 60 minutos antes do início).
  - Promocional: preço-base com o desconto do evento; limitado pela cota promocional.

  O total de uma venda soma os `calcularPreco()` da lista de ingressos, sem `if` nem `instanceof` por tipo. O único `switch` por modalidade fica na criação do ingresso (`GestaoEventos`), onde o texto digitado ou lido do CSV vira a subclasse correta.
- **Venda validada como um todo.** `Venda.addIngresso` confere evento ainda não iniciado, capacidade máxima, cota promocional, CPF repetido na mesma venda e justificativa da meia-entrada **antes** de registrar. Se qualquer ingresso falhar, nenhum é incluído e a venda não é registrada.
- **Vagas e ocupação** são calculadas a partir das vendas registradas no evento, para nunca ficarem incoerentes com elas. A disponibilidade promocional considera a cota promocional restante.
- **Eventos futuros e realizados.** Um evento é futuro enquanto o seu **horário de início** ainda não passou (data e hora comparadas com o relógio). Um evento que já começou aparece como realizado e não aceita vendas. Na carga dos CSV, cada venda é validada com a data da própria venda, para que vendas antigas sejam aceitas.
- **Eventos.** O identificador é único e gerado pelo sistema no formato `E001`, `E002`… Não há edição nem exclusão de eventos, conforme o enunciado.
- **Valores monetários** usam `BigDecimal` e são exibidos com duas casas decimais.
- **CPF** é texto de 11 dígitos, preservando zeros à esquerda, sem validar dígitos verificadores. Pode repetir entre vendas diferentes, mas não dentro da mesma venda.
- **Separação entre lógica e interface.** O pacote `dominio` não depende do Vaadin e poderia ser usado por outra interface. A janela do carrinho observa o `Carrinho` por um ouvinte simples (`Runnable`), o que mantém o `Carrinho` livre de Vaadin.
- **Entrada antecipada** só é usada nas consultas gerenciais (contagem por evento). Seguindo o enunciado, não há controle de portões, registro de entradas nem verificação de horário pela interface.
- **Consultas gerenciais com Stream API.** Usam `filter`, `map`, `flatMap`, `sorted`, `groupingBy` (arrecadação por modalidade, modalidade mais vendida), `counting` e `reduce`/`summingInt` (ingressos vendidos e arrecadação).

### Carrinho (decisão de interface)

- Uma venda pertence a um único evento, então o carrinho só aceita ingressos de **um evento por vez**. Para comprar de outro evento, é preciso esvaziá-lo.
- Colocar um ingresso no carrinho **não reserva a vaga**. Capacidade e cota promocional são conferidas apenas ao finalizar a venda; se falharem, o carrinho é mantido para o usuário corrigir.
- Não há pagamento eletrônico: "Finalizar venda" apenas registra a venda.
- O carrinho é uma única instância compartilhada pela aplicação. Isso basta para o uso local e didático descrito no enunciado.

## Esclarecimentos de requisitos

_Registrar aqui as dúvidas levadas ao professor e as respostas. Até o momento, nenhum esclarecimento foi solicitado._

| Data | Dúvida | Resposta |
|---|---|---|
| | | |

### Interpretações adotadas por nossa conta (confirmar, se necessário)

- O desconto promocional é digitado como número de 0 a 100 (por exemplo, `20` para 20%), o mesmo formato do `modalidades_evento.csv`.
- Colocar ingresso no carrinho não reserva vaga (ver acima).
- Em empate na "modalidade mais vendida", é exibida uma das modalidades empatadas.
- Evento sem vendas mostra "-" como modalidade mais vendida.

## Demonstração (roteiro)

1. **Carga de dados:** abrir a tela Eventos; mostrar os eventos do CSV, os filtros e o painel de detalhes (vagas e promocionais restantes).
2. **Venda válida com modalidades diferentes:** em Ingressos, escolher um evento futuro, adicionar um ingresso inteira, um VIP e um promocional (CPFs diferentes) e finalizar a venda pelo Carrinho. Conferir a queda das vagas em Eventos.
3. **Venda inválida:** tentar finalizar uma venda que viola uma regra (CPF repetido, mais ingressos que vagas, cota promocional esgotada, meia-entrada sem justificativa ou evento já iniciado) e mostrar que nada foi registrado.
4. **Consultas gerenciais:** em Eventos, mostrar arrecadação, ocupação, ranking, modalidade mais vendida e a coluna de entrada antecipada.
5. **Vendas:** abrir uma venda e mostrar os ingressos individuais.
6. **Explicações:** um exemplo de polimorfismo (`calcularPreco()` e `permiteEntradaAntecipada()`) e um exemplo de Stream API (`modalidadeMaisVendida` ou a arrecadação por modalidade).
