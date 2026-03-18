# 📋 Refatoração da Arquitetura - Produto

## 🎯 Resumo da Refatoração

O código foi refatorado seguindo os princípios **MVC**, **SOLID** (SRP e DIP) e o conceito de **Rich Domain Models**, separando completamente as responsabilidades entre as camadas.

---

## 📊 Estrutura da Arquitetura

```
┌─────────────────────────────────────────────────────────────┐
│  HTTP LAYER (View)                                          │
│  ┌─────────────────────────────────────────────────────────┐│
│  │ ProdutoController                                      ││
│  │ • Recebe requisições HTTP                              ││
│  │ • Mapeia para DTO                                      ││
│  │ • Orquestra chamadas de serviço                        ││
│  │ • Retorna DTOs como resposta                           ││
│  └─────────────────────────────────────────────────────────┘│
└────────────────────────┬────────────────────────────────────┘
                         │
                    (DTO/JSON)
                         │
┌────────────────────────▼────────────────────────────────────┐
│  BUSINESS LAYER (Service)                                  │
│  ┌─────────────────────────────────────────────────────────┐│
│  │ ProdutoService                                         ││
│  │ • Orquestra o fluxo de negócio                        ││
│  │ • Valida regras básicas                                ││
│  │ • Coordena com Model e Repository                     ││
│  │ • NÃO contém lógica de negócio específica (delegada)  ││
│  └─────────────────────────────────────────────────────────┘│
└────────────────────────┬────────────────────────────────────┘
                         │
                     (Domínio)
                         │
┌────────────────────────┬────────────────────────────────────┐
│  DOMAIN LAYER (Model)  │  DATA LAYER (Repository)         │
│  ┌──────────────────┐  │  ┌──────────────────────────────┐ │
│  │ Produto          │  │  │ ProdutoRepository (I)        │ │
│  │ (Rich Model)     │  │  │ • Define contrato            │ │
│  │                  │  │  │                              │ │
│  │ Validações:      │  │  │ ProdutoRepositoryImpl        │ │
│  │ • Premium        │  │  │ • Implementação com JDBC    │ │
│  │ • Desconto       │  │  │ • Acesso a dados            │ │
│  │ • Estoque        │  │  │ • Nenhuma lógica de negócio │ │
│  │ • Preço          │  │  └──────────────────────────────┘ │
│  │                  │  │                                   │
│  │ DomainException: │  │                                   │
│  │ • Violação de    │  │                                   │
│  │   regras         │  │                                   │
│  └──────────────────┘  │                                   │
└────────────────────────┴────────────────────────────────────┘
```

---

## 🔄 Fluxo de uma Requisição

```
1. HTTP Request (POST /produtos)
   └─> ProdutoRequestDTO (JSON → Object)

2. ProdutoController.cadastrarProduto()
   └─> Chama: ProdutoService.criarProduto()

3. ProdutoService.criarProduto()
   └─> Chama: Produto.criar() (validações de negócio)
   └─> Chama: ProdutoRepository.save() (persistência)

4. Produto.criar()
   ├─> Valida: Nome (obrigatório)
   ├─> Valida: Preço (> 0)
   ├─> Valida: Estoque (>= 0)
   ├─> Aplica: Regra Premium (nome contém "premium")
   ├─> Aplica: Desconto Atacado (estoque >= 50)
   └─> Retorna: Produto (objeto imutável)

5. ProdutoRepositoryImpl.save()
   └─> Insere no BD com JdbcTemplate

6. ProdutoController
   └─> Retorna: ProdutoResponseDTO (Object → JSON)

7. HTTP Response (201 Created)
```

---

## ✅ Princípios SOLID Implementados

### 1️⃣ **SRP - Single Responsibility Principle**

| Classe | Responsabilidade |
|--------|------------------|
| **ProdutoController** | Orquestração HTTP e mapeamento de DTOs |
| **ProdutoRequestDTO** | Validação e transporte de dados de entrada |
| **ProdutoResponseDTO** | Transporte de dados de saída (representação HTTP) |
| **ProdutoService** | Orquestração de regras de negócio |
| **Produto** | Validações e cálculos específicos do domínio |
| **ProdutoRepository** | Abstração do acesso a dados |
| **ProdutoRepositoryImpl** | Implementação de persistência com JDBC |
| **DomainException** | Exceção de violação de regras de negócio |

### 2️⃣ **DIP - Dependency Inversion Principle**

```java
// ❌ ANTES: Dependência direta de implementação
class ProdutoController {
    @Autowired
    private ProdutoRepositoryImpl repositoryImpl; // Acoplamento forte!
}

// ✅ DEPOIS: Dependência de abstração
class ProdutoService {
    private final ProdutoRepository repository; // Interface!
    
    @Autowired
    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository; // Injeta implementação dinamicamente
    }
}
```

---

## 🏗️ Camadas da Arquitetura MVC

### **View Layer (HTTP)**
- **ProdutoController**: Recebe requisições HTTP
- **ProdutoRequestDTO**: Dados de entrada
- **ProdutoResponseDTO**: Dados de saída
- **Responsabilidade**: Apenas coordenação HTTP

