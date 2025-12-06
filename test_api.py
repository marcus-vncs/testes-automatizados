#!/usr/bin/env python3
"""
Script de teste automatizado para Movies Battle API

Uso:
    python3 test_api.py

Requisitos:
    pip install requests colorama
"""

import requests
import json
import time
import sys
from datetime import datetime

# Tentar importar colorama para output colorido
try:
    from colorama import init, Fore, Style
    init(autoreset=True)
    HAS_COLOR = True
except ImportError:
    # Fallback sem cores
    HAS_COLOR = False
    class Fore:
        GREEN = RED = YELLOW = BLUE = CYAN = ""
    class Style:
        RESET_ALL = BRIGHT = ""

class MoviesBattleTest:
    """Classe para testar todos os endpoints da API Movies Battle"""
    
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url
        self.email = f"teste_{int(time.time())}@email.com"
        self.password = "senha123"
        self.token = None
        self.game_id = None
        self.movie1_id = None
        self.movie2_id = None
        
    def print_section(self, title, color=Fore.BLUE):
        """Imprime cabeçalho de seção"""
        print(f"\n{color}{'='*60}{Style.RESET_ALL}")
        print(f"{color}  {title}{Style.RESET_ALL}")
        print(f"{color}{'='*60}{Style.RESET_ALL}\n")
    
    def print_success(self, message):
        """Imprime mensagem de sucesso"""
        print(f"{Fore.GREEN}✅ {message}{Style.RESET_ALL}")
    
    def print_error(self, message):
        """Imprime mensagem de erro"""
        print(f"{Fore.RED}❌ {message}{Style.RESET_ALL}")
    
    def print_info(self, message):
        """Imprime mensagem informativa"""
        print(f"{Fore.CYAN}ℹ️  {message}{Style.RESET_ALL}")
    
    def print_warning(self, message):
        """Imprime mensagem de aviso"""
        print(f"{Fore.YELLOW}⚠️  {message}{Style.RESET_ALL}")
    
    def test_register(self):
        """Testa registro de usuário"""
        self.print_section("1/7 - REGISTRAR USUÁRIO", Fore.GREEN)
        
        url = f"{self.base_url}/api/user/registration"
        data = {
            "firstName": "Teste",
            "lastName": "Automatizado",
            "email": self.email,
            "password": self.password
        }
        
        self.print_info(f"Email: {self.email}")
        
        try:
            response = requests.post(url, json=data, timeout=10)
            print(f"Status: {response.status_code}")
            print(f"Resposta: {response.text}")
            
            # Extrair token
            import re
            match = re.search(
                r'[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}', 
                response.text
            )
            
            if match:
                self.token = match.group(0)
                self.print_success(f"Token extraído: {self.token[:20]}...")
            else:
                raise Exception("Token não encontrado na resposta")
                
        except requests.exceptions.ConnectionError:
            self.print_error("Não foi possível conectar à API. Verifique se a aplicação está rodando.")
            sys.exit(1)
        except Exception as e:
            self.print_error(f"Erro ao registrar: {str(e)}")
            raise
    
    def test_confirm(self):
        """Testa confirmação de email"""
        self.print_section("2/7 - CONFIRMAR EMAIL", Fore.GREEN)
        
        url = f"{self.base_url}/api/user/registration/confirm"
        params = {"token": self.token}
        
        try:
            response = requests.get(url, params=params, timeout=10)
            print(f"Status: {response.status_code}")
            print(f"Resposta: {response.text}")
            
            if "Confirmed" in response.text:
                self.print_success("Email confirmado com sucesso!")
            else:
                raise Exception("Falha ao confirmar email")
                
        except Exception as e:
            self.print_error(f"Erro ao confirmar: {str(e)}")
            raise
    
    def test_start_game(self):
        """Testa iniciar jogo"""
        self.print_section("3/7 - INICIAR JOGO", Fore.GREEN)
        
        url = f"{self.base_url}/api/start"
        auth = (self.email, self.password)
        
        try:
            response = requests.post(url, auth=auth, timeout=10)
            print(f"Status: {response.status_code}")
            
            if response.status_code != 200:
                self.print_error(f"Erro ao iniciar jogo: {response.text}")
                raise Exception("Falha ao iniciar jogo")
            
            data = response.json()
            print(json.dumps(data, indent=2, ensure_ascii=False))
            
            self.game_id = data.get("questionId")
            self.movie1_id = data.get("movie1", {}).get("id")
            self.movie2_id = data.get("movie2", {}).get("id")
            
            movie1_title = data.get("movie1", {}).get("title")
            movie2_title = data.get("movie2", {}).get("title")
            
            self.print_success("Jogo iniciado!")
            self.print_info(f"Game ID: {self.game_id}")
            self.print_info(f"Filme 1: {movie1_title} (ID: {self.movie1_id})")
            self.print_info(f"Filme 2: {movie2_title} (ID: {self.movie2_id})")
            
            return data
            
        except Exception as e:
            self.print_error(f"Erro ao iniciar jogo: {str(e)}")
            raise
    
    def test_guess(self, movie1_id, movie2_id, guess_id):
        """Testa fazer um palpite"""
        url = f"{self.base_url}/api/guess"
        auth = (self.email, self.password)
        data = {
            "gameId": self.game_id,
            "movie01": movie1_id,
            "movie02": movie2_id,
            "guess": guess_id
        }
        
        try:
            response = requests.post(url, json=data, auth=auth, timeout=10)
            
            if response.status_code != 200:
                self.print_error(f"Erro ao fazer palpite: {response.text}")
                raise Exception("Falha ao fazer palpite")
            
            return response.json()
            
        except Exception as e:
            self.print_error(f"Erro ao fazer palpite: {str(e)}")
            raise
    
    def test_multiple_guesses(self):
        """Testa múltiplos palpites"""
        self.print_section("4/7 - FAZER PALPITES", Fore.GREEN)
        
        right_answers = 0
        wrong_answers = 0
        
        movie1_id = self.movie1_id
        movie2_id = self.movie2_id
        
        for i in range(1, 6):
            print(f"\n{Fore.CYAN}Palpite #{i}...{Style.RESET_ALL}")
            
            # Alterna entre escolher movie1 e movie2
            guess_id = movie1_id if i % 2 != 0 else movie2_id
            
            result = self.test_guess(movie1_id, movie2_id, guess_id)
            
            if result.get("result") == "right":
                self.print_success("Acertou!")
                right_answers += 1
            elif result.get("result") == "wrong":
                self.print_error("Errou!")
                wrong_answers += 1
            
            # Atualizar para próxima pergunta
            if "question" in result and result["question"]:
                movie1_id = result["question"]["movie1"]["id"]
                movie2_id = result["question"]["movie2"]["id"]
                
                movie1_title = result["question"]["movie1"]["title"]
                movie2_title = result["question"]["movie2"]["title"]
                
                self.print_info(f"Próxima pergunta: {movie1_title} vs {movie2_title}")
            
            # Verificar se jogo ainda é válido
            if not result.get("gameValid", True):
                self.print_warning("Jogo encerrado automaticamente (3 erros)")
                break
            
            time.sleep(0.5)
        
        print(f"\n{Fore.CYAN}📊 Resumo dos palpites:{Style.RESET_ALL}")
        print(f"   Acertos: {Fore.GREEN}{right_answers}{Style.RESET_ALL}")
        print(f"   Erros: {Fore.RED}{wrong_answers}{Style.RESET_ALL}")
        
        return right_answers, wrong_answers
    
    def test_stop_game(self):
        """Testa encerrar jogo"""
        self.print_section("5/7 - ENCERRAR JOGO", Fore.GREEN)
        
        url = f"{self.base_url}/api/stop/game/{self.game_id}"
        auth = (self.email, self.password)
        
        try:
            response = requests.post(url, auth=auth, timeout=10)
            print(f"Status: {response.status_code}")
            
            if response.status_code != 200:
                self.print_error(f"Erro ao encerrar jogo: {response.text}")
                raise Exception("Falha ao encerrar jogo")
            
            data = response.json()
            print(json.dumps(data, indent=2, ensure_ascii=False))
            
            self.print_success("Jogo encerrado!")
            self.print_info(f"Pontuação final: {data.get('points')}")
            
            return data
            
        except Exception as e:
            self.print_error(f"Erro ao encerrar jogo: {str(e)}")
            raise
    
    def test_ranking(self):
        """Testa consultar ranking"""
        self.print_section("6/7 - CONSULTAR RANKING", Fore.GREEN)
        
        url = f"{self.base_url}/api/users/ranking/10"
        auth = (self.email, self.password)
        
        try:
            response = requests.get(url, auth=auth, timeout=10)
            print(f"Status: {response.status_code}")
            
            if response.status_code != 200:
                self.print_error(f"Erro ao consultar ranking: {response.text}")
                raise Exception("Falha ao consultar ranking")
            
            data = response.json()
            
            print(f"\n{Fore.CYAN}Top {len(data)} jogadores:{Style.RESET_ALL}")
            for idx, player in enumerate(data, 1):
                print(f"\n{idx}. Usuário #{player.get('userId')}")
                print(f"   Jogos: {player.get('quizzes')}")
                print(f"   Acertos: {player.get('allTimeRightAnswers')}")
                print(f"   Erros: {player.get('allTimeWrongAnswers')}")
                print(f"   Score: {player.get('score')}")
                print(f"   Taxa de acerto: {player.get('userRate')}%")
            
            self.print_success("Ranking consultado!")
            
            return data
            
        except Exception as e:
            self.print_error(f"Erro ao consultar ranking: {str(e)}")
            raise
    
    def run_all_tests(self):
        """Executa todos os testes"""
        start_time = time.time()
        
        self.print_section("TESTE COMPLETO - MOVIES BATTLE", Fore.BLUE)
        self.print_info(f"URL Base: {self.base_url}")
        self.print_info(f"Email gerado: {self.email}")
        
        try:
            # Executar testes
            self.test_register()
            self.test_confirm()
            self.test_start_game()
            right, wrong = self.test_multiple_guesses()
            result = self.test_stop_game()
            self.test_ranking()
            
            # Resumo final
            elapsed_time = time.time() - start_time
            
            self.print_section("7/7 - RESUMO FINAL", Fore.BLUE)
            
            print(f"{Fore.GREEN}✅ Registro:{Style.RESET_ALL} OK")
            print(f"{Fore.GREEN}✅ Confirmação:{Style.RESET_ALL} OK")
            print(f"{Fore.GREEN}✅ Login:{Style.RESET_ALL} OK")
            print(f"{Fore.GREEN}✅ Iniciar Jogo:{Style.RESET_ALL} OK")
            print(f"{Fore.GREEN}✅ Palpites:{Style.RESET_ALL} {right} acertos, {wrong} erros")
            print(f"{Fore.GREEN}✅ Encerrar Jogo:{Style.RESET_ALL} OK (Pontos: {result.get('points')})")
            print(f"{Fore.GREEN}✅ Ranking:{Style.RESET_ALL} OK")
            
            print(f"\n{Fore.GREEN}{Style.BRIGHT}🎉 TODOS OS TESTES PASSARAM COM SUCESSO!{Style.RESET_ALL}")
            
            print(f"\n{Fore.CYAN}Credenciais criadas:{Style.RESET_ALL}")
            print(f"  Email: {self.email}")
            print(f"  Senha: {self.password}")
            
            print(f"\n{Fore.CYAN}Tempo total: {elapsed_time:.2f} segundos{Style.RESET_ALL}")
            
            print(f"\n{Fore.YELLOW}Dica:{Style.RESET_ALL} Você pode usar essas credenciais para fazer login")
            print(f"       manualmente e testar mais funcionalidades!")
            
        except KeyboardInterrupt:
            self.print_warning("\nTestes interrompidos pelo usuário")
            sys.exit(130)
        except Exception as e:
            self.print_error(f"\nERRO: {str(e)}")
            sys.exit(1)

def main():
    """Função principal"""
    print(f"""
{Fore.BLUE}╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║          TESTE AUTOMATIZADO - MOVIES BATTLE              ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝{Style.RESET_ALL}
    """)
    
    # Verificar se requests está instalado
    try:
        import requests
    except ImportError:
        print(f"{Fore.RED}❌ Erro: biblioteca 'requests' não encontrada{Style.RESET_ALL}")
        print(f"\n{Fore.YELLOW}Instale com:{Style.RESET_ALL}")
        print(f"  pip install requests")
        print(f"\n{Fore.YELLOW}Ou com colorama para output colorido:{Style.RESET_ALL}")
        print(f"  pip install requests colorama")
        sys.exit(1)
    
    # Criar e executar testes
    test = MoviesBattleTest()
    test.run_all_tests()

if __name__ == "__main__":
    main()

