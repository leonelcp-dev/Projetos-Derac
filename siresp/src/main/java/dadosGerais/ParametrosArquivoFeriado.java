package dadosGerais;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ParametrosArquivoFeriado {
		
	INDICE_COLUNA_DATA(0, 0, "Data", "date", ""),
	INDICE_COLUNA_FERIADO(1, 1, "Feriado", "String", ""),
	
	LINHA_INICIAL_ARQUIVO(3, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	
	NOME_PLANILHA_CONSOLIDADA(4, 0, "Feriados", "", ""),
	
	EXTENSAO_ARQUIVO_FERIADO(5, 0, "xlsx", "", "");

	

	private int idUnico;
	private int indice;
	private String descricao;
	private String tipo;
	private String formato;
			
	ParametrosArquivoFeriado(int idUnico, int indice, String descricao, String tipo, String formato)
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
	
    private static final Map<Integer, ParametrosArquivoFeriado> POR_ID_UNICO =
        Arrays.stream(values()).collect(Collectors.toUnmodifiableMap(ParametrosArquivoFeriado::getIdUnico, Function.identity()));

    public static ParametrosArquivoFeriado poIdUnico(int idUnico) {
        return POR_ID_UNICO.get(idUnico); // pode retornar null se não existir
    }

}
