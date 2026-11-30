package dadosGerais;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ParametrosArquivoCriteriosCrossCacCmr {
		
	
	INDICE_COLUNA_FORMA_DE_RESOLUCAO(0, 0, "Forma de Resolução", "String", ""),
	INDICE_COLUNA_CROSS(1, 1, "CROSS", "String", ""),
	INDICE_COLUNA_RECLASSIFICACAO_CSRA(2, 2, "Reclassificação CSRA", "String", ""),
	INDICE_COLUNA_UR2(3, 3, "UR2  - usado no RDQA e talvez em mapa de fluxos (\"vazio\" = \"solicitações não pertinentes\"", "String", ""),
	INDICE_COLUNA_UE2(4, 4, "UE2", "Integer", ""),
	INDICE_COLUNA_CRITERIOS_DERAC_SIRESP(5, 5, "Critério DERAC / *SIRESP", "Integer", ""),
	INDICE_COLUNA_ENTENDIMENTO_CSAPTA(6, 6, "Entendimento CSAPTA                 (caso será autorizado pelo auditor?)", "Integer", ""),
	
	NOME_PLANILHA(40, 1, "critérios CROSS CAC CMR", "", ""),
	
	LINHA_INICIAL_PLANILHA(43, 2, "Ajustado de acordo com o Java, no arquivo é a linha 3", "", ""),
	
	EXTENSAO_ARQUIVO_RELATORIO(46, 0, "xlsx", "", ""),
	
	TEXTO_SOLICITANTE_EXECUTANTE(63, 0, "sol=exe", "", ""),
	TEXTO_EXECUTANTE_EXECUTANTE(64, 0, "exe=exe", "", "");
	

	private int idUnico;
	private int indice;
	private String descricao;
	private String tipo;
	private String formato;
			
	ParametrosArquivoCriteriosCrossCacCmr(int idUnico, int indice, String descricao, String tipo, String formato)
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
	
    private static final Map<Integer, ParametrosArquivoCriteriosCrossCacCmr> POR_ID_UNICO =
        Arrays.stream(values()).collect(Collectors.toUnmodifiableMap(ParametrosArquivoCriteriosCrossCacCmr::getIdUnico, Function.identity()));

    public static ParametrosArquivoCriteriosCrossCacCmr poIdUnico(int idUnico) {
        return POR_ID_UNICO.get(idUnico); // pode retornar null se não existir
    }

}
