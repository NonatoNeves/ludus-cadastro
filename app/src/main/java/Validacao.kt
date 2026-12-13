/**
 * Cadastro Local V1.1 — Validacao.kt
 * Autoria: Raimundo Nonato Neves Junior
 * Reúne as regras de validação e a formatação de CPF e CEP.
 */

// Usa o mesmo pacote da atividade para que ela possa chamar estas funções diretamente.
package br.ludus.cadastro

// object cria uma única instância compartilhada. As regras não dependem da tela nem do
// banco e podem ser testadas na máquina virtual Java.
object Validacao {
    // Recebe o CPF sem pontuação. O resultado indica apenas se o número passa nas regras
    // matemáticas.
    fun cpf(valor: String): Boolean {
        // Exige exatamente onze algarismos e rejeita sequências em que todos são iguais. Se o
        // formato falhar, o operador || evita avaliar a segunda condição.
        if (!valor.matches(Regex("[0-9]{11}")) || valor.all { it == valor.first() }) return false

        // Os índices começam em zero. Na primeira passagem, n vale 9 e calcula o décimo dígito.
        // Na segunda, n vale 10 e inclui o primeiro verificador na soma.
        for (n in 9..10) {
            // until exclui n. Multiplica os dígitos anteriores pelos pesos de 10 a 2 ou de 11 a 2.
            // sumOf soma os produtos e % 11 obtém o resto da divisão por 11.
            val resto = (0 until n).sumOf { valor[it].digitToInt() * (n + 1 - it) } % 11

            // Restos 0 e 1 produzem o dígito 0. Para os demais, subtrai o resto de 11. Uma
            // divergência com o dígito informado encerra a função imediatamente.
            if (valor[n].digitToInt() != (if (resto < 2) 0 else 11 - resto)) return false
        }

        // Chegar aqui significa que os dois verificadores coincidiram.
        return true
    }

    // A expressão regular da parte anterior ao @ exige grupos de caracteres separados por
    // pontos simples. Assim, não aceita ponto inicial, final ou duplicado.
    private val local = Regex("[a-zA-Z0-9_+%-]+([.][a-zA-Z0-9_+%-]+)*")

    // Cada parte do domínio pode ter de 1 a 63 caracteres. Hífens são permitidos apenas no
    // interior, entre extremidades alfanuméricas.
    private val rotulo = Regex("[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?")

    // Verifica a estrutura de um endereço convencional. A função não confirma a existência
    // da caixa postal.
    fun email(s: String): Boolean {
        // Descarta endereços com mais de 254 caracteres ou sem exatamente uma arroba.
        if (s.length > 254 || s.count { it == '@' } != 1) return false

        // Separa o nome antes da arroba e divide o domínio em partes usando o ponto literal. Em
        // exemplo.com.br, as partes são exemplo, com e br.
        val nome = s.substringBefore('@')
        val partes = s.substringAfter('@').split('.')

        // O operador && exige que todas as regras sejam atendidas. A parte local deve ter de 1
        // a 64 caracteres e seguir a expressão local.
        return nome.length in 1..64 && local.matches(nome) &&

            // Exige ao menos duas partes válidas no domínio e uma terminação de 2 a 63 letras sem
            // acentos. Vírgulas e espaços não passam por esses padrões.
            partes.size >= 2 && partes.all { rotulo.matches(it) } &&
            partes.last().matches(Regex("[a-zA-Z]{2,63}"))
    }

    // Filtra o texto caractere por caractere e preserva os algarismos como texto para
    // manter zeros à esquerda.
    fun digitos(s:String) = s.filter { it in '0'..'9' }

    // buildString monta o resultado gradualmente. O parâmetro cpf seleciona o padrão de CPF
    // quando verdadeiro e o de CEP quando falso.
    fun mascara(s:String,cpf:Boolean):String = buildString {
        // Percorre os dígitos já limpos. i é a posição iniciada em zero e c é o algarismo que
        // será escrito.
        digitos(s).forEachIndexed { i,c ->

            // Antes do quarto e do sétimo algarismos do CPF, acrescenta um ponto.
            if (cpf && (i==3 || i==6)) append('.')

            // Insere o hífen antes do décimo algarismo do CPF ou do sexto do CEP.
            if (i == (if(cpf) 9 else 5)) append('-')

            // Escreve o algarismo após o separador, se houver. Assim, uma entrada parcial não
            // termina com pontuação automática.
            append(c)
        }
    }
}
