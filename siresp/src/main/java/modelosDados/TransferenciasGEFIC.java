package modelosDados;

public class TransferenciasGEFIC 
{
	@ExcelColumn(header = "Paciente")
	private String paciente;
	
	@ExcelColumn(header = "Cpf")
	private String CPF;
	
	@ExcelColumn(header = "Data Transferência")
	private String dataTransferencia;
	
	@ExcelColumn(header = "Especialidade")
	private String especialidade;
	
	@ExcelColumn(header = "Subespecialidade")
	private String subespecialidade;
	
	@ExcelColumn(header = "Procedimento")
	private String procedimento;
	
	@ExcelColumn(header = "Estabelecimento Origem")
	private String estabelecimentoOrigem;
	
	@ExcelColumn(header = "Estabelecimento Destino")
	private String estabelecimentoDestino;
	
	public TransferenciasGEFIC() 
	{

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

	public String getPaciente() {
		return paciente;
	}

	public void setPaciente(String paciente) {
		this.paciente = paciente;
	}

	public String getCPF() {
		return CPF;
	}

	public void setCPF(String cPF) {
		CPF = cPF;
	}

	public String getDataTransferencia() {
		return dataTransferencia;
	}

	public void setDataTransferencia(String dataTransferencia) {
		this.dataTransferencia = dataTransferencia;
	}

	public String getProcedimento() {
		return procedimento;
	}

	public void setProcedimento(String procedimento) {
		this.procedimento = procedimento;
	}

	public String getEstabelecimentoOrigem() {
		return estabelecimentoOrigem;
	}

	public void setEstabelecimentoOrigem(String estabelecimentoOrigem) {
		this.estabelecimentoOrigem = estabelecimentoOrigem;
	}

	public String getEstabelecimentoDestino() {
		return estabelecimentoDestino;
	}

	public void setEstabelecimentoDestino(String estabelecimentoDestino) {
		this.estabelecimentoDestino = estabelecimentoDestino;
	}
	
	
	
}
