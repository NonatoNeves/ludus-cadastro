/**
 * Cadastro Local V1.1 — MainActivity.kt
 * Autoria: Raimundo Nonato Neves Junior
 * Gerencia o banco SQLite, a lista de pessoas e o formulário de cadastro.
 */

// O pacote reúne as classes do aplicativo. Validacao pertence ao mesmo pacote.
package br.ludus.cadastro

// As importações trazem os componentes de tela, acesso ao SQLite, desenho, eventos de
// texto e normalização de caracteres usados abaixo.
import android.app.*
import android.content.*
import android.database.sqlite.*
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.*
import android.widget.*
import android.text.*
import java.text.Normalizer

// Base centraliza a abertura de cadastro.db. O número 2 identifica a versão do esquema
// que o Android compara à versão gravada no aparelho.
class Base(val ctx:Context):SQLiteOpenHelper(ctx,"cadastro.db",null,2){
 // Na primeira abertura, cria a tabela e os exemplos. Em seguida aplica a mesma
 // atualização usada pelos aparelhos que já tinham a versão anterior.
 override fun onCreate(db:SQLiteDatabase){
  executar(db,"base.sql")
  executar(db,"v2.sql")
 }

 // Lê um arquivo de assets como texto. Cada linha precisa conter um comando SQL
 // completo. useLines fecha o leitor ao terminar, inclusive em caso de erro.
 private fun executar(db:SQLiteDatabase,arquivo:String){
  ctx.assets.open(arquivo).bufferedReader().useLines { lines -> lines.forEach { db.execSQL(it) } }
 }

 // Ao abrir uma base anterior à versão 2, executa a migração que inclui o e-mail e
 // atualiza os exemplos intactos, sem recriar a tabela.
 override fun onUpgrade(db:SQLiteDatabase,old:Int,new:Int){ if(old<2) executar(db,"v2.sql") }
}

// A atividade alterna entre lista e formulário. Cada tela é montada em Kotlin e
// substitui o conteúdo da mesma janela.
class MainActivity:Activity(){
 // lazy cria o auxiliar no primeiro acesso. A propriedade db pede a ele uma conexão que
 // permita leitura e gravação.
 private val helper by lazy { Base(this) }
 private val db get()=helper.writableDatabase

 // keys contém as colunas e labels os títulos apresentados. O mesmo índice liga os dois
 // conjuntos. Por exemplo, 4 identifica o CPF e 13 o e-mail.
 private val keys="nome sobrenome social rg cpf tipo logradouro numero complemento bairro cep cidade uf email".split(" ")
 private val labels="Nome completo *|Sobrenome|Nome social|RG|CPF|Tipo de logradouro|Logradouro|Número|Complemento|Bairro|CEP|Cidade|Estado (UF)|E-mail".split("|")

 // Cores compartilhadas pelos títulos, textos e botões.
 private val teal=Color.parseColor("#006D62")
 private val ink=Color.parseColor("#172F46")

 // query guarda a busca. current vale -1 na lista, 0 na inclusão e o identificador da
 // pessoa na edição.
 private var query=""
 private var current=-1L

 // Converte medidas independentes de densidade em pixels conforme a tela do aparelho.
 private fun dp(n:Int)=(resources.displayMetrics.density*n).toInt()

