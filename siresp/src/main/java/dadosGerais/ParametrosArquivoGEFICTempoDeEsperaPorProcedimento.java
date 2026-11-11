package dadosGerais;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ParametrosArquivoGEFICTempoDeEsperaPorProcedimento {
		
	
	INDICE_COLUNA_ESTABELECIMENTO(0, 0, "Estabelecimento", "String", ""),
	INDICE_COLUNA_ESPECIALIDADE(1, 1, "Especialidade", "String", ""),
	INDICE_COLUNA_SUBESPECIALIDADE(2, 2, "Subespecialidade", "String", ""),
	INDICE_COLUNA_PROCEDIMENTO(3, 3, "Subespecialidade", "String", ""),
	INDICE_COLUNA_QUANTIDADE_PACIENTES(4, 4, "Quantidade de Pacientes", "Integer", ""),
	INDICE_COLUNA_TEMPO_MEDIO_DE_ESPERA(5, 5, "Tempo médio de espera", "Integer", ""),
	INDICE_COLUNA_TEMPO_MAXIMO_DE_ESPERA(6, 6, "Tempo máximo de espera", "Integer", ""),
	
	NOME_PLANILHA(42, 1, "tempo_espera", "", ""),
	
	LINHA_INICIAL_ARQUIVO(43, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	
	EXTENSAO_ARQUIVO_RELATORIO_BAIXADO(44, 0, "xlsx", "", ""),
	
	TEXTO_DIAS(45, 0, "dias", "", "");
	

	private int idUnico;
	private int indice;
	private String descricao;
	private String tipo;
	private String formato;
			
	ParametrosArquivoGEFICTempoDeEsperaPorProcedimento(int idUnico, int indice, String descricao, String tipo, String formato)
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
	
    private static final Map<Integer, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento> POR_ID_UNICO =
        Arrays.stream(values()).collect(Collectors.toUnmodifiableMap(ParametrosArquivoGEFICTempoDeEsperaPorProcedimento::getIdUnico, Function.identity()));

    public static ParametrosArquivoGEFICTempoDeEsperaPorProcedimento poIdUnico(int idUnico) {
        return POR_ID_UNICO.get(idUnico); // pode retornar null se não existir
    }

}
