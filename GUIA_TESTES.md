# 🧪 Guia de Testes - Exemplos de Requisições

## ✅ Como Testar a Aplicação

Use uma das ferramentas abaixo:
- **Postman**: https://www.postman.com/
- **Thunder Client**: VSCode Extension
- **cURL**: Linha de comando
- **Insomnia**: https://insomnia.rest/

---

## 📍 Base URL
```
http://localhost:8080/produtos
```

---

## ✅ Cenário 1: Sucesso - Produto Normal

### Request
```http
POST /produtos HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "nome": "Mouse",
  "preco": 50.0,
  "estoque": 30
}
```

### Response (201 Created)
```json
{
  "mensagem": "Produto cadastrado com sucesso!",
  "nome": "Mouse",
  "preco": 50.0,
  "precoFinal": 50.0,
  "estoque": 30
}
```

**Por quê precoFinal = preco?**
- Estoque = 30 (< 50)
- Sem desconto de atacado

---

## ✅ Cenário 2: Sucesso - Produto com Desconto Atacado

### Request
```http
POST /produtos HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "nome": "Teclado",
  "preco": 100.0,
  "estoque": 50
}
```

### Response (201 Created)
```json
{
  "mensagem": "Produto cadastrado com sucesso!",
  "nome": "Teclado",
  "preco": 100.0,
  "precoFinal": 90.0,
  "estoque": 50
}
```

**Por quê precoFinal = 90.0?**
- Estoque = 50 (>= 50) ✓ Desconto Atacado
- Desconto = 100 * 10% = 10
- precoFinal = 100 - 10 = 90 ✓

---

## ✅ Cenário 3: Sucesso - Produto Premium com Preço Válido

### Request
```http
POST /produtos HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "nome": "Notebook Premium",
  "preco": 2500.0,
  "estoque": 100
}
```

### Response (201 Created)
```json
{
  "mensagem": "Produto cadastrado com sucesso!",
  "nome": "Notebook Premium",
  "preco": 2500.0,
  "precoFinal": 2250.0,
  "estoque": 100
}
```

**Validações atendidas:**
- Nome contém "premium" ✓
- Preço = 2500.0 >= 100.0 ✓ (Premium válido)
- Estoque = 100 >= 50 ✓ (Desconto Atacado)
- precoFinal = 2500 - (2500 * 0.1) = 2250 ✓

---

## ❌ Cenário 4: Erro - Produto Premium com Preço Insuficiente

### Request
```http
POST /produtos HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "nome": "Fone Premium",
  "preco": 50.0,
  "estoque": 10
}
```

### Response (400 Bad Request)
```json
{
  "mensagem": "Erro de validação: Produtos Premium não podem custar menos de R$ 100,00."
}
```

**O que aconteceu:**
1. Nome contém "premium" → isPremium() retorna true
2. Preço = 50.0 < 100.0 → Violação de regra!
3. Produto.criar() lança DomainException
4. Controller pega exceção
5. Retorna HTTP 400

---

## ❌ Cenário 5: Erro - Estoque Negativo

### Request
```http
POST /produtos HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "nome": "Mouse",
  "preco": 25.0,
  "estoque": -5
}
```

### Response (400 Bad Request)
```json
{
  "mensagem": "Erro de validação: Estoque do produto não pode ser negativo"
}
```

**O que aconteceu:**
1. Validação de estoque
2. estoque = -5 < 0 → Inválido!
3. DomainException lançada
4. HTTP 400 retornado

---

## ❌ Cenário 6: Erro - Preço Inválido

### Request
```http
POST /produtos HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "nome": "Keyboard",
  "preco": 0.0,
  "estoque": 50
}
```

### Response (400 Bad Request)
```json
{
  "mensagem": "Erro de validação: Preço do produto deve ser maior que zero"
}
```

---

## ❌ Cenário 7: Erro - Nome Vazio

### Request
```http
POST /produtos HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "nome": "",
  "preco": 50.0,
  "estoque": 10
}
```

### Response (400 Bad Request)
```json
{
  "mensagem": "Erro de validação: Nome do produto é obrigatório"
}
```

---

## ❌ Cenário 8: Erro - JSON Inválido

