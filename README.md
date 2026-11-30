# ReciclaBairro — API REST (POO, 2º período ADS)

Projeto acadêmico para organizar coletas seletivas e recompensar solicitantes e catadores. Java 21, Maven, Spring Boot 3.5.0, Spring Data JPA, SQL Server 2022, Docker Compose e Swagger.

## Executar

Instale Docker Desktop com Compose. Na pasta que contém pom.xml, copie .env.example para .env (PowerShell: Copy-Item .env.example .env; Linux/macOS: cp .env.example .env). Troque as duas senhas por valores fortes; não envie .env ao GitHub.

```sh
docker compose up --build
```

Abra http://localhost:8080/swagger-ui/index.html. O SQL Server cria o banco reciclabairro e o Hibernate cria as tabelas. O primeiro administrador é admin@reciclabairro.local, senha configurada em ADMIN_PASSWORD. A inicialização não altera uma senha já cadastrada. Use Authorize no Swagger para HTTP Basic. Para parar: docker compose down (preserva dados). Não use down -v se precisar preservar dados.

Para desenvolvimento sem contêiner da API, suba docker compose up -d database-init, configure DB_PASSWORD no ambiente e execute mvn spring-boot:run (JDK 21 e Maven instalados). Configure ADMIN_PASSWORD também na primeira execução.

## Estrutura

- model: entidades, enums, classe abstrata EntidadeBase, encapsulamento e métodos de negócio.
- repository: interfaces JpaRepository e consultas.
- interfaces: contrato genérico Consulta, implementado por UsuarioService.
- service: regras de negócio e transações.
- controller: verbos HTTP, DTOs (records como no exemplo de sala), validação e respostas.
- config: segurança, Swagger e inicialização.

A escolha do SQL Server atende à entrega do professor e reaproveita o Docker Compose de sala (SQL Server 2022, verificação de saúde e inicialização do banco). O SGBD relacional oferece chaves estrangeiras, unicidade e transações necessárias aos vínculos entre coleta, pesagem, usuário e resgate. Java 21 foi mantido.

## Roteiro de demonstração

1. POST /api/usuarios (sem autenticação) para cadastrar dois usuários. Exemplo JSON:

```json
{"nome":"Maria","email":"maria@example.org","senha":"Teste12345","perfil":"MORADOR","telefone":"81999999999","logradouro":"Rua A","numero":"10","bairro":"Centro","cep":"50000000"}
```

Repita com outro e-mail e perfil CATADOR. Autentique como Maria. GET /api/usuarios/me confirma o acesso. PUT /api/usuarios/me edita nome e endereço (sem email, senha ou perfil).

2. POST /api/coletas com {"material":"PLASTICO","volume":"PEQUENO","observacoes":"Sacolas"}. Anote o id da coleta. GET /api/coletas lista coletas visíveis.
3. Autentique como ADMIN. PATCH /api/coletas/{id}/agendar com {"data":"AAAA-MM-DD","periodo":"MANHA"} (substitua por hoje ou uma data futura).
4. Autentique como catador. PATCH /api/coletas/{id}/aceitar, sem corpo. POST /api/coletas/{id}/pesagem com {"peso":12.5}.
5. Autentique como Maria. PATCH /api/coletas/{id}/confirmacao com {"aceita":true}. GET /api/pontos/saldo deve retornar 125 para cada participante. GET /api/pontos/extrato mostra o crédito. Se aceita for false, a pesagem fica contestada, sem pontos. DELETE /api/coletas/{id} cancela uma coleta solicitada/agendada sem apagar histórico.
6. Como ADMIN, POST /api/usuarios/parceiros usando o JSON de cadastro com perfil PARCEIRO e um e-mail diferente. Anote o ID. POST /api/parceiros com {"usuarioId":3,"nome":"Farmácia","tipo":"FARMACIA","telefone":"81999999999","email":"loja@example.org","endereco":"Rua B"} (substitua 3 pelo ID correto).
7. Como ADMIN, POST /api/recompensas com {"parceiroId":1,"descricao":"Desconto","custo":100,"estoque":5} (ajuste o ID). GET lista; PUT /api/recompensas/{id} recebe descricao, custo e estoque; DELETE desativa.
8. Como Maria, POST /api/resgates com {"recompensaId":1,"chave":"pedido-maria-001"} (ajuste ID). Saldo esperado: 25. Repetir a mesma chave retorna o mesmo resgate. GET /api/resgates lista os próprios vouchers. DELETE /api/resgates/{id} cancela voucher válido e estorna o custo original.
9. Como parceiro titular, PATCH /api/resgates/validar com {"codigo":"COLE-O-UUID-RECEBIDO"}. A segunda tentativa deve retornar 409.

## Regras e status

Máximo de três coletas abertas; apenas ADMIN agenda; catador não aceita a própria coleta; peso máximo 15/40/100 kg conforme volume; confirmação ou contestação; confirmação automática após 48h; dez pontos por kg arredondados para baixo; saldo calculado pelo extrato; resgate transacional; voucher de 30 dias; expiração de pontos em 12 meses (aproximação do documento). As rotinas agendadas rodam enquanto a aplicação está ligada. Erros: 400 dados inválidos, 401 sem autenticação, 403 acesso negado, 404 registro ausente, 409 conflito, 500 erro inesperado.

## Limites desta entrega

Escopo POO: não inclui front-end, aplicativo, implantação pública, triggers/procedures SQL Server nem auditoria de segurança de produção. Crédito e expiração são implementados em Java para demonstrar regras de negócio; não instale simultaneamente triggers MySQL do PDF, pois isso duplicaria créditos. Proteções contra alterações diretas no banco, expiração FIFO exata, revisão administrativa de contestação, HTTPS e autenticação por token ficam para evolução. HTTP Basic apenas para ambiente local acadêmico. Respostas ainda usam entidades JPA, com senha omitida; antes de produção, usar DTOs específicos para minimizar dados pessoais. O esquema JPA não reproduz literalmente os nomes do DDL MySQL. Exclusões de registros históricos são lógicas.

## Testes e GitHub

mvn verify executa os testes unitários. O workflow .github/workflows/java.yml compila e testa a cada push ou pull request. Não substitui o teste completo com SQL Server. GitHub Pages não executa Java; o repositório permite compartilhar o código e cada colega executa localmente via Docker.

Clone com:

```sh
git clone https://github.com/Wesleyttiago/recicla-bairro.git
cd recicla-bairro
```

Ou use Code > Download ZIP no GitHub. Convide os colegas em Settings > Collaborators se eles precisarem editar.
