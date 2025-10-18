Documentação do Projeto - Sistema de Gerenciamento de Bar
1. Apresentação
O Sistema de Gerenciamento de Bar é uma aplicação desktop desenvolvida em Java que visa automatizar e atualizar as operações diárias de um estabelecimento do tipo bar/restaurante. O sistema oferece uma interface intuitiva para gerenciar clientes, produtos, comandos e relatórios, fornecendo um controle eficiente das operações do estabelecimento.

2. Descrição do Projeto
O sistema foi desenvolvido utilizando Java com interface gráfica Swing e persistência de dados com Hibernate/MySQL. A arquitetura do projeto segue o padrão MVC (Model-View-Controller), permitindo uma clara separação entre a interface do usuário, uma lógica de negócios e o acesso aos dados.

2.1 Principais Funcionalidades
Gestão de Clientes
Gestão de Produtos
Gestão de Comandos
Geração de Relatórios
3. Descrição dos Usuários
O sistema é destinado aos seguintes perfis de usuários:

Funcionários do Bar : Responsáveis ​​pelo atendimento e registro de comandos
Gerentes : Responsáveis ​​pela gestão de produtos e análise de relatórios
Administradores : Possuem acesso completo ao sistema, incluindo cadastro de funcionários
4. Necessidades Observadas e Regras de Negócio
4.1 Necessidades Observadas
Controle eficiente de comandos por cliente
Gestão de estoque de produtos
Acompanhamento de vendas e faturamento
Histórico de consumo por cliente
4.2 Regras de Negócio
Comandos

Uma comanda deve estar sempre associada a um cliente
Os itens podem ser aumentados à comando enquanto ela estiver aberta
O valor total é calculado automaticamente com base nos itens
Produtos

Todo produto deve ter um preço e quantidade em estoque
O estoque deve ser atualizado automaticamente após cada venda
Clientes

CPF é único e obrigatório para cadastro
Um cliente pode ter várias ordens
5. Requisitos Funcionais
RF01 - Gestão de Clientes
Cadastrar novo cliente
Editar dados do cliente
Consultar clientes
Visualizar histórico de comandos do cliente
RF02 - Gestão de Produtos
Cadastrar novo produto
Atualizar preço e estoque
Consultar produtos
Controle de estoque
RF03 - Gestão de Comandos
Abrir nova comanda
Adicionar itens à ordem
Fechar comando
Calcular valor total
RF04 - Relatórios
Gerar relatório de vendas
Relatório de produtos mais vendidos
Relatório de clientes/consumo
6. Requisitos Não Funcionais
RNF01 - Usabilidade
Interface intuitiva e responsiva
Tempo de resposta inferior a 2 segundos
Feedbacks visuais para operações importantes
RNF02 - Segurança
Autenticação de usuários
Registro de operações críticas
Backup automático dos dados
RNF03 - Persistência
Utilização do banco de dados MySQL
Mapeamento objeto-relacional com Hibernate
Consistência nas transações
RNF04 - Desempenho
Suporte a múltiplos usuários simultâneos
Otimização de consultas ao banco de dados
Cache de dados frequentemente acessado
7. Modelo de Dados
7.1 Principais Entidades
Cliente

Identificação (PK)
Nome
CPF
E-mail
Telefone
Produto

Identificação (PK)
Nome
Descrição
Preço
Estoque
Comando

Identificação (PK)
ID do cliente (FK)
Data_Abertura
Data_Fechamento
Valor_Total
Status
ItemComanda

Identificação (PK)
ID do comando (FK)
ID do produto (FK)
Quantidade
Valor_Unitário
Subtotal
8. Interfaces do Sistema
8.1 Telas Principais
Tela Principal (MainWindow)

Menu de navegação
Acesso rápido às principais funcionalidades
Visão geral do sistema
Tela de Clientes (ClientesWindow)

formulário de cadastro
Lista de clientes
Pesquisa e filtros
Operações CRUD
Tela de Produtos (ProdutosWindow)

Cadastro de produtos
Controle de estoque
Atualização de preços
Lista de produtos
Tela de Comandos (ComandasWindow)

Abertura de comandos
Adição de itens
Fechamento e pagamento
Visualização de comandos ativos
Tela de Relatórios (RelatoriosWindow)

Geração de relatórios
Filtros e parâmetros
Visualização e exportação
