package modelosDados;

public class EntradasGEFIC {
	
	private String siglaEstabelecimento;
	
	@ExcelColumn(header = "Estabelecimento")
	private String estabelecimento;
	
	@ExcelColumn(header = "Paciente")
	private String paciente;
	
	@ExcelColumn(header = "Data Indicação", pattern = "dd/mm/yyyy")
	private String dataIndicacao;
	
	@ExcelColumn(header = "Data Entrada", pattern = "dd/mm/yyyy")
	private String dataEntrada;
	
	@ExcelColumn(header = "Tempo em dias entre datas")
	private String tempoEmDiasEntreDatas;
	
	@ExcelColumn(header = "Data nascimento", pattern = "dd/mm/yyyy")
	private String dataNascimento;
	
	@ExcelColumn(header = "Idade")
	private String idade;
	
	@ExcelColumn(header = "Especialidade")
	private String especialidade;
	
	@ExcelColumn(header = "Subespecialidade")
	private String subespecialidade;
	
	@ExcelColumn(header = "Procedimento")
	private String procedimento;
	
	private int tempoEmDiasEntreDatasNumerico;
	
	public String getPaciente() {
		return paciente;
	}
	
	public void setPaciente(String paciente) {
		this.paciente = paciente;
	}

	public String getIdade() {
		return idade;
	}

	public void setIdade(String idade) {
		this.idade = idade;
	}

	public String getDataNascimento() {
		return dataNascimento;
	}

	public void setDataNascimento(String dataNascimento) {
		this.dataNascimento = dataNascimento;
	}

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

	public String getProcedimento() {
		return procedimento;
	}

	public void setProcedimento(String procedimento) {
		this.procedimento = procedimento;
	}

	public String getSiglaEstabelecimento() {
		return siglaEstabelecimento;
	}

	public void setSiglaEstabelecimento(String siglaEstabelecimento) {
		this.siglaEstabelecimento = siglaEstabelecimento;
	}

	public String getEstabelecimento() {
		return estabelecimento;
	}

	public void setEstabelecimento(String estabelecimento) {
		this.estabelecimento = estabelecimento;
	}

	public String getDataIndicacao() {
		return dataIndicacao;
	}

	public void setDataIndicacao(String dataIndicacao) {
		this.dataIndicacao = dataIndicacao;
	}

	public String getDataEntrada() {
		return dataEntrada;
	}

	public void setDataEntrada(String dataEntrada) {
		this.dataEntrada = dataEntrada;
	}

	public String getTempoEmDiasEntreDatas() {
		return tempoEmDiasEntreDatas;
	}

	public void setTempoEmDiasEntreDatas(String tempoEmDiasEntreDatas) {
		this.tempoEmDiasEntreDatas = tempoEmDiasEntreDatas;
	}

	public int getTempoEmDiasEntreDatasNumerico() {
		return tempoEmDiasEntreDatasNumerico;
	}

	public void setTempoEmDiasEntreDatasNumerico(int tempoEmDiasEntreDatasNumerico) {
		this.tempoEmDiasEntreDatasNumerico = tempoEmDiasEntreDatasNumerico;
	}

}
