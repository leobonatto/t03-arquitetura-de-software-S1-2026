# 👥 Pair Programming Handover - Guia para Rotação

## 📋 Resumo Executivo para o Próximo Colega

Quando você receber a responsabilidade de "Driver" (quem digita), leia este documento para entender o contexto do desenvolvimento.

---

## 🎯 O Problema Original

O código estava **quebrado arquiteturalmente**:

### ❌ ANTES - Código Monolítico
```java
@RestController
public class ProdutoController {
    @Autowired
    private JdbcTemplate jdbcTemplate;  // Acoplamento com banco!
    
    @PostMapping
    public ResponseEntity<Object> cadastrar(@RequestBody Map<String, Object> payload) {
        // Validações de negócio aqui (❌ lugar errado)
        if (nome.contains("premium") && preco < 100) {
            // erro
        }
        
        // Cálculos aqui (❌ lugar errado)
        if (estoque >= 50) {
            precoFinal = preco - (preco * 0.10);
        }
        
        // SQL aqui (❌ lugar errado)
        String sql = "INSERT INTO produto ...";
        jdbcTemplate.update(sql, ...);
        
        // Retorna Map genérico (❌ sem tipagem)
        return ResponseEntity.ok(new HashMap<>());
    }
}
```

**Problemas**:
- 🚨 Tudo em um lugar (violação de SRP)
- 🚨 Controller acoplado ao banco de dados
- 🚨 Map<String, Object> sem validação
- 🚨 Difícil de testar
- 🚨 Regras de negócio espalhadas

---

## ✅ A Solução - Arquitetura em Camadas

### 1️⃣ **Camada View (ProdutoController)**
```
Responsabilidade: Receber HTTP → Executar → Retornar HTTP

@RestController
→ Recebe ProdutoRequestDTO (tipado)
→ Chama ProdutoService
→ Retorna ProdutoResponseDTO (tipado)
→ Trata exceções e mapeia para HTTP Status
```

**Arquivo**: `ProdutoController.java`

### 2️⃣ **Camada DTO (Validação de Entrada/Saída)**
```
Responsabilidade: Transportar dados entre HTTP e aplicação

ProdutoRequestDTO:
- String nome
- Double preco
- Integer estoque

ProdutoResponseDTO:
- String mensagem
- String nome
- Double preco
- Double precoFinal
- Integer estoque
```

**Arquivos**: 
- `ProdutoRequestDTO.java` (entrada)
- `ProdutoResponseDTO.java` (saída)

### 3️⃣ **Camada Service (Orquestração)**
```
Responsabilidade: Coordenar fluxo de negócio

ProdutoService.criarProduto():
1. Chama Produto.criar() (validações)
2. Chama ProdutoRepository.save() (persistência)
3. Retorna Produto validado
```

**Arquivo**: `ProdutoService.java`

### 4️⃣ **Camada Domain (Modelo Rico)**
```
Responsabilidade: Encapsular lógica de negócio

Produto.criar():
✅ Valida nome (não nulo)
✅ Valida preço (> 0)
✅ Valida estoque (>= 0)
✅ Aplica regra Premium (nome com "premium" → preço >= 100)
✅ Aplica desconto Atacado (estoque >= 50 → 10% off)
✅ Retorna objeto imutável e válido

DomainException:
- Lançada quando regra de negócio é violada
```

**Arquivo**: `Produto.java`, `DomainException.java`

### 5️⃣ **Camada Data (Persistência)**
```
Responsabilidade: Acessar banco de dados - APENAS ISSO

ProdutoRepository (interface):
- Define contrato: save(Produto produto)

ProdutoRepositoryImpl (implementação):
- Implementa: save() com JdbcTemplate
- NÃO contém lógica de negócio
- NÃO contém validações
- NÃO contém cálculos
```

**Arquivos**: 
- `ProdutoRepository.java` (interface)
- `ProdutoRepositoryImpl.java` (implementação)

---

## 🔄 Fluxo Passo-a-Passo

### Quando chega uma requisição: `POST /produtos`

```
1. HTTP Request chega
   {
     "nome": "Notebook Premium",
     "preco": 150.0,
     "estoque": 60
   }

2. Controller.cadastrarProduto(ProdutoRequestDTO request)
   ├─ Sabe que request é tipado (String, Double, Integer)
   ├─ Chama: produtoService.criarProduto(
   │           request.getNome(),
   │           request.getPreco(),
   │           request.getEstoque()
   │         )
   │
   └─ Recebe: Produto validado
      {
        nome: "Notebook Premium"
        preco: 150.0
        estoque: 60
        precoFinal: 135.0  (10% off por atacado)
      }

3. Service.criarProduto()
   ├─ Chama: Produto.criar(nome, preco, estoque)
   │  
   │  Este método faz:
   │  ✓ Valida nome
   │  ✓ Valida preco
   │  ✓ Valida estoque
   │  ✓ Valida regra Premium
   │  ✓ Calcula Desconto Atacado
   │  ✓ Retorna Produto(imutável)
   │
   ├─ Chama: repository.save(produto)
   │  
   │  Este método faz:
   │  ✓ INSERT INTO produto (nome, preco, preco_final, estoque)
   │
   └─ Retorna: Produto

4. Controller.cadastrarProduto()
   ├─ Cria: ProdutoResponseDTO a partir de Produto
   │  {
   │    "mensagem": "Produto cadastrado com sucesso!",
   │    "nome": "Notebook Premium",
   │    "preco": 150.0,
   │    "precoFinal": 135.0,
   │    "estoque": 60
   │  }
   │
   └─ Retorna: ResponseEntity.status(201).body(responseDTO)

5. HTTP Response (201 Created)
   {
     "mensagem": "Produto cadastrado com sucesso!",
     "nome": "Notebook Premium",
     "preco": 150.0,
     "precoFinal": 135.0,
     "estoque": 60
   }
```

