# Manual do Ludus Cadastro 1.1

## Criar e localizar uma ficha

Toque em **Novo cadastro**. Apenas o nome completo é obrigatório. Para testar, use o nome Marina Exemplo e o e-mail marina@example.com. Preencha sobrenome, nome social e RG se desejar.

No endereço, selecione Rua, Avenida ou Travessa. Preencha logradouro, número, complemento, bairro, CEP, cidade e UF. Toque em **Salvar**. Digite parte do nome na busca e toque no cartão para abrir a ficha.

## Regras do formulário

| Campo | O que observar |
|---|---|
| CPF | Quando preenchido, exige 11 dígitos, dois verificadores corretos e um número ainda não cadastrado. Rejeita sequências de dígitos iguais. |
| E-mail | Aceita formatos convencionais como marina@example.com. Rejeita vírgulas, espaços e pontos consecutivos. |
| CEP | Quando preenchido, exige oito dígitos. A máscara insere o hífen. |

Se houver erro, toque em **Corrigir** para retornar ao primeiro campo inválido. Ao sair de uma ficha alterada, escolha entre continuar editando e descartar as mudanças.

## Conferir alteração e exclusão

1. Abra Marina Exemplo, altere a cidade para Fortaleza e salve.
2. Feche e abra o aplicativo. Pesquise Marina e confira a cidade.
3. Role até **Excluir cadastro** e escolha **Cancelar**. A ficha deve permanecer disponível.
4. Repita a operação e confirme a exclusão. A ficha não será recriada ao reabrir o aplicativo.

Desinstalar o aplicativo apaga o banco local. A atualização da versão 1.0 preserva fichas personalizadas. Um CPF antigo inválido precisa ser corrigido ou removido ao editar a ficha.

## Testes independentes

Na raiz do projeto, com Python 3, JDK e o compilador Kotlin instalados, execute os comandos a seguir. O teste do SQLite usa uma base em memória. Os dois programas devem imprimir OK.

```sh
python teste.py
kotlinc app/src/main/java/Validacao.kt Teste.kt -include-runtime -d testes.jar
java -jar testes.jar
```

Os testes não simulam toques nem verificam o desenho das telas.
