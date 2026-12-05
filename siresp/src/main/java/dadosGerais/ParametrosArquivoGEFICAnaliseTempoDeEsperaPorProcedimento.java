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
	
	INDICE_COLUNA_DESCRITIVO_CIRURGIAS_REALIZADAS(9, 0, "Tempo de Espera", "Integer", ""),
	
	INDICE_COLUNA_DESCRITIVO_CIRURGIAS_NAO_REALIZADAS(10, 0, "Tempo de Espera", "Integer", ""),
	
	NOME_PLANILHA_ANALISE(40, 1, "Análise", "", ""),
	NOME_PLANILHA_CIRURGIAS_REALIZADAS(41, 1, "Cirurgias Realizadas", "", ""),
	NOME_PLANILHA_CIRURGIAS_NAO_REALIZADAS(42, 1, "Cirurgias Não Realizadas", "", ""),
	
	LINHA_INICIAL_PLANILHA_ANALISE(43, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	LINHA_INICIAL_PLANILHA_CIRURGIAS_REALIZADAS(44, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	LINHA_INICIAL_PLANILHA_CIRURGIAS_NAO_REALIZADAS(45, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	
	EXTENSAO_ARQUIVO_RELATORIO_BAIXADO(46, 0, "xlsx", "", ""),
	
	MASCARA_QUANTIDADE_FILAS(50, 0, "@QTDEFILASREALIZADAS@", "", ""),
	MASCARA_QUANTIDADE_CIRURGIAS_REALIZADAS(51, 0, "@QTDECIRURGIASREALIZADAS@", "", ""),
	MASCARA_DESCRICAO_PROCEDIMENTO(52, 0, "@PROCEDIMENTO@", "", ""),
	MASCARA_PACIENTES_NA_FILA(53, 0, "@PACIENTESNAFILA@", "", ""),
	MASCARA_PLURAL_LETRA_S_PACIENTES(54, 0, "@PLURALLETRASPACIENTES@", "", ""),
	MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS(55, 0, "@PLURALLETRASPROCEDIMENTOS@", "", ""),
	MASCARA_PLURAL_LETRA_S_TEMPO(56, 0, "@PLURALLETRASTEMPO@", "", ""),
	MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_TOTAL(57, 0, "@PLURALLETRASCIRURGIAREALIZADATOTAL@", "", ""),
	MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO(58, 0, "@PLURALLETRASCIRURGIAREALIZADAPROCEDIMENTO@", "", ""),
	MASCARA_DIAS_DE_ESPERA(59, 0, "@DIASDEESPERA@", "", ""),
	MASCARA_TOTAL_REALIZADO(60, 0, "@TOTALREALIZADO@", "", ""),
	MASCARA_PORCENTAGEM_REALIZADA(61, 0, "@PORCENTAGEMREALIZADA@", "", ""),
	
	MASCARA_TIPO_FILA(62, 0,"@TIPOFILA@", "", ""),
	
	TEXTO_CIRURGIA(63, 0, "cirurgia", "", ""),
	TEXTO_ENTREGA(64, 0, "entrega", "", ""),
	
	TEXTO_RESUMO_CIRURGIAS_NAO_REALIZADAS(65, 0, "No mês de referência, não foi realizada nenhuma " + MASCARA_TIPO_FILA.getDescricao() + " em " + MASCARA_QUANTIDADE_FILAS.getDescricao() + " procedimento" + MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao() + " entre os dez com maior tempo de espera apontados no mês anterior:", "", ""),
	TEXTO_ITEM_CIRURGIAS_NAO_REALIZADAS(66, 0, MASCARA_DESCRICAO_PROCEDIMENTO.getDescricao() + " - esta fila tem " + MASCARA_PACIENTES_NA_FILA.getDescricao() + " usuário" + MASCARA_PLURAL_LETRA_S_PACIENTES.getDescricao() + ", com até " + MASCARA_DIAS_DE_ESPERA.getDescricao() + " dia" + MASCARA_PLURAL_LETRA_S_TEMPO.getDescricao() + " de espera.", "", ""),

	TEXTO_RESUMO_CIRURGIAS_REALIZADAS(67, 0, "Do total de " + MASCARA_TIPO_FILA.getDescricao() + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_TOTAL.getDescricao() + " realizada" + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_TOTAL.getDescricao() + " (" + MASCARA_TOTAL_REALIZADO.getDescricao() + "), foi possível observar a realização de apenas " + MASCARA_QUANTIDADE_CIRURGIAS_REALIZADAS.getDescricao() + " (" + MASCARA_PORCENTAGEM_REALIZADA.getDescricao() + "%) procedimentos nas filas com maior tempo de espera, conforme relacionado na anexo CODIGO_DOCUMENTO_SEI e descrito a seguir:", "", ""),
	TEXTO_ITEM_CIRURGIAS_REALIZADAS(68, 0, MASCARA_DESCRICAO_PROCEDIMENTO.getDescricao() + " - " + MASCARA_QUANTIDADE_CIRURGIAS_REALIZADAS.getDescricao() + " " + MASCARA_TIPO_FILA.getDescricao() + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao() + " realizada" + MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao() + ".", "", ""),
	
	QUANTIDADE_MAXIMA_ANALISE(69, 10, "Quantidade máxima de análise", "", "");
	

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
