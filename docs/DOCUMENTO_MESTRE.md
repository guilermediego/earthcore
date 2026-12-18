# EARTH CORE — Documento Mestre de Desenvolvimento

> **Segunda ordem.** Este documento foi registrado como a próxima especificação a ser desenvolvida, depois do PR #1 (Sintetizador, Refinaria do Núcleo e guia JEI). Ainda não foi implementado.

Minecraft 1.21.1 | NeoForge 21.1.268

Mod ID: "earthcore"
Dimensão: "earth_core"
Objetivo: Criar uma dimensão subterrânea geológica, inexplorada e tecnologicamente expansível, com mineração, processamento industrial, automação e integração com outros mods.

---

## 1. VISÃO GERAL DO MOD

Earth Core é um mod de tecnologia e exploração que adiciona uma dimensão inspirada nas regiões profundas do planeta.

A dimensão nunca foi habitada. Não existem civilizações antigas, ruínas, construções abandonadas ou instalações artificiais.

O jogador é o primeiro a chegar à dimensão e será responsável por explorar seus recursos, construir instalações industriais, desenvolver máquinas e transformar o ambiente natural em uma infraestrutura tecnológica.

O mod deve complementar outros mods de tecnologia, exploração e automação, não substituí-los.

### Identidade visual

- Estética sci-fi industrial.
- Geologia natural e ambientes subterrâneos.
- Máquinas com animações e indicadores luminosos.
- Tubulações, painéis, sistemas energéticos e equipamentos industriais.
- A aparência futurista deve vir da tecnologia construída pelo jogador, não de civilizações alienígenas.

### Restrições obrigatórias

Não adicionar:

- Civilizações.
- Ruínas ou cidades abandonadas.
- Laboratórios antigos.
- Fábricas pré-geradas.
- Criaturas ou animais.
- Árvores e vegetação.
- Alimentos naturais.
- Cristais fictícios.
- Chefão final.
- Grande estrutura central.
- Construções artificiais pré-geradas.

As estruturas da dimensão devem ser exclusivamente naturais.

---

## 2. DIMENSÃO EARTH CORE

Criar uma dimensão subterrânea com diferentes regiões geológicas.

A geração deve transmitir a sensação de estar explorando o interior do planeta.

### Características

- Grandes cavernas.
- Fendas geológicas verticais.
- Corredores naturais.
- Formações rochosas.
- Depósitos minerais.
- Fontes geotérmicas.
- Regiões com magma.
- Áreas de elevada temperatura.
- Grandes diferenças de profundidade.

A geração não deve ser simplesmente um conjunto de cavernas comuns do Minecraft com blocos diferentes.

Deve existir uma identidade própria para cada região.

### 2.1. Cinco zonas geológicas

#### Zona 1 — Crosta Interna

Região inicial da dimensão.

Características:

- Rochas relativamente estáveis.
- Cavernas de tamanho variado.
- Primeiros depósitos minerais.
- Fendas naturais.
- Temperaturas relativamente menores.

#### Zona 2 — Zona de Compressão

Região com formações geológicas mais densas.

Características:

- Rochas compactas.
- Grandes paredes rochosas.
- Corredores estreitos.
- Depósitos minerais concentrados.
- Formações resultantes da pressão geológica.

#### Zona 3 — Manto Rochoso

Região profunda com grandes formações naturais.

Características:

- Cavernas gigantes.
- Grandes massas rochosas.
- Regiões de elevada densidade mineral.
- Temperatura superior à das zonas anteriores.
- Formações geológicas complexas.

#### Zona 4 — Zona Geotérmica

Região com elevada atividade térmica.

Características:

- Fontes geotérmicas.
- Bolsões de magma.
- Vapor natural.
- Rochas vulcânicas.
- Temperaturas elevadas.
- Grandes fendas geológicas.

#### Zona 5 — Núcleo Profundo

Região mais profunda da dimensão.

Características:

- Rochas extremamente densas.
- Temperaturas muito elevadas.
- Grandes cavernas profundas.
- Depósitos minerais raros.
- Presença de materiais naturais especiais.

A região não deve possuir uma estrutura final ou um chefe.

### 2.2. Transição entre zonas

As cinco zonas devem possuir transições graduais.

Não utilizar paredes invisíveis ou mudanças abruptas de região.

A geologia, temperatura, densidade das rochas e distribuição dos recursos devem mudar progressivamente com a profundidade.

---

