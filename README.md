# Boleias UBI

Aplicação Android para publicar e procurar boleias. Uma conta pode publicar viagens como condutor e pedir lugares como passageiro, tendo depois acesso a toda a gestão da viagem.

## Ambiente e versões

| Componente | Versão ou configuração |
| --- | --- |
| Android Studio | Quail 4 (2026.1.4) ou versão compatível com AGP 9.4 e API 37 |
| JDK do Gradle | 17 ou superior compatível com o Gradle Wrapper |
| Gradle Wrapper | 9.6.0 |
| Android Gradle Plugin | 9.4.1 |
| Android SDK | API 37 para compilar e definir o alvo. Android 10 (API 29) ou superior para executar |
| Aplicação | 1.0, identificador `pt.ubi.pdm.boleiasubi` |
| Código e interface | Java 11, layouts XML e View Binding |


| Dependência | Versão |
| --- | --- |
| AndroidX Activity KTX | 1.13.0 |
| AppCompat | 1.8.0 |
| ConstraintLayout | 2.2.2 |
| Material Components | 1.14.0 |
| AndroidX Navigation Fragment e UI | 2.8.8 |
| AndroidX Security Crypto | 1.1.0 |
| Retrofit e conversor Gson | 2.9.0 |
| OkHttp Logging Interceptor | 4.11.0 |
| MapLibre Android SDK | 11.5.1 |
| JUnit, AndroidX Test Ext JUnit e Espresso | 4.13.2, 1.3.0 e 3.7.0 |

## Instalação e execução

1. Clonar o repositório e abrir a pasta raiz no Android Studio.
2. No SDK Manager, instalar a plataforma Android SDK 37 e os componentes de compilação pedidos pelo IDE. Em Gradle settings, selecionar um JDK compatível.
3. Sincronizar o projeto com o Gradle. A primeira sincronização precisa de Internet para descarregar o wrapper e as dependências.
4. Selecionar a configuração app e um emulador ou dispositivo Android com API 29 ou superior e acesso à Internet. Carregar em Run.

Para gerar o APK de debug na raiz do repositório:

```powershell
.\gradlew.bat :app:assembleDebug
```

## Configuração dos serviços e acesso aos dados

- **Supabase.** A app está ligada à instância do grupo através de `SupabaseClient`. A execução e a avaliação usam essa instância. Para testar, utilizar duas contas da aplicação com emails autorizados e verificados. É possível registar contas pela app com acesso às respetivas caixas de correio.
- **Base de dados.** A instância do grupo tem Supabase Auth, as tabelas `users`, `trips` e `ride_requests`, PostGIS e as funções `request_ride` e `decide_ride_request`. Para usar outra instância, pedir à equipa o esquema, as funções e as políticas de acesso já usados na avaliação. Com esse ambiente configurado, atualizar o URL e a chave pública em `SupabaseClient.java` e os URLs de autenticação em `SupabaseRepository.java`. Usar apenas a chave pública do cliente Android.
- **Mapas e percursos.** A app usa MapLibre com OpenFreeMap para o mapa, Geoapify e Nominatim para sugestões de moradas, e OSRM para calcular percursos. Para usar uma chave Geoapify própria, acrescentar esta linha ao `local.properties` da raiz, criado pelo Android Studio. O ficheiro está excluído do Git. Sem esta propriedade, o Gradle usa a configuração Geoapify predefinida do projeto.

```properties
geoapify.api.key=<chave-geoapify-autorizada>
```

## Guião de avaliação manual

Usar uma conta como condutor e outra como passageiro. É possível alternar entre as contas através de Terminar sessão ou usar dois emuladores.

| Exemplo | Partida | Destino | Horário | Lugares |
| --- | --- | --- | --- | --- |
| A | Faculdade de Engenharia (Pólo I) | Serra Shopping | 2026-12-15, 09:00 | 1 |
| B | Faculdade de Engenharia (Pólo I) | Serra Shopping | 2026-12-15, 11:00 | 2 |

1. **Conta.** Registar uma conta de teste, introduzir o código de oito dígitos recebido por email e iniciar sessão. Se forem usadas contas já verificadas, iniciar sessão diretamente.
2. **Publicação.** Como condutor, selecionar as moradas nas sugestões ou validá-las com Calcular percurso. Publicar as duas viagens do exemplo e confirmar que aparecem em As minhas viagens → Como condutor.
3. **Pesquisa e pedido.** Como passageiro, pesquisar pelo percurso e pelo dia do exemplo. Confirmar que a viagem A aparece antes da B. Abrir os detalhes, pedir um lugar em cada uma e verificar o estado Pendente em As minhas viagens → Como passageiro.
4. **Aceitação.** Como condutor, abrir Pedidos recebidos na viagem A, confirmar que o novo pedido mostra o nome do perfil quando disponível e carregar em Aceitar. Verificar que o pedido passa a Aceite e que fica com zero lugares livres. A viagem cheia deixa de aparecer em Explorar.
5. **Recusa.** Recusar o pedido da viagem B. Confirmar que passa a Recusado sem reduzir os lugares livres. Voltar à conta do passageiro e confirmar os dois estados em As minhas viagens.
6. **Perfil.** Em Perfil → Editar perfil, preencher nome, polo, curso e telefone com dados de teste. Guardar, voltar a abrir o perfil e confirmar que os dados foram gravados.
