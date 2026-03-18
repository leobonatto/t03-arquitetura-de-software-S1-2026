# 📊 Diagrama da Arquitetura MVC Refatorada

## Arhitetura em Camadas

```
┌─────────────────────────────────────────────────────────────────────┐
│                          VIEW LAYER (HTTP)                          │
│                                                                     │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │         ProdutoController (@RestController)                  │  │
│  │                                                              │  │
│  │  @PostMapping /produtos                                     │  │
│  │  cadastrarProduto(ProdutoRequestDTO request)                │  │
│  │     ├─ Recebe: JSON → DTO (validação estrutura)            │  │
│  │     ├─ Chama: ProdutoService.criarProduto()                │  │
│  │     ├─ Trata: DomainException → 400 Bad Request             │  │
│  │     ├─ Trata: Exception → 500 Internal Server Error         │  │
│  │     └─ Retorna: ProdutoResponseDTO (DTO → JSON)            │  │
│  │                                                              │  │
│  │  Status HTTP:                                               │  │
│  │  • 201 Created - sucesso                                   │  │
│  │  • 400 Bad Request - erro de negócio                       │  │
│  │  • 500 Internal Server Error - erro técnico                │  │
│  └──────────────────────────────────────────────────────────────┘  │
└──────────────────────────────┬──────────────────────────────────────┘
                               │
                    (Dados mappeados em DTOs)
                               │
┌──────────────────────────────▼──────────────────────────────────────┐
│                          DTO LAYER (View)                           │
│                                                                     │
│  ┌──────────────────────────┐  ┌──────────────────────────────┐  │
│  │  ProdutoRequestDTO       │  │  ProdutoResponseDTO         │  │
│  │                          │  │                              │  │
│  │  - nome: String          │  │  - mensagem: String         │  │
│  │  - preco: Double         │  │  - nome: String             │  │
│  │  - estoque: Integer      │  │  - preco: Double            │  │
│  │                          │  │  - precoFinal: Double       │  │
│  │  Uso: Desserialização    │  │  - estoque: Integer         │  │
│  │       JSON → Object      │  │                              │  │
│  │                          │  │  Uso: Serialização          │  │
│  │                          │  │       Object → JSON         │  │
│  └──────────────────────────┘  └──────────────────────────────┘  │
└──────────────────────────────┬──────────────────────────────────────┘
                               │
                   (orquestra fluxo de negócio)
                               │
┌──────────────────────────────▼──────────────────────────────────────┐
│                       BUSINESS LAYER (Service)                      │
│                                                                     │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │          ProdutoService (@Service)                           │  │
│  │                                                              │  │
│  │  criarProduto(nome, preco, estoque): Produto               │  │
│  │     │                                                        │  │
│  │     ├─ Orquestra: Produto.criar()  ─┐                      │  │
│  │     │            (validações)       │                      │  │
│  │     │                               ├─> Lógica de Negócio  │  │
│  │     ├─ Orquestra: repository.save() ─┤                      │  │
│  │     │            (persistência)      │                      │  │
│  │     │                               │                      │  │
│  │     └─ Retorna: Produto válido  ────┘                      │  │
│  │                                                              │  │
│  │  ⚠️ Nota: NÃO contém regras de negócio específicas         │  │
│  │          Apenas orquestra!                                 │  │
│  └──────────────────────────────────────────────────────────────┘  │
└────────────────┬───────────────────────────────┬────────────────────┘
                 │                               │
      (Factory Method)                   (Persistência via Interface)
                 │                               │
┌────────────────▼─────────────┐  ┌──────────────▼─────────────────┐
│   DOMAIN LAYER (Model)      │  │  DATA LAYER (Repository)       │
│                             │  │                                │
│ ┌─────────────────────────┐ │  │ ┌──────────────────────────┐  │
│ │  Produto (Rich Model)   │ │  │ │ ProdutoRepository ◄──┐  │  │
│ │                         │ │  │ │ (interface)           │  │  │
│ │ Campos:                 │ │  │ │                       │  │  │
│ │ - nome: String          │ │  │ │ + save(Produto)       │  │  │
│ │ - preco: Double         │ │  │ │                       │  │  │
│ │ - estoque: Integer      │ │  │ │ ┌──────────────────┐  │  │  │
│ │ - precoFinal: Double    │ │  │ │ │Implementação:    │  │  │  │
│ │ (imutável - final)      │ │  │ │ │ProdutoReposImpl   │  │  │  │
│ │                         │ │  │ │ │                  │  │  │  │
│ │ Factory Method:         │ │  │ │ │+ save(Produto)   │  │  │  │
│ │ + criar(nome, preco,    │ │  │ │ │  └─ JdbcTemplate │  │  │  │
│ │          estoque)       │ │  │ │ │    └─ SQL INSERT │  │  │  │
│ │    ├─ Valida nome       │ │  │ │ │                  │  │  │  │
│ │    ├─ Valida preco      │ │  │ │ │ Responsabilidade:│  │  │  │
│ │    ├─ Valida estoque    │ │  │ │ │ Apenas acesso    │  │  │  │
│ │    ├─ Aplica Premium    │ │  │ │ │ a dados!         │  │  │  │
│ │    ├─ Aplica Atacado    │ │  │ │ │                  │  │  │  │
│ │    └─ Retorna Produto   │ │  │ │ │ ❌ SEM validações│  │  │  │
│ │                         │ │  │ │ │ ❌ SEM cálculos  │  │  │  │
│ │ Exceções:               │ │  │ │ │ ❌ SEM lógica neg│  │  │  │
│ │ + DomainException       │ │  │ │ └──────────────────┘  │  │  │
│ │   (violação de regra)   │ │  │ │                       │  │  │
│ │                         │ │  │ │ Banco de Dados:      │  │  │
│ │ Responsabilidade:       │ │  │ │ ┌──────────────────┐ │  │  │
│ │ Validações + Negócio    │ │  │ │ │ PRODUTO          │ │  │  │
│ └─────────────────────────┘ │  │ │ │ ├─ ID (INT)       │ │  │  │
│                             │  │ │ │ ├─ NOME (VARCHAR) │ │  │  │
│                             │  │ │ │ ├─ PRECO (DOUBLE) │ │  │  │
│                             │  │ │ │ ├─ PRECO_FINAL    │ │  │  │
│                             │  │ │ │ │   (DOUBLE)      │ │  │  │
│                             │  │ │ │ └─ ESTOQUE (INT)  │ │  │  │
│                             │  │ │ └──────────────────┘ │  │  │
└─────────────────────────────┘  └──────────────────────────┘  │
```

