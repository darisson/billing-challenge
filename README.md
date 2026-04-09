# Billing Challenge

Aplicação Android desenvolvida como solução para o desafio técnico de Billing, com landing page de produto e fluxo de compra utilizando Google Play Billing Library.

## Objetivo

Construir um aplicativo Android com:

- tela principal contendo nome do produto, descrição e preço
- botão de compra
- integração com Google Play Billing
- tratamento dos estados de compra: sucesso, erro e cancelamento

## Tecnologias utilizadas

- Kotlin
- Jetpack Compose
- MVVM
- Clean Architecture
- Google Play Billing Library
- Room
- DataStore
- Kotlin Coroutines
- Flow

## Arquitetura

O projeto foi estruturado em dois módulos principais:

### `app`
Responsável por:
- interface com Jetpack Compose
- navegação
- ViewModel
- regras de negócio da tela
- persistência local com Room
- preferências com DataStore

### `billing`
Responsável por:
- encapsular a integração com Google Play Billing
- expor uma interface clara para o módulo `app`
- conter tanto a implementação real quanto a fake/mockada do fluxo de compra

## Estrutura do projeto
app/
└── src/main/java/com/darisson/billingchallenge/
├── app/
├── core/
├── data/
├── domain/
├── presentation/
└── MainActivity.kt

billing/
└── src/main/java/com/darisson/billing/
├── api/
├── di/
├── impl/
└── fake/

Decisões técnicas
1. Módulo de Billing isolado

A integração com a Google Play Billing Library foi separada em um módulo próprio (billing) para reduzir acoplamento e facilitar a manutenção e testabilidade.

2. Interface de abstração

Foi criada a interface BillingGateway, consumida pelo módulo app, evitando dependência direta da UI com classes da Billing Library.

3. Implementação real e fake

O projeto possui duas implementações do gateway de billing:

GooglePlayBillingGateway: integração real com Google Play Billing
FakeBillingGateway: implementação mockada para demonstração local do fluxo de compra sem depender de configuração na Play Console
4. Persistência local

O histórico de compras é salvo localmente com Room. Preferências simples, como último token de compra, são armazenadas com DataStore.

5. UI reativa

A tela utiliza StateFlow exposto pela ProductViewModel e renderiza a interface com base no ProductUiState.

### Integração real com Google Play Billing

A implementação real com Google Play Billing também está presente no projeto, porém o fluxo ponta a ponta com produto real depende de:

- conta ativa na Google Play Console
- criação do produto na Play Console
- configuração de conta tester/license tester
- publicação do app em ambiente de teste ou configuração compatível de teste

Por esse motivo, para fins de demonstração local do desafio, foi utilizada a implementação fake.