/**
 * Cadastro Local V1.1 — Teste.kt
 * Autoria: Raimundo Nonato Neves Junior
 * Executa verificações independentes da interface Android.
 */

// Importa o objeto de validação com o apelido V para chamar as mesmas funções usadas
// pelo aplicativo.
import br.ludus.cadastro.Validacao as V

// A execução começa em main. Cada check exige um resultado verdadeiro. Se a condição
// falhar, uma exceção interrompe o teste na linha correspondente.
fun main(){
 // Percorre exemplos aceitos, incluindo domínio com várias partes, sinal de mais e
 // hífen.
 for(s in listOf("nome@exemplo.com.br","a.b+tag@meu-site.org","teste01@example.com")) check(V.email(s))

 // O sinal ! inverte o resultado. O teste passa se cada endereço malformado for
 // rejeitado, inclusive nos casos de vírgula, espaço ou ponto duplicado.
 for(s in listOf("a@b,com","a@b;com","a@b:com","a@@b.com","a@b","a..b@c.com","a@b..com","a@-b.com","a @b.com","a@b.com.",".a@b.com","a@b_com.br","a@b/com")) check(!V.email(s))

 // Usa um CPF com verificadores conhecidos para confirmar que o cálculo aceita um
 // exemplo matematicamente válido.
 check(V.cpf("12345678909"))

 // Verifica a rejeição de dígitos incorretos, de sequências repetidas e de uma entrada
 // curta.
 for(s in listOf("12345678900","00000000000","11111111111","123")) check(!V.cpf(s))

 // Com true, compara a máscara de CPF com o texto esperado, incluindo os dois pontos
 // separadores e o hífen.
 check(V.mascara("12345678909",true)=="123.456.789-09")

 // Com false, confere a posição do hífen na máscara de CEP.
 check(V.mascara("60000000",false)=="60000-000")

 // A mensagem OK só aparece quando todas as verificações anteriores passam.
 println("OK")
}
