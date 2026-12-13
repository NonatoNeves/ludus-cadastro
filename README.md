# Ludus Cadastro

**Cadastro Local 1.1 · Android · Ludus Creative Lab**

Imagine que você está organizando uma oficina e precisa manter uma ficha de cada participante. Uma pessoa mudou de endereço. Outra escreveu o e-mail com uma vírgula no lugar do ponto. Como encontrar a ficha certa, corrigir o erro e conferir se a mudança ficou salva?

Com o **Ludus Cadastro**, você pode praticar essas tarefas no celular. O aplicativo funciona sem internet e já vem com **20 fichas fictícias**. Você pode começar a explorar assim que abrir o aplicativo pela primeira vez.

## Por que criei o aplicativo

Criei o Ludus Cadastro para ensinar programação a partir de uma tarefa conhecida por muita gente, o preenchimento de uma ficha. Quem está começando pode experimentar o aplicativo primeiro e, depois, descobrir como cada ação foi programada.

Uma pergunta orienta o projeto. O que acontece entre o momento em que você toca em **Salvar** e aquele em que encontra a ficha de novo? Para ajudar a acompanhar esse caminho, comentei o código em português.

**Use apenas dados fictícios nos exercícios.** As fichas ficam no aparelho. O aplicativo não exige senha, não oferece uma camada adicional de criptografia e não envia uma cópia para a nuvem. Desinstalar o aplicativo apaga os cadastros locais.

## Experimente em dois minutos

Vamos digitar um e-mail errado de propósito para ver como o aplicativo reage.

1. Na busca, digite `Joao`, sem acento. Abra a ficha de **João Vale**.
2. No campo **E-mail**, substitua o conteúdo por `joao@example,com`. Observe a vírgula antes de `com`.
3. Toque em **Salvar**. O aplicativo aponta o erro e mantém a ficha aberta.
4. Toque em **Corrigir**, troque a vírgula por um ponto e salve novamente. O endereço agora é `joao@example.com`.
5. Feche o aplicativo, abra outra vez e pesquise pelo novo e-mail.

Ao reencontrar João pelo endereço corrigido, você confirma duas coisas. O aplicativo aceitou o novo formato e guardou a alteração mesmo depois de fechado.

## Quatro tarefas que você já conhece

Em programação, a sigla **CRUD** reúne quatro operações comuns em sistemas de cadastro. Veja como praticar cada uma com uma ficha criada por você.

| Operação | O que fazer no aplicativo |
|---|---|
| **Criar** (Create) | Toque em **Novo cadastro**, digite **Marina Exemplo** no nome completo e salve. |
| **Consultar** (Read) | Digite **Marina** na busca e toque na ficha encontrada. |
| **Atualizar** (Update) | Preencha a cidade com **Fortaleza**, selecione **CE** e salve. |
| **Excluir** (Delete) | Abra a ficha de Marina, role até **Excluir cadastro** e toque em **Cancelar**. Confira se a ficha continua na lista. Para apagá-la, repita a operação e confirme. |

Somente o **nome completo** é obrigatório. Se você ainda não souber o CEP, por exemplo, pode deixar o campo vazio e completá-lo depois.

## Como o aplicativo identifica erros

| Campo | O que o aplicativo confere |
|---|---|
| CPF | Exige 11 algarismos, confere os dois últimos e rejeita sequências de algarismos iguais. Também impede que duas fichas usem o mesmo CPF. |
| E-mail | Confere se há uma única arroba, texto antes dela e um domínio com ponto depois dela, como em `marina@example.com`. Rejeita espaços, vírgulas e pontos consecutivos. |
| CEP | Exige oito algarismos e coloca o hífen automaticamente. Ao digitar `60000000`, você vê `60000-000`. |

### Para que servem os dois últimos números do CPF?

Eles são chamados de **dígitos verificadores**. Funcionam como uma conferência da digitação. O aplicativo usa os nove primeiros algarismos para calcular o décimo. Depois, usa os dez primeiros para calcular o último.

Se quiser acompanhar a conta, experimente no papel com a sequência `123456789`.

1. Multiplique o primeiro algarismo por 10, o segundo por 9 e continue diminuindo o peso até multiplicar o nono por 2. A soma dos resultados é **210**.
2. Divida 210 por 11. O resto é **1**. Quando o resto é 0 ou 1, o dígito verificador é **0**. Nos demais casos, subtraia o resto de 11.
3. Acrescente o zero à sequência e repita a conta, agora com pesos de 11 até 2. A soma é **255**. A divisão por 11 deixa resto **2**. Portanto, o segundo dígito é **11 − 2 = 9**.

O resultado termina em **09**. Esse método é conhecido como *módulo 11*.

A conferência matemática não comprova a identidade da pessoa nem a situação do CPF na Receita Federal. Os números dos exemplos podem coincidir com números já atribuídos. Da mesma forma, o aplicativo não consulta os Correios nem confirma se uma caixa de e-mail existe.

## Onde ficam as fichas

