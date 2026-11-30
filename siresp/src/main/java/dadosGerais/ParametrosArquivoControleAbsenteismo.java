package dadosGerais;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ParametrosArquivoControleAbsenteismo {
		
	
	INDICE_COLUNA_MES(0, 0, "Mês", "Integer", ""),
	INDICE_COLUNA_ANO(1, 1, "Ano", "Integer", ""),
	INDICE_COLUNA_RECEPCAO_FECHADA(2, 2, "Recepção Fechada", "String", ""),
	INDICE_COLUNA_ABSENTEISMO_EXECUTADO(3, 3, "Absenteísmo Executado", "String", ""),
	
	NOME_PLANILHA(40, 1, "Controle", "", ""),
	
	LINHA_INICIAL_PLANILHA(43, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	
	EXTENSAO_ARQUIVO_RELATORIO(46, 0, "xlsx", "", ""),
	TEXTO_SIM(47, 1, "SIM", "", ""),
	TEXTO_NAO(48, 1, "NÃO", "", "");
	

	private int idUnico;
	private int indice;
	private String descricao;
	private String tipo;
	private String formato;
			
	ParametrosArquivoControleAbsenteismo(int idUnico, int indice, String descricao, String tipo, String formato)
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
	
    private static final Map<Integer, ParametrosArquivoControleAbsenteismo> POR_ID_UNICO =
        Arrays.stream(values()).collect(Collectors.toUnmodifiableMap(ParametrosArquivoControleAbsenteismo::getIdUnico, Function.identity()));

    public static ParametrosArquivoControleAbsenteismo poIdUnico(int idUnico) {
        return POR_ID_UNICO.get(idUnico); // pode retornar null se não existir
    }

}