---

## 🔄 Fluxo Completo de uma Requisição

```
┌─────────────────────┐
│  Cliente HTTP       │
│  (Browser/API)      │
└──────────┬──────────┘
           │
           │ POST /produtos
           │ {
           │   "nome": "Mouse Premium",
           │   "preco": 150.0,
           │   "estoque": 75
           │ }
           │
           ▼
┌─────────────────────────────────────────┐
│ ProdutoController                       │
│ @PostMapping /produtos                  │
│                                         │
│ Request Body → ProdutoRequestDTO        │
│ {nome: "Mouse Premium",                 │
│  preco: 150.0,                          │
│  estoque: 75}                           │
└────────────┬────────────────────────────┘
             │
             │ call criarProduto()
             │
             ▼
┌─────────────────────────────────────────┐
│ ProdutoService                          │
│                                         │
│ 1. Chama Produto.criar()                │
│    (resultado: Produto validado)        │
│                                         │
│ 2. Chama repository.save()              │
│    (resultado: salvo no BD)             │
│                                         │
│ 3. Retorna Produto                      │
└────────────┬────────────────────────────┘
             │
             │ return Produto
             │
             ▼
┌──────────────────────────────────────────┐
│ Produto.criar() [Factory Method]        │
│                                         │
│ VALIDAÇÕES:                              │
│ ✓ nome != null && !empty                │
│ ✓ preco > 0                             │
│ ✓ estoque >= 0                          │
│                                         │
│ REGRAS DE NEGÓCIO:                       │
│ "Mouse Premium" contém "premium"        │
│ ✓ 150.0 >= 100.0 ✓ Premium OK           │
│                                         │
│ estoque = 75 >= 50                      │
│ ✓ Desconto Atacado: 150 * 0.9 = 135.0  │
│                                         │
│ RESULTADO:                               │
│ Produto {                                │
│   nome: "Mouse Premium",                │
│   preco: 150.0,                         │
│   estoque: 75,                          │
│   precoFinal: 135.0                     │
│ }                                       │
└──────────────┬───────────────────────────┘
               │
               │ return novo Produto()
               │
               ▼
┌──────────────────────────────────────────┐
│ ProdutoRepository.save()                │
│                                         │
│ INSERT INTO produto                     │
│   (nome, preco, preco_final, estoque)   │
│ VALUES                                   │
│   ("Mouse Premium", 150.0, 135.0, 75)   │
│                                         │
│ ✓ Sucesso - Produto salvo no BD         │
└──────────────┬───────────────────────────┘
               │
               │ (volta para Service)
               │
               ▼
┌──────────────────────────────────────────┐
│ ProdutoService (volta)                  │
│ Retorna: Produto                        │
└──────────────┬───────────────────────────┘
               │
               │ (volta para Controller)
               │
               ▼
┌──────────────────────────────────────────┐
│ ProdutoController                       │
│                                         │
│ Cria: ProdutoResponseDTO                │
│ {                                       │
│   "mensagem": "Produto cadastrado...",  │
│   "nome": "Mouse Premium",              │
│   "preco": 150.0,                       │
│   "precoFinal": 135.0,                  │
│   "estoque": 75                         │
│ }                                       │
│                                         │
│ Retorna HTTP 201 Created                │
└──────────────┬───────────────────────────┘
               │
               │ Response Body (JSON)
               │
               ▼
┌──────────────────────────────────────────┐
│ Cliente (Browser/API)                   │
│                                         │
│ HTTP 201 Created                        │
│ {                                       │
│   "mensagem": "Produto cadastrado...",  │
│   "nome": "Mouse Premium",              │
│   "preco": 150.0,                       │
│   "precoFinal": 135.0,                  │
│   "estoque": 75                         │
│ }                                       │
└──────────────────────────────────────────┘
```