## 3. GERAÇÃO GEOLÓGICA

Desenvolver um sistema de geração próprio.

### Formações naturais

- Cavernas pequenas, médias e gigantes.
- Fendas verticais.
- Colunas rochosas.
- Paredes geológicas.
- Bolsões de magma.
- Fontes geotérmicas.
- Grandes depósitos minerais.

### Distribuição dos recursos

Utilizar dois métodos de geração:

#### Veios minerais

- Pequenos, médios e grandes.
- Distribuição irregular.
- Frequência variável por região.
- Diferentes profundidades de geração.

#### Depósitos naturais

- Muito maiores que os veios comuns.
- Mais raros.
- Podem conter diferentes minerais.
- Parcialmente escondidos nas formações rochosas.
- Devem incentivar a exploração geológica.

Não concentrar todos os recursos raros exclusivamente no Núcleo Profundo.

### Otimização

- Utilizar o sistema nativo de worldgen do Minecraft sempre que possível.
- Evitar verificações constantes de blocos durante o jogo.
- Não realizar buscas globais por minérios.
- Evitar geração excessivamente complexa.
- Controlar a quantidade de partículas e efeitos ambientais.

---

## 4. GEOLOGIA E MINERAIS

Os recursos devem ser baseados em minerais e elementos reais.

Não criar nomes fictícios para substituir minerais naturais.

### Chromite (Cromita)

Aprovado como recurso próprio do Earth Core.

Características:

- Mineral natural que contém cromo.
- Aparece em veios e grandes depósitos.
- Deve possuir geração geológica própria.
- Precisa passar por processamento para produzir cromo utilizável.

### Integração com AllTheOres

O Earth Core deve aproveitar os recursos existentes no AllTheOres.

Não duplicar minérios que já estejam disponíveis nos outros mods instalados.

O objetivo é evitar excesso de minérios repetidos e aproveitar os materiais de outros mods.

Para as ligas, utilizar os materiais compatíveis existentes no ambiente instalado.

### Regra importante

Antes de registrar um novo minério, verificar:

1. Se outro mod já possui o recurso.
2. Se existe um item equivalente.
3. Se é possível utilizar o material existente.
4. Se realmente é necessário adicionar uma nova geração mineral.

Não substituir molibdênio por platina ou nióbio por irídio. Os materiais devem representar corretamente os componentes das ligas.

Se o AllTheOres instalado não fornecer molibdênio ou nióbio, procurar compatibilidade com outros mods ou criar uma alternativa configurável, sem inventar equivalências químicas.

Não adicionar Pentlandite, Hematite, Molybdenite e Columbite como novos minérios próprios do Earth Core.

---

## 5. SISTEMA DE LÍQUIDO METÁLICO

O projeto já possui o fluido "iron_nickel_alloy".

Preservar e desenvolver esse sistema.

### Objetivo

Criar um material líquido metálico natural e industrializável, relacionado à geologia da dimensão.

### Requisitos

- Fluido próprio registrado no NeoForge.
- Textura e aparência de metal líquido.
- Balde correspondente.
- Transporte por sistemas de fluidos compatíveis.
- Possibilidade de utilização em máquinas.
- Integração com o sistema de processamento industrial.

Não transformar esse material em um cristal ou recurso mágico.

---

## 6. SISTEMA DE MÁQUINAS

O Earth Core deve possuir máquinas úteis em modpacks tecnológicos.

As máquinas devem ter funcionalidades próprias, mas também precisam trabalhar com os recursos e sistemas de outros mods.

### 6.1. Core Gate

Bloco responsável pelo acesso à dimensão.

Características:

- Aparência industrial.
- Integração com a dimensão "earth_core".
- Ativação por mecanismo próprio.
- Efeitos visuais e sonoros.
- Funcionamento consistente ao atravessar dimensões.

### 6.2. Core Generator

Máquina responsável pelo sistema de energia do Earth Core.

Características:

- Interface própria.
- Indicador de energia.
- Barra de progresso quando estiver produzindo.
- Possibilidade de upgrades.
- Integração com sistemas energéticos compatíveis de outros mods.

Não criar um sistema energético isolado sem necessidade.

### 6.3. Geothermal Generator

Gerador que aproveita a energia térmica das regiões geotérmicas.

Características:

- Aproveitar fontes de calor da dimensão.
- Produzir energia.
- Possuir interface de funcionamento.
- Indicador de temperatura.
- Indicador de produção.
- Possibilidade de upgrades.