O aplicativo usa o **SQLite**, um programa que organiza os dados em um arquivo no próprio aparelho. Para entender como ele funciona, imagine uma planilha chamada `pessoas`. Cada linha representa uma pessoa e cada coluna guarda uma informação.

| Parte da ficha | Informações guardadas |
|---|---|
| Identificação | Número interno da ficha, nome completo, sobrenome e nome social |
| Documentos e contato | RG, CPF e e-mail |
| Endereço | Tipo de logradouro (Rua, Avenida ou Travessa), nome do logradouro, número, complemento, bairro, CEP, cidade e estado |

Se duas pessoas se chamarem Marina Exemplo, cada ficha terá um número interno diferente. Ao salvar uma mudança, o aplicativo usa esse número para atualizar somente a ficha que você abriu.

## Como estudar o código

O aplicativo foi escrito em **Kotlin**, uma linguagem de programação usada para criar aplicativos Android. Se esta é a sua primeira leitura de código, comece pelo erro de e-mail que você acabou de testar.

1. Abra [Validacao.kt](app/src/main/java/Validacao.kt) e procure por `fun email`. Uma função é um trecho de código que realiza uma tarefa. Essa recebe o endereço digitado e informa se o formato foi aceito.
2. Abra [MainActivity.kt](app/src/main/java/MainActivity.kt) e procure por `fun problema`. Ali você encontra a mensagem que orienta a correção. Depois, procure por `root.action("Salvar")` para ver como o aplicativo decide se pode gravar a ficha.
3. Abra [base.sql](app/src/main/assets/base.sql) para conhecer a tabela e as 20 fichas iniciais. Em [v2.sql](app/src/main/assets/v2.sql), veja como a versão 1.1 acrescenta o campo de e-mail e atualiza os exemplos originais.

O [manual de uso](MANUAL.md) traz mais exercícios e instruções para executar os testes.

## Como conferi o funcionamento

O arquivo [Teste.kt](Teste.kt) reúne exemplos que o aplicativo deve aceitar ou recusar. Um deles verifica se a vírgula no lugar do ponto faz o e-mail ser rejeitado. Outros conferem o cálculo do CPF e a posição dos pontos e hífens.

O arquivo [teste.py](teste.py) cria um banco temporário para testar a inclusão, a consulta, a alteração e a exclusão. Também verifica se a atualização preserva uma ficha modificada e mantém excluída uma ficha que já havia sido apagada. Esses testes não alteram os dados do celular.

## Evolução do projeto

| Versão | O que mudou |
|---|---|
| 1.0 | Primeira versão com busca, inclusão, edição, exclusão e 20 fichas de exemplo. |
| 1.1 | Campo de e-mail, cálculo dos dígitos do CPF, formatação automática de CPF e CEP e alertas para orientar a correção. |
| 1.1 comentada | Explicações em português nos arquivos Kotlin para acompanhar o funcionamento de cada bloco de código. |

## Como executar o projeto no computador

Esta parte é para quem deseja criar o aplicativo a partir do código. Se você já tem o aplicativo instalado, pode seguir os exercícios diretamente no celular.

1. Baixe e descompacte o projeto. No Android Studio, escolha **File → Open** e abra a pasta que contém `settings.gradle`.
2. Use o JDK 17 e o Android SDK 35, ferramentas necessárias para preparar o aplicativo. Aguarde o Android Studio sincronizar o projeto.
3. Selecione o módulo `app` e escolha um celular ou emulador com Android 8.0 ou superior. O emulador simula um celular no computador.
4. Clique em **Run** para abrir o aplicativo no dispositivo escolhido.

Para gerar um **APK**, o arquivo de instalação do Android, abra o terminal na pasta do projeto. No Windows, use o PowerShell.

```powershell
.\gradlew.bat assembleDebug
```

No Linux ou macOS, use o seguinte comando.

```bash
bash gradlew assembleDebug
```

O arquivo fica em `app/build/outputs/apk/debug/`. A versão gerada no computador pode ter uma assinatura diferente da que está instalada no celular. Nesse caso, use um emulador para testar sem apagar as fichas existentes.

## Sobre o autor e o Ludus Creative Lab

Sou **[Raimundo Nonato Neves Junior](https://github.com/NonatoNeves)**. Trabalho com audiovisual na Casa Amarela Eusélio Oliveira, da Universidade Federal do Ceará. Minha formação inclui Ciências, Artes Visuais e Ciências Contábeis. Também tenho experiência no ensino de informática e lógica de programação.

O **Ludus Creative Lab** reúne meus projetos de jogos e aplicativos. No Ludus Cadastro, procurei aproximar a experiência de quem preenche uma ficha da experiência de quem aprende a programar essa mesma ficha.

## Autoria e direitos autorais

© 2026 Raimundo Nonato Neves Junior · Ludus Creative Lab.

O projeto está disponível para consulta e estudo, sem licença de código aberto. Para solicitar autorização de uso ou redistribuição do material de minha autoria, entre em contato pelo [meu perfil no GitHub](https://github.com/NonatoNeves). As ferramentas e bibliotecas de terceiros mantêm suas próprias licenças.