---

## ⚙️ Dependências Entre Componentes

```
    ┌──────────────────────┐
    │ ProdutoController    │
    │                      │
    │ @Autowired           │
    │ ProdutoService       │
    └─────────────┬────────┘
                  │
                  │ (via constructor injection)
                  │
                  ▼
    ┌──────────────────────┐
    │ ProdutoService       │
    │                      │
    │ @Autowired           │
    │ ProdutoRepository    │◄─────────────┐
    └─────────────┬────────┘              │
                  │                       │
                  │ (usa)                 │
                  │                       │ (implements)
                  ▼                       │
    ┌──────────────────────┐              │
    │ Produto              │              │
    │ (Rich Model)         │   ┌──────────┴─────────┐
    │                      │   │                    │
    │ + criar()            │   ▼ (interface)       ▼
    │ - isPremium()        │   ProdutoRepository  (impl)
    │ - aplicarDesconto()  │   │                    │
    └──────────────────────┘   │   ┌────────────────┘
                                │   │
                                │   │
                                ▼   ▼
                           ProdutoRepositoryImpl
                           
                           + save(Produto)
                               └─ JdbcTemplate
                                  └─ SQL INSERT
```

**Nenhuma dependência cíclica!** ✅

---

## 🎯 Matriz de Responsabilidades

| Classe | View | Business | Domain | Data |
|--------|------|----------|--------|------|
| **ProdutoController** | ✅ | | | |
| **ProdutoRequestDTO** | ✅ (entrada) | | | |
| **ProdutoResponseDTO** | ✅ (saída) | | | |
| **ProdutoService** | | ✅ | | |
| **Produto** | | | ✅ | |
| **DomainException** | | | ✅ | |
| **ProdutoRepository** | | | | ✅ |
| **ProdutoRepositoryImpl** | | | | ✅ |

---

## 🔐 Segurança & Validação

### Camadas de Validação

```
HTTP Request
    │
    ├─ [View Layer: ProdutoRequestDTO]
    │  └─ Estrutura tipada (String, Double, Integer)
    │
    ├─ [Business Layer: ProdutoService]
    │  └─ Valida fluxo de negócio
    │
    └─ [Domain Layer: Produto.criar()]
       ├─ Validação de dados (não nulo, formato)
       ├─ Validação de regras (Premium >= 100)
       ├─ Lógica de cálculo (Desconto Atacado)
       └─ Retorna objeto garantidamente válido
              │
              ▼
       ┌──────────────────────┐
       │ [Data Layer: Save]   │
       │ INSERT no BD         │
       │ SEM validações       │
       │ (já validado antes)  │
       └──────────────────────┘
```

---

## 📈 Benefícios da Arquitetura

| Aspecto | Benefício |
|---------|-----------|
| **Testabilidade** | Cada camada pode ser testada isoladamente |
| **Manutenibilidade** | Mudanças isoladas por camada |
| **Reutilização** | Service pode ser usado em CLI, Job, etc |
| **Escalabilidade** | Adicionar features não quebra camadas anteriores |
| **Flexibilidade** | Trocar implementação (JPA, MongoDB, etc) |
| **Segurança** | Validações em múltiplos pontos |
| **Desempenho** | Cache pode ser adicionado no Service |

---

**Status**: ✅ Arquitetura Refatorada Completamente
**Compilação**: ✅ BUILD SUCCESS
**Próximo Passo**: Fork + Branch + PR no GitHub
