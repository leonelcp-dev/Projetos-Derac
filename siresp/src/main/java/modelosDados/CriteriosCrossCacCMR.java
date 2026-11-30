package modelosDados;

public class CriteriosCrossCacCMR 
{
	
	//Critério = "sol=exe", então usa unidade solicitante
	//Critério = "exe=exe", então usa unidade executante
	//Demais critérios = "Solicitações Não Pertinentes", que será preenchido vazio no monitoramento
	
	@ExcelColumn(header = "Forma de Resolução")
	private String formaDeResolucao;
	
	@ExcelColumn(header = "CROSS")
	private String cross;
	
	@ExcelColumn(header = "Reclassificação CSRA")
	private String reclassificacaoCSRA;
	
	@ExcelColumn(header = "UR2  - usado no RDQA e talvez em mapa de fluxos (\"vazio\" = \"solicitações não pertinentes\"")
	private String ur2;
	
	@ExcelColumn(header = "UE2")
	private String ue2;
	
	@ExcelColumn(header = "Critério DERAC / *SIRESP")
	private String criterioDeracSiresp;
	
	@ExcelColumn(header = "Entendimento CSAPTA                 (caso será autorizado pelo auditor?)")
	private String entendimentoCSAPTA;

	public String getFormaDeResolucao() 
	{
		return formaDeResolucao;
	}

	public void setFormaDeResolucao(String formaDeResolucao) 
	{
		this.formaDeResolucao = formaDeResolucao;
	}

	public String getCross() {
		return cross;
	}

	public void setCross(String cross) {
		this.cross = cross;
	}

	public String getReclassificacaoCSRA() {
		return reclassificacaoCSRA;
	}

	public void setReclassificacaoCSRA(String reclassificacaoCSRA) {
		this.reclassificacaoCSRA = reclassificacaoCSRA;
	}

	public String getUr2() {
		return ur2;
	}

	public void setUr2(String ur2) {
		this.ur2 = ur2;
	}

	public String getUe2() {
		return ue2;
	}

	public void setUe2(String ue2) {
		this.ue2 = ue2;
	}

	public String getCriterioDeracSiresp() {
		return criterioDeracSiresp;
	}

	public void setCriterioDeracSiresp(String criterioDeracSiresp) {
		this.criterioDeracSiresp = criterioDeracSiresp;
	}

	public String getEntendimentoCSAPTA() {
		return entendimentoCSAPTA;
	}

	public void setEntendimentoCSAPTA(String entendimentoCSAPTA) {
		this.entendimentoCSAPTA = entendimentoCSAPTA;
	}
	
	

	
}
