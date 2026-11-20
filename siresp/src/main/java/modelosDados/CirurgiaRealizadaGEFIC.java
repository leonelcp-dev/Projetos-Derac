package modelosDados;

public class CirurgiaRealizadaGEFIC 
{
	
	//Tempo de espera (Execução - indicação)	Tempo médio de Espera	Tempo máximo de Espera	Observações

	
	@ExcelColumn(header = "Iniciais da usuária")
	private String iniciaisDaUsuaria;
	
	@ExcelColumn(header = "Paciente")
	private String paciente;
	
	@ExcelColumn(header = "Idade")
	private String idade;
	
	@ExcelColumn(header = "Priorização")
	private String priorizacao;
	
	@ExcelColumn(header = "Especialidade")
	private String especialidade;
	
	@ExcelColumn(header = "Subespecialidade")
	private String subespecialidade;
	
	@ExcelColumn(header = "Procedimento")
	private String procedimento;
	
	@ExcelColumn(header = "CID")
	private String CID;
	
	@ExcelColumn(header = "Data indicação")
	private String dataIndicacao;
	
	@ExcelColumn(header = "Data de inserção")
	private String dataInsercao;
	
	@ExcelColumn(header = "Data de execução")
	private String dataExecucao;
	
	@ExcelColumn(header = "Data de saída")
	private String dataSaida;
	
	@ExcelColumn(header = "Estabelecimento")
	private String estabelecimento;
	
	@ExcelColumn(header = "Situação")
	private String situacao;
	
	@ExcelColumn(header = "Cidade")
	private String cidade;
	
	@ExcelColumn(header = "Tempo de espera (Execução - indicação)")
	private String tempoDeEspera;
	
	@ExcelColumn(header = "Tempo médio de Espera")
	private String tempoMedioDeEspera;
	
	@ExcelColumn(header = "Tempo máximo de Espera")
	private String tempoMaximoDeEspera;
	
	@ExcelColumn(header = "Observações")
	private String observacoes;
	
	private int tempoEsperaNumerico;
	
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
	
	public String getPriorizacao() {
		return priorizacao;
	}

	public void setPriorizacao(String priorizacao) {
		this.priorizacao = priorizacao;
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
	
	public String getCID() {
		return CID;
	}

	public void setCID(String CID) {
		this.CID = CID;
	}
	
	public String getDataindicacao() {
		return dataIndicacao;
	}

	public void setDataindicacao(String dataIndicacao) {
		this.dataIndicacao = dataIndicacao;
	}
	
	public String getDatadeinsercao() {
		return dataInsercao;
	}

	public void setDatadeinsercao(String dataInsercao) {
		this.dataInsercao = dataInsercao;
	}
	
	public String getDatadeexecucao() {
		return dataExecucao;
	}

	public void setDatadeexecucao(String dataExecucao) {
		this.dataExecucao = dataExecucao;
	}
	
	public String getDatadesaida() {
		return dataSaida;
	}

	public void setDatadesaida(String dataSaida) {
		this.dataSaida = dataSaida;
	}
	
	public String getEstabelecimento() {
		return estabelecimento;
	}

	public void setEstabelecimento(String estabelecimento) {
		this.estabelecimento = estabelecimento;
	}
	
	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}
	
	public String getCidade() {
		return cidade;
	}

	public void setCidade(String cidade) {
		this.cidade = cidade;
	}
	
	public String getObservacoes() {
		return observacoes;
	}

	public void setObservacoes(String observacoes) {
		this.observacoes = observacoes;
	}

	public int getTempoEsperaNumerico() {
		return tempoEsperaNumerico;
	}

	public void setTempoEsperaNumerico(int tempoEsperaNumerico) {
		this.tempoEsperaNumerico = tempoEsperaNumerico;
	}

	public String getIniciaisDaUsuaria() {
		return iniciaisDaUsuaria;
	}

	public void setIniciaisDaUsuaria(String iniciaisDaUsuaria) {
		this.iniciaisDaUsuaria = iniciaisDaUsuaria;
	}

	public String getTempoDeEspera() {
		return tempoDeEspera;
	}

	public void setTempoDeEspera(String tempoDeEspera) {
		this.tempoDeEspera = tempoDeEspera;
	}

	public String getTempoMedioDeEspera() {
		return tempoMedioDeEspera;
	}

	public void setTempoMedioDeEspera(String tempoMedioDeEspera) {
		this.tempoMedioDeEspera = tempoMedioDeEspera;
	}

	public String getTempoMaximoDeEspera() {
		return tempoMaximoDeEspera;
	}

	public void setTempoMaximoDeEspera(String tempoMaximoDeEspera) {
		this.tempoMaximoDeEspera = tempoMaximoDeEspera;
	}
	
}