 // Cria um recipiente que empilha os componentes de cima para baixo.
 private fun box()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}

 // Esta extensão de LinearLayout cria um texto, ajusta a aparência e o adiciona à tela.
 // also devolve o próprio TextView para permitir alterações posteriores.
 private fun LinearLayout.label(s:String,size:Int=15,color:Int=ink)=TextView(context).also{
  it.text=s; it.textSize=size.toFloat(); it.setTextColor(color); it.setPadding(0,dp(6),0,dp(4)); addView(it)
 }

 // Cria um botão reutilizável. O parâmetro click recebe a função que será executada
 // quando alguém tocar no botão.
 private fun LinearLayout.action(s:String,color:Int=teal,click:()->Unit){
  // apply configura o botão antes de inseri-lo. A largura -1 ocupa o espaço disponível e
  // a altura é de 50 dp.
  addView(Button(context).apply{
   text=s; isAllCaps=false; setTextColor(Color.WHITE); textSize=16f

   // Desenha um fundo com a cor escolhida e cantos arredondados.
   background=GradientDrawable().apply{cornerRadius=dp(12).toFloat();setColor(color)}

   // Repassa o toque à função fornecida por quem criou o botão.
   setOnClickListener{click()}
  },LinearLayout.LayoutParams(-1,dp(50)).apply{topMargin=dp(10)})
 }

 // Monta a parte comum das telas e devolve o recipiente para receber o conteúdo
 // específico.
 private fun page(title:String):LinearLayout{
  val root=box()
  root.setBackgroundColor(Color.parseColor("#F1F6F7"))

  // Quando o Android informa o espaço ocupado pelas barras do sistema, soma essas medidas
  // às margens internas para proteger o conteúdo.
  root.setOnApplyWindowInsetsListener{v,i->
   v.setPadding(dp(18)+i.systemWindowInsetLeft,dp(10)+i.systemWindowInsetTop,dp(18)+i.systemWindowInsetRight,dp(8)+i.systemWindowInsetBottom); i
  }

  // Insere a identificação e o título, depois torna esta estrutura a tela visível.
  root.label("LUDUS    /    CADASTRO LOCAL",12,teal)
  root.label(title,27).paint.isFakeBoldText=true
  setContentView(root)
  return root
 }

 // A área de rolagem recebe o espaço vertical restante pelo peso 1. O chamador recebe a
 // coluna interna para adicionar os itens que vão rolar.
 private fun LinearLayout.scroll():LinearLayout{
  val body=box()
  addView(ScrollView(context).apply{addView(body)},LinearLayout.LayoutParams(-1,0,1f))
  return body
 }

 // Para comparar textos, converte para minúsculas, separa os acentos das letras e remove
 // tudo fora de a-z e 0-9. Assim, João e joao têm a mesma chave de busca.
 private fun clean(s:String)=Normalizer.normalize(s.lowercase(),Normalizer.Form.NFD).replace(Regex("[^a-z0-9]"),"")

 // Reconstrói a lista a partir do banco sempre que o usuário retorna à tela inicial.
 private fun home(){
  current=-1
  val root=page("Pessoas")

  // Restaura o termo pesquisado e reserva áreas para a contagem e os resultados.
  val search=EditText(this).apply{hint="Buscar por nome, CPF, RG ou e-mail";textSize=16f;setSingleLine();setText(query)}
  root.addView(search)
  val count=root.label("",14,teal)
  val list=root.scroll()

  // O identificador zero abre uma ficha vazia para inclusão.
  root.action("+   Novo cadastro"){form(0)}

  // Guarda cada pessoa como um par formado pelo identificador e uma lista de valores.
  val rows=mutableListOf<Pair<Long,List<String>>>()

  // Consulta as pessoas em ordem de nome. use fecha o cursor depois da leitura.
  db.rawQuery("SELECT * FROM pessoas ORDER BY nome COLLATE NOCASE",null).use{c->

   // Avança uma linha por vez. A primeira coluna é o ID. As demais são lidas pelo nome em
   // keys e valores nulos são apresentados como texto vazio.
   while(c.moveToNext()) rows.add(c.getLong(0) to keys.map{c.getString(c.getColumnIndexOrThrow(it)).orEmpty()})
  }

  // Refaz apenas os cartões usando os dados já carregados, sem consultar o banco a cada
  // tecla.
  fun draw(){
   list.removeAllViews()
   val q=clean(query)

   // filter mantém uma pessoa quando pelo menos um campo contém a busca normalizada. Uma
   // busca vazia inclui todas as pessoas.
   val matches=rows.filter{r->r.second.any{clean(it).contains(q)}}
   count.text=if(matches.isEmpty()) "Nenhum cadastro encontrado" else "${matches.size} de ${rows.size} cadastros"

   // Para cada resultado, separa o par em id e valores e cria um cartão branco.
   for((id,v) in matches){
    val card=box()
    card.background=GradientDrawable().apply{setColor(Color.WHITE);cornerRadius=dp(14).toFloat()}
    card.setPadding(dp(14),dp(6),dp(14),dp(8))

    // Mostra o nome em destaque e reúne nome social, cidade e UF, omitindo itens vazios.
    card.label(v[0],18).paint.isFakeBoldText=true
    card.label(listOf(v[2],v[11],v[12]).filter{it.isNotEmpty()}.joinToString("  ·  ")+"    ›",14,teal)

    // O toque abre a ficha com os dados da pessoa. A margem inferior separa cartões
    // vizinhos.
    card.setOnClickListener{form(id,v)}
    list.addView(card,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(8)})
   }
  }

  // TextWatcher acompanha a edição da busca. A filtragem acontece depois que o texto
  // muda.
  search.addTextChangedListener(object:TextWatcher{
   // Antes da edição não é necessário guardar a posição nem o texto anterior.
   override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}

   // Registra o texto final e atualiza os resultados imediatamente.
   override fun afterTextChanged(s:Editable?){query=s.toString();draw()}

   // A fase intermediária fica vazia para evitar uma segunda atualização.
   override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}
  })

  // Exibe os resultados iniciais mesmo antes de o usuário digitar.
  draw()
 }

 // Abre a ficha para inclusão ou edição. Sem dados recebidos, cria um texto vazio para
 // cada coluna.
 private fun form(id:Long,data:List<String> = List(keys.size){""}){
  current=id
  val root=page(if(id==0L)"Novo cadastro" else "Editar cadastro")
  val body=root.scroll()

  // Guarda referências aos controles na ordem das colunas. A ordem visual coloca o e-mail
  // logo depois do CPF, mantendo o índice 13.
  val fields=Array<View>(labels.size){View(this)}
  val ordem=listOf(0,1,2,3,4,13,5,6,7,8,9,10,11,12)

  // Percorre a ordem visual e acrescenta os títulos das seções antes do nome e do tipo de
  // logradouro.
  ordem.forEach{i->
   val name=labels[i]
   if(i==0 || i==5)body.label(if(i==0)"DADOS PESSOAIS" else "ENDEREÇO",14,teal)
   body.label(name,14)

   // Tipo de logradouro e UF usam listas de opções. O travessão representa uma UF ainda
   // não escolhida.
   val field=if(i==5 || i==12){
    val options=if(i==5) listOf("Rua","Avenida","Travessa") else "— AC AL AP AM BA CE DF ES GO MA MT MS MG PA PB PR PE PI RJ RN RS RO RR SC SP SE TO".split(" ")

    // O adaptador transforma as opções em itens do seletor. Seleciona o valor salvo ou a
    // primeira opção quando não encontra correspondência.
    Spinner(this).apply{
     adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,options)
     setSelection(options.indexOf(data[i]).coerceAtLeast(0))
     minimumHeight=dp(48)
    }

   // Os demais campos usam caixas de texto de uma linha.
   }else EditText(this).apply{
    setSingleLine()

    // CPF e CEP abrem o teclado numérico e permitem os sinais usados pelas máscaras.
    if(i==4 || i==10){keyListener=android.text.method.DigitsKeyListener.getInstance("0123456789.-");setRawInputType(InputType.TYPE_CLASS_NUMBER);hint=if(i==4)"11 dígitos" else "8 dígitos"}

    // Solicita ao Android um teclado adequado para digitar e-mails e mostra um exemplo.
    if(i==13){
     inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
     hint="nome@exemplo.com.br"
    }

    // Preenche o valor inicial antes de ligar os observadores, evitando tratar a abertura
    // da ficha como digitação.
    setText(if(i==4 || i==10) Validacao.mascara(data[i],i==4) else data[i])
    if(i==4 || i==10 || i==13) observar(this,i)
   }

   // Insere o controle na tela e guarda sua referência pelo índice da coluna.
   body.addView(field)
   fields[i]=field
  }

  // Lê a ficha na ordem do banco. Nos seletores, converte o travessão em texto vazio.
  fun values()=fields.map{if(it is Spinner)it.selectedItem.toString().removePrefix("—") else {
    val raw=(it as EditText).text.toString()

    // Retira a máscara do CPF e do CEP. Preserva espaços no e-mail para detectar erros e
    // remove espaços das extremidades dos outros textos.
    when(fields.indexOf(it)){4,10->Validacao.digitos(raw);13->raw;else->raw.trim()}
   }}

  // Guarda os valores iniciais para detectar mudanças mesmo que o usuário volte a
  // escrever o conteúdo original.
  val initial=values()

  // Se nada mudou, retorna à lista. Caso contrário, só abandona a edição após
  // confirmação.
  cancel={if(values()==initial)home() else AlertDialog.Builder(this).setMessage("Descartar as alterações?").setNegativeButton("Continuar editando",null).setPositiveButton("Descartar"){_,_->home()}.show()}

  // Apenas uma pessoa já gravada pode ser excluída.
  if(id>0)body.action("Excluir cadastro",Color.parseColor("#AA3242")){
   // Mostra o nome na confirmação. Ao confirmar, substitui o marcador ? pelo ID da pessoa
   // e exclui somente essa linha antes de voltar à lista.
   AlertDialog.Builder(this).setMessage("Excluir ${data[0]} definitivamente?").setNegativeButton("Cancelar",null).setPositiveButton("Excluir"){_,_->db.delete("pessoas","id=?",arrayOf(id.toString()));home()}.show()
  }

  // Ao tocar em Salvar, lê os campos e verifica os dados antes de escrever no banco.
  root.action("Salvar"){
   val v=values()

   // Destaca o campo com problema e exibe a explicação em uma caixa de diálogo.
   fun error(i:Int,msg:String){
    val input=fields[i] as EditText
    input.requestFocus()
    input.error=msg

    // O botão Corrigir devolve o foco ao campo e posiciona o cursor no final do texto.
    AlertDialog.Builder(this).setTitle("Confira o campo "+labels[i].removeSuffix(" *"))
     .setMessage(msg).setPositiveButton("Corrigir"){_,_->input.requestFocus();input.setSelection(input.length())}.show()
   }

   // Verifica nome, CPF, e-mail e CEP nessa ordem. mapNotNull conserva apenas os pares de
   // índice e mensagem que representam erros.
   val erros=listOf(0,4,13,10).mapNotNull{i->problema(i,v[i])?.let{i to it}}

   // Marca todos os campos inválidos. return@action encerra apenas a ação de salvar após
   // mostrar o primeiro problema.
   erros.forEach{(i,msg)->(fields[i] as EditText).error=msg}
   if(erros.isNotEmpty())return@action error(erros.first().first,erros.first().second)

   // ContentValues associa cada coluna ao valor correspondente. CPF vazio vira NULL para
   // permitir vários cadastros sem CPF na coluna de valores únicos.
   val cv=ContentValues()
   keys.forEachIndexed{i,k->if(i==4 && v[i].isEmpty())cv.putNull(k) else cv.put(k,v[i])}

   // Tenta gravar a ficha. O ID zero indica inserção. Na edição, o parâmetro do filtro
   // id=? limita a mudança à pessoa escolhida.
   try{
    if(id==0L)db.insertOrThrow("pessoas",null,cv) else db.update("pessoas",cv,"id=?",arrayOf(id.toString()))

    // Após gravar, limpa a busca, recarrega a lista e exibe uma confirmação breve.
    query=""; home()
    Toast.makeText(this,"Cadastro salvo",Toast.LENGTH_SHORT).show()

   // A interface interpreta uma violação de restrição do SQLite como CPF duplicado e
   // mantém a ficha aberta para correção.
   }catch(e:SQLiteConstraintException){error(4,"CPF já cadastrado")}
  }

  // O botão da tela usa a mesma verificação de alterações que o comando Voltar do
  // Android.
  root.action("Voltar",ink){cancel()}
 }

 // when avalia as regras em sequência. A primeira condição verdadeira fornece a
 // mensagem. O resultado null significa que não há erro.
 private fun problema(i:Int,s:String):String?=when{
  // Verifica primeiro o nome obrigatório. Os outros campos podem ficar vazios.
  i==0 && s.isBlank()->"Informe o nome completo."
  s.isEmpty()->null

  // Para CPF preenchido, confere o tamanho antes de calcular os dígitos verificadores.
  i==4 && s.length!=11->"O CPF deve ter 11 dígitos."
  i==4 && !Validacao.cpf(s)->"CPF inválido. Confira os dígitos. Sequências com todos os números iguais também são inválidas."

  // Verifica a sintaxe do e-mail e a quantidade de dígitos do CEP, sem consultar serviços
  // externos.
  i==13 && !Validacao.email(s)->"Use o formato nome@exemplo.com.br. Separe as partes do domínio com pontos. Evite vírgulas, espaços e pontos consecutivos."
  i==10 && s.length!=8->"O CEP deve ter 8 dígitos."
  else->null
 }

 // Instala os eventos de edição e de saída do campo. O índice informa qual regra e
 // máscara usar.
 private fun observar(input:EditText,i:Int){
  // O observador mantém o texto anterior e uma trava para que a própria formatação não
  // provoque uma sequência de chamadas recursivas.
  input.addTextChangedListener(object:TextWatcher{
   var alterando=false
   var anterior=""

   // Guarda o conteúdo anterior somente se a mudança não foi feita pela máscara.
   override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){if(!alterando)anterior=s.toString()}

   // A fase intermediária não modifica o campo. A formatação aguarda a edição terminar.
   override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}

   // Após a mudança, ignora a chamada provocada pela própria substituição de texto.
   override fun afterTextChanged(s:Editable){
    if(alterando)return
    val raw=s.toString()

    // Apenas CPF e CEP recebem máscara. Limita a posição do cursor ao tamanho real da
    // entrada.
    if(i!=13){
     val pos=input.selectionStart.coerceIn(0,raw.length)
     val fmt=Validacao.mascara(raw,i==4)

     // Evita substituir texto idêntico e respeita a exclusão manual de um separador que a
     // máscara recolocaria imediatamente.
     if(fmt!=raw && !(raw.length<anterior.length && fmt==anterior)){
      // Ativa a trava, aplica a máscara e calcula a nova posição do cursor formatando apenas
      // o trecho à esquerda dele. Depois libera a trava.
      alterando=true
      s.replace(0,s.length,fmt)
      input.setSelection(Validacao.mascara(raw.take(pos),i==4).length.coerceAtMost(fmt.length))
      alterando=false
     }
    }

    // Valida o e-mail a cada edição. Para CPF e CEP, espera a quantidade esperada de
    // dígitos antes de exibir erros durante a digitação.
    val valor=if(i==13)raw else Validacao.digitos(raw)
    input.error=if(i==13 || valor.length >= (if(i==4)11 else 8)) problema(i,valor) else null
   }
  })

  // Ao sair do campo, valida também entradas incompletas que ainda não geraram aviso
  // durante a digitação.
  input.setOnFocusChangeListener{_,focus->if(!focus){
   val raw=input.text.toString()
   input.error=problema(i,if(i==13)raw else Validacao.digitos(raw))
  }}
 }

 // Guarda a ação de cancelamento da ficha atual. Antes de abrir uma ficha, a função está
 // vazia.
 private var cancel:()->Unit={}

 // Na lista, delega Voltar ao Android. No formulário, verifica se há alterações a
 // descartar.
 override fun onBackPressed(){if(current<0)super.onBackPressed() else cancel()}

 // O Android chama onCreate ao criar a atividade. Inicializa a classe base e abre a
 // lista.
 override fun onCreate(state:Bundle?){super.onCreate(state);home()}

 // Ao destruir a atividade, fecha o auxiliar do banco e conclui o encerramento da
 // janela.
 override fun onDestroy(){helper.close();super.onDestroy()}
}