---

## 🚨 Cenários de Erro

### Cenário 1: Produto Premium com Preço Insuficiente
```
POST /produtos
{
  "nome": "Fone Premium",
  "preco": 50.0,        ❌ Viola regra!
  "estoque": 10
}

Fluxo:
1. Controller chama Service
2. Service chama Produto.criar()
3. Produto.criar() valida:
   - nome: ✓ "Fone Premium" não é nulo
   - isPremium(): ✓ contém "premium"
   - preco: ❌ 50.0 < 100.0
   
   throw new DomainException("Produtos Premium não...")

4. Controller pega DomainException
   return ResponseEntity.status(400).body(erro)

5. HTTP Response (400 Bad Request)
   {
     "mensagem": "Erro de validação: Produtos Premium..."
   }
```

### Cenário 2: Estoque Negativo
```
POST /produtos
{
  "nome": "Mouse",
  "preco": 25.0,
  "estoque": -5         ❌ Viola validação!
}

Fluxo:
1. Controller → Service → Produto.criar()
2. Valida estoque:
   if (estoque == null || estoque < 0)
       throw new DomainException("Estoque do produto não...")
3. Controller pega erro
4. HTTP 400

Response: {"mensagem": "Erro de validação: Estoque..."}
```

---

## 💡 Princípios Implementados

### 🔹 SRP - Single Responsibility Principle
```
Cada classe tem UMA responsabilidade:
- Controller: HTTP
- DTO: Transporte e validação de estrutura
- Service: Orquestração
- Model: Lógica de negócio
- Repository: Persistência
```

### 🔹 DIP - Dependency Inversion
```
Service depende de:
  └─ ProdutoRepository (interface)
      └─ implementada por ProdutoRepositoryImpl

Benefício: Trocar implementação sem impactar Service!

Exemplo futuro:
- Hoje: JdbcTemplate
- Amanhã: JPA
- Depois: MongoDB
Apenas troca a implementação, Service não muda!
```

### 🔹 Rich Domain Model
```
Produto não é só um "contenedor de dados"
Produto é um objeto com:
- Validações (isPremium)
- Comportamento (aplicarDesconto)
- Invariantes garantidos
- Factory method (criar)
```

---

## 📝 O que o Próximo Developer Precisa Saber

### ❓ Como adicionar uma nova regra de negócio?

**Exemplo: Adicionar regra de "Produto Nacional" com 5% de desconto extra**

1. **Ir para Produto.java**
   ```java
   private static boolean isNacional(String nome) {
       return nome.toLowerCase().contains("nacional");
   }
   
   private static double aplicarDescontoNacional(double preco, boolean nacional) {
       if (nacional) {
           return preco - (preco * 0.05);
       }
       return preco;
   }
   ```

2. **Atualizar criar()**
   ```java
   public static Produto criar(String nome, Double preco, Integer estoque) {
       // ... validações anteriores ...
       
       double precoComDesconto = aplicarDescontoAtacado(preco, estoque);
       
       boolean nacional = isNacional(nome);
       if (nacional) {
           precoComDesconto = aplicarDescontoNacional(precoComDesconto, true);
       }
       
       return new Produto(nome, preco, estoque, precoComDesconto);
   }
   ```

3. **Pronto!** Service e Controller continuam iguais! 

### ❓ Como trocar de JdbcTemplate para JPA?

1. **Não toca em nada de Controller ou Service**
2. **Apenas cria novo ProdutoRepositoryImpl com JPA**
3. **Tira o JdbcTemplate do antigo**
4. **Spring troca automaticamente a implementação injetada**

---

## 🎯 Checklist Para o Desenvolvedor Atual

- ✅ Entendeu a divisão em 5 camadas?
- ✅ Sabe onde colocar validações (Model)?
- ✅ Sabe onde colocar orquestração (Service)?
- ✅ Sabe que Controller é "fino"?
- ✅ Sabe que Repository só acessa dados?
- ✅ Consegue compilar e rodar mvn clean compile?
- ✅ Entendeu como testar manualmente via HTTP?

---

## 🔗 Arquivo de Referência

Veja também: `ARQUITETURA_REFATORADA.md`

---

**Dúvidas Comuns**:
- "Por que dois arquivos de DTO?" → Um é entrada, outro é saída (separação)
- "Por que Produto não tem ID?" → Ainda não foi implementado persistência com ID
- "Por que usar interface Repository?" → Flexibilidade de implementação futura
- "Por que DomainException?" → Diferencia erros de negócio de erros técnicos

---

**Bom desenvolvimento! 🚀**
