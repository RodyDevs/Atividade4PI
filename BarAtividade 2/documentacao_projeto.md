# Documentação do Projeto - Sistema de Gerenciamento de Bar

## 1. Apresentação
O Sistema de Gerenciamento de Bar é uma aplicação desktop desenvolvida em Java que visa automatizar e otimizar as operações diárias de um estabelecimento do tipo bar/restaurante. O sistema oferece uma interface intuitiva para gerenciar clientes, produtos, comandas e relatórios, proporcionando um controle eficiente das operações do estabelecimento.

## 2. Descrição do Projeto
O sistema foi desenvolvido utilizando Java com interface gráfica Swing e persistência de dados com Hibernate/MySQL. A arquitetura do projeto segue o padrão MVC (Model-View-Controller), permitindo uma clara separação entre a interface do usuário, a lógica de negócios e o acesso aos dados.

### 2.1 Principais Funcionalidades
- Gestão de Clientes
- Gestão de Produtos
- Gestão de Comandas
- Geração de Relatórios

## 3. Descrição dos Usuários
O sistema é destinado aos seguintes perfis de usuários:

- **Funcionários do Bar**: Responsáveis pelo atendimento e registro de comandas
- **Gerentes**: Responsáveis pela gestão de produtos e análise de relatórios
- **Administradores**: Possuem acesso completo ao sistema, incluindo cadastro de funcionários

## 4. Necessidades Observadas e Regras de Negócio

### 4.1 Necessidades Observadas
- Controle eficiente de comandas por cliente
- Gestão de estoque de produtos
- Acompanhamento de vendas e faturamento
- Histórico de consumo por cliente

### 4.2 Regras de Negócio
1. **Comandas**
   - Uma comanda deve estar sempre associada a um cliente
   - Itens podem ser adicionados à comanda enquanto ela estiver aberta
   - O valor total é calculado automaticamente com base nos itens

2. **Produtos**
   - Todo produto deve ter um preço e quantidade em estoque
   - O estoque deve ser atualizado automaticamente após cada venda

3. **Clientes**
   - CPF é único e obrigatório para cadastro
   - Um cliente pode ter múltiplas comandas

## 5. Requisitos Funcionais

### RF01 - Gestão de Clientes
- Cadastrar novo cliente
- Editar dados do cliente
- Consultar clientes
- Visualizar histórico de comandas do cliente

### RF02 - Gestão de Produtos
- Cadastrar novo produto
- Atualizar preço e estoque
- Consultar produtos
- Controle de estoque

### RF03 - Gestão de Comandas
- Abrir nova comanda
- Adicionar itens à comanda
- Fechar comanda
- Calcular valor total

### RF04 - Relatórios
- Gerar relatório de vendas
- Relatório de produtos mais vendidos
- Relatório de clientes/consumo

## 6. Requisitos Não Funcionais

### RNF01 - Usabilidade
- Interface intuitiva e responsiva
- Tempo de resposta inferior a 2 segundos
- Feedbacks visuais para operações importantes

### RNF02 - Segurança
- Autenticação de usuários
- Registro de operações críticas
- Backup automático dos dados

### RNF03 - Persistência
- Utilização de banco de dados MySQL
- Mapeamento objeto-relacional com Hibernate
- Consistência nas transações

### RNF04 - Performance
- Suporte a múltiplos usuários simultâneos
- Otimização de consultas ao banco de dados
- Cache de dados frequentemente acessados

## 7. Modelo de Dados

### 7.1 Principais Entidades

1. **Cliente**
   - ID (PK)
   - Nome
   - CPF
   - Email
   - Telefone

2. **Produto**
   - ID (PK)
   - Nome
   - Descrição
   - Preço
   - Estoque

3. **Comanda**
   - ID (PK)
   - Cliente_ID (FK)
   - Data_Abertura
   - Data_Fechamento
   - Valor_Total
   - Status

4. **ItemComanda**
   - ID (PK)
   - Comanda_ID (FK)
   - Produto_ID (FK)
   - Quantidade
   - Valor_Unitario
   - Subtotal

## 8. Interfaces do Sistema

### 8.1 Telas Principais

1. **Tela Principal (MainWindow)**
   - Menu de navegação
   - Acesso rápido às principais funcionalidades
   - Visão geral do sistema

2. **Tela de Clientes (ClientesWindow)**
   - Formulário de cadastro
   - Lista de clientes
   - Pesquisa e filtros
   - Operações CRUD

3. **Tela de Produtos (ProdutosWindow)**
   - Cadastro de produtos
   - Controle de estoque
   - Atualização de preços
   - Lista de produtos

4. **Tela de Comandas (ComandasWindow)**
   - Abertura de comandas
   - Adição de itens
   - Fechamento e pagamento
   - Visualização de comandas ativas

5. **Tela de Relatórios (RelatoriosWindow)**
   - Geração de relatórios
   - Filtros e parâmetros
   - Visualização e exportação