A produção deve depender das condições térmicas e dos recursos disponíveis.

### 6.4. Ore Synthesizer

Máquina de síntese de recursos.

Características:

- Interface própria.
- Consumo de energia.
- Receitas configuráveis.
- Indicador de progresso.
- Sistema de upgrades.

A síntese não deve tornar a mineração desnecessária. Deve ter custos e limitações adequados.

### 6.5. Loot Extractor

Máquina existente no projeto.

Sua função e receitas precisam respeitar o novo conceito da dimensão.

Não utilizar estruturas artificiais, ruínas ou loot de civilizações antigas como fonte de recursos.

Se a função atual depender dessas estruturas, deverá ser adaptada ou desativada até receber uma finalidade compatível com a dimensão natural.

---

## 7. SISTEMA DE UPGRADES

O projeto já possui uma estrutura de upgrades.

Desenvolver melhorias que realmente alterem o funcionamento das máquinas.

Categorias:

- Velocidade de processamento.
- Eficiência energética.
- Capacidade de processamento.
- Produção.
- Otimização operacional.

Os upgrades devem ser visíveis na interface e apresentar efeitos reais.

Não criar upgrades apenas decorativos.

---

## 8. SISTEMA DE TUBOS

O Earth Core deve possuir um sistema de transporte tecnológico.

O sistema deve ser simples, funcional e compatível com inventários e máquinas de outros mods.

### Tipos de tubos

#### Item Conduit

- Transporte de itens.
- Conexão entre máquinas e inventários.
- Transferência automática.
- Sem inventário próprio dentro do tubo.

#### Fluid Conduit

- Transporte de água, lava e fluidos de outros mods.
- Compatibilidade com máquinas externas.
- Transporte de metais líquidos quando suportado.

#### Energy Conduit

- Transporte de energia.
- Conexão entre geradores, máquinas e baterias.

### Configuração

Evitar interfaces com dezenas de slots.

Utilizar configurações simples:

- Entrada.
- Saída.
- Entrada e saída.
- Bloqueio de conexão.
- Filtro simples quando necessário.
- Prioridade opcional.

Os tubos devem transportar os materiais diretamente entre blocos conectados.

### Progressão

- Tubos básicos.
- Tubos reforçados.
- Tubos térmicos.
- Tubos avançados.

Cada categoria deve oferecer uma melhoria funcional.

### Compatibilidade

Utilizar APIs e capacidades nativas do NeoForge.

Implementar integração com outros mods quando possível, incluindo Create e Mekanism.

Não obrigar o jogador a utilizar exclusivamente os tubos do Earth Core.

---

## 9. FORNO DE LIGAS — ALLOY FURNACE

Criar uma máquina industrial especializada na fabricação de ligas metálicas.

Esta máquina é uma das funcionalidades principais do sistema tecnológico.

### 9.1. Entrada e saída

Entrada:

- Metais líquidos por tubos.
- Compatibilidade com fluidos de outros mods.
- Possibilidade de inserir materiais por itens quando necessário.

Saída:

- Exclusivamente barras sólidas de ligas.

Regra obrigatória:
O forno não possui saída de fluidos e nunca deve produzir ligas líquidas.

Toda a produção termina em barras.

### 9.2. Compatibilidade

- Utilizar APIs nativas de fluidos do NeoForge.
- Permitir integração com Create.
- Permitir integração com Mekanism.
- Aceitar fluidos de outros mods quando existir compatibilidade.
- Não criar um sistema de fluidos isolado.

### 9.3. Interface

A interface deve possuir:

- Seleção da liga.
- Indicador de cada metal necessário.
- Volume exigido em mL.
- Volume recebido em mL.
- Porcentagem exigida.
- Porcentagem atual.
- Balança de composição.
- Barra de progresso.
- Espaço de saída para barras.

Não utilizar dezenas de slots.

A interface deve ser industrial, organizada e fácil de compreender.

### 9.4. Balança de composição

O sistema deve verificar a composição antes de permitir a fabricação.

Exibir:

- Quantidade necessária.
- Quantidade recebida.
- Percentual esperado.
- Percentual atual.
- Quantidade que falta.
- Estado da composição.

Se a proporção estiver errada, não permitir a conclusão da receita.

Os valores devem ser configuráveis por receita.

#### Unidade de medida

A interface deve exibir volumes em mL.

Internamente, utilizar massa e densidade dos materiais para calcular corretamente as proporções metalúrgicas.

