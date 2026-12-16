package dadosGerais;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento {
		
	
	INDICE_COLUNA_ESTABELECIMENTO(0, 0, "Estabelecimento", "String", ""),
	INDICE_COLUNA_ESPECIALIDADE(1, 1, "Especialidade", "String", ""),
	INDICE_COLUNA_SUBESPECIALIDADE(2, 2, "Subespecialidade", "String", ""),
	INDICE_COLUNA_PROCEDIMENTO(3, 3, "Subespecialidade", "String", ""),
	INDICE_COLUNA_REALIZADOS(4, 4, "Realizados", "Integer", ""),
	INDICE_COLUNA_REALIZADOS_POR_TEMPO_DE_ESPERA(5, 5, "Realizados acima do Tempo Médio de Espera", "Integer", ""),
	INDICE_COLUNA_PACIENTES_NA_FILA(6, 6, "Pacientes na Fila", "Integer", ""),
	INDICE_COLUNA_TEMPO_MEDIO_DE_ESPERA(7, 7, "Tempo Médio de Espera", "Integer", ""),
	INDICE_COLUNA_TEMPO_MAXIMO_DE_ESPERA(8, 8, "Tempo Máximo de Espera", "Integer", ""),
	INDICE_COLUNA_SITUACAO_TEMPO_MEDIO_DE_ESPERA(9, 9, "Situação Tempo Médio de Espera", "String", ""),
	INDICE_COLUNA_SITUACAO_TEMPO_MAXIMO_DE_ESPERA(10, 10, "Situação Tempo Médio de Espera", "String", ""),
	
	INDICE_COLUNA_DESCRITIVO_CIRURGIAS_REALIZADAS(11, 0, "Tempo de Espera", "Integer", ""),
	
	INDICE_COLUNA_DESCRITIVO_CIRURGIAS_NAO_REALIZADAS(12, 0, "Tempo de Espera", "Integer", ""),
	
	INDICE_COLUNA_DESCRITIVO_COMPLEMENTOS(13, 0, "Tempo de Espera", "Integer", ""),
	
	NOME_PLANILHA_ANALISE(30, 1, "Análise", "", ""),
	NOME_PLANILHA_CIRURGIAS_REALIZADAS(31, 1, "Cirurgias Realizadas", "", ""),
	NOME_PLANILHA_CIRURGIAS_NAO_REALIZADAS(32, 1, "Cirurgias Não Realizadas", "", ""),
	NOME_PLANILHA_COMPLEMENTOS(33, 1, "Complementos", "", ""),
	
	LINHA_INICIAL_PLANILHA_ANALISE(34, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	LINHA_INICIAL_PLANILHA_CIRURGIAS_REALIZADAS(35, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	LINHA_INICIAL_PLANILHA_CIRURGIAS_NAO_REALIZADAS(36, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	LINHA_INICIAL_PLANILHA_COMPLEMENTOS_TEMPO_DE_ESPERA(37, 0, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	LINHA_INICIAL_PLANILHA_COMPLEMENTOS_CIRURGIAS_REALIZADOS_COM_MAIOR_TEMPO_DE_ESPERA(38, 2, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	
	EXTENSAO_ARQUIVO_RELATORIO_BAIXADO(39, 0, "xlsx", "", ""),
	
	MASCARA_QUANTIDADE_FILAS(50, 0, "@QTDEFILASREALIZADAS@", "", ""),
	MASCARA_QUANTIDADE_CIRURGIAS_REALIZADAS(51, 0, "@QTDECIRURGIASREALIZADAS@", "", ""),
	MASCARA_DESCRICAO_PROCEDIMENTO(52, 0, "@PROCEDIMENTO@", "", ""),
	MASCARA_PACIENTES_NA_FILA(53, 0, "@PACIENTESNAFILA@", "", ""),
	MASCARA_PLURAL_LETRA_S_PACIENTES(54, 0, "@PLURALLETRASPACIENTES@", "", ""),
	MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS(55, 0, "@PLURALLETRASPROCEDIMENTOS@", "", ""),
	MASCARA_PLURAL_LETRA_S_TEMPO_MEDIO(56, 0, "@PLURALLETRASTEMPOMEDIO@", "", ""),
	MASCARA_PLURAL_LETRA_S_TEMPO_MAXIMO(57, 0, "@PLURALLETRASTEMPOMAXIMO@", "", ""),
	MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_TOTAL(58, 0, "@PLURALLETRASCIRURGIAREALIZADATOTAL@", "", ""),
	MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO(59, 0, "@PLURALLETRASCIRURGIAREALIZADAPROCEDIMENTO@", "", ""),
	MASCARA_MEDIA_DIAS_DE_ESPERA(60, 0, "@MEDIADIASDEESPERA@", "", ""),
	MASCARA_MAXIMO_DIAS_DE_ESPERA(61, 0, "@MAXIMODIASDEESPERA@", "", ""),
	MASCARA_TOTAL_REALIZADO(62, 0, "@TOTALREALIZADO@", "", ""),
	MASCARA_TOTAL_REALIZADO_NO_TEMPO(63, 0, "@TOTALREALIZADONOTEMPO@", "", ""),
	MASCARA_PORCENTAGEM_REALIZADA(64, 0, "@PORCENTAGEMREALIZADA@", "", ""),
	MASCARA_QUANTIDADE_PROCEDIMENTOS(65, 0, "@QUANTIDADEPROCEDIMENTOS@", "", ""),
	MASCARA_QUANTIDADE_ANALISADA(66, 0, "@QUANTIDADEANALISADA@", "", ""),
	MASCARA_MES_ANO_ANTERIOR(67, 0, "@MESANTERIOR@", "", ""),
	MASCARA_MES_ANO_ATUAL(68, 0, "@MESATUAL@", "", ""),
	MASCARA_ESTABELECIMENTO(69, 0, "@ESTABELECIMENTO@", "", ""),
	MASCARA_TIPO_FILA(70, 0,"@TIPOFILA@", "", ""),
	MASCARA_SITUACAO_TEMPO_MEDIO_DE_ESPERA(71, 0, "@MASCARASITUACAOTEMPOMEDIODEESPERA@", "", ""),
	MASCARA_SITUACAO_TEMPO_MAXIMO_DE_ESPERA(72, 0, "@MASCARASITUACAOTEMPOMAXIMODEESPERA@", "", ""),
	
	TEXTO_CIRURGIA(73, 0, "cirurgia", "", ""),
	TEXTO_ENTREGA(74, 0, "entrega", "", ""),
	
	TEXTO_AUMENTOU(75, 0, "AUMENTOU", "", ""),
	TEXTO_DIMINUIU(76, 0, "DIMINUIU", "", ""),
	TEXTO_MANTEVE(77, 0, "MANTEVE", "", ""),
	
	TEXTO_RESUMO_CIRURGIAS_NAO_REALIZADAS(78, 0, "No mês de referência, não foi realizada nenhuma " + MASCARA_TIPO_FILA.getDescricao() + " em " + MASCARA_QUANTIDADE_FILAS.getDescricao() + " procedimento" + MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao() + " entre os " + MASCARA_QUANTIDADE_ANALISADA.getDescricao() + " com maior tempo de espera apontados no mês anterior:", "", ""),
	TEXTO_ITEM_CIRURGIAS_NAO_REALIZADAS(79, 0, MASCARA_DESCRICAO_PROCEDIMENTO.getDescricao() + " - esta fila tem " + MASCARA_PACIENTES_NA_FILA.getDescricao() + " usuário" + MASCARA_PLURAL_LETRA_S_PACIENTES.getDescricao() + ", com tempo médio de " + MASCARA_MEDIA_DIAS_DE_ESPERA.getDescricao() + " dia" + MASCARA_PLURAL_LETRA_S_TEMPO_MEDIO.getDescricao() + " e com até " + MASCARA_MAXIMO_DIAS_DE_ESPERA.getDescricao() + " dia" + MASCARA_PLURAL_LETRA_S_TEMPO_MAXIMO.getDescricao() + " de espera.", "", ""),

	TEXTO_RESUMO_CIRURGIAS_REALIZADAS(80, 0, "Do total de " + MASCARA_TIPO_FILA.getDescricao() + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_TOTAL.getDescricao() + " realizada" + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_TOTAL.getDescricao() + " (" + MASCARA_TOTAL_REALIZADO.getDescricao() + "), foi possível observar a realização de apenas " + MASCARA_QUANTIDADE_CIRURGIAS_REALIZADAS.getDescricao() + " (" + MASCARA_PORCENTAGEM_REALIZADA.getDescricao() + "%) procedimentos nas filas com maior tempo de espera, conforme relacionado na anexo CODIGO_DOCUMENTO_SEI e descrito a seguir:", "", ""),
	TEXTO_ITEM_CIRURGIAS_REALIZADAS(81, 0, MASCARA_DESCRICAO_PROCEDIMENTO.getDescricao() + " - " + MASCARA_QUANTIDADE_CIRURGIAS_REALIZADAS.getDescricao() + " " + MASCARA_TIPO_FILA.getDescricao() + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao() + " realizada" + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao() + ".", "", ""),
	
	TEXTO_SEM_REDUCAO_TEMPO_MEDIO_DE_ESPERA(82, 0, "NÃO HOUVE DIMINUIÇÃO DO TEMPO MÉDIO DE ESPERA NOS PROCEDIMENTOS", "", ""),
	TEXTO_SEM_REDUCAO_TEMPO_MAXIMO_DE_ESPERA(83, 0, "NÃO HOUVE DIMINUIÇÃO DO TEMPO MÁXIMO DE ESPERA NOS PROCEDIMENTOS", "", ""),

	TEXTO_COM_REDUCAO_TEMPO_MEDIO_DE_ESPERA(84, 0, "HOUVE diminuição do tempo médio de espera em " + MASCARA_QUANTIDADE_PROCEDIMENTOS.getDescricao() + " procedimento" + MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao(), "", ""),
	TEXTO_COM_REDUCAO_TEMPO_MAXIMO_DE_ESPERA(85, 0, "HOUVE diminuição do tempo máximo de espera em " + MASCARA_QUANTIDADE_PROCEDIMENTOS.getDescricao() + " procedimento" + MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao() , "", ""),
	
	TEXTO_TEMPO_ESPERA(86, 0, "Ao comparar o tempo de espera dos " + MASCARA_QUANTIDADE_ANALISADA.getDescricao() + " procedimentos com maior tempo de espera do relatório de " + MASCARA_MES_ANO_ATUAL.getDescricao() + " em relação ao relatório de " + MASCARA_MES_ANO_ANTERIOR.getDescricao() + ", " + MASCARA_SITUACAO_TEMPO_MEDIO_DE_ESPERA.getDescricao() + " e " + MASCARA_SITUACAO_TEMPO_MAXIMO_DE_ESPERA.getDescricao() + ".", "", ""),
	
	TEXTO_CIRURGIAS_REALIZADAS_NO_TEMPO(87, 0, "Ainda, conforme retratado no anexo DOCUMENTO_SEI foi observado que, das " + MASCARA_TOTAL_REALIZADO.getDescricao() + " " + MASCARA_TIPO_FILA.getDescricao() + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao() + " realizada" + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao() + " no mês, " + MASCARA_TOTAL_REALIZADO_NO_TEMPO.getDescricao() + " procedimento" + MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao() + " foram em usuários que aguardavam em fila há tempo igual ou superior à media do tempo de espera. Em todos os demais casos, os procedimentos foram realizados em usuários com espera inferior à média de tempo de espera e muito inferior ao tempo máximo de espera para a realização do mesmo procedimento no " + MASCARA_ESTABELECIMENTO.getDescricao() + ".", "", ""),
	
	QUANTIDADE_MAXIMA_ANALISE(88, 10, "Quantidade máxima de análise", "", "");
	

	private int idUnico;
	private int indice;
	private String descricao;
	private String tipo;
	private String formato;
			
	ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento(int idUnico, int indice, String descricao, String tipo, String formato)
	{
		this.setIdUnico(idUnico);
		this.setIndice(indice);
		this.setDescricao(descricao);
		this.setTipo(tipo);
		this.setFormato(formato);
	}

	public int getIndice() {
		return indice;
	}

	public void setIndice(int indice) {
		this.indice = indice;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public int getIdUnico() {
		return idUnico;
	}

	public void setIdUnico(int idUnico) {
		this.idUnico = idUnico;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getFormato() {
		return formato;
	}

	public void setFormato(String formato) {
		this.formato = formato;
	}	
	
    private static final Map<Integer, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento> POR_ID_UNICO =
        Arrays.stream(values()).collect(Collectors.toUnmodifiableMap(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento::getIdUnico, Function.identity()));

    public static ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento poIdUnico(int idUnico) {
        return POR_ID_UNICO.get(idUnico); // pode retornar null se não existir
    }

}
