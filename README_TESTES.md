# 🧪 Como Executar os Testes

Este diretório contém scripts para testar a aplicação Movies Battle de ponta a ponta.

## 📁 Arquivos Disponíveis

1. **`GUIA_TESTES_CURL.md`** - Documentação completa com todos os comandos cURL
2. **`test_full_flow.sh`** - Script Bash automatizado
3. **`test_api.py`** - Script Python automatizado

---

## 🚀 Início Rápido

### Passo 1: Iniciar a Aplicação

```bash
# Certifique-se que a aplicação está rodando
./mvnw spring-boot:run

# Ou se já compilou
java -jar target/moviesbattle-*.jar
```

### Passo 2: Escolha um método de teste

---

## 🔧 Método 1: Script Bash (Recomendado)

**Vantagens:** Rápido, não precisa instalar nada além do cURL.

```bash
# Executar o script
./test_full_flow.sh
```

**Saída esperada:**

```
=====================================
   TESTE COMPLETO - MOVIES BATTLE
=====================================

[1/7] Registrando usuário...
      ✅ Token extraído...

[2/7] Confirmando email...
      ✅ Email confirmado com sucesso!

[3/7] Iniciando jogo...
      ✅ Jogo iniciado!

[4/7] Fazendo palpites...
      ✅ Acertou!
      ❌ Errou!
      ...

[5/7] Encerrando jogo...
      ✅ Jogo encerrado!

[6/7] Consultando ranking...
      ✅ Ranking consultado!

🎉 TODOS OS TESTES PASSARAM COM SUCESSO!
```

---

## 🐍 Método 2: Script Python

**Vantagens:** Output mais bonito e colorido, melhor para debugging.

### Instalar Dependências

```bash
# Obrigatório
pip install requests

# Opcional (para output colorido)
pip install colorama
```

### Executar

```bash
python3 test_api.py
```

**Saída esperada:**

```
╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║          TESTE AUTOMATIZADO - MOVIES BATTLE              ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝

============================================================
  1/7 - REGISTRAR USUÁRIO
============================================================

ℹ️  Email: teste_1234567890@email.com
✅ Token extraído...

...

🎉 TODOS OS TESTES PASSARAM COM SUCESSO!
```

---

## 📖 Método 3: Comandos cURL Manuais

**Vantagens:** Controle total, ideal para testar cenários específicos.

Consulte o arquivo **`GUIA_TESTES_CURL.md`** para:
- Todos os comandos cURL detalhados
- Exemplos de cada endpoint
- Cenários de erro
- Troubleshooting

---

## 🎯 O Que os Scripts Testam

Fluxo completo testado pelos scripts:

1. ✅ **Registrar usuário** - Criar nova conta
2. ✅ **Confirmar email** - Ativar conta com token
3. ✅ **Autenticar** - Login com Basic Auth
4. ✅ **Iniciar jogo** - Receber primeira pergunta
5. ✅ **Fazer palpites** - 5 palpites (acertos e erros)
6. ✅ **Encerrar jogo** - Finalizar e ver pontuação
7. ✅ **Consultar ranking** - Ver top 10 jogadores

---

## 🔍 Verificar se Funcionou

### Após executar os scripts, você deve ter:

1. **Novo usuário criado** no banco de dados
2. **Jogo completo** registrado com pontuação
3. **Ranking atualizado** com as estatísticas
4. **Credenciais funcionais** para testes manuais

### Testar manualmente com as credenciais:

Os scripts exibem no final:

```
Credenciais criadas:
  Email: teste_1234567890@email.com
  Senha: senha123
```

Use essas credenciais para:

```bash
# Iniciar outro jogo
curl -X POST http://localhost:8080/api/start \
  -u "teste_1234567890@email.com:senha123"
```

---

## 🐛 Troubleshooting

### Erro: "Connection refused"

**Problema:** Aplicação não está rodando.

**Solução:**
```bash
# Iniciar a aplicação
./mvnw spring-boot:run
```

---

### Erro: "Token not found"

**Problema:** Formato da resposta mudou.

**Solução:** Verifique os logs da aplicação e ajuste a extração do token no script.

---

### Erro: "401 Unauthorized"

**Problema:** Credenciais inválidas ou usuário não confirmado.

**Solução:**
1. Verifique se o email foi confirmado
2. Tente com outro usuário
3. Execute o script novamente

---

### Script Python: "ModuleNotFoundError: No module named 'requests'"

**Problema:** Biblioteca não instalada.

**Solução:**
```bash
pip install requests colorama
```

---

### jq: command not found (apenas Bash script)

**Problema:** jq não está instalado (opcional).

**Solução:** O script funciona sem jq, mas o output fica menos formatado.

Para instalar:
```bash
# MacOS
brew install jq

# Linux
apt-get install jq
```

---

## 📊 Comparação dos Métodos

| Característica | Bash Script | Python Script | cURL Manual |
|----------------|-------------|---------------|-------------|
| **Facilidade** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ |
| **Setup** | Nenhum | pip install | Nenhum |
| **Output** | Bom | Excelente | Básico |
| **Flexibilidade** | Média | Alta | Muito Alta |
| **Debug** | Médio | Fácil | Manual |
| **Velocidade** | Rápido | Rápido | Manual |

---

## 🎓 Próximos Passos

Após validar que tudo funciona:

1. **Explorar a API** manualmente com as credenciais criadas
2. **Testar cenários de erro** (veja `GUIA_TESTES_CURL.md`)
3. **Criar testes de integração** no código Java
4. **Configurar CI/CD** para rodar os testes automaticamente

---

## 📝 Personalizar os Testes

### Bash Script

Edite as variáveis no início do arquivo:

```bash
BASE_URL="http://localhost:8080"
EMAIL="seu_email@email.com"  # Remova o timestamp para usar email fixo
PASSWORD="sua_senha"
```

### Python Script

Modifique a classe `MoviesBattleTest`:

```python
def __init__(self, base_url="http://localhost:8080"):
    self.base_url = base_url
    self.email = "seu_email@email.com"  # Email fixo
    self.password = "sua_senha"
```

---

## 🤝 Contribuindo

Encontrou um bug ou quer melhorar os scripts?

1. Edite o arquivo relevante
2. Teste suas mudanças
3. Documente no `GUIA_TESTES_CURL.md`

---

## ✅ Checklist Final

Antes de considerar os testes completos:

- [ ] Script Bash executa sem erros
- [ ] Script Python executa sem erros
- [ ] Todos os 7 passos passam com sucesso
- [ ] Credenciais geradas funcionam manualmente
- [ ] Ranking é atualizado corretamente
- [ ] Testei cenários de erro (opcional)

---

## 📞 Suporte

- **Documentação completa:** `GUIA_TESTES_CURL.md`
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **H2 Console:** http://localhost:8080/h2-console

---

## 🎬 Exemplo de Execução Completa

```bash
# Terminal 1: Iniciar aplicação
./mvnw spring-boot:run

# Terminal 2: Executar testes
./test_full_flow.sh

# Resultado: 
# ✅ Todos os testes passam
# 📧 Credenciais geradas para uso manual
# 🎮 Pronto para jogar!
```

---

**Boa sorte nos testes! 🚀**

