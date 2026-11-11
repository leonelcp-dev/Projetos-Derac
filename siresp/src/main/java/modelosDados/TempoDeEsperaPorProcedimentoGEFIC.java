package modelosDados;

public class TempoDeEsperaPorProcedimentoGEFIC 
{

	@ExcelColumn(header = "Estabelecimento")
	private String estabelecimento;
	
	@ExcelColumn(header = "Especialidade")
	private String especialidade;
	
	@ExcelColumn(header = "Subespecialidade")
	private String subespecialidade;
	
	@ExcelColumn(header = "Procedimento")
	private String procedimento;
	
	@ExcelColumn(header = "Quantidade de pacientes")
	private String quantidadePacientes;
	
	@ExcelColumn(header = "Tempo médio de espera")
	private String tempoMedioEspera;
	
	@ExcelColumn(header = "Tempo máximo de espera")
	private String tempoMaximoEspera;
	
	private int tempoMaximoEsperaNumerico;
	
	public String getEspecialidade() {
		return especialidade;
	}

	public void setEspecialidade(String especialidade) {
		this.especialidade = especialidade;
	}
	
	public String getSubespecialidade() {
		return subespecialidade;
	}

	public void setSubespecialidade(String subespecialidade) {
		this.subespecialidade = subespecialidade;
	}

	public String getEstabelecimento() {
		return estabelecimento;
	}

	public void setEstabelecimento(String estabelecimento) {
		this.estabelecimento = estabelecimento;
	}
	
	public String getProcedimento() {
		return procedimento;
	}

	public void setProcedimento(String procedimento) {
		this.procedimento = procedimento;
	}

	public int getTempoMaximoEsperaNumerico() {
		return tempoMaximoEsperaNumerico;
	}

	public void setTempoMaximoEsperaNumerico(int tempoMaximoEsperaNumerico) {
		this.tempoMaximoEsperaNumerico = tempoMaximoEsperaNumerico;
	}

	public String getQuantidadePacientes() {
		return quantidadePacientes;
	}

	public void setQuantidadePacientes(String quantidadePacientes) {
		this.quantidadePacientes = quantidadePacientes;
	}

	public String getTempoMaximoEspera() {
		return tempoMaximoEspera;
	}

	public void setTempoMaximoEspera(String tempoMaximoEspera) {
		this.tempoMaximoEspera = tempoMaximoEspera;
	}

	public String getTempoMedioEspera() {
		return tempoMedioEspera;
	}

	public void setTempoMedioEspera(String tempoMedioEspera) {
		this.tempoMedioEspera = tempoMedioEspera;
	}
	
}
