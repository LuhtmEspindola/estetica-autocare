# AutoCare — Sistema de Agendamento para Estética Automotiva

Desenvolvido por **Luiza Helena** · © 2026

Aplicação web Java para controle de clientes e agendamento de serviços em uma estética automotiva, permitindo que os próprios clientes realizem seus agendamentos de forma autônoma, em conformidade com a **Lei Geral de Proteção de Dados (LGPD — Lei nº 13.709/2018)**.

---

## Tecnologias Utilizadas

| Tecnologia | Versão | Função |
|---|---|---|
| Java | 17 | Linguagem principal |
| Spring Boot | 3.2.0 | Framework web |
| Spring Data MongoDB | 3.2.0 | Persistência de dados |
| Thymeleaf | 3.x | Template engine (HTML) |
| MongoDB Atlas | Cloud | Banco de dados NoSQL |
| Maven | 3.x | Gerenciador de dependências |
| Apache NetBeans | 29 | IDE recomendada |

---

## Pré-requisitos

Antes de compilar e executar, certifique-se de ter instalado:

- **JDK 17** ou superior — [Baixar](https://www.oracle.com/java/technologies/downloads/#java17)
- **Apache Maven 3.8+** — [Baixar](https://maven.apache.org/download.cgi)
- **Conta no MongoDB Atlas** (gratuita) — [Criar conta](https://www.mongodb.com/atlas)
- **Git** (opcional) — para clonar o repositório

Verifique as instalações no terminal:
```bash
java -version
mvn -version
```

---

## Configuração do Banco de Dados (MongoDB Atlas)

### 1. Criar o Cluster gratuito

1. Acesse [mongodb.com/atlas](https://www.mongodb.com/atlas) e faça login
2. Clique em **"Create"** → selecione o plano **M0 Free**
3. Escolha o provedor e região mais próximos (ex.: AWS / São Paulo)
4. Clique em **"Create Deployment"**

### 2. Configurar acesso

1. Em **Database Access** → **Add New Database User**
   - Usuário: `autocare_user` (ou o nome que preferir)
   - Senha: crie uma senha forte e **anote**
   - Role: `Atlas admin`
2. Em **Network Access** → **Add IP Address** → clique em **"Allow Access from Anywhere"** (para desenvolvimento)

### 3. Obter a Connection String

1. Na tela do cluster, clique em **"Connect"**
2. Escolha **"Drivers"** → selecione **Java** / versão **4.3 or later**
3. Copie a connection string, que terá este formato:
   ```
   mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/?appName=AutoCare
   ```

### 4. Configurar no projeto

Abra o arquivo `src/main/resources/application.properties` e substitua:

```properties
spring.data.mongodb.uri=mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/?appName=AutoCare
spring.data.mongodb.database=autocare
```

> **Atenção:** substitua `<usuario>`, `<senha>` e `<cluster>` pelos valores reais da sua conta.
> Nunca publique este arquivo com credenciais reais em repositórios públicos.

---

## Como Compilar e Executar

### Opção 1 — Pelo Terminal (recomendado)

```bash
# 1. Acesse a pasta do projeto
cd caminho/para/estetica-automotiva

# 2. Compile o projeto
mvn clean compile

# 3. Execute a aplicação
mvn spring-boot:run
```

Aguarde a mensagem:
```
Started EsteticaAutomotivaApplication in X.XXX seconds
```

Acesse no navegador: **http://localhost:8080**

---

### Opção 2 — Pelo Apache NetBeans

1. Abra o NetBeans
2. **File → Open Project** → selecione a pasta `estetica-automotiva`
3. Aguarde o NetBeans baixar as dependências Maven automaticamente
4. No painel **Navigator** (esquerdo inferior), clique em **`spring-boot run`**

> **Importante:** não use o botão "Run" padrão do NetBeans (F6) — use sempre `spring-boot run` no painel de goals do Maven.

---

### Opção 3 — Gerar JAR executável

```bash
# Gerar o JAR
mvn clean package -DskipTests

# Executar o JAR gerado
java -jar target/estetica-automotiva-1.0.0.jar
```

---

## Dados de Acesso Iniciais

Na primeira execução, o sistema cria automaticamente os seguintes dados:

| Perfil | E-mail | Senha |
|---|---|---|
| **Gestor (Admin)** | admin@estetica.com | admin123 |
| **Cliente (Teste)** | cliente@teste.com | teste123 |

Além disso, 5 tipos de serviço são cadastrados automaticamente:
- Lavagem Simples — R$ 49,90
- Lavagem Completa — R$ 89,90
- Lavagem com Cera — R$ 139,90
- Detalhamento Completo — R$ 299,90
- Higienização Interna — R$ 179,90

> Altere as senhas padrão após o primeiro acesso.

---

## Estrutura do Projeto

```
estetica-automotiva/
├── src/
│   ├── main/
│   │   ├── java/com/estetica/
│   │   │   ├── config/          # DataInitializer, GlobalExceptionHandler
│   │   │   ├── controller/      # AdminController, ClienteController,
│   │   │   │                    # FuncionarioController, HomeController
│   │   │   ├── model/           # Agendamento, Cliente, Funcionario,
│   │   │   │                    # HorarioSlot, TipoServico
│   │   │   ├── repository/      # Interfaces MongoDB (Spring Data)
│   │   │   └── service/         # AgendamentoService, ClienteService,
│   │   │                        # FuncionarioService, TipoServicoService
│   │   └── resources/
│   │       ├── static/css/      # style.css
│   │       ├── templates/       # Templates Thymeleaf
│   │       │   ├── admin/       # Dashboard, Agenda, Clientes, Funcionários, Serviços
│   │       │   ├── auth/        # Login, Cadastro
│   │       │   └── cliente/     # Área do cliente, Agendamentos, Perfil
│   │       └── application.properties
└── pom.xml
```

---

## Funcionalidades

### Área do Cliente
- Cadastro com consentimento LGPD obrigatório
- Login e logout
- Agendamento autônomo de serviços com grade de horários disponíveis
- Edição e cancelamento de agendamentos
- Gerenciamento de perfil (nome, telefone, placas de veículos)
- Alteração de senha
- **Exclusão definitiva da conta** (direito ao esquecimento — LGPD Art. 18, VI)

### Área do Gestor (Admin)
- Dashboard com estatísticas em tempo real
- **Agenda diária e semanal** com filtro por data
- Confirmar, concluir, reagendar e cancelar agendamentos
- Atribuição de funcionário responsável por cada serviço
- Listagem de clientes com dados sensíveis anonimizados (LGPD)
- Exclusão definitiva de clientes
- Cadastro e gestão de **tipos de serviço** (nome, descrição, preço, duração)
- Cadastro e gestão de **funcionários** (nome, cargo, telefone, e-mail)

---

## Conformidade com a LGPD

- Consentimento explícito registrado no cadastro com timestamp
- CPF exibido anonimizado nas listagens: `***.456.***-**`
- E-mail mascarado: `jo***@gmail.com`
- Telefone mascarado: `(11) ****-5678`
- Direito de acesso, retificação e exclusão disponíveis na área do cliente
- Dados utilizados exclusivamente para gerenciamento de agendamentos
- Senhas armazenadas com hash SHA-256

---

## Solução de Problemas

| Problema | Solução |
|---|---|
| `Could not find goal 'run'` | Use `spring-boot:run` (com dois pontos), não `run` |
| Erro de conexão com MongoDB | Verifique a connection string e se o IP está liberado no Atlas |
| Porta 8080 em uso | Adicione `server.port=8081` no `application.properties` |
| `BUILD FAILURE` na compilação | Execute `mvn clean` e tente novamente |
| Página em branco após login | Limpe o cache do navegador (Ctrl+Shift+Delete) |
