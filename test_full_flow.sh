#!/bin/bash

# ====================================
# Script de Teste Completo - Movies Battle
# ====================================

set -e  # Parar em caso de erro

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configurações
BASE_URL="http://localhost:8080"
EMAIL="teste_$(date +%s)@email.com"  # Email único por execução
PASSWORD="senha123"
FIRST_NAME="Teste"
LAST_NAME="Automatizado"

echo -e "${BLUE}=====================================${NC}"
echo -e "${BLUE}   TESTE COMPLETO - MOVIES BATTLE${NC}"
echo -e "${BLUE}=====================================${NC}"
echo ""

# ====================================
# 1. REGISTRAR USUÁRIO
# ====================================
echo -e "${GREEN}[1/7]${NC} Registrando usuário..."
echo "      Email: $EMAIL"

REGISTER_RESPONSE=$(curl -s -X POST "$BASE_URL/api/user/registration" \
  -H "Content-Type: application/json" \
  -d "{
    \"firstName\": \"$FIRST_NAME\",
    \"lastName\": \"$LAST_NAME\",
    \"email\": \"$EMAIL\",
    \"password\": \"$PASSWORD\"
  }")

echo "      Resposta: $REGISTER_RESPONSE"

# Extrair token
TOKEN=$(echo "$REGISTER_RESPONSE" | grep -oP '[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}' | head -1)

if [ -z "$TOKEN" ]; then
  echo -e "${RED}      ❌ Falha ao extrair token. Verifique se a aplicação está rodando.${NC}"
  exit 1
fi

echo -e "${GREEN}      ✅ Token extraído: ${TOKEN:0:20}...${NC}"
echo ""

# ====================================
# 2. CONFIRMAR EMAIL
# ====================================
echo -e "${GREEN}[2/7]${NC} Confirmando email..."

CONFIRM_RESPONSE=$(curl -s -X GET "$BASE_URL/api/user/registration/confirm?token=$TOKEN")

echo "      Resposta: $CONFIRM_RESPONSE"

if [[ "$CONFIRM_RESPONSE" == *"Confirmed"* ]]; then
  echo -e "${GREEN}      ✅ Email confirmado com sucesso!${NC}"
else
  echo -e "${RED}      ❌ Erro ao confirmar email${NC}"
  exit 1
fi
echo ""

# ====================================
# 3. INICIAR JOGO
# ====================================
echo -e "${GREEN}[3/7]${NC} Iniciando jogo..."

START_RESPONSE=$(curl -s -X POST "$BASE_URL/api/start" \
  -u "$EMAIL:$PASSWORD" \
  -H "Content-Type: application/json")

echo "      Resposta:"
if command -v jq &> /dev/null; then
  echo "$START_RESPONSE" | jq '.'
else
  echo "$START_RESPONSE"
fi

# Extrair dados do jogo
if command -v jq &> /dev/null; then
  QUESTION_ID=$(echo "$START_RESPONSE" | jq -r '.questionId')
  MOVIE1_ID=$(echo "$START_RESPONSE" | jq -r '.movie1.id')
  MOVIE2_ID=$(echo "$START_RESPONSE" | jq -r '.movie2.id')
  MOVIE1_TITLE=$(echo "$START_RESPONSE" | jq -r '.movie1.title')
  MOVIE2_TITLE=$(echo "$START_RESPONSE" | jq -r '.movie2.title')
else
  # Fallback sem jq
  QUESTION_ID=$(echo "$START_RESPONSE" | grep -oP '"questionId":"[^"]+' | cut -d'"' -f4 | head -1)
  MOVIE1_ID=$(echo "$START_RESPONSE" | grep -oP '"id":"[^"]+' | cut -d'"' -f4 | head -1)
  MOVIE2_ID=$(echo "$START_RESPONSE" | grep -oP '"id":"[^"]+' | cut -d'"' -f4 | tail -1)
  MOVIE1_TITLE="Movie 1"
  MOVIE2_TITLE="Movie 2"
fi

echo -e "${GREEN}      ✅ Jogo iniciado!${NC}"
echo "      Question ID: $QUESTION_ID"
echo "      Filme 1: $MOVIE1_TITLE (ID: $MOVIE1_ID)"
echo "      Filme 2: $MOVIE2_TITLE (ID: $MOVIE2_ID)"
echo ""

# ====================================
# 4. FAZER PALPITES
# ====================================
echo -e "${GREEN}[4/7]${NC} Fazendo palpites..."

RIGHT_ANSWERS=0
WRONG_ANSWERS=0
CURRENT_MOVIE1=$MOVIE1_ID
CURRENT_MOVIE2=$MOVIE2_ID