Não tratar mL como se fosse massa.

### 9.5. Ligas disponíveis

#### Stainless Steel 304

Composição:

- Ferro.
- Cromo.
- Níquel.

#### Inconel 625

Composição:

- Níquel.
- Cromo.
- Molibdênio.
- Nióbio.

Não simplificar o Inconel 625 para apenas níquel e cromo.

Os componentes devem ser obtidos através dos recursos disponíveis nos mods instalados, sem duplicar minérios desnecessariamente.

#### NiFe

Composição:

- Níquel.
- Ferro.

As três ligas devem possuir receitas específicas, com proporções configuráveis.

Não utilizar uma receita genérica que aceite quantidades arbitrárias.

Observação: as receitas de jogo devem ser identificadas como simplificadas quando não reproduzirem integralmente a composição metalúrgica comercial. Para o Inconel 625, preservar os quatro componentes especificados.

---

## 10. AMBIENTE E IMERSÃO

A dimensão deve possuir características ambientais que reforcem a sensação de profundidade.

### Temperatura

- Aumentar gradualmente com a profundidade.
- Regiões geotérmicas devem ser mais quentes.
- Máquinas podem aproveitar fontes naturais de calor.

### Pressão

- Representar as condições geológicas das regiões profundas.
- Pode influenciar sistemas e máquinas específicas.
- Evitar penalidades constantes e irritantes.

### Vapor e magma

- Fontes naturais de vapor.
- Bolsões de magma.
- Efeitos térmicos.
- Partículas controladas.

### Sons

- Sons ambientes subterrâneos.
- Ruídos geológicos.
- Tremores ocasionais.
- Sons industriais das máquinas.

Os efeitos ambientais devem ser imersivos, mas leves para o desempenho.

---

## 11. INTEGRAÇÃO COM OUTROS MODS

O Earth Core deve funcionar bem em modpacks.

Prioridades:

- AllTheOres.
- Create.
- Mekanism.
- Sistemas de energia externos.
- Sistemas de fluidos externos.
- Sistemas de inventário externos.
- JEI.

### Regras de compatibilidade

- Não duplicar itens de outros mods.
- Não registrar minérios que já estejam disponíveis.
- Utilizar tags quando apropriado.
- Utilizar receitas configuráveis.
- Evitar dependências obrigatórias desnecessárias.
- Não exigir que o jogador substitua seus sistemas tecnológicos existentes.

O Earth Core deve adicionar funcionalidades que complementem os mods já instalados.

---

## 12. INTERFACE E APRESENTAÇÃO DAS MÁQUINAS

Todas as máquinas importantes devem possuir interfaces completas.

Elementos necessários:

- Barra de progresso.
- Indicador de energia.
- Indicador de temperatura quando aplicável.
- Entrada e saída de materiais.
- Informações de funcionamento.
- Espaço para upgrades quando aplicável.
- Indicadores de erro.
- Feedback visual de funcionamento.

As interfaces devem ser consistentes entre as máquinas.

Não deixar espaços vazios sem função.

---

## 13. OTIMIZAÇÃO E DESEMPENHO

O mod deve ser otimizado para funcionar junto de grandes modpacks.

Requisitos:

- Evitar tarefas constantes desnecessárias.
- Não realizar varreduras globais de blocos.
- Controlar partículas e animações.
- Utilizar sistemas nativos do Minecraft e NeoForge.
- Otimizar a geração de chunks.
- Evitar cálculos complexos a cada tick.
- Salvar corretamente os dados das máquinas.
- Não perder materiais durante carregamento ou descarregamento de chunks.

Priorizar desempenho e estabilidade.

---

## 14. ARQUITETURA E ORGANIZAÇÃO DO PROJETO

Manter a estrutura existente do projeto.

O código atual já possui classes e sistemas relacionados a:

- "CoreDimension"
- "CoreGateBlock"
- "CoreGeneratorBlock"
- "CoreGeneratorBlockEntity"
- "GeothermalGenerator"
- "LootExtractor"
- "OreSynthesizer"
- "ModFluids"
- "StructureSources"
- "Upgrades"

Preservar funcionalidades existentes quando forem compatíveis com as novas especificações.

Não apagar ou substituir arquivos sem analisar suas dependências.

### Recursos existentes a verificar

