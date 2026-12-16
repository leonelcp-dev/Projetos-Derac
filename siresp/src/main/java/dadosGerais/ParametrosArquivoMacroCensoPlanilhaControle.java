package dadosGerais;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ParametrosArquivoMacroCensoPlanilhaControle {
	

	INDICE_COLUNA_1_BP(0, 0, "1 BP", "", ""),
	INDICE_COLUNA_2_CHPEO(1, 1, "2 CHPEO", "", ""),
	INDICE_COLUNA_3_HMCP(2, 2, "3 HMCP", "", ""),
	INDICE_COLUNA_4_IMC(3, 3, "4 IMC", "", ""),
	INDICE_COLUNA_5_HMMG(4, 4, "5 HMMG", "", ""),
	INDICE_COLUNA_6_IPH(5, 5, "6 IPH", "", ""),
	INDICE_COLUNA_7_MATER(6, 6, "7 MATER", "", ""),
	INDICE_COLUNA_CAPS_AD_SUDOESTE(7, 7, "CAPS AD SUDOESTE", "", ""),
	INDICE_COLUNA_CAPS_ANTONIO_ORLANDO(8, 8, "CAPS ANTONIO ORLANDO", "", ""),
	INDICE_COLUNA_CAPS_DAVID(9, 9, "CAPS DAVID", "", ""),
	INDICE_COLUNA_CAPS_ESPERANCA(10, 10, "CAPS ESPERANCA", "", ""),
	INDICE_COLUNA_CAPS_ESTACAO(11, 11, "CAPS ESTACAO", "", ""),
	INDICE_COLUNA_CAPS_INDEPENDENCIA(12, 12, "CAPS INDEPENDENCIA", "", ""),
	INDICE_COLUNA_CAPS_INTEGRACAO(13, 13, "CAPS INTEGRACAO", "", ""),
	INDICE_COLUNA_CAPS_NOVO_TEMPO(14, 14, "CAPS NOVO TEMPO", "", ""),
	INDICE_COLUNA_CAPS_REVIVER(15, 15, "CAPS REVIVER", "", ""),
	INDICE_COLUNA_CAPS_RODA_VIVA(16, 16, "CAPS RODA VIVA", "", ""),
	INDICE_COLUNA_CAPS_SUL(17, 17, "CAPS_SUL", "", ""),

	LINHA_INICIAL_ARQUIVO(18, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	
	NOME_PLANILHA(19, 0, "Plan2", "", ""),
	NOME_ARQUIVO(20, 0, "Processar censo.xlsm", "", ""),
	
	EXTENSAO_ARQUIVO(21, 0, "xlsx", "", ""), 
	TEXTO_INDICE_COLUNA(22, 0, "INDICE_COLUNA_", "", "");
	

	private int idUnico;
	private int indice;
	private String descricao;
	private String tipo;
	private String formato;
			
	ParametrosArquivoMacroCensoPlanilhaControle(int idUnico, int indice, String descricao, String tipo, String formato)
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
	
    private static final Map<Integer, ParametrosArquivoMacroCensoPlanilhaControle> POR_ID_UNICO =
        Arrays.stream(values()).collect(Collectors.toUnmodifiableMap(ParametrosArquivoMacroCensoPlanilhaControle::getIdUnico, Function.identity()));

    public static ParametrosArquivoMacroCensoPlanilhaControle poIdUnico(int idUnico) {
        return POR_ID_UNICO.get(idUnico); // pode retornar null se não existir
    }

}