### Request
```http
POST /produtos HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "nome": "Mouse"
  "preco": 50.0,
  "estoque": 10
}
```

### Response (400 Bad Request)
Erro de sintaxe JSON (Spring valida automaticamente)

---

## 📝 Usando cURL

### Teste de Sucesso
```bash
curl -X POST http://localhost:8080/produtos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Mouse",
    "preco": 50.0,
    "estoque": 30
  }'
```

### Teste de Erro - Premium Inválido
```bash
curl -X POST http://localhost:8080/produtos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Monitor Premium",
    "preco": 80.0,
    "estoque": 20
  }'
```

---

## 📊 Tabela de Casos de Teste

| ID | Cenário | Nome | Preço | Estoque | Resultado | Status HTTP |
|----|---------|------|-------|---------|-----------|------------|
| 1 | Normal | Mouse | 50 | 30 | ✅ Sucesso | 201 |
| 2 | Atacado | Teclado | 100 | 50 | ✅ Sucesso | 201 |
| 3 | Premium OK | Laptop Premium | 1500 | 75 | ✅ Sucesso | 201 |
| 4 | Premium Inválido | Fone Premium | 50 | 10 | ❌ Erro | 400 |
| 5 | Estoque Negativo | Mouse | 25 | -5 | ❌ Erro | 400 |
| 6 | Preço Zero | Keyboard | 0 | 50 | ❌ Erro | 400 |
| 7 | Nome Vazio | "" | 50 | 10 | ❌ Erro | 400 |
| 8 | Combinado OK | MacBook Premium | 10000 | 100 | ✅ Sucesso | 201 |

---

## 🔍 Verificação no Banco de Dados

Após executar os testes com sucesso, verifique o banco:

```sql
SELECT * FROM produto;

-- Resultado esperado (exemplo com 3 inserts bem-sucedidos):
-- id | nome | preco | preco_final | estoque
-- 1  | Mouse | 50.0 | 50.0 | 30
-- 2  | Teclado | 100.0 | 90.0 | 50
-- 3  | Notebook Premium | 2500.0 | 2250.0 | 100
```

---

## 🚀 Como Executar

### 1. Start da Aplicação
```bash
cd c:\Users\ggleo\OneDrive\Documentos\GitHub\t03-arquitetura-de-software-S1-2026

# Build
./mvnw clean install

# Run
./mvnw spring-boot:run
```

Saída esperada:
```
2026-03-18 19:17:10.123 INFO ... ArquiteturaSoftwareApplication : Started application in X.XXX seconds
Tomcat started on port(s): 8080
```

### 2. Abra uma nova aba do terminal e execute um teste
```bash
curl -X POST http://localhost:8080/produtos \
  -H "Content-Type: application/json" \
  -d '{"nome":"Mouse","preco":50.0,"estoque":30}'
```

### 3. Resultado
```json
{
  "mensagem": "Produto cadastrado com sucesso!",
  "nome": "Mouse",
  "preco": 50.0,
  "precoFinal": 50.0,
  "estoque": 30
}
```

✅ **Tudo funcionando!**

---

## 🔗 Postman Collection

Se usar Postman, importe esta collection:

```json
{
  "info": {
    "name": "Arquitetura Software - Produtos",
    "schema": "https://schema.getpostman.com/json/collection/v2.0.0/collection.json"
  },
  "item": [
    {
      "name": "Produto Normal",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"nome\":\"Mouse\",\"preco\":50.0,\"estoque\":30}"
        },
        "url": {
          "raw": "http://localhost:8080/produtos",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["produtos"]
        }
      }
    },
    {
      "name": "Produto com Desconto",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"nome\":\"Teclado\",\"preco\":100.0,\"estoque\":50}"
        },
        "url": {
          "raw": "http://localhost:8080/produtos",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["produtos"]
        }
      }
    },
    {
      "name": "Premium Inválido",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"nome\":\"Fone Premium\",\"preco\":50.0,\"estoque\":10}"
        },
        "url": {
          "raw": "http://localhost:8080/produtos",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["produtos"]
        }
      }
    }
  ]
}
```

---

**Teste todos os cenários e valide o comportamento esperado!** 🎯