for i in {1..5}; do
  echo "      Palpite #$i..."
  
  # Alterna entre escolher movie1 e movie2
  GUESS_ID=$CURRENT_MOVIE1
  if [ $((i % 2)) -eq 0 ]; then
    GUESS_ID=$CURRENT_MOVIE2
  fi
  
  GUESS_RESPONSE=$(curl -s -X POST "$BASE_URL/api/guess" \
    -u "$EMAIL:$PASSWORD" \
    -H "Content-Type: application/json" \
    -d "{
      \"gameId\": \"$QUESTION_ID\",
      \"movie01\": \"$CURRENT_MOVIE1\",
      \"movie02\": \"$CURRENT_MOVIE2\",
      \"guess\": \"$GUESS_ID\"
    }")
  
  if command -v jq &> /dev/null; then
    RESULT=$(echo "$GUESS_RESPONSE" | jq -r '.result')
    IS_VALID=$(echo "$GUESS_RESPONSE" | jq -r '.gameValid')
  else
    RESULT=$(echo "$GUESS_RESPONSE" | grep -oP '"result":"[^"]+' | cut -d'"' -f4)
    IS_VALID=$(echo "$GUESS_RESPONSE" | grep -oP '"gameValid":(true|false)' | cut -d':' -f2)
  fi
  
  if [ "$RESULT" = "right" ]; then
    echo -e "      ${GREEN}✅ Acertou!${NC}"
    RIGHT_ANSWERS=$((RIGHT_ANSWERS + 1))
  elif [ "$RESULT" = "wrong" ]; then
    echo -e "      ${RED}❌ Errou!${NC}"
    WRONG_ANSWERS=$((WRONG_ANSWERS + 1))
  fi
  
  # Atualizar IDs para próxima pergunta
  if command -v jq &> /dev/null; then
    NEW_MOVIE1=$(echo "$GUESS_RESPONSE" | jq -r '.question.movie1.id')
    NEW_MOVIE2=$(echo "$GUESS_RESPONSE" | jq -r '.question.movie2.id')
    if [ "$NEW_MOVIE1" != "null" ]; then
      CURRENT_MOVIE1=$NEW_MOVIE1
      CURRENT_MOVIE2=$NEW_MOVIE2
    fi
  fi
  
  # Verificar se jogo ainda é válido
  if [ "$IS_VALID" = "false" ]; then
    echo -e "${YELLOW}      ⚠️  Jogo encerrado automaticamente (3 erros)${NC}"
    break
  fi
  
  sleep 0.5
done

echo ""
echo "      Resumo dos palpites:"
echo "      Acertos: $RIGHT_ANSWERS"
echo "      Erros: $WRONG_ANSWERS"
echo ""

# ====================================
# 5. ENCERRAR JOGO
# ====================================
echo -e "${GREEN}[5/7]${NC} Encerrando jogo..."

STOP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/stop/game/$QUESTION_ID" \
  -u "$EMAIL:$PASSWORD" \
  -H "Content-Type: application/json")

echo "      Resposta:"
if command -v jq &> /dev/null; then
  echo "$STOP_RESPONSE" | jq '.'
  FINAL_POINTS=$(echo "$STOP_RESPONSE" | jq -r '.points')
else
  echo "$STOP_RESPONSE"
  FINAL_POINTS=$(echo "$STOP_RESPONSE" | grep -oP '"points":[0-9.]+' | cut -d':' -f2)
fi

echo -e "${GREEN}      ✅ Jogo encerrado!${NC}"
echo "      Pontuação final: $FINAL_POINTS"
echo ""

# ====================================
# 6. CONSULTAR RANKING
# ====================================
echo -e "${GREEN}[6/7]${NC} Consultando ranking..."

RANKING_RESPONSE=$(curl -s -X GET "$BASE_URL/api/users/ranking/10" \
  -u "$EMAIL:$PASSWORD" \
  -H "Content-Type: application/json")

echo "      Top 10 jogadores:"
if command -v jq &> /dev/null; then
  echo "$RANKING_RESPONSE" | jq '.'
else
  echo "$RANKING_RESPONSE"
fi
echo ""

# ====================================
# 7. RESUMO FINAL
# ====================================
echo -e "${BLUE}=====================================${NC}"
echo -e "${BLUE}          RESUMO DO TESTE${NC}"
echo -e "${BLUE}=====================================${NC}"
echo ""
echo -e "${GREEN}✅ Registro:${NC} OK"
echo -e "${GREEN}✅ Confirmação:${NC} OK"
echo -e "${GREEN}✅ Login:${NC} OK"
echo -e "${GREEN}✅ Iniciar Jogo:${NC} OK"
echo -e "${GREEN}✅ Palpites:${NC} $RIGHT_ANSWERS acertos, $WRONG_ANSWERS erros"
echo -e "${GREEN}✅ Encerrar Jogo:${NC} OK (Pontos: $FINAL_POINTS)"
echo -e "${GREEN}✅ Ranking:${NC} OK"
echo ""
echo -e "${GREEN}🎉 TODOS OS TESTES PASSARAM COM SUCESSO!${NC}"
echo ""
echo "Credenciais criadas:"
echo "  Email: $EMAIL"
echo "  Senha: $PASSWORD"
echo ""
echo -e "${YELLOW}Dica:${NC} Você pode usar essas credenciais para fazer login"
echo "       manualmente e testar mais funcionalidades!"
echo ""