- Dimensão "earth_core".
- Bioma da dimensão.
- Dimension Type.
- Noise Settings.
- Density Functions.
- Features.
- Estruturas.
- Receitas.
- Menus.
- Telas.
- Block Entities.
- Loot Tables.
- Fluido "iron_nickel_alloy".
- Balde do fluido.
- Sistema de upgrades.

### Estruturas incompatíveis

O projeto possui referências anteriores a estruturas vanilla e sistemas de loot.

Remover ou desativar a geração de estruturas artificiais que contrariem o novo conceito, incluindo:

- Vilas.
- Mansões.
- Templos.
- Fortalezas.
- Minas abandonadas.
- Cidades antigas.
- Bastiões.
- Postos de saqueadores.
- Naufrágios.
- Portais em ruínas.
- Outras construções pré-geradas.

A dimensão deve ser natural e inexplorada.

---

## 15. ORDEM DE DESENVOLVIMENTO

Desenvolver por etapas para evitar incompatibilidades.

### Etapa 1 — Dimensão

- Corrigir e estabilizar a dimensão.
- Implementar as cinco zonas geológicas.
- Configurar biomas.
- Configurar geração de cavernas.
- Implementar transições entre regiões.

### Etapa 2 — Geologia

- Criar blocos rochosos.
- Implementar Chromite.
- Implementar veios minerais.
- Implementar grandes depósitos.
- Ajustar distribuição por profundidade.

### Etapa 3 — Sistemas ambientais

- Temperatura.
- Pressão.
- Fontes geotérmicas.
- Vapor.
- Magma.
- Efeitos visuais e sonoros.

### Etapa 4 — Máquinas

- Core Gate.
- Core Generator.
- Geothermal Generator.
- Ore Synthesizer.
- Sistemas de upgrades.
- Sistema de processamento do líquido ferro-níquel.

### Etapa 5 — Transporte

- Item Conduit.
- Fluid Conduit.
- Energy Conduit.
- Compatibilidade com outros mods.

### Etapa 6 — Metalurgia

- Alloy Furnace.
- Entrada de metais líquidos.
- Balança de composição.
- Receitas de Stainless Steel 304.
- Receitas de Inconel 625.
- Receitas de NiFe.
- Produção de barras sólidas.

### Etapa 7 — Integração

- AllTheOres.
- Create.
- Mekanism.
- JEI.
- Tags e receitas externas.

### Etapa 8 — Testes

- Testar criação de mundos.
- Testar geração em diferentes profundidades.
- Testar receitas.
- Testar fluidos.
- Testar transporte.
- Testar salvamento de máquinas.
- Testar compatibilidade.
- Testar desempenho em modpacks.

---

## 16. REGRAS PARA A IA DE DESENVOLVIMENTO

1. Não modificar o conceito principal do Earth Core.
2. Não adicionar civilizações, ruínas ou criaturas.
3. Não inventar minérios sem necessidade.
4. Verificar os itens de outros mods antes de criar recursos duplicados.
5. Não remover funcionalidades existentes sem analisar o código.
6. Não criar máquinas sem uma função útil.
7. Não criar interfaces cheias de slots desnecessários.
8. Não criar sistemas de transporte incompatíveis com outros mods.
9. Não produzir ligas líquidas no Alloy Furnace.
10. Não alterar receitas de ligas sem respeitar seus componentes.
11. Não implementar tudo de uma vez sem testar cada etapa.
12. Não afirmar que uma funcionalidade está concluída sem verificar sua implementação.

### Método de trabalho obrigatório

Antes de modificar o projeto:

- Analisar os arquivos existentes.
- Identificar sistemas já implementados.
- Verificar dependências.
- Identificar funcionalidades incompatíveis com as novas regras.

Durante o desenvolvimento:

- Fazer alterações pequenas e organizadas.
- Manter compatibilidade com Minecraft 1.21.1 e NeoForge 21.1.268.
- Compilar após cada etapa importante.
- Corrigir erros antes de continuar.

Ao concluir cada etapa:

- Informar os arquivos criados ou modificados.
- Informar o que realmente funciona.
- Informar o que ainda falta.
- Apresentar os resultados dos testes.

## OBJETIVO FINAL

Earth Core deve ser uma dimensão subterrânea natural, extensa e geologicamente variada, onde o jogador encontra recursos, desenvolve tecnologia, constrói instalações industriais, automatiza processos e integra suas máquinas com os grandes mods tecnológicos do Minecraft.

O mod deve oferecer uma experiência própria sem competir desnecessariamente com os sistemas que outros mods já fazem bem.
