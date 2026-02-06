# Googol: Motor de pesquisa de páginas Web

**Sistemas Distribuídos 2024/25**

---

## Resumo

Este projeto tem como objetivo criar um motor de pesquisa de páginas Web com funcionalidades semelhantes a serviços como Google.com, Qwant.com e Ecosia.org. O sistema inclui indexação automática (**Web crawler**) e um motor de busca (**search engine**).

Os resultados das pesquisas devem apresentar:

* URL da página.


* Título.


* Uma citação de texto.


* Ordenação por relevância baseada no número de ligações de outras páginas.



---

## 1. Objetivos do Projeto

Ao final do projeto, o estudante deverá ter desenvolvido:

* Um sistema cliente-servidor para pesquisa Web.


* Uma aplicação distribuída utilizando **RPC/RMI** com camada de acesso a dados.


* Disponibilidade garantida através de redundância.


* Consistência obtida via algoritmo de **reliable multicast** sobre RPC/RMI.


* Processamento paralelo para melhoria de desempenho.



---

## 2. Arquitetura do Sistema

A arquitetura global consiste em quatro componentes principais:

1. 
**Downloaders:** Componentes que obtêm e analisam páginas HTML (usando bibliotecas como **jsoup** ou **BeautifulSoup**) em paralelo.


2. 
**Index Storage Barrels:** Servidores centrais replicados que armazenam o índice invertido e metadados.


3. 
**RPC/RMI Gateway:** Porta de entrada para os clientes, responsável por despachar pedidos para os Barrels e gerir falhas.


4. 
**RPC/RMI Client:** Interface simples para os utilizadores interagirem com o sistema.



> **Nota Técnica:** O índice invertido associa palavras a conjuntos de URLs. Em Java, pode ser estruturado como `HashMap<String, HashSet<String>>`.
> 
> 

---

## 3. Funcionalidades (Meta 1 e Meta 2)

O sistema deve suportar as seguintes operações:

* 
**Indexação:** Introdução manual de URLs ou indexação recursiva de links encontrados.


* 
**Pesquisa:** Consulta de termos com resultados agrupados de 10 em 10.


* 
**Estatísticas em Tempo Real:** Visualização das 10 pesquisas mais comuns, Barrels ativos e tempos de resposta.


* 
**Consulta de Ligações:** Listar páginas que apontam para um URL específico.


* 
**Partição do Índice (Grupos de 3):** Divisão do índice entre Barrels (ex: A-M e N-Z).



---

## 4. Evolução para a Meta 2 (Interface Web)

Na segunda fase, o sistema é expandido com um frontend moderno:

* 
**Tecnologias:** Uso de **Spring Boot** (Java/Thymeleaf) ou **FastAPI** (Python) seguindo a arquitetura **MVC**.


* 
**Interoperabilidade:** O servidor Web atua como um cliente do servidor RPC/RMI da Meta 1.


* 
**WebSockets:** Utilizados para notificações em tempo real e atualização de estatísticas sem refrescamento de página.


* **Integração REST:**
* 
**Hacker News:** Indexar "top stories" baseadas nos termos de pesquisa.


* 
**OpenAI:** Gerar análises contextuais dos resultados usando inteligência artificial.





---

## 5. Requisitos Não-Funcionais e Entrega

* 
**Tolerância a Falhas:** Implementação de estratégias de **failover** e *retries* em caso de queda de componentes.


* 
**Relatório:** Deve incluir descrição detalhada da arquitetura, algoritmos de replicação, métodos remotos e testes realizados.


* 
**Entrega:** Arquivo ZIP via InforEstudante contendo código-fonte, relatório e ficheiro README com instruções de instalação.



---

Seria útil que eu elaborasse um exemplo de estrutura para o seu relatório ou detalhasse o funcionamento do algoritmo de reliable multicast mencionado?