### **Model Layer (Rich Domain)**
- **Produto**: Modelo rico em comportamento
- **DomainException**: Exceções de domínio
- **Responsabilidade**: 
  - Encapsular lógica de negócio
  - Garantir invariantes
  - Validar regras

### **Business Layer (Service)**
- **ProdutoService**: Orquestrador de negócio
- **Responsabilidade**:
  - Coordenar com Model
  - Coordenar com Repository
  - Gerenciar transações

### **Data Layer (Repository)**
- **ProdutoRepository**: Interface de contrato
- **ProdutoRepositoryImpl**: Implementação com JDBC
- **Responsabilidade**: Apenas acesso a dados

---

## 🎯 Regras de Negócio

### 1. **Produto Premium**
- **Critério**: Nome contém a palavra "premium" (case-insensitive)
- **Validation**: Preço mínimo de R$ 100,00
- **Localização**: `Produto.ispremium()` e `Produto.criar()`

### 2. **Desconto Atacado**
- **Critério**: Estoque >= 50 unidades
- **Desconto**: 10% do preço base
- **Localização**: `Produto.aplicarDescontoAtacado()`

### 3. **Validações Obrigatórias**
- **Nome**: Não vazio
- **Preço**: > 0
- **Estoque**: >= 0
- **Localização**: `Produto.criar()`

---

## 🔐 Segurança & Validações

### ✅ DTOs Tipados
```
❌ ANTES:
Map<String, Object> payload = request.getBody();
String nome = (String) payload.get("nome"); // Type casting inseguro!

✅ DEPOIS:
ProdutoRequestDTO request = ... // Validação automática
String nome = request.getNome(); // Type-safe!
```

### ✅ Validações em Camadas
- **Controller**: Valida DTO (estrutura)
- **Service**: Valida fluxo de negócio
- **Model**: Valida regras de domínio

### ✅ Tratamento de Exceções
```java
try {
    Produto produto = produtoService.criarProduto(...);
    // Sucesso
} catch (DomainException e) {
    // Erro de negócio (BAD_REQUEST 400)
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
} catch (Exception e) {
    // Erro técnico (INTERNAL_SERVER_ERROR 500)
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
}
```

---

## 📦 Dependências Entre Classes

```
ProdutoController
    │
    └─> (injection) ProdutoService
                     │
                     ├─> (uses) Produto
                     │
                     └─> (injection via interface) ProdutoRepository
                                                   │
                                                   └─> (implemented by) ProdutoRepositoryImpl
                                                                         │
                                                                         └─> (uses) JdbcTemplate
```

**Nenhuma dependência cíclica!** ✅

---

## 🧪 Como Testar

### Teste de Integração - Produto Premium com Preço Insuficiente
```json
POST /produtos
{
  "nome": "Notebook Premium",
  "preco": 50.0,      // ❌ < 100
  "estoque": 10
}

Response: 400 Bad Request
{
  "mensagem": "Erro de validação: Produtos Premium não podem custar menos de R$ 100,00."
}
```

### Teste de Sucesso - Produto com Desconto Atacado
```json
POST /produtos
{
  "nome": "Mouse",
  "preco": 100.0,
  "estoque": 50      // ✅ >= 50 → Desconto de 10%
}

Response: 201 Created
{
  "mensagem": "Produto cadastrado com sucesso!",
  "nome": "Mouse",
  "preco": 100.0,
  "precoFinal": 90.0,    // 10% de desconto
  "estoque": 50
}
```

---

## 📚 Benefícios da Refatoração

| Aspecto | Antes | Depois |
|---------|-------|--------|
| **Acoplamento** | Alto (Controller ↔ BD direto) | Baixo (via interfaces) |
| **Testabilidade** | Difícil (precisa BD) | Fácil (mocks) |
| **Manutenção** | Frágil (mudança no BD quebra Controller) | Robusta (isolamento) |
| **Segurança** | Baixa (Map<String,Object>) | Alta (DTOs tipados) |
| **Regras de Negócio** | Espalhadas | Centralizadas (Model) |
| **Reutilização** | Baixa | Alta (Service pode ser usado em CLI, etc) |
| **Escalabilidade** | Limitada | Excelente (adicionar recursos facilmente) |

---

## 🚀 Próximos Passos Opcionais

1. **Spring Data JPA**: Trocar JdbcTemplate por @Entity + JpaRepository
2. **GitHub Actions**: Configurar CI/CD (mvn clean test)
3. **SonarCloud**: Análise de qualidade de código
4. **Testes Unitários**: Adicionar @Test para cada camada
5. **DTOs com Validação**: Adicionar @NotNull, @NotBlank, @Min, @Max

---

## 📄 Referência de Commits

```bash
# 1. Criar branch feature
git checkout -b feature/MVC

# 2. Fazer todos os commits
git add .
git commit -m "refactor: separar responsabilidades em camadas MVC e SOLID"

# 3. Push para GitHub
git push origin feature/MVC

# 4. Criar PR no GitHub
# De: feature/MVC
# Para: main
```

---

**Status**: ✅ Refatoração Completa
**Data**: 18/03/2026
**Versão Java**: 11
**Versão Spring Boot**: 2.7.18
