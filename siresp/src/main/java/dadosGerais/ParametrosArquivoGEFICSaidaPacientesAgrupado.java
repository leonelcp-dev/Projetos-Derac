package dadosGerais;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ParametrosArquivoGEFICSaidaPacientesAgrupado {
		

	INDICE_COLUNA_ESTABELECIMENTO(0, 0, "Estabelecimento", "String", ""),
	INDICE_COLUNA_COMPETENCIA(1, 1, "Competência", "Date mês/ano", "mmm/yyyy"),
	INDICE_COLUNA_PACIENTE(2, 2, "Paciente", "String", ""),
	INDICE_COLUNA_DATA_SAIDA(3, 3, "Data saída", "Date", "dd/MM/yyyy"),
	INDICE_COLUNA_MOTIVO_SAIDA(4, 4, "Motivo saída", "String", ""),
	INDICE_COLUNA_DATA_NASCIMENTO(5, 5, "Data nascimento", "Date", "dd/MM/yyyy"),
	INDICE_COLUNA_IDADE(6, 6, "Idade", "Integer", ""),
	INDICE_COLUNA_ESPECIALIDADE(7, 7, "Especialidade", "String", ""),
	INDICE_COLUNA_SUBESPECIALIDADE(8, 8, "Subespecialidade", "String", ""),
	INDICE_COLUNA_PROCEDIMENTO(9, 9, "Procedimento", "String", ""),
	INDICE_COLUNA_SITUACAO(10, 10, "Situação", "String", ""),
	
	NOME_PLANILHA(41, 0, "saidas_pacientes", "", ""),
	
	TEXTO_MOTIVO_OUTROS(42, 0, "OUTROS", "", ""),
	
	LINHA_INICIAL_ARQUIVO(43, 1, "Ajustado de acordo com o Java, no arquivo é a linha 2", "", ""),
	
	EXTENSAO_ARQUIVO_RELATORIO_BAIXADO(44, 0, "xlsx", "", "");
	

	private int idUnico;
	private int indice;
	private String descricao;
	private String tipo;
	private String formato;
			
	ParametrosArquivoGEFICSaidaPacientesAgrupado(int idUnico, int indice, String descricao, String tipo, String formato)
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
	
    private static final Map<Integer, ParametrosArquivoGEFICSaidaPacientesAgrupado> POR_ID_UNICO =
        Arrays.stream(values()).collect(Collectors.toUnmodifiableMap(ParametrosArquivoGEFICSaidaPacientesAgrupado::getIdUnico, Function.identity()));

    public static ParametrosArquivoGEFICSaidaPacientesAgrupado poIdUnico(int idUnico) {
        return POR_ID_UNICO.get(idUnico); // pode retornar null se não existir
    }

}
