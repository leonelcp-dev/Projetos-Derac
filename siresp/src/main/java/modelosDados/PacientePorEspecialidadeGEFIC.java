package modelosDados;

public class PacientePorEspecialidadeGEFIC 
{
	@ExcelColumn(header = "Estabelecimento")
	private String estabelecimento;
	
	@ExcelColumn(header = "Especialidade")
	private String especialidade;
	
	@ExcelColumn(header = "Subespecialidade")
	private String subespecialidade;
	
	@ExcelColumn(header = "Total pacientes")
	private String totalPacientes;
	
	private int totalPacientesNumerico;
	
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
	
	public int getTotalPacientesNumerico() {
		return totalPacientesNumerico;
	}

	public void setTotalPacientesNumerico(int totalPacientesNumerico) {
		this.totalPacientesNumerico = totalPacientesNumerico;
	}

	public String getTotalPacientes() {
		return totalPacientes;
	}

	public void setTotalPacientes(String totalPacientes) {
		this.totalPacientes = totalPacientes;
	}
	
}
